from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import struct

root = Path('projects/diablo-m-bot')
source = root / 'buildv89/Diablo-M-Bot-v6.4.apk'
out = root / 'buildv90/unsigned.apk'
with ZipFile(source) as apk:
    entries = [(info, apk.read(info.filename)) for info in apk.infolist()
               if not info.filename.startswith('META-INF/')]
payload = {info.filename: data for info, data in entries}
data = bytearray(payload['AndroidManifest.xml'])
def u16(pos): return struct.unpack_from('<H', data, pos)[0]
def u32(pos): return struct.unpack_from('<I', data, pos)[0]
def put32(pos, value): struct.pack_into('<I', data, pos, value)

pool = 8
count, flags, strings_start = u32(pool+8), u32(pool+16), u32(pool+20)
if flags & 0x100:
    raise RuntimeError('Unexpected UTF-8 string pool')
strings = []
for i in range(count):
    offset = u32(pool+28+4*i)
    pos = pool+strings_start+offset
    length = u16(pos)
    pos += 2
    strings.append((data[pos:pos+length*2].decode('utf-16le'), pos, length))
code_pos = None
name_value = None
pos = 8
while pos < len(data):
    chunk_type, chunk_size = u16(pos), u32(pos+4)
    if chunk_size < 8:
        raise RuntimeError('Malformed manifest chunk')
    if chunk_type == 0x102:
        element = strings[u32(pos+20)][0]
        attr_start, attr_size, attr_count = u16(pos+24), u16(pos+26), u16(pos+28)
        for i in range(attr_count):
            attr = pos+16+attr_start+i*attr_size
            name = strings[u32(attr+4)][0]
            if element == 'manifest' and name == 'versionCode':
                code_pos = attr+16
            elif element == 'manifest' and name == 'versionName':
                name_value = strings[u32(attr+8)]
    pos += chunk_size
if code_pos is None or name_value is None:
    raise RuntimeError('Manifest version fields missing')
old_name, string_pos, old_length = name_value
new_name = '6.5'
if old_length != len(new_name):
    raise RuntimeError('Version name length changed; string pool needs rebuilding')
data[string_pos:string_pos+old_length*2] = new_name.encode('utf-16le')
put32(code_pos, 47)
payload['AndroidManifest.xml'] = bytes(data)
payload['classes.dex'] = (root/'buildv90/dex/classes.dex').read_bytes()
payload['assets/target.jpg'] = (root/'assets/return/target.jpg').read_bytes()
payload['assets/navigate.jpg'] = (root/'assets/return/navigate.jpg').read_bytes()
with ZipFile(out, 'w', ZIP_DEFLATED) as apk:
    written = set()
    for info, _ in entries:
        apk.writestr(info, payload[info.filename]); written.add(info.filename)
    for name, content in payload.items():
        if name not in written:
            apk.writestr(name, content)
