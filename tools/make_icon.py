# Generates res/drawable/ic_launcher.png (pixel cat on a cozy green tile).
from PIL import Image
art = [
"................",
"................",
"..o.........o...",
"..oo.......oo...",
"..opo.....opo...",
"..owwooooowwo...",
"..owwwwwwwwwo...",
"..owewwwwwewo...",
"..owwwwpwwwwo...",
"..opwwwwwwwpo...",
"...owwwwwwwo....",
"..owwwwwwwwwo...",
"..owowwwwwowo...",
"...ooooooooo....",
"................",
"................",
]
pal = {'o':(74,58,48),'e':(74,58,48),'w':(251,241,225),'p':(242,160,168)}
S=16
im = Image.new("RGBA",(S,S),(0,0,0,0))
bg=(203,216,158); line=(94,75,60)
for y in range(S):
    for x in range(S):
        if 0<x<S-1 and 0<y<S-1: im.putpixel((x,y),bg)
for i in range(1,S-1):
    for p in [(i,0),(i,S-1),(0,i),(S-1,i)]: im.putpixel(p,line)
for y,row in enumerate(art):
    for x,ch in enumerate(row):
        if ch in pal: im.putpixel((x,y),pal[ch]+(255,))
im.resize((192,192),Image.NEAREST).save("res/drawable/ic_launcher.png")
