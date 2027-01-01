from texlib import *
N=16
P=dict(
 veil=ramp('#17122a #211a3a #2c244d #392f62 #493d7a #5f5296'),
 moss=ramp('#0d2b45 #10455a #15626c #1f8582 #3bb39b #7fe3bf #d2ffe6'),
 lune=ramp('#6a6d96 #8b8fb6 #a9aed0 #c6cbe4 #dfe4f4 #f6f8ff'),
 luneleaf=ramp('#12617f #1b87a0 #2fb0bd #5ed6d0 #9cf2df #e4fff4'),
 amber=ramp('#5c2a10 #8a4713 #b96a18 #e0952a #f7bd4d #ffe08a #fff6cf'),
 honey=ramp('#3d2118 #532f1f #6c4028 #875434 #a56c42 #c48b58'),
 ember=ramp('#1f1014 #2f191b #432423 #5a312b #744336'),
 emberleaf=ramp('#7c1d1a #ad2f1c #dc5420 #f58529 #ffb84a #ffe48c'),
 glass=ramp('#4d3d6b #68558c #8672ab #a793c6 #c9b8e0 #eadff8'),
 ink=ramp('#0a0f1c #12202f #183442 #1d4b52 #246c64 #35a080 #7cf2b4'),
 gloom=ramp('#072a3a #0b4a55 #117469 #22a383 #57dc9f #b4ffc4 #f0ffe0'),
 stem=ramp('#1b2236 #28324a #38455f #4c5b77 #66778f'),
 pearl=ramp('#a08f94 #bba9a6 #d3c2b8 #e6d8cb #f5ecdf #fffdf6'),
 rose=ramp('#7c1747 #b02a5b #e04a78 #ff7d98 #ffb5b8 #ffe6df'),
 azure=ramp('#16307f #1f5bb8 #2f8de4 #5bbcf7 #a5e4ff #e6fbff'),
 violet=ramp('#3a1180 #5d24b8 #8644e6 #ae76ff #d4b0ff #f4e8ff'),
 citrine=ramp('#8a4a0c #c27a12 #eba51e #ffd046 #fff0a0 #fffce0'),
 marble=ramp('#a9a8c4 #c3c3d9 #d9dae9 #eaebf5 #f8f9ff'),
 gold=ramp('#6b3f12 #a86c1c #dba12f #ffd25e #fff2b0'),
 star=ramp('#123a7a #1f6fc4 #46b0f0 #96e6ff #eefcff'),
 opal=ramp('#1a0f33 #3b1f73 #c03fa8 #ff8fc0 #7df0e0 #fff8d8'))
def S(n,o): save(o,'block/'+n)
def bevel(c,l=.18,d=.25,n=16):
    c=c.astype(float).copy(); c[0,:]+=(255-c[0,:])*l; c[:,0]+=(255-c[:,0])*l*.7; c[-1,:]*=1-d; c[:,-1]*=1-d*.8; return c
# ---------- stones
def strata(name,pal,sh=(1,2.2,4,3.4,1.8,.5),cells=3,cy=6,cracks=5):
    r=rng(name); a=.75*fbm(r,N,cells,3,cy)+.25*r.random((N,N)); c=tone(a,pal,sh).astype(float)
    for _ in range(cracks):                       # broken horizontal cracks with a lit lower lip
        x,y=r.integers(0,N,2); L=r.integers(3,7)
        for i in range(L):
            c[y%N,(x+i)%N]=pal[0]; c[(y+1)%N,(x+i)%N]=np.array(pal[-2])*.9
            if r.random()<.35: y+=r.choice([-1,1])
    return c
veil=strata('veilstone',P['veil']); S('veilstone',img(veil))
honey=strata('honeystone',P['honey'],cells=2,cy=8,cracks=4); S('honeystone',img(honey))
def facets(name,pal,k=11):
    r=rng(name); pts=r.random((k,2))*N; y,x=np.mgrid[0:N,0:N]; D=[]
    for px,py in pts:
        dx=np.minimum(abs(x-px),N-abs(x-px)); dy=np.minimum(abs(y-py),N-abs(y-py)); D.append(dx+dy*1.1+.35*np.hypot(dx,dy))
    D=np.array(D); o=D.argsort(0); near=o[0]; edge=np.take_along_axis(D,o[:2],0); e=edge[1]-edge[0]
    t=r.permutation(np.linspace(.12,.86,k))[near]; gx=(((x-pts[near,0]+8)%16-8)-((y-pts[near,1]+8)%16-8))/26
    return np.clip(t-gx,0,.999),e
a,e=facets('glasslith',P['glass']); g=idx(np.clip(.34+a*.42,0,.999),P['glass']).astype(float); g[e<.6]=g[e<.6]*.45+np.array(P['glass'][4])*.55; S('glasslith',img(g))
pearl=tone(.55*fbm(rng('ps'),N,3,2,5)+.45*rng('ps2').random((N,N)),P['pearl'],(.6,1.6,4,4,2,.5)).astype(float); S('pearlsand',img(pearl))
ps=strata('pearlstone',P['pearl'],cells=2,cy=5,cracks=4); S('pearlstone',img(ps))
# ---------- bricks & polished
def bricks(name,pal,rows=4,bw=8,moss=None,deep=0):
    r=rng(name); c=np.zeros((N,N,3)); rh=N//rows; n=.6*fbm(r,N,4,2)+.4*r.random((N,N))
    for ry in range(rows):
        off=(bw//2)*(ry%2)
        for bx in range(-1,N//bw+1):
            base=r.uniform(.38,.62)
            for y in range(rh):
                for x in range(bw):
                    X=(bx*bw+x+off); Y=ry*rh+y
                    if not 0<=X<N: continue
                    if y==rh-1 or x==bw-1: c[Y,X]=pal[0]; continue
                    v=base+(n[Y,X]-.5)*.45+(.22 if y==0 else 0)+(.1 if x==0 else 0)-(.16 if y==rh-2 else 0)
                    c[Y,X]=pal[int(np.clip(v,.17,.99)*len(pal))]
    return c
S('veilstone_bricks',img(bricks('vb',P['veil']))); S('starmarble_bricks',img(bricks('mb',[mix(P['marble'][0],(110,108,150),.5)]+P['marble'])))
S('pearlstone_bricks',img(bricks('pb',P['pearl'])))
pv=bevel(tone(fbm(rng('pv'),N,2,2)*.8+rng('pv3').random((N,N))*.2,P['veil'][1:],(1,3,4,2,.2))); S('polished_veilstone',img(pv))
# marble: soft warm-cool veining
r=rng('marble'); w=fbm(r,N,2,3); y,x=np.mgrid[0:N,0:N]; v=np.abs(np.sin((x+y)*np.pi/16+w*6.0)); mar=idx(np.clip(.35+v*.62,0,.999),P['marble']).astype(float)
mar[(v<.09)]=mix(P['marble'][0],P['gold'][3],.45); S('starmarble',img(mar))
pm=bevel(mar*.35+np.array(P['marble'][3])*.65,.3,.2); S('polished_starmarble',img(pm))
def star(o,cx,cy,R,pal,rays=4):
    y,x=np.mgrid[0:16,0:16]; dx=abs(x+.5-cx);dy=abs(y+.5-cy); f=np.sqrt(dx)+np.sqrt(dy); m=f<np.sqrt(R)
    d=np.hypot(dx,dy); k=np.clip(1-f/np.sqrt(R),0,.999)
    o[m]=np.array(pal)[(k[m]*1.5*len(pal)).clip(0,len(pal)-1).astype(int)]; return m
def chisel(name,base,lo,hi,sym,pal):
    c=base.copy(); c[1:-1,1]=lo;c[1:-1,-2]=hi;c[1,1:-1]=lo;c[-2,1:-1]=hi; m=sym(c,pal); S(name,img(c)); return m
mv=chisel('chiseled_veilstone',pv,P['veil'][0],P['veil'][4],lambda c,p:star(c,8,8,6.2,p),[P['veil'][0],P['veil'][0],P['veil'][1]])
mg=chisel('gilded_starmarble',pm,P['gold'][1],P['gold'][3],lambda c,p:star(c,8,8,7,p),P['gold'][1:])
# rune stone: glowing glyphs on veilstone bricks (base + emissive overlay)
GL=["..#..#..##..","..#..#....#.",".###.#.####.","...#.#.#....","...#.###..#.",".###......#.","......#.###.",".####.#.#...",".#....#.###."]
ov=blank(); base=pv.copy()
for yy,row in enumerate(GL):
    for xx,ch in enumerate(row):
        if ch=='#': X,Y=xx+2,yy+3; base[Y,X]=P['star'][1]; put(ov,X,Y,P['star'][3 if (xx+yy)%3 else 4])
S('rune_veilstone',img(base)); S('rune_veilstone_glow',ov)
# pillar
c=np.zeros((N,N,3)); pr=[.1,.45,.75,.95,.8,.5,.12,.5,.8,.95,.8,.5,.12,.6,.8,.3]
for X in range(N): c[:,X]=P['marble'][int(min(pr[X],.99)*5)]
n=rng('pil').random((N,N)); c[n>.9]*=.94; S('starmarble_pillar',img(c))
t=pm.copy(); yy,xx=np.mgrid[0:16,0:16]; d=np.maximum(abs(xx-7.5),abs(yy-7.5)); t[(d>5)&(d<6)]=P['marble'][0]; t[(d>2)&(d<3)]=P['gold'][2]; S('starmarble_pillar_top',img(t))
# ---------- soils
def turf(name,pal,sh,soil,fringe,specks):
    r=rng(name); a=.5*fbm(r,N,4,2)+.5*r.random((N,N)); top=tone(a,pal[:-1],sh).astype(float)
    for _ in range(specks):
        X,Y=r.integers(0,N,2); top[Y,X]=pal[-1]; top[Y,(X+1)%N]=pal[-2]
    S(name+'_top',img(top)); s=soil.copy(); h=r.integers(fringe[0],fringe[1]+1,N)
    for X in range(N):
        for Y in range(h[X]):
            s[Y,X]=top[(Y*3+5)%N,X] if Y<h[X]-1 else np.array(pal[1])
        if h[X]<N: s[h[X],X]=np.array(s[h[X],X])*.62
        if r.random()<.2: s[max(0,h[X]-2),X]=pal[-2]
    S(name+'_side',img(s)); return top
turf('moonmoss',P['moss'],(1,2.4,3.6,2.6,1,.3),veil,(3,6),6)
turf('amber_turf',P['amber'],(.5,1.4,3,3.6,2.2,.7),honey,(2,5),7)
ink=strata('inkstone',P['ink'][:5],(2,3,3,1.6,.5),cracks=3); S('inkstone',img(ink))
turf('ink_turf',P['ink'],(1.2,2.6,3,2.2,1.1,.25),ink,(3,7),3)
# ---------- wood
def bark(name,pal,crack=None,scars=False):
    r=rng(name); a=.7*fbm(r,N,8,2,2)+.3*r.random((N,N)); c=tone(a,pal[1:],(1,2.4,3,2,.8)[:len(pal)-1]).astype(float)
    for _ in range(4):
        X=r.integers(0,N); y0=r.integers(0,N)
        for i in range(r.integers(5,12)): c[(y0+i)%N,X%N]=pal[0]; c[(y0+i)%N,(X+1)%N]=pal[-1]; X+=r.choice([0,0,0,1,-1])
    if scars:
        for _ in range(5):
            X,Y=r.integers(0,N,2)
            for i in range(r.integers(3,6)): c[Y,(X+i)%N]=pal[0]; c[(Y+1)%N,(X+i)%N]=pal[1]
    g=blank()
    if crack:
        for _ in range(2):
            X=r.integers(2,14); Y=r.integers(0,10)
            for i in range(r.integers(4,7)): put(g,X,(Y+i)%N,crack[2 if i%2 else 3]); c[(Y+i)%N,X]=crack[1]; X=(X+r.choice([0,0,1,-1]))%N
    return c,g
def rings(name,pal,barkc,heart=None):
    y,x=np.mgrid[0:N,0:N]; r=rng(name); d=np.maximum(abs(x-7.5),abs(y-7.5))*.6+np.hypot(x-7.5,y-7.5)*.4+fbm(r,N,3,2)*1.2
    c=np.array(pal)[(1+((d*1.1).astype(int)%2)*2+(r.random((N,N))>.8)).clip(0,len(pal)-1)].astype(float)
    m=np.maximum(abs(x-7.5),abs(y-7.5))>7; c[m]=barkc[m]
    if heart is not None: c[d<1.8]=heart[2]; c[d<1.2]=heart[3]
    return c
for nm,pal,cr,pl,hrt in(('lune',P['lune'],P['star'],ramp('#7e80ad #9ea2c9 #b5b9da #c9cde8 #dde1f4'),P['star']),('ember',P['ember']+[hx('#8f5a45')],P['amber'][2:],ramp('#6a2b1c #8a3d24 #a9522e #c46a3a #dd8a50'),P['amber'][2:])):
    b,gl=bark(nm+'log',pal,cr,nm=='lune'); S(nm+'_log',img(b)); S(nm+'_log_glow',gl); S(nm+'_log_top',img(rings(nm+'t',pl,b,hrt)))
b,_=bark('gloomstem',P['stem']); S('gloom_stem',img(b)); gp=ramp('#123a44 #1a5158 #24696a #33837c #4ea08e'); S('gloom_stem_top',img(rings('gt',gp,b,P['gloom'][2:])))
def planks(name,pal):
    r=rng(name); c=np.zeros((N,N,3)); g=fbm(r,N,2,3,16)
    for i in range(4):
        base=r.uniform(.4,.62); cut=r.integers(2,14)
        for y in range(4):
            for x in range(N):
                v=base+(g[i*4+y,(x+i*5)%N]-.5)*.5+(.14 if y==0 else 0)
                c[i*4+y,x]=pal[int(np.clip(v,.21,.99)*5)]
                if y==3: c[i*4+y,x]=pal[0]
            if y<3: c[i*4+y,cut]=pal[0]; c[i*4+y,(cut+1)%16]=pal[-1]
    return c
W=dict(lune=ramp('#7e80ad #9ea2c9 #b5b9da #c9cde8 #dde1f4'),ember=ramp('#5e2419 #8a3d24 #a9522e #c46a3a #dd8a50'),gloom=gp)
for n_,p in W.items():
    pk=planks(n_+'pl',p); S(n_+'_planks',img(pk))
    # door: two panels with a round window and star latch
    for half in('top','bottom'):
        d=blank(); d[:,:]=(*p[2],255); d[...,:3]=np.where((np.mgrid[0:16,0:16][1]%4==3)[...,None],p[1],pk*.55+np.array(p[2])*.45)
        d[:,0]=(*p[0],255); d[:,-1]=(*p[0],255); d[:,1]=(*p[4],255)
        if half=='top': d[0,:]=(*p[0],255)
        else: d[-1,:]=(*p[0],255)
        yy,xx=np.mgrid[0:16,0:16]
        if half=='top':
            q=np.hypot(xx-7.5,yy-7.5); d[(q<5.2)]=(*p[0],255); d[q<4.2]=0
            gcol={'lune':P['star'],'ember':P['amber'][2:],'gloom':P['gloom'][2:]}[n_]
            for X in range(4,12):
                if q[7,X]<4.4: d[7,X]=(*p[1],255)
            for Y in range(4,12): d[Y,7]=(*p[1],255)
            d[6:9,6:9]=(*gcol[3],255); d[7,7]=(*gcol[4],255)
        else:
            for a0 in(2,): d[a0:14,3]=(*p[0],255); d[a0:14,12]=(*p[0],255); d[a0,3:13]=(*p[0],255); d[13,3:13]=(*p[4],255)
            d[1,13]=(*P['gold'][3],255); d[2,13]=(*P['gold'][2],255)
        S(f'{n_}_door_{half}',d)
    td=blank(); td[...,:3]=pk; td[...,3]=255; td[0,:]=td[-1,:]=(*p[0],255); td[:,0]=td[:,-1]=(*p[0],255)
    for a0,b0 in((3,7),(9,13)):
        for a1,b1 in((3,7),(9,13)): td[a0:b0,a1:b1]=0
    S(n_+'_trapdoor',td)
def leaves(name,pal,sh,holes=.17,glow=7):
    r=rng(name); a=.45*fbm(r,N,5,2)+.55*r.random((N,N)); c=tone(a,pal,sh); al=np.where(r.random((N,N))<holes,0,255); o=img(c,al)
    for _ in range(15):  # little leaf shapes
        X,Y=r.integers(0,N,2); k=r.integers(2,len(pal)-1)
        for dx,dy,q in((0,0,0),(1,0,0),(0,1,-1),(1,1,-1),(-1,0,1)): o[(Y+dy)%N,(X+dx)%N]=(*pal[int(np.clip(k+q,0,len(pal)-1))],255)
    for _ in range(glow): X,Y=r.integers(0,N,2); o[Y,X]=(*pal[-1],255)
    return o
S('lune_leaves',leaves('ll',P['luneleaf'],(1.4,2.4,2.8,2,1,.3))); S('ember_leaves',leaves('el',P['emberleaf'],(1.4,2.4,2.8,2,1,.3)))
# ---------- gloomcap
r=rng('cap'); a=fbm(r,N,3,3); c=tone(a*.8+r.random((N,N))*.2,P['gloom'][:5],(1.4,2.6,3,2,1)).astype(float)
for X,Y,R in((3,4,2.2),(11,3,1.5),(8,10,2.6),(14,12,1.6),(2,13,1.3)):
    y,x=np.mgrid[0:16,0:16]; dx=np.minimum(abs(x-X),16-abs(x-X));dy=np.minimum(abs(y-Y),16-abs(y-Y)); d=np.hypot(dx,dy); c[d<R+.9]=P['gloom'][3]; c[d<R]=P['gloom'][5]; c[d<R*.5]=P['gloom'][6]
S('gloomcap',img(c)); c=np.zeros((N,N,3))
for X in range(N): c[:,X]=P['gloom'][[1,3,5,3][X%4]]
c[r.random((N,N))>.86]=P['gloom'][6]; S('gloomcap_gills',img(c))
# ---------- coral blocks (brain-like maze) 
def coralb(name,pal):
    r=rng(name); f=fbm(r,N,4,2); g=np.sin(f*17); c=idx(np.clip(.52+g*.3,0,.999),pal[:-1]).astype(float); q=r.random((N,N)); c[(g>.8)&(q>.5)]=pal[-1]; return c
for k in('rose','azure','citrine'): S(k+'_coral_block',img(coralb(k+'cb',P[k])))
# ---------- crystals (translucent)
def crystal(name,pal,al=205):
    """big calm facets with lit ridges: reads as one gem even when many blocks touch"""
    a,e=facets(name,pal,5); v=.40+a*.34; y,x=np.mgrid[0:16,0:16]
    v+=.05*np.sin((x+y)*np.pi/8); c=idx(np.clip(v,0,.999),pal).astype(float); A=np.full((N,N),al)
    m=e<.75; c[m]=c[m]*.35+np.array(pal[4])*.65; A[m]=235
    for o0 in(3,4,11): q=((x-y)%16==o0)&((x+2*y)%7<5); c[q]=c[q]*.45+np.array(pal[5])*.55; A[q]=240
    return img(c,A)
for k in('rose','azure','violet'): S(k+'_prism',crystal(k+'pr',P[k]))
S('amber_crystal',crystal('ambc',P['amber'][1:],205)); 
def cluster(name,pal,sh):
    o=blank()
    for X,Y0,hh,w,l in sh:    # base x, lean, height, width, side
        for i in range(hh):
            y=15-i; cx=X+l*i/6; ww=w if i<hh-2 else max(1,w-(i-(hh-3)))
            for j in range(ww):
                xx=int(round(cx-ww/2+j)); t=j/max(1,ww-1) if ww>1 else 0; k=4-int(t*3); k+=1 if i>hh*.7 else 0; k-=1 if i<2 else 0
                put(o,xx,y,pal[int(np.clip(k,0,5))])
    return o
SH=[(4,0,7,3,-1.6),(12,0,8,3,1.5),(10,0,11,3,.7),(7,0,14,4,-.2),(2,0,4,2,-1),(14,0,4,2,1)]
for k in('rose','azure','violet'): S(k+'_cluster',cluster(k,P[k],SH))
S('amber_cluster',cluster('a',P['amber'][1:],SH))
# ---------- ores: host + emissive overlay
def ore(name,host,pal,kind):
    o=blank(); r=rng(name+'x'); h=host.copy()
    if kind=='star': spots=[(4,4),(11,3),(8,9),(3,12),(13,12)]; shp=[(0,0,4),(1,0,3),(-1,0,3),(0,1,3),(0,-1,3),(2,0,1),(-2,0,1),(0,2,1),(0,-2,1)]
    elif kind=='opal': spots=[(4,5),(11,4),(7,11),(13,11)]; shp=[(0,0,5),(1,0,3),(0,1,4),(1,1,2),(-1,0,2),(0,-1,3),(2,1,1),(1,-1,4),(-1,1,1)]
    else: spots=[(4,4),(12,5),(7,10),(13,13),(2,12)]; shp=[(0,0,5),(1,0,4),(0,1,4),(1,1,3),(-1,1,2),(0,-1,5),(1,2,2)]
    for i,(X,Y) in enumerate(spots):
        for dx,dy,k in shp:
            if i>2 and abs(dx)+abs(dy)>1: continue
            k=(k+i)%5+1 if kind=='opal' else k; x,y=(X+dx)%16,(Y+dy)%16; put(o,x,y,pal[min(k,len(pal)-1)])
            for ax,ay in((0,1),(1,0)):
                q=((x+ax)%16,(y+ay)%16)
                if o[q[1],q[0],3]==0: h[q[1],q[0]]=np.array(h[q[1],q[0]])*.55
    o[:,:,3]=np.where(o[:,:,3]>0,255,0); full=img(h); m=o[...,3]>0; full[m]=o[m]; S(name,full); S(name+'_glow',o)
from PIL import Image as I
es=np.array(I.open('/home/claude/ref/assets/assets/minecraft/textures/block/end_stone.png').convert('RGB')) if 0 else strata('endish',ramp('#a9ad7c #c0c48d #d5d99f #e0e4ad #ecefc2 #f6f8d8'),cracks=3)
ore('veilstone_stellarite_ore',veil,P['star'],'star'); ore('end_stellarite_ore',es,P['star'],'star'); ore('void_opal_ore',veil,P['opal'],'opal'); ore('sunamber_ore',honey,P['amber'][1:],'amber')
# storage blocks
def gemblock(name,pal,k=7):
    a,e=facets(name,pal,k); c=idx(np.clip(a*.8+.15,0,.999),pal).astype(float); c[e<.8]=pal[-1]; return bevel(c,.45,.35)
S('stellarite_block',img(gemblock('sb',P['star'],6))); S('sunamber_block',img(gemblock('ab',P['amber'][1:],6)))
c=gemblock('ob',P['veil'],7); y,x=np.mgrid[0:16,0:16]; h=(fbm(rng('obh'),N,2,2)*5).astype(int); oc=np.array([P['opal'][2],P['opal'][3],P['opal'][4],P['azure'][3],P['violet'][3],P['opal'][5]])[h]; S('void_opal_block',img(c*.35+oc*.65))
# starglass
c=np.zeros((N,N,3)); c[:]=hx('#16204a'); r=rng('sg'); f=fbm(r,N,2,2); c+=f[...,None]*np.array([40,28,80]); A=np.full((N,N),150)
for _ in range(9): X,Y=r.integers(2,14,2); c[Y,X]=P['star'][4]; A[Y,X]=255
c[0,:]=c[:,0]=P['gold'][3]; c[-1,:]=c[:,-1]=P['gold'][1]; A[0,:]=A[-1,:]=A[:,0]=A[:,-1]=255; S('starglass',img(c,A))
# star lantern / lighthouse lens / altar
yy,xx=np.mgrid[0:16,0:16]; q=np.hypot(xx-7.5,yy-7.5); c=idx(np.clip(1-q/10,0,.999),P['star']).astype(float); star(c,8,8,8,P['star'][2:]); c[0,:]=c[:,0]=P['gold'][3];c[-1,:]=c[:,-1]=P['gold'][1]
for a0,b0 in((0,0),(0,15),(15,0),(15,15)): c[a0,b0]=P['gold'][4]
S('star_lantern',img(c)); c=np.zeros((N,N,3))
for Y in range(N): c[Y,:]=ramp('#ff9ed0 #ffd0e8 #fff6ff #e8d8ff #bfa6ff')[Y%5]
c[:,0]=P['gold'][3];c[:,-1]=P['gold'][1]; c[:,7:9]=c[:,7:9]*.5+127; S('beacon_lens',img(c))
c=pm.copy(); c[:3]=P['gold'][2]; c[0]=P['gold'][4]; c[2]=P['gold'][0]; c[-2:]=P['gold'][1]; cc=c.copy(); star(cc,8,9,5,P['star']); S('astral_altar_side',img(cc))
c=pm.copy(); c[(q>6)&(q<7.2)]=P['gold'][3]; c[(q>4)&(q<4.9)]=P['star'][1]; m=star(c,8,8,8,P['star']); S('astral_altar_top',img(c)); g=blank(); k=star(np.zeros((16,16,3)),8,8,8,P['star']); g[k]=(*P['star'][3],255); S('astral_altar_glow',g)
# updraft bloom
c=tone(fbm(rng('ub'),N,4,2),P['azure'],(1,2,3,2,1,.4)).astype(float); ang=np.arctan2(yy-7.5,xx-7.5); sw=np.sin(ang*3+q*1.1); c[sw>.2]=P['azure'][3]; c[sw>.7]=P['azure'][4]; c[q<2.4]=P['azure'][0]; c[q<1.5]=P['azure'][5]; S('updraft_bloom_top',img(c)); S('updraft_bloom_side',img(tone(fbm(rng('us'),N,8,2,2),P['azure'][:5],(1,2,3,2,1))))
# ---------- plants (cross)
def blades(name,pal,n,hmin,hmax,tip=None,lean=1.3):
    r=rng(name); o=blank()
    for i in np.argsort(r.random(n)):
        X=1+i*14/(n-1); hh=r.integers(hmin,hmax+1); l=r.uniform(-lean,lean); k=r.integers(0,2)
        for j in range(hh):
            x=X+l*(j/6)**1.6; t=j/hh; c=pal[int(np.clip(k+t*(len(pal)-2),0,len(pal)-1))]; put(o,round(x),15-j,c)
            if j<hh*.5: put(o,round(x)+1,15-j,pal[int(np.clip(k-1+t*2,0,9))])
        if tip: put(o,round(x),15-hh,tip)
    return o
S('lunegrass',blades('lg',P['moss'][:6],9,5,12,P['moss'][6])); S('amber_grass',blades('ag',P['amber'][1:6],10,6,13,P['amber'][6]))
S('ink_roots',blades('ir',P['ink'][2:6]+[P['gloom'][4]],8,4,9,P['gloom'][5],2.4))
def tall(name,pal,head):
    r=rng(name); o=blank(16,32)
    for i,X in enumerate((3,6,9,12,14)):
        hh=(25,30,27,31,22)[i]; l=(-1.6,-.6,.6,.9,1.5)[i]
        for j in range(hh):
            x=X+l*(j/16)**2; y=31-j; c=pal[int(np.clip(1+j/hh*3.5,0,len(pal)-1))]; put(o,round(x),y,c)
            if j>hh-9:
                w=1 if (hh-j)%2 else 0; c=head[int(np.clip((j-hh+9)/2,0,len(head)-1))]; put(o,round(x),y,c); put(o,round(x)+1,y,head[1] if w else head[2]); 
                if w: put(o,round(x)-1,y,head[2])
        if i%2:
            for j in range(4): put(o,round(X+2+j*.7),31-8-j,pal[2])
    return o
t=tall('reed',P['amber'],P['amber'][3:]); S('amber_reeds_top',t[:16]); S('amber_reeds_bottom',t[16:])
def flower(stem,rows,pal,sx=7): 
    o=blank()
    for y in range(8,16): put(o,sx,y,stem[2 if y%3 else 1]); 
    put(o,sx-1,13,stem[3]);put(o,sx-2,12,stem[3]);put(o,sx+1,12,stem[2]);put(o,sx+2,11,stem[3])
    a=art(rows,pal); h,w=a.shape[:2]; X=sx-w//2
    for y in range(h):
        for x in range(w):
            if a[y,x,3]: o[y,X+x]=a[y,x]
    return o
s=P['star']; S('starbell',flower(P['moss'],["....w....","...wcw...","w..cbc..w",".wccbccw.","..cbybc..",".cb.y.bc.","cb..y..bc","c...w...c"],{'w':s[4],'c':s[3],'b':s[2],'y':P['gold'][4]}))
e=P['emberleaf']; S('sunspike',flower(P['amber'],["....y....",".o..y..o.","..o.y.o..","...oyo...","ooyywyyoo","...oyo...","..o.y.o..",".o..y..o."],{'w':hx('#fffdf0'),'y':e[5],'o':e[3]}))
v=P['violet']; S('voidlily',flower(P['stem'],["v...w...v","vv.vwv.vv","bvvvwvvvb",".bvvyvvb.","..bbybb..","....y...."],{'w':v[5],'v':v[3],'b':v[1],'y':P['rose'][4]}))
o=blank(); G=P['gloom']
for X,Y,w in((5,6,7),(11,9,5),(3,11,3)):
    for y in range(Y+2,16): put(o,X,y,P['stem'][3 if y%2 else 4])
    for dy in range(3):
        for dx in range(-(w//2)+(1 if dy==0 else 0),w//2+1-(1 if dy==0 else 0)): put(o,X+dx,Y+dy-0,G[[5,4,2][dy]] if (dx+dy)%3 else G[[6,5,3][dy]])
S('inkshroom',o)
def fan(pal,name):
    o=blank(); r=rng(name)
    for a0 in np.linspace(-1.25,1.25,11):
        L=12.5-abs(a0)*2.4+r.uniform(-1,1)
        for j in np.arange(0,L,.5):
            a1=a0*(.5+.5*min(1,j/6)); x=7.5+np.sin(a1)*j; y=15-np.cos(a1)*j; put(o,round(x),round(y),pal[int(np.clip(1+j/L*4,0,5))])
    for R,k in((6,3),(9.5,4)):
        for a1 in np.linspace(-1,1,26): 
            if r.random()<.8: put(o,round(7.5+np.sin(a1)*R),round(15-np.cos(a1)*R),pal[k])
    return o
for k in('rose','azure','citrine'): S(k+'_coral_fan',fan(P[k],k))
o=blank()
for i,X in enumerate((2,4,6,8,10,12,14)):
    for j in range((7,10,12,9,12,10,6)[i]): x=X+np.sin(j*.7+i)*1.1; put(o,round(x),15-j,P['pearl'][2+(j>5)*1]); 
    put(o,round(x),15-j-1,P['rose'][4]); put(o,round(x),15-j,P['rose'][3])
S('pearl_anemone',o)
def vine(tip,pal,gl,name):
    o=blank(); r=rng(name)
    for i,X in enumerate((3,7,11,14)):
        L=16 if not tip else (9,14,11,6)[i]
        for y in range(L):
            x=X+round(np.sin((y+i*5)*2*np.pi/16)*1.2); put(o,x,y,pal[2+(y+i)%3])
            if (y+i*3)%5==0: put(o,x-1,y,pal[3]); put(o,x+1,(y+1)%16,pal[4])
        if tip: put(o,x,L,gl[1]); put(o,x-1,L,gl[1]); put(o,x+1,L,gl[1]); put(o,x,L+1,gl[2]); put(o,x,L-1,gl[0])
    return o
S('lune_vine',vine(0,P['luneleaf'],0,'lv')); S('lune_vine_tip',vine(1,P['luneleaf'],[P['gold'][2],P['gold'][3],P['gold'][4]],'lv')); S('gloom_tendril',vine(0,P['gloom'],0,'gv')); S('gloom_tendril_tip',vine(1,P['gloom'],[P['violet'][2],P['violet'][3],P['violet'][5]],'gv'))
for k,lf,st in(('lune',P['luneleaf'],P['lune']),('ember',P['emberleaf'],P['ember'])):
    o=blank()
    for y in range(8,16): put(o,7,y,st[3]);put(o,8,y,st[1])
    for cx,cy,R in((7.5,4.5,3.6),(3.8,7.5,2.3),(11.5,7,2.5)):
        for y in range(16):
            for x in range(16):
                d=np.hypot(x-cx,y-cy)
                if d<R and (x*7+y*3)%11: put(o,x,y,lf[int(np.clip(4.4-d*.8-(y-cy)*.25+((x*5+y*3)%3-1)*.6,0,5))])
    S(k+'_sapling',o)
if __name__=='__main__':
    import glob; fs=sorted(glob.glob(AS+'/textures/block/*.png')); print(len(fs)); sheet(fs,'/tmp/blocks.png',5,13)
