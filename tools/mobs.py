"""Mob models: one description gives the Java geometry, the skin and the glow map."""
from texlib import *
from blocks_tex import P
import math
JAVA=os.path.join(ROOT,'..','..','client','java','endupdate','client','Geo.java')
class M:
    def __init__(s,name): s.name=name; s.parts=[]; s.ix={}; s.cubes=[]
    def part(s,n,parent=None,at=(0,0,0),rot=(0,0,0)):
        o=s.ix[parent]['abs'] if parent else (0,0,0)
        p=dict(n=n,parent=parent,at=at,rot=rot,cubes=[],abs=tuple(o[i]+at[i] for i in range(3))); s.parts.append(p); s.ix[n]=p; return n
    def box(s,n,x,y,z,w,h,d,st,inf=0,share=None,mirror=False):
        c=dict(part=n,o=(x,y,z),s=(w,h,d),st=st,inf=inf,share=share,mirror=mirror); s.ix[n]['cubes'].append(c); s.cubes.append(c)
    def pack(s):
        sh={}; L=[]
        for c in s.cubes:
            if c['share'] and (c['share'],c['s']) in sh: c['ref']=sh[(c['share'],c['s'])]; continue
            if c['share']: sh[(c['share'],c['s'])]=c
            w,h,d=map(math.ceil,c['s']); c['fw'],c['fh']=2*(w+d),h+d; L.append(c)
        L.sort(key=lambda c:(-c['fh'],-c['fw']))
        for W,H in((64,64),(128,64),(128,128),(256,128),(256,256),(512,256),(512,512)):
            shelves=[]; ok=True; Y=0
            for c in L:
                if c['fw']>W: ok=False;break
                for t in shelves:
                    if t[2]+c['fw']<=W and c['fh']<=t[1]: c['uv']=(t[2],t[0]); t[2]+=c['fw']; break
                else:
                    if Y+c['fh']>H: ok=False;break
                    shelves.append([Y,c['fh'],c['fw']]); c['uv']=(0,Y); Y+=c['fh']
            if ok: break
        s.W,s.H=W,H
        for c in s.cubes:
            if 'ref' in c: c['uv']=c['ref']['uv']
        s.L=L
    def paint(s,suffix='',pals=None):
        im=blank(s.W,s.H); gl=blank(s.W,s.H); r=rng(s.name); NZ=r.random((64,64)); SN=fbm(r,64,9,3)
        for c in s.L:
            w,h,d=map(math.ceil,c['s']); u,v=c['uv']; ax=[s.ix[c['part']]['abs'][i]+c['o'][i] for i in range(3)]
            faces={'up':(u+d,v,w,d),'down':(u+d+w,v,w,d),'right':(u,v+d,d,h),'front':(u+d,v+d,w,h),'left':(u+d+w,v+d,d,h),'back':(u+2*d+w,v+d,w,h)}
            for f,(U,Vv,fw,fh) in faces.items():
                for j in range(fh):
                    for i in range(fw):
                        if f=='up': l=(i,0,d-1-j)
                        elif f=='down': l=(i,h-1,d-1-j)
                        elif f=='right': l=(0,j,d-1-i)
                        elif f=='left': l=(w-1,j,i)
                        elif f=='front': l=(i,j,0)
                        else: l=(w-1-i,j,d-1)
                        q=dict(f=f,i=i,j=j,w=fw,h=fh,l=l,s=(w,h,d),X=ax[0]+l[0]+.5,Y=ax[1]+l[1]+.5,Z=ax[2]+l[2]+.5,n=NZ[(Vv+j)%64,(U+i)%64],m=SN[(int(ax[1]+l[1])+int(l[2]*.7))%64,(int(abs(ax[0]+l[0]))+int(ax[2]+l[2]))%64],p=pals or {},part=c['part'])
                        col=c['st'](q)
                        if col is None: continue
                        a=255; g=False
                        if len(col)==2: col,g=col
                        if isinstance(g,(int,float)) and not isinstance(g,bool): a=int(g); g=False
                        if g=='ga': a=170; g=True
                        im[Vv+j,U+i]=(*[int(max(0,min(255,k))) for k in col[:3]],a)
                        if g: gl[Vv+j,U+i]=(*[int(k) for k in col[:3]],255)
        save(im,f'entity/{s.name}{suffix}'); save(gl,f'entity/{s.name}{suffix}_glow')
    def java(s):
        f=lambda v:('%.3f'%v).rstrip('0').rstrip('.')+'F'; o=[f'\tpublic static LayerDefinition {s.name}() {{','\t\tMeshDefinition mesh = new MeshDefinition(); PartDefinition root = mesh.getRoot();']
        for k,p in enumerate(s.parts):
            b='CubeListBuilder.create()'
            for c in p['cubes']:
                x,y,z=c['o'];w,h,d=c['s']; b+=f'.texOffs({c["uv"][0]}, {c["uv"][1]}).addBox({f(x)}, {f(y)}, {f(z)}, {f(w)}, {f(h)}, {f(d)}'+(f', new CubeDeformation({f(c["inf"])})' if c['inf'] else '')+')'
            par=f'p{[q["n"] for q in s.parts].index(p["parent"])}' if p['parent'] else 'root'
            o.append(f'\t\tPartDefinition p{k} = {par}.addOrReplaceChild("{p["n"]}", {b}, PartPose.offsetAndRotation({", ".join(f(v) for v in (*p["at"],*p["rot"]))}));')
        o.append(f'\t\treturn LayerDefinition.create(mesh, {s.W}, {s.H});\n\t}}'); return '\n'.join(o)
LT=dict(up=.2,down=-.26,front=.03,back=-.05,left=-.03,right=-.03)
def sh(pal,q,base=.5,nz=.22,edge=.12):
    """shade a palette with face light, noise and edge highlights"""
    v=base+LT[q['f']]+(q['n']-.5)*nz+(q['m']-.5)*.3
    if q['j']==0 and q['h']>2: v+=edge
    if q['j']==q['h']-1 and q['h']>2: v-=edge
    if q['i'] in(0,q['w']-1) and q['w']>3: v+=edge*.4
    return pal[int(max(0,min(.999,v))*len(pal))]
G=P['gold'];S_=P['star'];V=P['violet'];A=P['azure'];R=P['rose'];MO=P['gloom'];AM=P['amber'];VB=P['veil']
models=[]
# ------------------------------------------------ SKYRAY
m=M('skyray'); skin=ramp('#131a4d #1c2f7a #2850a8 #3a7fd0 #5bb4ee'); belly=ramp('#8f86b8 #b3abd4 #d4cdec #efeafc #ffffff')
def ray(q):
    x,z=abs(q['X']),q['Z']
    if q['f']=='down':
        if (int(z)%6==0) and 2<x<9 and abs(z)<8: return R[3],True
        return sh(belly,q,.95)
    if q['f']=='up':
        k=(int(q['X'])*13+int(z)*29)%67
        if k==0: return S_[4],True
        if k==1: return S_[3],True
        d=abs(z+ x*.28-2)
        if d<.9 and x>6: return R[3],True          # glowing chevrons along the wings
        if 5<abs(z+x*.28-2)<5.9 and x>12 and int(x)%3: return A[3],True
    v=.55-x/90+(.1 if z<-10 else 0)
    return sh(skin,q,v,.25)
m.part('body',at=(0,14,0)); m.box('body',-9,-3,-15,18,6,28,ray); m.box('body',-5,-4.5,-9,10,2,18,ray)
m.part('head','body',(0,0,-15)); m.box('head',-7,-2.5,-6,14,5,6,ray)
def eye(q): return (S_[4],True) if q['f'] in('left','right','front') else (S_[2],True)
m.box('head',-7.6,-1.5,-5,1,2,3,eye,share='eye'); m.box('head',6.6,-1.5,-5,1,2,3,eye,share='eye')
for s,sg in(('l',1),('r',-1)):
    m.part('horn_'+s,'head',(5*sg,0,-6),(.15,-.25*sg,0)); m.box('horn_'+s,-1.5,-1.5,-7,3,3,7,ray)
    m.part('wing1_'+s,'body',(9*sg,0,-2)); m.box('wing1_'+s,0 if sg>0 else -16,-2,-11,16,4,23,ray)
    m.part('wing2_'+s,'wing1_'+s,(16*sg,0,0)); m.box('wing2_'+s,0 if sg>0 else -14,-1.5,-8,14,3,17,ray)
    m.part('wing3_'+s,'wing2_'+s,(14*sg,0,1)); m.box('wing3_'+s,0 if sg>0 else -12,-1,-5,12,2,10,ray)
m.part('tail1','body',(0,0,13)); m.box('tail1',-2.5,-2,0,5,4,12,ray)
m.part('tail2','tail1',(0,0,12)); m.box('tail2',-1.5,-1.5,0,3,3,14,ray)
m.part('tail3','tail2',(0,0,14)); m.box('tail3',-1,-1,0,2,2,14,ray)
def fin(q): return (R[3+(q['j']+q['i'])%2],True) if q['h']>2 and q['i']%3==0 else sh(R[1:5],q,.5)
m.box('tail3',-.5,-5,6,1,10,9,fin)
def har(q): return sh(G[1:],q,.6) if q['j']%4 else VB[1]
m.part('saddle','body',(0,-3,0)); m.box('saddle',-6,-3,-6,12,2,12,lambda q: sh([hx('#5a1b3a'),hx('#7c2450'),hx('#a33768'),hx('#c95c86')],q,.5) if 0<q['i']<q['w']-1 and 0<q['j']<q['h']-1 else G[3]); m.box('saddle',-9.5,-1.6,-3,19,8,3,har)
m.pack(); m.paint(); models.append(m)
# ------------------------------------------------ DRIFT JELLY (three colours)
m=M('drift_jelly')
def jel(q):
    p=q['p']['a']; t=(q['Y']+8)/22
    if q['f']=='up' : 
        r=math.hypot(q['X'],q['Z'])
        if int(math.degrees(math.atan2(q['Z'],q['X'])))%45<9 and r>2: return p[5],True
        return sh(p,q,.72),175
    if (q['i']%6==1 and q['h']>2): return p[4],True
    if q['j']==q['h']-1: return p[5],'ga'
    return sh(p,q,.42+ (1-q['j']/q['h'])*.22),165
def core(q): return q['p']['b'][4-(q['i']+q['j'])%2],True
def ten(q): return (q['p']['a'][5],True) if q['j']%5==2 else (sh(q['p']['a'],q,.6),190)
def rib(q):
    if (q['j']+ (1 if q['i']>q['w']/2 else 0))%4==3: return None
    return q['p']['b'][3+(q['j']%2)],'ga'
m.part('bell',at=(0,4,0)); m.box('bell',-7,-9,-7,14,4,14,jel); m.box('bell',-9,-5,-9,18,7,18,jel); m.part('rim','bell',(0,2,0)); m.box('rim',-10,0,-10,20,3,20,jel)
m.part('core','bell',(0,-1,0)); m.box('core',-3,-3,-3,6,6,6,core)
for i in range(8):
    a=i*math.pi/4; x,z=math.sin(a)*8,math.cos(a)*8; m.part(f't{i}','rim',(x,3,z)); m.box(f't{i}',-1,0,-1,2,9,2,ten,share='t'); m.part(f't{i}b',f't{i}',(0,9,0)); m.box(f't{i}b',-.5,0,-.5,1,9,1,ten,share='tb'); m.part(f't{i}c',f't{i}b',(0,9,0)); m.box(f't{i}c',-.5,0,-.5,1,8,1,ten,share='tc')
for i in range(4):
    m.part(f'arm{i}','core',(0,3,0),(0,i*math.pi/2+.4,0)); m.box(f'arm{i}',-2,0,2,4,14,1,rib,share='arm'); m.part(f'arm{i}b',f'arm{i}',(0,14,0)); m.box(f'arm{i}b',-1.5,0,2,3,10,1,rib,share='armb')
m.pack(); m.paint('_rose',dict(a=R,b=P['citrine'])); m.paint('_azure',dict(a=A,b=R)); m.paint('_citrine',dict(a=P['citrine'],b=P['azure'])); models.append(m)
# ------------------------------------------------ LUMOTH
m=M('lumoth'); fur=ramp('#8f93b8 #b7bcda #d9def2 #f3f5ff #ffffff'); LL=P['luneleaf']
def fu(q): return sh(fur,q,.55,.5)
def wing(cx,cz,R0):
    def f(q):
        x,z=abs(q['X']),q['Z']; L=q['l']; w,_,d=q['s']
        if q['f'] not in('up','down'): return LL[4],True
        xx=L[0] if q['X']>0 else w-1-L[0]; zz=L[2]
        # rounded silhouette
        e=((xx-w*.45)/(w*.56))**2+((zz-d*.5)/(d*.52))**2
        if e>1.04 or (xx>w*.55 and (zz+xx)%5==0 and e>.8): return None
        r=math.hypot(xx-cx,zz-cz)
        if r<R0*.45: return G[4],True
        if r<R0: return LL[0]
        if r<R0+1: return LL[5],True
        if e>.84: return LL[5],True
        if (zz-int(d*.5))%4==0 and xx<w*.6: return LL[3],True
        return sh(LL[:5],q,.25+xx/w*.45,.3)
    return f
m.part('body',at=(0,16,0)); m.box('body',-3,-3,-4,6,6,7,fu); m.box('body',-3.5,-3.5,-5,7,5,3,fu)
m.part('abdomen','body',(0,0,3),(-.2,0,0)); m.box('abdomen',-2.5,-2.5,0,5,5,8,lambda q:(LL[4],True) if q['f'] in('left','right','up','down') and q['l'][2]%3==2 else sh(P['lune'],q,.5))
m.part('head','body',(0,-1,-5)); m.box('head',-2.5,-2.5,-4,5,5,4,fu); m.box('head',-3.2,-1.5,-3.6,2,3,3,lambda q:(LL[1] if q['n']>.5 else LL[0]),share='e'); m.box('head',1.2,-1.5,-3.6,2,3,3,lambda q:LL[0],share='e')
for s,sg in(('l',1),('r',-1)):
    m.part('ant_'+s,'head',(1.2*sg,-2.5,-3),(-.5,-.35*sg,.3*sg)); m.box('ant_'+s,-1.5,-8,0,3,8,1,lambda q:(G[4],True) if q['j']<2 else (fur[2] if q['i']==1 else (fur[3] if q['j']%2 else None)),share='ant')
    m.part('wing_u_'+s,'body',(2.5*sg,-2.5,-1)); m.box('wing_u_'+s,0 if sg>0 else -18,0,-9,18,.5,13,wing(11,6,3))
    m.part('wing_l_'+s,'body',(2.5*sg,-2,2)); m.box('wing_l_'+s,0 if sg>0 else -12,0,-1,12,.5,12,wing(7,7,2.2))
    for k in range(3): m.part(f'leg{k}_{s}','body',(2.5*sg,2.5,-3+k*2.4),(0,0,-.5*sg)); m.box(f'leg{k}_{s}',-.5,0,-.5,1,5,1,lambda q:P['lune'][1],share='leg')
m.pack(); m.paint(); models.append(m)
# ------------------------------------------------ GLIMMERHART
m=M('glimmerhart'); co=ramp('#4a2318 #6e3620 #96502a #bd7137 #dd9a4f #f5c983'); cream=ramp('#c99a62 #e6c08a #f8e2b8 #fff6df'); CR=AM[2:]
def coat(q):
    if q['part']=='body':
        if q['f'] in('left','right') and q['l'][1]>7 or q['f']=='down': return sh(cream,q,.5)
        k=(int(q['Z'])*7+int(q['Y'])*11+int(q['X'])*5)%29
        if k==0 and q['l'][1]<7: return AM[6],True
        if q['f']=='up' and abs(q['X'])<1.1: return co[1]
    return sh(co,q,.55,.25)
def cry(q): return CR[int(min(4,max(0,1+ (1-q['j']/max(1,q['h']))*2.6+(q['n']>.6))))],True
def leg(q): return sh(co,q,.5-q['j']/q['h']*.3) if q['j']<q['h']-2 else (AM[5],True) if q['j']==q['h']-2 else co[0]
m.part('body',at=(0,8,0)); m.box('body',-5,-5,-10,10,11,21,coat); m.box('body',-4,-3,-13,8,10,4,lambda q:sh(cream,q,.6,.5))
m.part('neck','body',(0,-2,-10),(.55,0,0)); m.box('neck',-3,-13,-3.5,6,15,7,coat); m.box('neck',-2,-10,-5,4,11,2,lambda q:sh(cream,q,.7,.5))
m.part('head','neck',(0,-12,0),(-.5,0,0)); m.box('head',-3.5,-6,-5,7,7,8,coat); m.box('head',-2,-3,-10.5,4,4,6,lambda q:(co[0] if q['f']=='front' and q['j']<2 else sh(cream if q['f']=='down' or q['l'][1]>2 else co,q,.55)))
m.box('head',-3.9,-3.6,-3.2,1,2,2,lambda q:(AM[6],True) if q['n']>.4 else (AM[5],True),share='eye'); m.box('head',2.9,-3.6,-3.2,1,2,2,eye,share='eye')
for s,sg in(('l',1),('r',-1)):
    m.part('ear_'+s,'head',(3.2*sg,-4.5,1),(0,-.3*sg,1.1*sg)); m.box('ear_'+s,-1,-5,-.5,2,5,1,lambda q:cream[1] if q['i']==0 else co[3],share='ear')
    m.part('ant_'+s,'head',(2*sg,-6,0),(-.35,0,.42*sg)); m.box('ant_'+s,-1,-9,-1,2,10,2,cry,share='a1')
    m.part('ant2_'+s,'ant_'+s,(0,-8,0),(.5,0,.5*sg)); m.box('ant2_'+s,-1,-10,-1,2,10,2,cry,share='a1')
    m.part('ant3_'+s,'ant_'+s,(0,-6,0),(-.9,0,.15*sg)); m.box('ant3_'+s,-.5,-7,-.5,1,7,1,cry,share='a2')
    m.part('ant4_'+s,'ant2_'+s,(0,-5,0),(-.8,0,-.7*sg)); m.box('ant4_'+s,-.5,-7,-.5,1,7,1,cry,share='a2')
    m.part('ant5_'+s,'ant2_'+s,(0,-7,0),(.6,0,.8*sg)); m.box('ant5_'+s,-.5,-5,-.5,1,5,1,cry,share='a3')
    for k,z in(('f',-7.5),('b',8)):
        n=f'leg_{k}{s}'; m.part(n,'body',(3.2*sg,4,z)); m.box(n,-2,-1,-2,4,8,4,coat,share='lu'); m.part(n+'2',n,(0,7,0)); m.box(n+'2',-1.5,0,-1.5,3,9,3,leg,share='ll')
for i,(x,z,h,rz,rx) in enumerate(((-2,-4,6,-.3,.2),(1.5,-1,8,.2,-.1),(-1,3,7,-.15,-.3),(2,6,5,.35,-.35))): m.part(f'cr{i}','body',(x,-4.6,z),(rx,.5,rz)); m.box(f'cr{i}',-1,-h,-1,2,h,2,cry)
m.part('tail','body',(0,-3,11),(.5,0,0)); m.box('tail',-1.5,0,-1,3,7,2,lambda q:sh(cream,q,.7))
m.pack(); m.paint(); models.append(m)
# ------------------------------------------------ SHARDLING
m=M('shardling')
def sc(q):
    p=q['p']['a']; v=(q['l'][0]*3+q['l'][1]*5+q['l'][2]*2)%11
    if v==0: return p[5],True
    if q['i'] in(0,q['w']-1) or q['j'] in(0,q['h']-1): return p[4],True
    return sh(p[:5],q,.42,.35)
def sh_(q): return sh(VB,q,.45)
m.part('body',at=(0,16,0)); m.box('body',-5,-4,-5,10,7,10,sh_); m.box('body',-3.5,-2.5,-6,7,4,2,lambda q:VB[0]); m.box('body',-2.8,-1.6,-6.4,2,2,1,lambda q:(S_[4],True),share='e'); m.box('body',.8,-1.6,-6.4,2,2,1,lambda q:(S_[4],True),share='e')
for i,(x,z,w,h,rx,rz) in enumerate(((0,0,5,13,-.08,.05),(-3.4,1,4,9,.1,-.45),(3.4,1,4,10,.05,.5),(0,3.6,4,9,-.55,0),(-1.6,-3,3,7,.5,-.25),(2.2,-3,3,6,.5,.35))): m.part(f'sp{i}','body',(x,-3,z),(rx,.3*i,rz)); m.box(f'sp{i}',-w/2,-h,-w/2,w,h,w,sc); m.box(f'sp{i}',-w/2+1,-h-2,-w/2+1,w-2,2,w-2,sc)
for s,sg in(('l',1),('r',-1)):
    for k,z in enumerate((-3.5,0,3.5)):
        n=f'leg{k}_{s}'; m.part(n,'body',(4.5*sg,1,z),(0,(k-1)*-.4*sg,.5*sg)); m.box(n,0 if sg>0 else -6,-1,-1,6,2,2,sh_,share='lg'); m.part(n+'b',n,(5.5*sg,0,0),(0,0,.5*sg)); m.box(n+'b',-1,0,-1,2,8,2,sc,share='lgb')
m.pack(); m.paint('_rose',dict(a=R)); m.paint('_azure',dict(a=A)); m.paint('_violet',dict(a=V)); models.append(m)
# ------------------------------------------------ GLOOMSTALKER
m=M('gloomstalker'); hide=ramp('#04060c #090e18 #0f1826 #172536 #223649')
def hd(q):
    if q['part'] in('body','chest','tail1','tail2') and q['f'] in('left','right'):
        w=int(q['Z']+3*math.sin(q['Y']*.5))%7
        if w==0 and 1<q['l'][1]<7: return MO[3],True
    return sh(hide,q,.45,.3)
def capf(q): return (MO[6],True) if q['n']>.8 else (MO[4 if q['f']=='up' else 3],True)
m.part('body',at=(0,11,0)); m.box('body',-4,-4,-4,8,8,16,hd); m.part('chest','body',(0,0,-4)); m.box('chest',-5,-5,-8,10,10,9,hd)
m.part('neck','chest',(0,-2,-7),(.25,0,0)); m.box('neck',-3,-3,-6,6,6,7,hd)
m.part('head','neck',(0,-1,-5),(-.15,0,0)); m.box('head',-4,-4,-7,8,6,8,hd); m.box('head',-2.5,-1.5,-12,5,3,6,hd)
for i,(x,y) in enumerate(((-4.3,-2.6),(3.3,-2.6),(-3.6,-.8),(2.6,-.8))): m.box('head',x,y,-7.5+.01*i,1 if i<2 else 1,1,2.5 if i<2 else 2,lambda q:(hx('#eaffd8'),True),share='ey%d'%(i//2))
m.part('jaw','head',(0,1.6,-5),(.25,0,0)); m.box('jaw',-2.5,0,-7,5,2,8,hd)
for x in(-2.2,1.2): m.box('head',x,1.3,-11.6,1,3,1,lambda q:hx('#dff5e6'),share='fang')
for s,sg in(('l',1),('r',-1)):
    m.part('ear_'+s,'head',(2.8*sg,-3.5,-.5),(-.5,0,.35*sg)); m.box('ear_'+s,-1,-6,-.5,2,6,1,lambda q:hide[3] if q['i'] else (MO[2],True),share='ear')
    for k,par,z in(('f','chest',-4),('b','body',9)):
        n=f'leg_{k}{s}'; m.part(n,par,(3.6*sg,2,z)); m.box(n,-2,-2,-2.5,4,8,5,hd,share='lu'); m.part(n+'2',n,(0,5.5,.5)); m.box(n+'2',-1.5,0,-1.5,3,5,3,hd,share='ll'); m.box(n+'2',-2,4,-3.5,4,2,5,lambda q:(MO[4],True) if q['f']=='front' and q['j']==1 and q['i']%2==0 else sh(hide,q,.4),share='paw')
for i,(x,z,w,y) in enumerate(((0,-3,5,-7.5),(-2,2,3,-6.5),(1.6,5,4,-6.5),(0,9,3,-6))): m.part(f'cap{i}','body',(x,0,z),(-.15,0,x*.1)); m.box(f'cap{i}',-w/2,y,-w/2,w,2,w,capf); m.box(f'cap{i}',-.5,y+2,-.5,1,3,1,lambda q:P['stem'][4],share='st')
m.part('tail1','body',(0,-2,12),(-.45,0,0)); m.box('tail1',-1.5,-1.5,0,3,3,10,hd); m.part('tail2','tail1',(0,0,10),(.3,0,0)); m.box('tail2',-1,-1,0,2,2,10,hd); m.part('tail3','tail2',(0,0,10),(.35,0,0)); m.box('tail3',-1.5,-1.5,0,3,3,4,capf)
m.pack(); m.paint(); models.append(m)
# ------------------------------------------------ VOID SENTINEL
m=M('void_sentinel'); arm=ramp('#1a1434 #2a2150 #3d3270 #574a94 #7b6dbd #a79bdf')
def ar(q):
    if (q['j'] in(0,q['h']-1) or q['i'] in(0,q['w']-1)) and q['h']>3: return sh(G[1:],q,.5,.2)
    if q['f'] in('front','back') and q['w']>=8 and abs(q['i']-(q['w']-1)/2)+abs(q['j']-(q['h']-1)/2)<2.6: return S_[4 if abs(q['i']-(q['w']-1)/2)<1 else 3],True
    return sh(arm,q,.45,.2)
def cl(q):
    t=q['j']/max(1,q['h'])
    if q['h']>6 and t>.7 and (q['i']*5+int(q['X']))%4==0 and q['j']>q['h']*.7+(q['i']*7%5): return None
    if (q['i']*7+q['j']*13)%53==0: return S_[3],True
    return sh(ramp('#0e0a20 #171030 #221844 #2f225c'),q,.6-t*.35,.25)
m.part('body',at=(0,2,0)); m.box('body',-6,-2,-3.5,12,11,7,ar); m.box('body',-4.5,9,-3,9,4,6,lambda q:sh(arm,q,.25))
m.part('head','body',(0,-3,0)); m.box('head',-5,-10,-5,10,10,10,lambda q:(lambda a,b:(S_[4],True) if q['f']=='front' and a<.6 and 2<b<9 else (S_[2],True) if q['f']=='front' and a<1.6 and 3<b<8 else VB[0] if q['f']=='front' and a<3.2 and 2<=b<=9 else ar(q))(abs(q['i']-4.5),q['j']))
m.box('head',-1,-16,-4,2,7,10,lambda q:(S_[3],True) if q['j']==0 else sh(G[1:],q,.5)); 
for s,sg in(('l',1),('r',-1)):
    m.part('horn_'+s,'head',(5*sg,-7,0),(0,0,.6*sg)); m.box('horn_'+s,-1,-8,-1,2,8,2,lambda q:sh(G[1:],q,.7-q['j']*.05),share='hn')
    m.part('paul_'+s,'body',(8.5*sg,-2,0),(0,0,.18*sg)); m.box('paul_'+s,-4,-4,-5,8,6,10,ar,share='pl')
    m.part('arm_'+s,'body',(8*sg,1,0)); m.box('arm_'+s,-2,0,-2,4,8,4,lambda q:sh(arm,q,.3),share='ar'); m.part('fore_'+s,'arm_'+s,(0,8.5,0)); m.box('fore_'+s,-2.5,0,-2.5,5,8,5,ar,share='fo')
for i in range(4): m.part(f'cl{i}','body',(0,12,0),(0,i*math.pi/2,0)); m.box(f'cl{i}',-5,0,-4,10,15,1,cl,share='cl')
m.part('ring','body',(0,-2,6))
for i in range(12): m.part(f'rg{i}','ring',(0,0,0),(0,0,i*math.pi/6)); m.box(f'rg{i}',-3.2,-13,-.5,6,1,1,lambda q:(S_[3+(q['i']%3==0)],True),share='rg')
m.part('glaive','fore_r',(0,8,0),(1.57,0,0)); m.box('glaive',-.7,-18,-.7,1.4,34,1.4,lambda q:G[2] if q['j']%8==0 else arm[1]); m.box('glaive',-.5,-32,-2.5,1,15,5,lambda q:(S_[4],True) if (q['f'] in('left','right') and (q['l'][2]<1)) else None if q['f'] in('left','right') and q['j']+ (q['l'][2])*1.6<5 else (S_[2+(q['j']%2)],True) if q['f'] in('left','right') else S_[3]); m.box('glaive',-1.5,-18,-2.5,3,2,5,lambda q:G[3])
m.pack(); m.paint(); models.append(m)
# ------------------------------------------------ THE LAST ASTRONOMER
m=M('astronomer'); rb=ramp('#070a22 #0c1238 #131c54 #1d2c78 #2c43a0'); mar=P['marble']
def robe(q):
    x=int(q['X'])*3+q['i']; k=(q['i']*17+q['j']*31+int(q['Y'])*7)%97
    if k==0: return S_[4],True
    if k in(1,40): return S_[2],True
    if q['h']>6 and q['j']>=q['h']-2: return sh(G[1:],q,.6) if q['j']==q['h']-1 else G[1]
    if q['h']>6 and (q['i']*2+q['j']*3)%23==0 and q['f'] in('front','back','left','right'): return G[3],True      # constellation threads
    if q['i'] in(0,) and q['h']>6: return G[2]
    return sh(rb,q,.45,.2)
def gold(q): return sh(G,q,.6,.25)
def mask(q):
    if q['f']!='front': return sh(G,q,.5)
    a=abs(q['i']-(q['w']-1)/2); j=q['j']
    if 4<=j<=5 and 1.4<a<4: return S_[4],True
    if j in(3,6) and 1.4<a<3.6: return rb[0]
    if a<1 and 1<=j<=2: return hx('#ffb04a'),True
    if j==10 and a<2.2: return G[0]
    if a<.6 and 6<j<9: return G[4]
    if j>6 and a>3 and (j+int(a))%3==0: return S_[3],True
    return sh(G[1:],q,.62-a*.05,.12)
def moon(pal):
    def f(q):
        k=(q['i']*5+q['j']*9)%13
        return (pal[5],True) if k==0 else (sh(pal[1:5],q,.55,.5),True)
    return f
m.part('body',at=(0,-30,0)); m.box('body',-8,-2,-5,16,19,10,robe); m.box('body',-3,1,-6,6,6,2,lambda q:(S_[4],True) if abs(q['i']-2.5)+abs(q['j']-2.5)<2.2 and q['f']=='front' else gold(q))
m.part('mantle','body',(0,-2,0)); m.box('mantle',-14,-3,-7,28,6,14,lambda q:gold(q) if q['j'] in(0,q['h']-1) else robe(q)); 
for s,sg in(('l',1),('r',-1)): m.part('spike_'+s,'mantle',(13*sg,-2,0),(0,0,.5*sg)); m.box('spike_'+s,-2.5,-9,-2.5,5,10,5,gold,share='spk'); m.box('spike_'+s,-1.5,-14,-1.5,3,5,3,lambda q:(S_[3],True) if q['n']>.5 else (S_[4],True),share='spt')
m.part('head','body',(0,-5,-1)); m.box('head',-7,-14,-6,14,15,13,lambda q:rb[0] if q['f']=='front' else robe(q)); m.box('head',-5,-12,-7.5,10,12,2,mask)
for i in range(7):
    a=(i-3)*.42; m.part(f'ray{i}','head',(0,-8,-2),(0,0,a)); L=15 if i%2 else 11; m.box(f'ray{i}',-1,-10-L*.75,-.5,2,L,1,lambda q:(G[4],True) if q['i']==0 and q['j']<4 else sh(G[1:],q,.7),share='ray%d'%(i%2))
for i,(w,h,d) in enumerate(((18,9,13),(23,10,17),(28,11,21),(24,9,18))):
    y=(17,8.5,9.5,10.5)[i]; m.part(f'robe{i}',('body','robe0','robe1','robe2')[i],(0,y,0)); m.box(f'robe{i}',-w/2,0,-d/2,w,h,d,robe)
for i in range(6): a=i*math.pi/3; m.part(f'tat{i}','robe3',(math.sin(a)*8,8,math.cos(a)*6),(0,a,0)); m.box(f'tat{i}',-3,0,-.5,6,13,1,cl,share='tat')
for s,sg in(('l',1),('r',-1)):
    for k,(y,rz) in enumerate(((1,-.55),(8,-.2))):
        n=f'arm{k}_{s}'; m.part(n,'body',((11-k*2)*sg,y,0),(0,0,rz*sg)); m.box(n,-3,-1,-3,6,15,6,robe,share='ar'); m.part(n+'b',n,(0,14,0),(-.6,0,0)); m.box(n+'b',-3.5,0,-3.5,7,12,7,robe,share='arb'); m.box(n+'b',-2,12,-1.5,4,6,3,gold,share='hand'); 
        for z in range(3): m.box(n+'b',-2.2+z*1.6,17.5,-1,1,5,1,gold,share='fing')
def rg(q): return (S_[3],True) if q['f'] in('front','back') and q['j']==1 and q['i']%3!=0 else sh(G[1:],q,.6)
m.part('halo','body',(0,-6,9))
for i in range(16): m.part(f'h{i}','halo',(0,0,0),(0,0,i*math.pi/8)); m.box(f'h{i}',-6.6,-33,-1,13,3,2,rg,share='h'); (i%2==0) and m.box(f'h{i}',-1,-38,-.5,2,5,1,lambda q:(S_[4],True) if q['j']<2 else gold(q),share='ht')
m.part('halo2','body',(0,-6,9),(1.1,0,.4))
for i in range(12): m.part(f'k{i}','halo2',(0,0,0),(0,0,i*math.pi/6)); m.box(f'k{i}',-6,-22.4,-.5,12,2,1,rg,share='k')
for i,(z,p) in enumerate(((11,A),(8,R),(6,P['citrine']))): m.part(f'moon{i}','body',(0,0,0)); m.part(f'mb{i}',f'moon{i}',(0,0,-44+i*7)); m.box(f'mb{i}',-z/2,-z/2,-z/2,z,z,z,moon(p)); m.box(f'mb{i}',-z/2-1,-z/2+1.5,-z/2+1.5,z+2,z-3,z-3,moon(p)); m.box(f'mb{i}',-z/2+1.5,-z/2-1,-z/2+1.5,z-3,z+2,z-3,moon(p)); m.box(f'mb{i}',-z/2+1.5,-z/2+1.5,-z/2-1,z-3,z-3,z+2,moon(p))
m.pack(); m.paint(); models.append(m)
# ------------------------------------------------ small effect models
m=M('falling_star'); m.part('core',at=(0,0,0))
def hot(q): return (S_[4] if q['n']>.45 else S_[3],True)
m.box('core',-4,-4,-4,8,8,8,hot); m.part('c2','core',(0,0,0),(.785,0,.785)); m.box('c2',-4,-4,-4,8,8,8,hot,share='h'); m.part('c3','core',(0,0,0),(0,.785,.785)); m.box('c3',-4,-4,-4,8,8,8,hot,share='h')
m.pack(); m.paint(); models.append(m)
os.makedirs(os.path.dirname(JAVA),exist_ok=True)
open(JAVA,'w').write('// Generated by tools/mobs.py\npackage endupdate.client;\n\nimport net.minecraft.client.model.geom.PartPose;\nimport net.minecraft.client.model.geom.builders.*;\n\npublic final class Geo {\n'+'\n\n'.join(k.java() for k in models)+'\n}\n')
# effect textures
def radial(n,f):
    y,x=np.mgrid[0:n,0:n]; X=(x+.5)/n*2-1;Y=(y+.5)/n*2-1; return f(np.hypot(X,Y),np.arctan2(Y,X),X,Y)
def disk(r,a,X,Y):
    n=r.shape[0]; o=np.zeros((n,n,4)); t=np.clip((r-.34)/.66,0,1); sw=.5+.5*np.sin(a*3+np.log(r+.02)*9); s2=.5+.5*np.sin(a*7-np.log(r+.02)*16); v=(1-t)**1.5*(.55+.45*sw)*(.75+.25*s2); v[r<.34]=0; v*=np.clip((1-r)*6,0,1)
    o[...,0]=255*np.clip(.75+v*1.2,0,1);o[...,1]=255*np.clip(v*1.5+.12,0,1);o[...,2]=255*np.clip(v*1.7-.45,0,1)+50*(1-v); o[...,3]=255*np.clip(v*1.7,0,1); return o
save(radial(128,disk),'entity/accretion')
def glow(r,a,X,Y):
    o=np.zeros(r.shape+(4,)); v=np.clip(1-r,0,1)**2.2; o[...,:3]=255; o[...,3]=255*v; return o
save(radial(64,glow),'entity/halo_glow')
b=blank(16); b[:]=(4,2,8,255); save(b,'entity/void_black')
if __name__=='__main__':
    for k in models: print(k.name,k.W,k.H,len(k.parts))
    ims=[Image.open(AS+f'/textures/entity/{n}.png') for n in('skyray','glimmerhart','void_sentinel','astronomer','lumoth','gloomstalker')]; W=1500; o=Image.new('RGB',(W,900),(60,55,75)); x=y=0; hh=0
    for i in ims:
        i=i.resize((i.width*2,i.height*2),0)
        if x+i.width>W: x=0;y+=hh+4;hh=0
        o.paste(i,(x,y),i); x+=i.width+4; hh=max(hh,i.height)
    o.save('/tmp/mobs.png')
