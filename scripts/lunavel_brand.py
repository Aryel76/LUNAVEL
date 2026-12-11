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
    # Cassy: compact smiling cassette with cyan and purple headphones.
    col=background
    def rr(a,b,c,d,r):
        xx=max(a+r-x,0,x-(c-r)); yy=max(b+r-y,0,y-(d-r))
        return a<=x<=c and b<=y<=d and xx*xx+yy*yy<=r*r
    if 27**2<(x-54)**2+(y-49)**2<32**2 and y<48: col=(126,85,245,255)
    if rr(24,43,84,78,7): col=(68,34,112,255)
    if rr(27,45,81,74,5): col=(246,196,153,255)
    if 49<y<54 and 28<x<80: col=(240,113,80,255)
    if 54<y<58 and 28<x<80: col=(255,174,80,255)
    if rr(34,53,74,68,7): col=(38,21,57,255)
    for cx in (43,65):
        if (x-cx)**2+(y-60)**2<6**2: col=(90,193,247,255)
        if (x-cx)**2+(y-60)**2<4.5**2: col=(17,24,48,255)
        if (x-cx+1.4)**2+(y-58.5)**2<1.7**2: col=(255,255,255,255)
    if 50<x<58 and abs(y-(70-0.13*(x-54)**2))<.9: col=(77,38,66,255)
    for a,c in ((19,30),(78,89)):
        if rr(a,47,c,66,5): col=(49,33,85,255)
        if rr(a+1,49,c-1,64,4): col=(56,221,246,255)
        if rr(a+3,51,c-3,62,3): col=(116,70,220,255)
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

# Cassy vector artwork for launcher, splash, widgets and theme-adaptive monochrome.
cassy_vector = "<vector xmlns:android=\"http://schemas.android.com/apk/res/android\" android:width=\"108dp\" android:height=\"108dp\" android:viewportWidth=\"108\" android:viewportHeight=\"108\">\n    <path android:strokeColor=\"#B065FF\" android:strokeWidth=\"5\" android:fillColor=\"#00000000\" android:pathData=\"M24,52 C24,9 84,9 84,52\"/>\n    <path android:fillColor=\"#492A76\" android:pathData=\"M31,42 L77,42 Q84,42 84,49 L84,71 Q84,79 77,79 L31,79 Q24,79 24,71 L24,49 Q24,42 31,42Z\"/>\n    <path android:fillColor=\"#F6C499\" android:pathData=\"M33,45 L75,45 Q81,45 81,51 L81,68 Q81,74 75,74 L33,74 Q27,74 27,68 L27,51 Q27,45 33,45Z\"/>\n    <path android:fillColor=\"#F07150\" android:pathData=\"M28,49 L80,49 L80,54 L28,54Z\"/>\n    <path android:fillColor=\"#FFAE50\" android:pathData=\"M28,54 L80,54 L80,58 L28,58Z\"/>\n    <path android:fillColor=\"#261539\" android:pathData=\"M41,53 L67,53 Q74,53 74,60 Q74,68 67,68 L41,68 Q34,68 34,60 Q34,53 41,53Z\"/>\n    <path android:fillColor=\"#5AC1F7\" android:pathData=\"M43,54 A6,6 0,1 1,43 66 A6,6 0,1 1,43 54Z M65,54 A6,6 0,1 1,65 66 A6,6 0,1 1,65 54Z\"/>\n    <path android:fillColor=\"#111830\" android:pathData=\"M43,55.5 A4.5,4.5 0,1 1,43 64.5 A4.5,4.5 0,1 1,43 55.5Z M65,55.5 A4.5,4.5 0,1 1,65 64.5 A4.5,4.5 0,1 1,65 55.5Z\"/>\n    <path android:fillColor=\"#FFFFFF\" android:pathData=\"M41,57 A1.5,1.5 0,1 1,41 60 A1.5,1.5 0,1 1,41 57Z M63,57 A1.5,1.5 0,1 1,63 60 A1.5,1.5 0,1 1,63 57Z\"/>\n    <path android:strokeColor=\"#4D2642\" android:strokeWidth=\"1.7\" android:strokeLineCap=\"round\" android:fillColor=\"#00000000\" android:pathData=\"M50,69 Q54,73 58,69\"/>\n    <path android:fillColor=\"#38DDF6\" android:pathData=\"M24,47 Q19,47 19,52 L19,61 Q19,66 24,66 Q30,66 30,61 L30,52 Q30,47 24,47Z M84,47 Q78,47 78,52 L78,61 Q78,66 84,66 Q89,66 89,61 L89,52 Q89,47 84,47Z\"/>\n    <path android:fillColor=\"#7446DC\" android:pathData=\"M24,51 Q22,51 22,54 L22,59 Q22,62 24,62 Q27,62 27,59 L27,54 Q27,51 24,51Z M84,51 Q81,51 81,54 L81,59 Q81,62 84,62 Q86,62 86,59 L86,54 Q86,51 84,51Z\"/>\n</vector>\n"
cassy_mono = "<vector xmlns:android=\"http://schemas.android.com/apk/res/android\" android:width=\"108dp\" android:height=\"108dp\" android:viewportWidth=\"108\" android:viewportHeight=\"108\">\n    <path android:strokeColor=\"#FFFFFF\" android:strokeWidth=\"5\" android:fillColor=\"#00000000\" android:pathData=\"M24,52 C24,9 84,9 84,52\"/>\n    <path android:fillColor=\"#FFFFFF\" android:fillType=\"evenOdd\" android:pathData=\"M31,42 L77,42 Q84,42 84,49 L84,71 Q84,79 77,79 L31,79 Q24,79 24,71 L24,49 Q24,42 31,42Z M43,53 A7,7 0,1 1,43 67 A7,7 0,1 1,43 53Z M65,53 A7,7 0,1 1,65 67 A7,7 0,1 1,65 53Z\"/>\n    <path android:fillColor=\"#FFFFFF\" android:pathData=\"M24,47 Q19,47 19,52 L19,61 Q19,66 24,66 L28,66 L28,47Z M84,47 Q89,47 89,52 L89,61 Q89,66 84,66 L80,66 L80,47Z\"/>\n</vector>\n"
for p in root.rglob("*.xml"):
    if any(part in ("build",".git") for part in p.parts): continue
    if ("composeResources" in p.parts or "res" in p.parts) and p.stem in {"mono","monochrome","ic_launcher_foreground","lunavel_icon"}:
        if p.read_text(encoding="utf-8").lstrip().startswith("<vector"):
            p.write_text(cassy_mono if p.stem=="monochrome" else cassy_vector,encoding="utf-8")

# Cassy variants use the same recognizable cassette silhouette and unique skin accessories.
skin_variants={
    "aurora": ("#B6A4F3","#8AD5D1","#F1BC9D","#5AC1F7"),
    "retro": ("#D4A06B","#BF7357","#F1D2A2","#BAE0D2"),
    "vinyl": ("#C4C4C4","#E44B4B","#928B80","#F9D28C"),
    "neon": ("#EE53F9","#38DDF6","#22244D","#C1F4FF"),
    "editorial": ("#9C8074","#C5A48A","#EFE2CC","#766459"),
}
for name,(head,ear,body,eye) in skin_variants.items():
    art=cassy_vector.replace("#B065FF",head).replace("#38DDF6",ear).replace("#F6C499",body).replace("#5AC1F7",eye)
    if name=="vinyl":
        art=art.replace("</vector>",'<path android:fillColor="#D4C4A5" android:pathData="M43,82 L65,82 L60,88 L48,88 Z"/></vector>')
    if name=="neon":
        art=art.replace("</vector>",'<path android:strokeColor="#38DDF6" android:strokeWidth="1.5" android:fillColor="#00000000" android:pathData="M35,85 L45,85 L49,81 L54,90 L59,83 L72,83"/></vector>')
    target=root/"composeApp/src/commonMain/composeResources/drawable"/("cassy_"+name+".xml")
    target.write_text(art,encoding="utf-8")
