from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import struct

root = Path(__file__).resolve().parents[1]
base = root / 'buildv161' / 'Diablo-M-Bot-v10.36.apk'
classes = Path(__file__).parent / 'dex/classes.dex'
out = Path(__file__).parent / 'unsigned.apk'
with ZipFile(base) as apk:
    entries = [(info, apk.read(info.filename)) for info in apk.infolist()
               if not info.filename.startswith('META-INF/')]
payload = {info.filename: data for info, data in entries}
payload['classes.dex'] = classes.read_bytes()
payload['assets/target.jpg'] = (root / 'assets/return/target.jpg').read_bytes()
payload['assets/navigate.jpg'] = (root / 'assets/return/navigate.jpg').read_bytes()
payload['assets/maps/sw-moonlit.jpg'] = (root / 'assets/maps/sw-moonlit.jpg').read_bytes()
payload['assets/maps/sw-glade.jpg'] = (root / 'assets/maps/sw-glade.jpg').read_bytes()
payload['assets/maps/sw-wicker.jpg'] = (root / 'assets/maps/sw-wicker.jpg').read_bytes()
manifest = bytearray(payload['AndroidManifest.xml'])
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
new_name = '10.37'
if old_name != '10.36':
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
put32(code_pos, 119)
payload['AndroidManifest.xml'] = bytes(manifest)
with ZipFile(out, 'w', ZIP_DEFLATED) as apk:
    map_assets = ('assets/maps/sw-moonlit.jpg', 'assets/maps/sw-glade.jpg', 'assets/maps/sw-wicker.jpg')
    for info, _ in entries:
        if info.filename not in map_assets:
            apk.writestr(info, payload[info.filename])
    for name in ('assets/maps/sw-moonlit.jpg', 'assets/maps/sw-glade.jpg', 'assets/maps/sw-wicker.jpg'):
        apk.writestr(name, payload[name])
