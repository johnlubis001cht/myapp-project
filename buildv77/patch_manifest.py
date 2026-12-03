from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import struct
apk=Path('projects/diablo-m-bot/buildv77/stage/unsigned-v5.2.apk')
tmp=apk.with_suffix('.patched.apk')
with ZipFile(apk) as z:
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
o=8; code_at=name_at=None
while o<len(data):
    typ=u16(o); size=u32(o+4)
    if size<8: raise RuntimeError('bad chunk')
    if typ==0x102:
        element=strings[u32(o+20)][0]; start=u16(o+24); step=u16(o+26); n=u16(o+28)
        for j in range(n):
            a=o+16+start+j*step; name=strings[u32(a+4)][0]
            if element=='manifest' and name=='versionCode': code_at=a+16
            if element=='manifest' and name=='versionName':
                val=strings[u32(a+4)][0]
                if val!='versionName': pass
                name_index=u32(a+8)
                existing=strings[name_index]
                if existing[2]!=3: raise RuntimeError('unexpected version string length')
                data[existing[1]:existing[1]+6]='5.2'.encode('utf-16le')
    o+=size
if code_at is None: raise RuntimeError('versionCode missing')
put32(code_at,34)
with ZipFile(tmp,'w',ZIP_DEFLATED) as z:
    for info,b in entries:
        z.writestr(info,bytes(data) if info.filename=='AndroidManifest.xml' else b)
tmp.replace(apk)
