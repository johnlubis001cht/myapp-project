from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import struct

root = Path(__file__).resolve().parents[1]
base = root / 'buildv255/Diablo-M-Bot-v10.122.apk'
classes = Path(__file__).parent / 'dex/classes.dex'
out = Path(__file__).parent / 'unsigned.apk'
with ZipFile(base) as apk:
    entries = [(info, apk.read(info.filename)) for info in apk.infolist()
               if not info.filename.startswith('META-INF/')]
payload = {info.filename: data for info, data in entries}
payload['classes.dex'] = classes.read_bytes()
payload['assets/mines.jpg'] = (root / 'assets/mines.jpg').read_bytes()
payload['assets/gems.jpg'] = (root / 'assets/gems.jpg').read_bytes()
payload['assets/pickaxe.jpg'] = (root / 'assets/pickaxe.jpg').read_bytes()
payload['assets/hand.jpg'] = (root / 'assets/hand.jpg').read_bytes()
payload['assets/target.jpg'] = (root / 'assets/return/target.jpg').read_bytes()
payload['assets/target2.jpg'] = (root / 'assets/return/target2.jpg').read_bytes()
payload['assets/navigate.jpg'] = (root / 'assets/return/navigate.jpg').read_bytes()
payload['assets/maps/sw-moonlit.jpg'] = (root / 'assets/maps/sw-moonlit.jpg').read_bytes()
payload['assets/maps/sw-glade.jpg'] = (root / 'assets/maps/sw-glade.jpg').read_bytes()
payload['assets/maps/sw-wicker.jpg'] = (root / 'assets/maps/sw-wicker.jpg').read_bytes()
manifest = bytearray(payload['AndroidManifest.xml'])
def add_storage_permissions(data):
    def u16at(pos): return struct.unpack_from('<H', data, pos)[0]
    def u32at(pos): return struct.unpack_from('<I', data, pos)[0]
    pool = 8
    pool_size = u32at(pool + 4)
    count = u32at(pool + 8)
    style_count = u32at(pool + 12)
    flags = u32at(pool + 16)
    strings_start = u32at(pool + 20)
    styles_start = u32at(pool + 24)
    if flags & 0x100:
        raise RuntimeError('Expected UTF-16 manifest string pool')
    strings = []
    for i in range(count):
        pos = pool + strings_start + u32at(pool + 28 + 4*i)
        length = u16at(pos)
        strings.append(data[pos+2:pos+2+length*2].decode('utf-16le'))
    required = ['uses-permission', 'name', 'http://schemas.android.com/apk/res/android',
                'android.permission.READ_EXTERNAL_STORAGE', 'android.permission.WRITE_EXTERNAL_STORAGE']
    indices = {}
    for value in required:
        if value in strings: indices[value] = strings.index(value)
        else: indices[value] = len(strings); strings.append(value)
    if strings == [data[pool + strings_start + u32at(pool + 28 + 4*i) + 2:pool + strings_start + u32at(pool + 28 + 4*i) + 2 + u16at(pool + strings_start + u32at(pool + 28 + 4*i))*2].decode('utf-16le') for i in range(count)]:
        return data
    if style_count:
        raise RuntimeError('Cannot extend a styled manifest string pool')
    offsets=[]; blob=bytearray()
    for value in strings:
        offsets.append(len(blob)); raw=value.encode('utf-16le'); blob += struct.pack('<H',len(value))+raw+b'\0\0'
    new_count=len(strings); new_strings_start=28+4*new_count
    new_pool_size=new_strings_start+len(blob)
    pool_header=struct.pack('<HH6I',0x0001,28,new_pool_size,new_count,0,flags,new_strings_start,0)
    new_pool=pool_header+b''.join(struct.pack('<I',off) for off in offsets)+blob
    data=data[:pool]+new_pool+data[pool+pool_size:]
    struct.pack_into('<I',data,4,len(data))
    root_strings=strings
    def start_node(name):
        name_idx=indices['name']; ns_idx=indices['http://schemas.android.com/apk/res/android']; value_idx=indices[name]
        attr=struct.pack('<IIIHBBI',ns_idx,name_idx,value_idx,8,0,3,value_idx)
        ext=struct.pack('<IIHHHHHH',0xffffffff,indices['uses-permission'],20,20,1,0,0,0)
        return struct.pack('<HHIII',0x0102,16,56,0,0xffffffff)+ext+attr
    def end_node():
        return struct.pack('<HHIII',0x0103,16,24,0,0xffffffff)+struct.pack('<II',0xffffffff,indices['uses-permission'])
    nodes=b''.join(start_node(permission)+end_node() for permission in required[3:])
    pos=8
    while pos<len(data):
        typ=u16at(pos); size=u32at(pos+4)
        if typ==0x0102:
            element_idx=u32at(pos+20)
            if root_strings[element_idx]=='application':
                data=data[:pos]+nodes+data[pos:]
                struct.pack_into('<I',data,4,len(data))
                return bytes(data)
        pos+=size
    raise RuntimeError('Manifest application node missing')
manifest = bytearray(add_storage_permissions(manifest))
def u16(pos): return struct.unpack_from('<H', manifest, pos)[0]
def u32(pos): return struct.unpack_from('<I', manifest, pos)[0]
def put32(pos, value): struct.pack_into('<I', manifest, pos, value)
pool = 8
count = u32(pool + 8)
strings_start = u32(pool + 20)
strings = []
for i in range(count):
    offset = u32(pool + 28 + 4 * i)
    pos = pool + strings_start + offset
    length = u16(pos)
    pos += 2
    strings.append((manifest[pos:pos + length * 2].decode('utf-16le'), pos, length))
code_pos = name_value = None
pos = 8
while pos < len(manifest):
    chunk_type, chunk_size = u16(pos), u32(pos + 4)
    if chunk_size < 8:
        raise RuntimeError('Malformed manifest chunk')
    if chunk_type == 0x102:
        element = strings[u32(pos + 20)][0]
        attr_start, attr_size, attr_count = u16(pos + 24), u16(pos + 26), u16(pos + 28)
        for i in range(attr_count):
            attr = pos + 16 + attr_start + i * attr_size
            name = strings[u32(attr + 4)][0]
            if element == 'manifest' and name == 'versionCode':
                code_pos = attr + 16
            elif element == 'manifest' and name == 'versionName':
                name_value = strings[u32(attr + 8)]
    pos += chunk_size
if code_pos is None or name_value is None:
    raise RuntimeError('Manifest version fields missing')
old_name, string_pos, old_length = name_value
new_name = '10.123'
if old_name != '10.122':
    raise RuntimeError(f'Unexpected base version name: {old_name}')
if old_length != len(new_name):
    index = next(i for i, value in enumerate(strings) if value[0] == old_name)
    entry_offset = u32(pool + 28 + 4 * index)
    pool_size = u32(pool + 4)
    styles_start = u32(pool + 24)
    if len(new_name) != old_length + 1:
        raise RuntimeError('This build patch expects a one-character version-name increase')
    manifest[string_pos - 2:string_pos] = struct.pack('<H', len(new_name))
    manifest[string_pos:string_pos + old_length * 2] = new_name[:old_length].encode('utf-16le')
    manifest[string_pos + old_length * 2:string_pos + old_length * 2] = new_name[-1].encode('utf-16le')
    for i in range(count):
        off_pos = pool + 28 + 4 * i
        offset = u32(off_pos)
        if offset > entry_offset:
            put32(off_pos, offset + 2)
    manifest[pool + pool_size + 2:pool + pool_size + 2] = b'\0\0'
    put32(pool + 4, pool_size + 4)
    if styles_start:
        put32(pool + 24, styles_start + 4)
    put32(4, u32(4) + 4)
    if code_pos >= pool + pool_size:
        code_pos += 4
else:
    manifest[string_pos:string_pos + old_length * 2] = new_name.encode('utf-16le')
put32(code_pos, 205)
payload['AndroidManifest.xml'] = bytes(manifest)
with ZipFile(out, 'w', ZIP_DEFLATED) as apk:
    map_assets = ('assets/maps/sw-moonlit.jpg', 'assets/maps/sw-glade.jpg', 'assets/maps/sw-wicker.jpg')
    for info, _ in entries:
        if info.filename not in map_assets and info.filename not in ('assets/mines.jpg', 'assets/gems.jpg', 'assets/pickaxe.jpg', 'assets/hand.jpg'):
            apk.writestr(info, payload[info.filename])
    for name in ('assets/maps/sw-moonlit.jpg', 'assets/maps/sw-glade.jpg', 'assets/maps/sw-wicker.jpg'):
        apk.writestr(name, payload[name])
    for name in ('assets/mines.jpg', 'assets/gems.jpg', 'assets/pickaxe.jpg', 'assets/hand.jpg'):
        apk.writestr(name, payload[name])
