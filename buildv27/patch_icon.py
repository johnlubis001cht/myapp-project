import struct, zipfile
from pathlib import Path
APP=Path('/data/data/com.termux/files/home/projects/diablo-m-bot')
BASE=APP/'buildv8/base-patched.apk'
OUT=APP/'buildv27/icon-resources.apk'
PNG=APP/'res/drawable/ic_launcher.png'

def u8len(n):
    if n>0x7f:return bytes((0x80|(n>>8),n&255))
    return bytes((n,))
def u16len(n):
    if n>0x7fff:return struct.pack('<H',0x8000|(n>>16))+struct.pack('<H',n&0xffff)
    return struct.pack('<H',n)
def parse_pool(data, base=0):
    typ,hs,size=struct.unpack_from('<HHI',data,base)
    count,scount,flags,strings_start,styles_start=struct.unpack_from('<IIIII',data,base+8)
    offsets=struct.unpack_from('<'+'I'*count,data,base+hs) if count else ()
    strings=[]
    for off in offsets:
        q=base+strings_start+off
        if flags&0x100:
            n=data[q];q+=1
            if n&0x80:n=((n&0x7f)<<8)|data[q];q+=1
            n8=data[q];q+=1
            if n8&0x80:n8=((n8&0x7f)<<8)|data[q];q+=1
            strings.append(data[q:q+n8].decode('utf-8'))
        else:
            n=struct.unpack_from('<H',data,q)[0];q+=2
            if n&0x8000:n=((n&0x7fff)<<16)|struct.unpack_from('<H',data,q)[0];q+=2
            strings.append(data[q:q+n*2].decode('utf-16le'))
    return strings,flags,scount

def make_pool(strings,flags):
    utf8=bool(flags&0x100); data=b''; offsets=[]
    for s in strings:
        offsets.append(len(data))
        if utf8:
            b=s.encode('utf-8'); u=len(s.encode('utf-16le'))//2
            data+=u8len(u)+u8len(len(b))+b+b'\0'
        else:
            b=s.encode('utf-16le'); data+=u16len(len(b)//2)+b+b'\0\0'
    while len(data)%4:data+=b'\0'
    hs=28; start=hs+4*len(offsets)
    size=start+len(data)
    header=struct.pack('<HHI',1,hs,size)+struct.pack('<IIIII',len(strings),0,flags,start,0)
    return header+struct.pack('<'+'I'*len(offsets),*offsets)+data

def chunk(data,off):
    return struct.unpack_from('<HHI',data,off)

def patch_arsc(data):
    _,root_hs,_=chunk(data,0)
    children=[];p=root_hs
    while p<len(data):
        typ,hs,size=chunk(data,p); children.append((typ,data[p:p+size]));p+=size
    global_idx=next(i for i,(t,_) in enumerate(children) if t==1)
    gstrings,gflags,gstyles=parse_pool(children[global_idx][1])
    if 'res/drawable/ic_launcher.png' not in gstrings:gstrings.append('res/drawable/ic_launcher.png')
    file_index=gstrings.index('res/drawable/ic_launcher.png')
    children[global_idx]=(1,make_pool(gstrings,gflags))
    pkgidx=next(i for i,(t,_) in enumerate(children) if t==0x200)
    pkg=children[pkgidx][1];_,pkg_hs,pkg_size=chunk(pkg,0)
    type_off,last_type,key_off,last_key,type_id_off=struct.unpack_from('<IIIII',pkg,268)
    types,tflags,_=parse_pool(pkg,type_off)
    keys,kflags,_=parse_pool(pkg,key_off)
    if 'drawable' not in types:types.append('drawable')
    if 'ic_launcher' not in keys:keys.append('ic_launcher')
    type_index=types.index('drawable'); key_index=keys.index('ic_launcher')
    type_pool=make_pool(types,tflags);key_pool=make_pool(keys,kflags)
    body=[];q=pkg_hs
    while q<pkg_size:
        t,h,z=chunk(pkg,q);body.append(pkg[q:q+z]);q+=z
    sample_type=next(c for c in body if struct.unpack_from('<H',c)[0]==0x0201)
    config=sample_type[20:84]
    spec=struct.pack('<HHIB3sII',0x202,16,20,3,b'\0\0\0',1,0)
    entry=struct.pack('<HHI',8,0,key_index)+struct.pack('<HBBI',8,0,3,file_index)
    typ=struct.pack('<HHIBBHII',0x201,84,104,3,0,0,1,88)+config+struct.pack('<I',0)+entry
    body.extend([spec,typ])
    new_type_off=pkg_hs
    new_key_off=new_type_off+len(type_pool)
    rebuilt=bytearray(pkg[:pkg_hs])
    struct.pack_into('<IIIII',rebuilt,268,new_type_off,3,new_key_off,max(last_key, key_index+1),type_id_off)
    rebuilt+=type_pool+key_pool+b''.join(body)
    struct.pack_into('<I',rebuilt,4,len(rebuilt))
    children[pkgidx]=(0x200,bytes(rebuilt))
    out=bytearray(data[:root_hs])+b''.join(c for _,c in children)
    struct.pack_into('<I',out,4,len(out))
    return bytes(out)

def patch_manifest(data):
    _,root_hs,_=chunk(data,0)
    strings_pool=parse_pool(data,root_hs)[0]
    strings_pool.append('icon')
    icon_index=len(strings_pool)-1
    android_ns=strings_pool.index('http://schemas.android.com/apk/res/android')
    poolflags=parse_pool(data,root_hs)[1]
    old_pool=data[root_hs:root_hs+chunk(data,root_hs)[2]]
    new_pool=make_pool(strings_pool,poolflags)
    children=[];p=root_hs+len(old_pool);root_size=struct.unpack_from('<I',data,4)[0]
    # Iterate remaining chunks; resource map is replaced and application tag is extended.
    while p<root_size:
        typ,hs,size=chunk(data,p);c=bytearray(data[p:p+size])
        if typ==0x180:
            old_count=(size-hs)//4
            ids=list(struct.unpack_from('<'+'I'*old_count,data,p+hs)) if old_count else []
            if len(ids)<=icon_index:ids.extend([0]*(icon_index+1-len(ids)))
            ids[icon_index]=0x01010002
            c=bytearray(struct.pack('<HHI',0x180,8,8+4*len(ids))+struct.pack('<'+'I'*len(ids),*ids))
        elif typ==0x102:
            name_idx=struct.unpack_from('<I',data,p+20)[0]
            if name_idx<len(strings_pool) and strings_pool[name_idx]=='application':
                attr_start,attr_size,attr_count=struct.unpack_from('<HHH',data,p+24)
                attr_off=16+attr_start+attr_count*attr_size
                attr=struct.pack('<IIIHBBI',android_ns,icon_index,0xffffffff,8,0,1,0x7f030000)
                c[ attr_off:attr_off ]=attr
                struct.pack_into('<I',c,4,len(c))
                struct.pack_into('<H',c,28,attr_count+1)
        children.append(bytes(c));p+=size
    # Keep all original chunks except the string pool and rebuilt resource map.
    out=bytearray(data[:root_hs])+new_pool+b''.join(children)
    struct.pack_into('<I',out,4,len(out))
    return bytes(out)

with zipfile.ZipFile(BASE,'r') as zin:
    files={n:zin.read(n) for n in zin.namelist()}
files['resources.arsc']=patch_arsc(files['resources.arsc'])
files['AndroidManifest.xml']=patch_manifest(files['AndroidManifest.xml'])
files['res/drawable/ic_launcher.png']=PNG.read_bytes()
with zipfile.ZipFile(OUT,'w',zipfile.ZIP_DEFLATED) as zout:
    for name,data in files.items():zout.writestr(name,data)
print(OUT)
