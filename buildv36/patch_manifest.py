from pathlib import Path
from zipfile import ZipFile
import struct
src=Path('projects/diablo-m-bot/Test.apk')
out=Path('projects/diablo-m-bot/buildv36/AndroidManifest.xml')
with ZipFile(src) as z:
    data=bytearray(z.read('AndroidManifest.xml'))
def u16(o): return struct.unpack_from('<H',data,o)[0]
def u32(o): return struct.unpack_from('<I',data,o)[0]
def put16(o,v): struct.pack_into('<H',data,o,v)
def put32(o,v): struct.pack_into('<I',data,o,v)
pool=8
count=u32(pool+8); flags=u32(pool+16); strings_start=u32(pool+20)
if flags & 0x100: raise RuntimeError('expected UTF-16 string pool')
strings=[]
for i in range(count):
    off=u32(pool+28+4*i); q=pool+strings_start+off
    n=u16(q); q+=2
    strings.append((data[q:q+n*2].decode('utf-16le'),q,n))
name_indices={name:i for i,(name,_,_) in enumerate(strings)}
o=8; version_data=None; app_icon_attr=None; activity_offset=None
while o<len(data):
    typ=u16(o); size=u32(o+4)
    if size<8: raise RuntimeError('invalid chunk')
    if typ==0x102:
        element_name=strings[u32(o+20)][0]
        attr_start=u16(o+24); attr_size=u16(o+26); attr_count=u16(o+28)
        for j in range(attr_count):
            a=o+16+attr_start+j*attr_size
            attr_name=strings[u32(a+4)][0]
            if element_name=='manifest' and attr_name=='versionCode': version_data=a+16
            if element_name=='application' and attr_name=='icon': app_icon_attr=bytes(data[a:a+attr_size])
        if element_name=='activity' and activity_offset is None: activity_offset=o
    o+=size
if version_data is None or app_icon_attr is None or activity_offset is None: raise RuntimeError('required attributes missing')
put32(version_data,4)
if '2.0' not in name_indices: raise RuntimeError('versionName string missing')
_,q,n=strings[name_indices['2.0']]
if n!=3: raise RuntimeError('unexpected versionName length')
data[q:q+n*2]='2.2'.encode('utf-16le')
attr_start=u16(activity_offset+24); attr_size=u16(activity_offset+26); attr_count=u16(activity_offset+28)
for j in range(attr_count):
    a=activity_offset+16+attr_start+j*attr_size
    if strings[u32(a+4)][0]=='icon': raise RuntimeError('activity icon already set')
insert_at=activity_offset+u32(activity_offset+4)
data[insert_at:insert_at]=app_icon_attr
put16(activity_offset+28,attr_count+1)
put32(activity_offset+4,u32(activity_offset+4)+attr_size)
put32(4,u32(4)+attr_size)
out.write_bytes(data)
