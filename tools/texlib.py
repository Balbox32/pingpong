"""Small pixel-art toolkit: palettes, tileable noise, shading helpers."""
import numpy as np, os, zlib
from PIL import Image
ROOT=os.path.join(os.path.dirname(os.path.abspath(__file__)),'..','src','main','resources')
AS=os.path.join(ROOT,'assets','endupdate'); DA=os.path.join(ROOT,'data','endupdate')
def hx(s): s=s.lstrip('#'); return tuple(int(s[i:i+2],16) for i in (0,2,4))
def ramp(s): return [hx(c) for c in s.split()]
def rng(name): return np.random.default_rng(zlib.crc32(name.encode()))
def smooth(t): return t*t*(3-2*t)
def vnoise(r,n,cells,cy=None):
    """tileable value noise n x n with given cell count"""
    cy=cy or cells; g=r.random((cy,cells)); y,x=np.mgrid[0:n,0:n]; fx=x/n*cells; fy=y/n*cy
    x0=fx.astype(int);y0=fy.astype(int);tx=smooth(fx-x0);ty=smooth(fy-y0);x1=(x0+1)%cells;y1=(y0+1)%cy
    return (g[y0,x0]*(1-tx)+g[y0,x1]*tx)*(1-ty)+(g[y1,x0]*(1-tx)+g[y1,x1]*tx)*ty
def fbm(r,n,cells=3,oct=3,cy=None):
    a=np.zeros((n,n));w=1;t=0
    for i in range(oct):
        c=min(n,cells*2**i); a+=w*vnoise(r,n,c,min(n,(cy or cells)*2**i)); t+=w; w*=.55
    a/=t; return (a-a.min())/(np.ptp(a)+1e-9)
def idx(a,pal,bias=0):
    """value 0..1 -> palette by rank so every tone is used in a controlled share"""
    n=len(pal); i=np.clip((a*n+bias).astype(int),0,n-1); return np.array(pal)[i]
def rank(a):
    o=a.ravel().argsort().argsort().reshape(a.shape); return o/(a.size-1)
def tone(a,pal,shares):
    """shares: fraction of pixels per tone, dark to light"""
    q=rank(a); c=np.cumsum(shares)/np.sum(shares); i=np.searchsorted(c,q); return np.array(pal)[np.clip(i,0,len(pal)-1)]
def img(rgb,a=None):
    rgb=np.clip(np.array(rgb),0,255).astype(np.uint8); h,w=rgb.shape[:2]; o=np.zeros((h,w,4),np.uint8); o[...,:3]=rgb; o[...,3]=255 if a is None else np.clip(a,0,255)
    return o
def save(o,path,base=None):
    p=os.path.join(base or AS,'textures',path+'.png'); os.makedirs(os.path.dirname(p),exist_ok=True); Image.fromarray(np.asarray(o).astype(np.uint8),'RGBA').save(p)
def blank(n=16,m=None): return np.zeros((m or n,n,4),np.uint8)
def put(o,x,y,c,a=255):
    h,w=o.shape[:2]
    if 0<=x<w and 0<=y<h: o[int(y),int(x)]=(*c[:3],a)
def mix(a,b,t): return tuple(int(round(a[i]*(1-t)+b[i]*t)) for i in range(3))
def art(rows,pal):
    """ascii sprite"""
    h=len(rows); w=max(map(len,rows)); o=np.zeros((h,w,4),np.uint8)
    for y,r in enumerate(rows):
        for x,ch in enumerate(r):
            if ch in pal: c=pal[ch]; o[y,x]=(*(hx(c) if isinstance(c,str) else c)[:3],255)
    return o
def sheet(paths,out,scale=5,cols=14,bg=(58,50,70),label=False):
    ims=[Image.open(p).convert('RGBA') for p in paths]; c=16*scale; rows=(len(ims)+cols-1)//cols
    S=Image.new('RGBA',(cols*(c+6),rows*(c+6)),bg+(255,))
    for i,im in enumerate(ims):
        if im.height>im.width: im=im.crop((0,0,im.width,im.width))
        im=im.resize((c,c),0); S.alpha_composite(im,((i%cols)*(c+6)+3,(i//cols)*(c+6)+3))
    S.convert('RGB').save(out)
