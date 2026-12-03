from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import struct
src=Path('buildv81/Diablo-M-Bot-v5.6.apk')
out=Path('buildv82/stage/unsigned.apk')
with ZipFile(src) as z:
    entries=[(i,z.read(i.filename)) for i in z.infolist()]
data=bytearray(dict((i.filename,b) for i,b in entries)['AndroidManifest.xml'])
def u16(o): return struct.unpack_from('<H',data,o)[0]
def u32(o): return struct.unpack_from('<I',data,o)[0]
def put32(o,v): struct.pack_into('<I',data,o,v)
pool=8; count=u32(pool+8); flags=u32(pool+16); strings_start=u32(pool+20)
if flags & 0x100: raise RuntimeError('unexpected UTF-8 string pool')
strings=[]
for i in range(count):
    off=u32(pool+28+4*i); q=pool+strings_start+off; n=u16(q); q+=2
    strings.append((data[q:q+n*2].decode('utf-16le'),q,n))
o=8; code_at=None; version_name=None
while o<len(data):
    typ=u16(o); size=u32(o+4)
    if size<8: raise RuntimeError('bad chunk')
    if typ==0x102:
        element=strings[u32(o+20)][0]; start=u16(o+24); step=u16(o+26); n=u16(o+28)
        for j in range(n):
            a=o+16+start+j*step; name=strings[u32(a+4)][0]
            if element=='manifest' and name=='versionCode': code_at=a+16
            if element=='manifest' and name=='versionName': version_name=strings[u32(a+8)]
    o+=size
if code_at is None or version_name is None: raise RuntimeError('manifest version fields missing')
put32(code_at,39)
old=version_name[0]
encoded='5.7'.encode('utf-16le')
if version_name[2] != len('5.7'): raise RuntimeError('unexpected version string length')
data[version_name[1]:version_name[1]+len(encoded)]=encoded
payload={info.filename:body for info,body in entries}; payload['AndroidManifest.xml']=bytes(data); payload['classes.dex']=Path('buildv82/dex3/classes.dex').read_bytes()
with ZipFile(out,'w',ZIP_DEFLATED) as z:
    for info,_ in entries: z.writestr(info,payload[info.filename])
