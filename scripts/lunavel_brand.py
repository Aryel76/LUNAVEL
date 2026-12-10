"""Prepare LUNAVEL raster branding and visible strings for Android builds.
Uses only Python's standard library; leaves upstream legal notices intact.
"""
import pathlib, struct, zlib, re, math
root = pathlib.Path(__file__).resolve().parents[1]

def chunk(tag, data):
    return struct.pack(">I", len(data)) + tag + data + struct.pack(">I", zlib.crc32(tag + data) & 0xffffffff)

def polygon(x,y,points):
    hit=False
    for a,b in zip(points,points[1:]+points[:1]):
        if (a[1]>y)!=(b[1]>y) and x < (b[0]-a[0])*(y-a[1])/(b[1]-a[1])+a[0]:
            hit=not hit
    return hit

def pixel(x,y,background):
    # Luna, tres barras de audio y estrella: mismos colores del vector Android.
    col = background
    if (x-55)**2+(y-53)**2 < 32**2 and (x-69)**2+(y-44)**2 > 31**2:
        col=(182,164,243,255)
    for cx,h in [(58,19),(68,36),(78,19)]:
        dy=max(abs(y-54)-(h/2-3),0)
        if (x-cx)**2+dy**2<=9:
            col=(138,213,209,255)
    if polygon(x,y,[(83,27),(85,33),(91,35),(85,37),(83,43),(81,37),(75,35),(81,33)]):
        col=(241,188,157,255)
    return col

def raster(path, transparent=False, round_icon=False):
    data=path.read_bytes()
    if data[:8]!=b'\x89PNG\r\n\x1a\n': return
    w,h=struct.unpack(">II",data[16:24])
    rows=[]
    for j in range(h):
        row=bytearray([0])
        for i in range(w):
            vals=[]
            for dx,dy in [(0.25,0.25),(0.75,0.25),(0.25,0.75),(0.75,0.75)]:
                x=(i+dx)*108/w; y=(j+dy)*108/h
                bg=(24,34,56,255)
                if transparent or (round_icon and (x-54)**2+(y-54)**2>54**2): bg=(0,0,0,0)
                vals.append(pixel(x,y,bg))
            a=sum(v[3] for v in vals)
            row.extend([round(sum(v[k]*v[3] for v in vals)/a) if a else 0 for k in range(3)]+[round(a/4)])
        rows.append(row)
    path.write_bytes(b'\x89PNG\r\n\x1a\n'+chunk(b'IHDR',struct.pack(">IIBBBBB",w,h,8,6,0,0,0))+chunk(b'IDAT',zlib.compress(b''.join(rows),9))+chunk(b'IEND',b''))

for p in root.rglob("*.png"):
    if any(part in ("build",".git") for part in p.parts): continue
    if ("composeResources" in p.parts or "res" in p.parts) and p.stem in {"app_icon","circle_app_icon","ic_launcher","ic_launcher_round","ic_launcher_foreground"}:
        raster(p,transparent=p.stem=="ic_launcher_foreground",round_icon=p.stem in {"circle_app_icon","ic_launcher_round"})

# Only change visible app-branding string values, not service names or attribution.
protected=("credit","copyright","developer","license","lyrics_about","lyrics_feedback","devices_step","lastfm","discord","ltd_","listen_together")
for p in root.rglob("strings.xml"):
    if "composeResources" not in p.parts and "res" not in p.parts: continue
    raw=p.read_text(encoding="utf-8")
    def change(m):
        key, value=m.group(1),m.group(2)
        if any(k in key.lower() for k in protected): return m.group(0)
        value=re.sub(r"(?<![\w/.:])(?:Limusic|SimpMusic)(?![\w./])","LUNAVEL",value)
        return m.group(0).replace(m.group(2),value,1) if m.group(2) else m.group(0)
    new=re.sub(r'<string\s+name="([^"]+)"[^>]*>(.*?)</string>',change,raw,flags=re.S)
    if new!=raw:p.write_text(new,encoding="utf-8")
