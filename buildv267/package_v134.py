from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import struct

root = Path(__file__).resolve().parents[1]
base = Path('/data/data/com.termux/files/home/storage/downloads/Diablo M Bot/Diablo-M-Bot-v10.133.apk')
out = Path(__file__).parent / 'unsigned.apk'
with ZipFile(base) as src:
    entries = [(info, src.read(info.filename)) for info in src.infolist() if not info.filename.startswith('META-INF/')]
payload = {info.filename: data for info, data in entries}
data = bytearray(payload['AndroidManifest.xml'])
def u16(pos): return struct.unpack_from('<H', data, pos)[0]
def u32(pos): return struct.unpack_from('<I', data, pos)[0]
def put32(pos, val): struct.pack_into('<I', data, pos, val)
pool = 8
pool_size = u32(pool + 4)
count = u32(pool + 8)
flags = u32(pool + 16)
strings_start = u32(pool + 20)
if flags & 0x100:
    raise RuntimeError('Expected UTF-16 Android manifest string pool')
strings=[]
for i in range(count):
    pos=pool+strings_start+u32(pool+28+4*i)
    length=u16(pos)
    strings.append((data[pos+2:pos+2+length*2].decode('utf-16le'),pos+2,length))
code_pos=name_value=None
pos=8
while pos<len(data):
    typ,size=u16(pos),u32(pos+4)
    if size<8: raise RuntimeError('Malformed manifest chunk')
    if typ==0x0102:
        element=strings[u32(pos+20)][0]
        attr_start,attr_size,attr_count=u16(pos+24),u16(pos+26),u16(pos+28)
        for i in range(attr_count):
            attr=pos+16+attr_start+i*attr_size
            name=strings[u32(attr+4)][0]
            if element=='manifest' and name=='versionCode': code_pos=attr+16
            elif element=='manifest' and name=='versionName': name_value=strings[u32(attr+8)]
    pos+=size
if code_pos is None or name_value is None: raise RuntimeError('Manifest version fields not found')
old_name,string_pos,old_length=name_value
new_name='10.134'
if old_name!='10.133' or old_length!=len(new_name): raise RuntimeError(f'Unexpected base version: {old_name}')
data[string_pos:string_pos+old_length*2]=new_name.encode('utf-16le')
put32(code_pos,216)
payload['AndroidManifest.xml']=bytes(data)
payload['classes.dex']=Path(__file__).parent.joinpath('dexpatched/classes.dex').read_bytes()
with ZipFile(out,'w',ZIP_DEFLATED) as dst:
    for info,_ in entries:
        dst.writestr(info,payload[info.filename])
