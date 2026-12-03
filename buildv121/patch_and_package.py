from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import struct

root = Path(__file__).resolve().parents[1]
base = root / 'buildv120/Diablo-M-Bot-v9.5.apk'
classes = Path(__file__).parent / 'dex-final/classes.dex'
out = Path(__file__).parent / 'unsigned.apk'
with ZipFile(base) as apk:
    entries = [(info, apk.read(info.filename)) for info in apk.infolist()
               if not info.filename.startswith('META-INF/')]
payload = {info.filename: data for info, data in entries}
payload['classes.dex'] = classes.read_bytes()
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
new_name = '9.6'
if old_name != '9.5' or old_length != len(new_name):
    raise RuntimeError(f'Unexpected base version name: {old_name}')
manifest[string_pos:string_pos + old_length * 2] = new_name.encode('utf-16le')
put32(code_pos, 78)
payload['AndroidManifest.xml'] = bytes(manifest)
with ZipFile(out, 'w', ZIP_DEFLATED) as apk:
    for info, _ in entries:
        apk.writestr(info, payload[info.filename])
