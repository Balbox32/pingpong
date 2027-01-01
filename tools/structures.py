"""Builds the big structures block by block and saves them as structure templates."""
import numpy as np,os,struct,gzip,math,zlib
OUT=os.path.join(os.path.dirname(os.path.abspath(__file__)),'..','src','main','resources','data','endupdate','structure')
N='endupdate:'
# ---- tiny NBT writer
def nb(v):
    if isinstance(v,bool): return 1,struct.pack('>b',v)
    if isinstance(v,int): return 3,struct.pack('>i',v)
    if isinstance(v,L): return 4,struct.pack('>q',int(v))
    if isinstance(v,float): return 6,struct.pack('>d',v)
    if isinstance(v,str): b=v.encode(); return 8,struct.pack('>H',len(b))+b
    if isinstance(v,dict): return 10,b''.join((lambda t,b,k:bytes([t])+struct.pack('>H',len(k))+k+b)(*nb(x),k.encode()) for k,x in v.items())+b'\0'
    if isinstance(v,list):
        if not v: return 9,b'\0'+struct.pack('>i',0)
        e=[nb(x) for x in v]; return 9,bytes([e[0][0]])+struct.pack('>i',len(e))+b''.join(x[1] for x in e)
class L(int): pass
class B:
    def __init__(s,x,y,z,seed): s.s=(x,y,z); s.b={}; s.nbt={}; s.e=[]; s.r=np.random.default_rng(seed); s.cx=x//2; s.cz=z//2
    def set(s,x,y,z,b,keep=False):
        x,y,z=int(round(x)),int(round(y)),int(round(z))
        if 0<=x<s.s[0] and 0<=y<s.s[1] and 0<=z<s.s[2] and not(keep and (x,y,z) in s.b): s.b[x,y,z]=b if isinstance(b,str) else b[int(s.r.integers(len(b)))]; s.nbt.pop((x,y,z),None)
    def get(s,x,y,z): return s.b.get((x,y,z))
    def rm(s,x,y,z): s.b.pop((x,y,z),None)
    def air(s,x,y,z): s.set(x,y,z,'minecraft:air')
    def box(s,x0,y0,z0,x1,y1,z1,b):
        for x in range(x0,x1+1):
            for y in range(y0,y1+1):
                for z in range(z0,z1+1): s.set(x,y,z,b)
    def chest(s,x,y,z,facing,table): s.set(x,y,z,f'minecraft:chest[facing={facing},type=single,waterlogged=false]'); s.nbt[x,y,z]={'id':'minecraft:chest','LootTable':N+'chests/'+table}
    def mob(s,x,y,z,t): s.e.append((x,y,z,{'id':N+t,'PersistenceRequired':True}))
    def save(s,name):
        pal={};bl=[]
        for (x,y,z),b in sorted(s.b.items(),key=lambda k:(k[0][1],k[0][0],k[0][2])):
            i=pal.setdefault(b,len(pal)); o={'pos':[x,y,z],'state':i}
            if (x,y,z) in s.nbt: o['nbt']=s.nbt[x,y,z]
            bl.append(o)
        P=[]
        for b in pal:
            n,_,pr=b.partition('['); d={'Name':n}
            if pr: d['Properties']=dict(k.split('=') for k in pr[:-1].split(','))
            P.append(d)
        ents=[{'pos':[x+.5,float(y),z+.5],'blockPos':[x,y,z],'nbt':n} for x,y,z,n in s.e]
        t,b=nb({'DataVersion':4671,'size':list(s.s),'palette':P,'blocks':bl,'entities':ents}); os.makedirs(OUT,exist_ok=True)
        open(f'{OUT}/{name}.nbt','wb').write(gzip.compress(b'\x0a\0\0'+b,9,mtime=0)); print(name,s.s,len(bl),'blocks')
SM=N+'starmarble_bricks';PM=N+'polished_starmarble';GM=N+'gilded_starmarble';PI=N+'starmarble_pillar[axis=y]';SG=N+'starglass';SL=N+'star_lantern';VB=N+'veilstone_bricks';PV=N+'polished_veilstone';RV=N+'rune_veilstone';CV=N+'chiseled_veilstone';MB=N+'starmarble'
WALL='[east=none,north=none,south=none,up=true,waterlogged=false,west=none]'
SMM=[SM]*7+[MB,PM]
# ================================================================ FALLEN OBSERVATORY (boss arena)
def observatory():
    s=B(47,40,47,11); c=23
    for x in range(47):
        for z in range(47):
            r=math.hypot(x-c,z-c); a=math.atan2(z-c,x-c)
            if r<=22.4:
                s.set(x,0,z,VB); 
                if r<=21: s.set(x,1,z,VB if r>19 else PV)
                if r<=19.4:
                    # inlaid star chart: rings, spokes and a golden star
                    k=PM
                    if abs(r-17.5)<.6 or abs(r-11)<.5: k=GM
                    elif abs(r-14.2)<.6: k=RV
                    elif r<10 and abs(math.sin(a*4))<.9/max(r,1): k=PV
                    elif r>11.5 and r<17 and abs(math.sin(a*6))<.55/max(r*.5,1): k=GM
                    elif (x+z)%2==0: k=SM
                    s.set(x,2,z,k)
                    for y in range(3,24): s.air(x,y,z)
                elif r<=21: s.set(x,2,z,VB)
                if 20.9<r<=22.4:
                    s.set(x,1,z,N+'veilstone_brick_slab[type=bottom,waterlogged=false]')
    # wall drum with tall windows
    for x in range(47):
        for z in range(47):
            r=math.hypot(x-c,z-c); a=(math.degrees(math.atan2(z-c,x-c))+360)%360
            if 18.4<r<=19.8:
                sec=a%30; door=min(a%90,90-a%90)<8.5
                for y in range(3,15):
                    if door and y<10: 
                        if not(y>=8 and min(a%90,90-a%90)>4): s.air(x,y,z); continue
                    w=8<sec<22 and 5<=y<=12 and not(door and y<12)
                    s.set(x,y,z,SG if w and r>18.9 and not(y in(5,12) and not 11<sec<19) else ('minecraft:air' if w else SMM))
                s.set(x,15,z,GM)
    for i in range(12):   # ribs and lanterns
        a=math.radians(i*30); x,z=c+math.cos(a)*18,c+math.sin(a)*18
        if i%3: 
            for y in range(3,15): s.set(x,y,z,PI)
            s.set(x,14,z,GM); s.set(c+math.cos(a)*17,13,c+math.sin(a)*17,SL)
        for y in range(1,17): 
            if i%3: s.set(c+math.cos(a)*20.6,y,c+math.sin(a)*20.6,PI if y<16 else GM)
    for k in range(4):    # doorways framed in gold
        a=math.radians(k*90); ux,uz=round(math.cos(a)),round(math.sin(a)); px,pz=-uz,ux
        for sgn in(-4,4):
            for y in range(3,11): s.set(c+ux*20+px*sgn,y,c+uz*20+pz*sgn,PI)
            s.set(c+ux*20+px*sgn,11,c+uz*20+pz*sgn,SL)
        for q in range(-4,5): s.set(c+ux*20+px*q,10 if abs(q)<4 else 11,c+uz*20+pz*q,GM)
        for st in range(3):
            for q in range(-3,4): s.set(c+ux*(21+st)+px*q,2-st if st<2 else 0,c+uz*(21+st)+pz*q,SM)
    # dome: gold ribs, starglass panes, a slit for the telescope and a collapsed quarter
    R=19.4; cut=math.radians(38)
    for x in range(47):
        for y in range(16,40):
            for z in range(47):
                dx,dy,dz=x-c,(y-15.5)*1.0,z-c; d=math.sqrt(dx*dx+dy*dy+dz*dz)
                if not R-1<d<=R+.15: continue
                a=math.atan2(dz,dx); el=math.atan2(dy,math.hypot(dx,dz))
                broken=abs(((a-math.radians(215)+math.pi)%(2*math.pi))-math.pi); edge=.62+.22*math.sin(el*9)+.14*math.sin(a*17)
                if broken<edge and el<1.25: continue
                if abs(((a-cut+math.pi)%(2*math.pi))-math.pi)*math.cos(el)*R<2.6 and el<1.45 and el>.1: 
                    continue
                rib=abs(math.sin(a*6))*math.cos(el)*R/6*1.0
                s.set(x,y,z,GM if rib<.45 or abs(el-.55)<.03 or abs(el-1.02)<.03 else SG if (hash((x//2,y//2,z//2))%9) else N+'starglass')
    for i in range(90):   # rubble under the hole
        a=math.radians(215)+s.r.normal(0,.35); r=s.r.uniform(8,24); x,z=c+math.cos(a)*r,c+math.sin(a)*r
        if s.get(int(round(x)),2,int(round(z))): 
            for y in range(3,3+int(s.r.integers(1,4) if r>13 else 1)): s.set(x,y,z,[SM,GM,PM,N+'starmarble_brick_slab[type=bottom,waterlogged=false]'] if y==3 else [SM,MB])
    # telescope: a long tilted barrel on a fork, pointing through the slit
    d=np.array([math.cos(cut)*.72,.69,math.sin(cut)*.72]); d/=np.linalg.norm(d); u=np.cross(d,[0,1,0]); u/=np.linalg.norm(u); v=np.cross(d,u); o=np.array([c,13.5,c])
    for t in np.arange(-9,19,.4):
        rr=1.5 if t<-3 else 2.2 if t<11 else 2.9
        for q in np.arange(0,6.3,.16):
            p=o+d*t+(u*math.cos(q)+v*math.sin(q))*rr; gold=abs(t%7)<.7 or t>17.4 or t<-8.3
            s.set(*p,GM if gold else N+'polished_veilstone')
        if t>17.2:
            for rr2 in np.arange(0,2.5,.6):
                for q in np.arange(0,6.3,.4): s.set(*(o+d*16.6+(u*math.cos(q)+v*math.sin(q))*rr2),N+'beacon_lens')
    for sg in(-1,1):
        b=o+u*3.2*sg
        for y in np.arange(3,14.5,.5): s.set(b[0],y,b[2],PI if y<13 else GM)
        for k in range(1,3): s.set(b[0]+u[0]*k*sg,3,b[2]+u[2]*k*sg,GM)
    # altar dais beneath it
    for x in range(c-4,c+5):
        for z in range(c-4,c+5):
            r=math.hypot(x-c,z-c)
            if r<4.3: s.set(x,3,z,SM if r>3.2 else PM)
            if r<2.4: s.set(x,4,z,GM if r>1.5 else PM)
            if r<1.2:
                for y in range(5,9): s.air(x,y,z)
    s.set(c,5,c,N+'astral_altar')
    for dx,dz in((3,0),(-3,0),(0,3),(0,-3)): s.set(c+dx,4,c+dz,N+'starmarble_brick_wall'+WALL); s.set(c+dx,5,c+dz,SL)
    # alcoves with loot and two guards
    for i,(a,f) in enumerate(((45,'north'),(135,'north'),(225,'south'),(315,'south'))):
        x,z=c+math.cos(math.radians(a))*16.3,c+math.sin(math.radians(a))*16.3
        if i!=2: s.chest(int(round(x)),3,int(round(z)),f,'observatory' if i!=1 else 'treasure')
        for k in(-1,1): s.set(x+k*1.6,3,z-k*1.6*(1 if a in(45,225) else -1),[N+'veilstone_brick_wall'+WALL])
    for a in(20,160,290): s.mob(int(c+math.cos(math.radians(a))*13),3,int(c+math.sin(math.radians(a))*13),'void_sentinel')
    # an orrery hung in the dome: small planets on gold arms
    for i,(r,y,b,R2) in enumerate(((7,22,N+'rose_coral_block',1),(10.5,25,N+'stellarite_block',1.4),(5,28,N+'sunamber_block',1))):
        a=i*2.2+2.6; 
        for t in np.arange(0,r,.5): s.set(c+math.cos(a)*t,y,c+math.sin(a)*t,N+'starmarble_pillar[axis=%s]'%('x' if abs(math.cos(a))>.7 else 'z') if t>1 else GM)
        for x in range(-2,3):
            for y2 in range(-2,3):
                for z in range(-2,3):
                    if x*x+y2*y2+z*z<=R2*R2+.2: s.set(c+math.cos(a)*r+x,y+y2,c+math.sin(a)*r+z,b)
    for y in range(20,35): s.set(c,y,c,PI if y%5 else GM)
    s.save('observatory')
# ================================================================ LEVIATHAN SKELETON
def leviathan():
    s=B(33,24,63,12); c=16; bn='minecraft:bone_block[axis=%s]'; PB=[N+'pearlstone']*2
    def bone(p,a,r=1.0):
        R=math.ceil(r)
        for x in range(-R,R+1):
            for y in range(-R,R+1):
                for z in range(-R,R+1):
                    if x*x+y*y+z*z<=r*r+.25: s.set(p[0]+x,p[1]+y,p[2]+z,bn%a if s.r.random()<.72 else PB)
    spine=lambda z: 13.5+2.6*math.sin((z-8)/46*math.pi)-max(0,(z-40))*.42
    for z in np.arange(17,61.5,.5): 
        t=(z-17)/45; bone((c+1.6*math.sin(z*.11),spine(z),z),'z',1.6-t*.75)
        if z%3==0: 
            for k in np.arange(1,5-t*3.5,.5): s.set(c+1.6*math.sin(z*.11),spine(z)+1.3+k,z+k*.4,bn%'y')
    for i,z in enumerate(range(20,48,4)):   # ribs
        w=10.8*math.sin(math.pi*(i+1.6)/9.2); cx=c+1.6*math.sin(z*.11); top=spine(z)
        for sg in(-1,1):
            broken=.62 if (i,sg) in((2,1),(5,-1)) else 1
            for a in np.arange(0,2.5*broken,.06): bone((cx+sg*math.sin(a)*w*(1.05 if a<1.6 else 1),top*.48+math.cos(a)*top*.52+.3,z+a*1.5),'y' if .7<a<2.3 else 'x',.95-.28*a/2.5)
    # skull
    for x in range(-7,8):
        for y in range(0,13):
            for z in range(0,18):
                hx=6.9*(1-((9-z)/15)**2 if z<9 else 1-((z-9)/15)**2); hy=6.2*(.5+.5*min(1,z/10)); q=(x/hx)**2+((y-8)/hy)**2 if hx>0 else 9
                shell=q<=1 and ((x/(hx-1.4))**2+((y-8)/(hy-1.4))**2>1 or z>15)
                eye=math.hypot(z-10.5,y-9.3)<2.3 and abs(x)>3
                if y>=5 and shell and not eye: s.set(c+x,y,z+1,bn%'z' if (x+y+z)%4 else PB)
                if y<4 and abs(abs(x)-hx*.86)<1 and z<15 and y>=1: s.set(c+x,y+(1 if z>10 else 0),z+1,bn%'z')
    for z in range(1,13,2):
        for sg in(-1,1):
            X=c+sg*(6.9*(1-((9-z)/15)**2))*.86; 
            for y in(4,5): s.set(X,y,z+1,N+'starmarble_pillar[axis=y]')
    for sg in(-1,1): s.set(c+sg*5,9,12,N+'rose_prism'); s.set(c+sg*4,9,11,N+'star_lantern')
    # life has moved in
    cor=['rose','azure','citrine']
    for _ in range(620):
        x,z=int(s.r.integers(0,33)),int(s.r.integers(0,63)); k=cor[int(s.r.integers(3))]
        for y in range(22,0,-1):
            if s.get(x,y,z) and not s.get(x,y+1,z) and 'fan' not in s.get(x,y,z) and 'anem' not in s.get(x,y,z):
                if s.r.random()<.35: s.set(x,y,z,N+k+'_coral_block'); s.set(x,y+1,z,N+k+'_coral_fan')
                elif s.r.random()<.4 and y<22 and 'minecraft' not in s.get(x,y,z): s.set(x,y+1,z,N+'pearl_anemone')
                break
    # its heart became an opal nest
    for x in range(-2,3):
        for y in range(-2,3):
            for z in range(-2,3):
                q=x*x+y*y+z*z
                if 3<q<=6.5: s.set(c+x,6+y,29+z,[N+'void_opal_block',N+'violet_prism',N+'violet_prism',N+'rose_prism'])
                elif q<=3: s.air(c+x,6+y,29+z)
    s.chest(c,5,29,'south','treasure'); s.chest(c,5,8,'south','ruins')
    for y in range(7): 
        for x,z in((c-1,8),(c+1,8)): pass
    for x,z in((c,5),(c,8),(c,29)): 
        for y in range(1,5): s.set(x,y,z,N+'pearlstone',keep=True)
    s.save('leviathan')
# ================================================================ VOID LIGHTHOUSE
def lighthouse():
    s=B(21,52,21,13); c=10
    for x in range(21):
        for z in range(21):
            r=math.hypot(x-c,z-c)
            for y in range(0,3):
                if r<=10-y*1.2: s.set(x,y,z,VB if (x*7+z*3+y)%6 else PV)
    for y in range(3,38):
        t=(y-3)/35; R=6.3-2.2*t
        for x in range(21):
            for z in range(21):
                r=math.hypot(x-c,z-c); a=math.atan2(z-c,x-c)
                if R-1.15<r<=R:
                    band=(a*3/math.pi*1.0+y*.18)%2<1     # spiral stripe
                    b=SMM if band else [VB]*6+[PV]
                    if y%9==0: b=GM
                    if y%9 in(4,5,6) and abs(math.sin(a*2+y//9*.8))<.17: b=SG
                    s.set(x,y,z,b)
                elif r<=R-1.15: s.air(x,y,z)
        a=y*.52; 
        for q in np.arange(1.0,R-1,.5):
            for da in(0,.28): s.set(c+math.cos(a+da)*q,y,c+math.sin(a+da)*q,N+'starmarble_brick_slab[type=%s,waterlogged=false]'%('bottom' if da else 'top'))
        s.set(c,y,c,PI if y%6 else SL)
    for y in range(3,7):
        for q in(-1,0,1): 
            for z in range(0,6): 
                if s.get(c+q,y,z) : s.air(c+q,y,z)
    for y in range(3,8): s.set(c-2,y,4,PI); s.set(c+2,y,4,PI)
    for q in range(-2,3): s.set(c+q,7,4,GM)
    s.set(c-2,8,4,SL); s.set(c+2,8,4,SL)
    for x in range(21):   # gallery
        for z in range(21):
            r=math.hypot(x-c,z-c); a=math.atan2(z-c,x-c)
            if r<=5.6: s.set(x,37,z,SM if r>2.5 or r<1 else PM)
            if 2.2<r<4 and -.1<((a-37*.52+math.pi)%(2*math.pi))-math.pi<1.2: s.air(x,37,z)
            if r<=7.6: s.set(x,38,z,GM if r>6.6 else PM) if not(s.get(x,37,z)=='minecraft:air') else s.air(x,38,z)
            if 6.5<r<=7.6: s.set(x,39,z,N+'starmarble_brick_wall'+WALL)
    for y in range(39,45):   # lens room
        for x in range(21):
            for z in range(21):
                r=math.hypot(x-c,z-c); a=math.atan2(z-c,x-c)
                if 3.7<r<=4.7: s.set(x,y,z,PI if abs(math.sin(a*4))<.24 else SG)
                elif r<=3.7 and not(s.get(x,y-1,z)=='x'): s.set(x,y,z,N+'beacon_lens' if r<2.3 and 40<=y<=43 else GM if r<2.3 and y in(39,44) else 'minecraft:air')
    for y in range(45,52):   # roof
        R=6.2-(y-45)*1.05
        for x in range(21):
            for z in range(21):
                r=math.hypot(x-c,z-c)
                if R-1.5<r<=R or y==45 and r<=R: s.set(x,y,z,GM if y==45 and r>R-1 else VB if y<50 else GM)
    s.set(c,51,c,SL)
    s.chest(c-2,3,c+3,'north','ruins'); s.chest(c+3,38,c-3,'south','treasure')
    s.mob(c+2,3,c,'void_sentinel'); s.mob(c,39,c-5,'void_sentinel')
    s.save('void_lighthouse')
# ================================================================ HALO GATE
def halo():
    s=B(43,46,17,14); c=21; cz=8; cy=24
    for x in range(43):
        for z in range(17):
            d=math.hypot((x-c)/20,(z-cz)/7.6)
            if d<=1: s.set(x,0,z,VB); s.set(x,1,z,PV if d<.93 else VB)
            if d<=.72: s.set(x,2,z,SM if d>.64 else RV if abs(d-.45)<.04 else PM if (x+z)%2 else SM)
    for a in np.arange(0,2*math.pi,.011):
        deg=math.degrees(a)%360
        gap=(52<deg<66) or (118<deg<124)
        for r in np.arange(17.2,20.6,.45):
            for z in(-1,0,1):
                if abs(z)==1 and (r<17.8 or r>20.1): continue
                x,y=c+math.cos(a)*r,cy+math.sin(a)*r
                if y<2: continue
                if gap:
                    if s.r.random()<.05: s.set(x+s.r.normal(0,1.2),y+s.r.normal(0,1.2),cz+z+s.r.normal(0,1),SM)
                    continue
                k=GM if r<17.8 else (SL if z!=0 and abs(r-18.9)<.3 and int(deg)%15<3 else RV if z!=0 and abs(r-18.9)<.3 else SMM if int(deg/30)%2 else [SM,PM])
                if r>20 and int(deg)%30<3: k=GM
                s.set(x,y,cz+z,k)
    for k in range(12):    # spikes of light on the rim
        a=math.radians(k*30+15); deg=math.degrees(a)
        if 50<deg<68: continue
        for r in np.arange(20.5,23.5,.5): 
            x,y=c+math.cos(a)*r,cy+math.sin(a)*r
            if y>3: s.set(x,y,cz,N+'azure_prism' if r>21.4 else GM)
    for a in np.arange(0,2*math.pi,.02):   # a thinner inner ring, turned
        x,y,z=c+math.cos(a)*14.5,cy+math.sin(a)*14.5,cz+math.cos(a)*4.6
        if y>3 and not(200<math.degrees(a)<216): s.set(x,y,z,N+'stellarite_block' if int(math.degrees(a))%20<2 else GM)
    for sg in(-1,1):       # plinths
        for y in range(2,13):
            w=3-(y-2)//5
            for x in range(-w,w+1):
                for z in range(-w,w+1): s.set(c+sg*17+x,y,cz+z,VB if y%5 else CV,keep=True)
    for x,z in((c-8,cz-5),(c+8,cz-5),(c-8,cz+5),(c+8,cz+5)):
        for y in range(3,8): s.set(x,y,z,PI)
        s.set(x,8,z,SL)
    for x in range(-2,3):
        for z in range(-2,3):
            if abs(x)+abs(z)<4: s.set(c+x,2,cz+z,N+'updraft_bloom' if abs(x)+abs(z)<2 else GM)
    s.chest(c-5,3,cz,'east','treasure'); s.chest(c+5,3,cz,'west','ruins')
    s.mob(c-7,3,cz-2,'void_sentinel'); s.mob(c+7,3,cz+2,'void_sentinel')
    for x in range(-15,16):
        for y in range(3,9):
            for z in range(-4,5): s.set(c+x,y,cz+z,'minecraft:air',keep=True) if math.hypot(x/20,z/7.6)<.7 else None
    s.save('halo_gate')
# ================================================================ PRISM VAULT (half-buried geode)
def vault():
    s=B(27,24,27,15); c=13; cy=11; R=11.4; col=['azure','violet','rose']
    for x in range(27):
        for y in range(24):
            for z in range(27):
                dx,dy,dz=x-c,y-cy,z-c; w=.9*math.sin(dx*.55+dz*.3)+.7*math.sin(dy*.6+dx*.2); d=math.sqrt(dx*dx+dy*dy*1.05+dz*dz)+w*.55
                if d>R: continue
                if dz<-4 and abs(dx)+abs(dy-1.2)*.9<3.4+s.r.random()*.6 and d>5: 
                    s.air(x,y,z); continue          # the crack you walk in through
                if dy>6 and math.hypot(dx-3,dz-2)<3.2: s.air(x,y,z) if d<R-.5 else None; continue
                if d>R-1.3: s.set(x,y,z,[N+'veilstone']*4+[N+'glasslith'])
                elif d>R-2.3: s.set(x,y,z,N+'glasslith')
                elif d>R-3.3: k=col[int((math.atan2(dz,dx)+math.pi)/2.1+dy*.13)%3]; s.set(x,y,z,N+k+'_prism')
                else: s.air(x,y,z)
    for _ in range(520):
        a,b=s.r.uniform(0,6.283),math.acos(s.r.uniform(-1,1)); d=np.array([math.sin(b)*math.cos(a),math.cos(b),math.sin(b)*math.sin(a)])
        for t in np.arange(0,R,.5):
            p=np.round(np.array([c,cy,c])+d*t).astype(int); q=s.get(*p)
            if q and 'prism' in q:
                back=np.round(np.array([c,cy,c])+d*(t-1)).astype(int); D=back-p
                if abs(D).sum()==1 and s.get(*back)=='minecraft:air':
                    f={(1,0,0):'east',(-1,0,0):'west',(0,1,0):'up',(0,-1,0):'down',(0,0,1):'south',(0,0,-1):'north'}[tuple(int(i) for i in D)]; k=q.split(':')[1].split('_')[0]; s.set(*back,N+f'{k}_cluster[facing={f},waterlogged=false]')
                break
    for i in range(7):     # big inner crystals
        a=i*.9+.6; r=5.6; d=np.array([-math.cos(a)*.45,1,-math.sin(a)*.45]); d/=np.linalg.norm(d); L_=s.r.uniform(4,8); k=col[i%3]
        if abs(math.sin(a)+1)<.35: continue
        for t in np.arange(0,L_,.4):
            for ox,oz in((0,0),(1,0),(0,1),(1,1)) if t<L_*.6 else((0,0),): s.set(c+math.cos(a)*r+d[0]*t+ox,cy-7+t*d[1],c+math.sin(a)*r+d[2]*t+oz,N+k+'_prism')
    for x in range(-3,4):
        for z in range(-3,4):
            if x*x+z*z<=10: 
                for y in range(cy-9,cy-4): s.set(c+x,y,c+z,PV if y<cy-5 else (RV if 5<x*x+z*z else PM))
                for y in range(cy-4,cy-1): s.air(c+x,y,c+z)
    s.chest(c,cy-4,c,'north','treasure'); s.chest(c+2,cy-4,c,'north','ruins')
    for dx,dz in((-3,0),(3,0),(0,3)): s.set(c+dx,cy-4,c+dz,N+'void_opal_block')
    s.mob(c-2,cy-4,c-1,'shardling'); s.mob(c+2,cy-4,c+2,'shardling'); s.mob(c-1,cy-4,c+2,'shardling')
    s.save('prism_vault')
# ================================================================ WAYFARER SHRINE
def shrine():
    s=B(13,13,13,16); c=6
    for x in range(13):
        for z in range(13):
            r=math.hypot(x-c,z-c)
            if r<=6.3: s.set(x,0,z,[VB,VB,VB,N+'veilstone'])
            if r<=4.6: s.set(x,1,z,RV if abs(r-3)<.5 else PV if r<3 else VB)
    for i,(h,top) in enumerate(((9,1),(9,1),(5,0),(7,0),(9,1),(3,0))):
        a=math.radians(i*60+30); x,z=c+math.cos(a)*5,c+math.sin(a)*5
        for y in range(1,h): s.set(x,y,z,PI if y<h-1 else GM if top else [SM,PI])
        if top: s.set(x,h,z,SL)
    for i in(0,4): 
        a0,a1=math.radians(i*60+30),math.radians(i*60+90 if i==0 else i*60+30+120)
        p=np.array([math.cos(a0)*5,0,math.sin(a0)*5]); q=np.array([math.cos(a1)*5,0,math.sin(a1)*5])
        for t in np.arange(0,1.01,.1):
            k=p*(1-t)+q*t
            if i==0 or t<.38: s.set(c+k[0],9+(1 if .25<t<.75 else 0),c+k[2],SM if .1<t<.9 else GM)
    s.set(c,2,c,GM); s.set(c,3,c,N+'starmarble_brick_wall'+WALL); s.set(c,4,c,SL)
    s.chest(c,2,c+2,'north','ruins')
    for x,z in((c-2,c-1),(c+2,c),(c-1,c-3)): s.set(x,2,z,[N+'lune_sapling',N+'starbell',N+'inkshroom']) if 0 else None
    for _ in range(7): x,z=c+int(s.r.integers(-5,6)),c+int(s.r.integers(-5,6)); (s.get(x,0,z) and not s.get(x,1,z)) and s.set(x,1,z,[N+'veilstone_brick_slab[type=bottom,waterlogged=false]',SM])
    s.save('wayfarer_shrine')
observatory(); leviathan(); lighthouse(); halo(); vault(); shrine()
