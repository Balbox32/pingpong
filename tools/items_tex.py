from texlib import *
from blocks_tex import P
import json,math
def S(n,o): save(o,'item/'+n)
st=P['star'];vb=P['veil'];gd=P['gold']; T={'o':hx('#0c2350'),'1':st[0],'2':st[1],'3':st[2],'4':st[3],'5':st[4],'k':vb[0],'h':vb[2],'H':vb[4],'j':vb[5],'g':gd[2],'G':gd[3],'y':gd[4],'v':P['violet'][2],'V':P['violet'][3],'w':hx('#ffffff')}
S('stellarite_pickaxe',art(["................",".....ooooo......","....o445433o....",".....oo33443o...",".......oGg343o..","........hHo343o.",".......hHo.o34o.","......hHo...o4o.",".....hHo....o5o.","....hHo.....o4o.","...hHo......o3o.","..hHo........o..",".GHo............",".ygo............","................","................"],T))
S('stellarite_axe',art(["................",".......oo.......","......o45oo.....",".....o4543Go....",".....o3344gHo...",".....o2334Hh3o..",".....o123hHo2o..","......oohHo.o...",".......hHo......","......hHo.......",".....hHo........","....hHo.........","...hHo..........","..GHo...........","..ygo...........","................"],T))
S('stellarite_shovel',art(["................","...........ooo..","..........o455o.",".........o34454o",".........o23344o",".........Go2333o","........hHgo22o.",".......hHo.ooo..","......hHo.......",".....hHo........","....hHo.........","...hHo..........","..hHo...........",".GHo............",".ygo............","................"],T))
S('stellarite_hoe',art(["................","......ooooo.....",".....o45433o....","......ooo34Go...",".........ohHo...",".........hHo....","........hHo.....",".......hHo......","......hHo.......",".....hHo........","....hHo.........","...hHo..........","..hHo...........",".GHo............",".ygo............","................"],T))
S('stellarite_sword',art([".............ooo","............o45o","...........o454o","..........o454o.",".........o354o..","........o354o...",".......o354o....","......o354o.....",".oo..o254o......",".oGoo254o.......","..oGy24o........","...oGgo.........","..hHoGGo........",".hHo..oo........","yHo.............","gy.............."],T))
S('stellarite_spear',art(["..............oo",".............o5o","............o45o","..........oo45o.","..........oG3o..","..........ygoo..",".........hHo....","........hHo.....",".......hHo......","......hHo.......",".....hHo........","....hHo.........","...hHo..........","..hHo...........",".GHo............",".yo............."],T))
S('stellarite_helmet',art(["................","................","......oGGo......","....oo4yy4oo....","...o34455443o...","..o3445554432o..","..o34444444320..".replace('0','o'),"..o33oooooo32o..","..o3ok....ko2o..","..o3ok.VV.ko2o..","..o2ok....ko1o..","..oooo....oooo..","................","................","................","................"],T))
S('stellarite_chestplate',art(["................","..oooo....oooo..",".oG44oo..oo33go.",".o3454GooG4432o.",".o33445GG44322o.",".oo344wyyw432oo.","..oo34yVVy42oo..","...o34yVVy32o...","...o344yy432o...","...o33444332o...","...o33433322o...","...oG332232go...","...o2332222o....".replace("o....","1o..."),"...o2222211o....","....oooooooo....","................"],T))
S('stellarite_leggings',art(["................","...oooooooooo...","...oGGyyyyGgo...","...o34455432o...","...o34433432o...","...o344oo332o...","...o34o..o32o...","...o34o..o32o...","...oG4o..oGgo...","...o33o..o22o...","...o33o..o22o...","...o32o..o21o...","...o32o..o21o...","...oooo..oooo...","................","................"],T))
S('stellarite_boots',art(["................","................","................","................","...oooo..oooo...","...oG4o..oGgo...","...o34o..o32o...","...o34o..o32o...","...o34o..o32o...","..o344o..o322o..",".o3443o..o3221o.",".o4332o..o3211o.",".oGGggo..oGgggo.",".oooooo..oooooo.","................","................"],T))
def gem(pal,rows,extra={}): 
    d={str(i):c for i,c in enumerate(pal)}; d.update({'o':mix(pal[0],(0,0,0),.55)},**extra); return art(rows,d)
S('raw_stellarite',gem(st,["................","......oo........",".....o34o..oo...","....o3443oo42o..","....o34423342o..","...o2343214431o.","..o1233214543o..",".o34212344432o..",".o3443123332oo..","..o344312221321o","..o2343211o3442o","...o12321oo2331o","....oo11o..o11o.","......oo....oo..","................","................"]))
S('stellarite_ingot',gem(st,["................","................",".......w........".replace('w','4'),"......343.......","...o.24442.o....","....o.343.o.....","..oo34444443oo..",".o3444433344430o","o344443323443321","o33344433332221o","o2333333322211oo","o122222221111o..",".oo111111oooo...","...oooooo.......","................","................"]))
S('void_opal',gem(P['opal'],["................","................",".....oooooo.....","....o455432o....","...o45543322o...","..o4554432220o..".replace('0','1'),"..o4543322244o..","..o3432225440o..".replace('0','1'),"..o2322244431o..","..o1224443211o..","...o12433211o...","....o122211o....",".....oooooo.....","................","................","................"]))
am=P['amber'][1:]
S('sunamber',gem(am,["................",".......oo.......","......o45o......",".....o3455o.....","....o334454o....","....o3344543o...","...o23334443o...","...o22k334432o..".replace('k','0'),"...o2233333320..".replace('0','o'),"...o122333321o..","....o12222211o..",".....o111111o...","......oooooo....","................","................","................"]))
def shards(pal): return gem(pal,["................","...........oo...","..........o45o..",".....oo..o345o..","....o45oo3445o..","....o3454344o...","...o23453343o...","...o2344233o....","..o12343233o....","..o1233122o.oo..","...o12312o.o44o.","....oo11oo2343o.","......oo.o1232o.",".........o112o..","..........ooo...","................"])
S('prism_shard',shards([P['violet'][0],P['violet'][1],P['rose'][2],P['violet'][3],P['azure'][3],P['azure'][5]]))
S('amberfruit',gem(am,["................",".......77.......","......7.66......",".....7..666.....",".....oo.66......","...oo34oo.......","..o334443oo.....","..o3455443o.....",".o33454433oo....",".o3334443320o...".replace('0','2'),".o2233333221o...","..o22233221o....","..o1222211o.....","...oo111oo......",".....ooo........","................"],{'7':P['ember'][3],'6':P['emberleaf'][3]}))
S('reef_jelly',gem(P['rose'],["................",".....oooooo.....","...oo344443oo...","..o34455544430..".replace('0','o'),"..o3455544433o..",".o344444433332o.",".o333333333222o.",".o2o2oo2oo2o2o..","..o.3..3..2.o...","....2..3..3.....","...3...2..2.....","...2..3....3....","......2....2....","......3.........","................","................"]))
S('lumoth_dust',gem([P['luneleaf'][0]]+P['luneleaf'][1:],["................","................",".......4........","...5..454.......",".......4...3....","....3.....343...","..........030....".replace('0','3'),".....4..oo......","....44oo43oo....","...o4445444330..".replace('0','o'),"..o344544434320.".replace('0','o'),".o23344434433221"," oooooooooooooo.".replace(' ','.'),"................","................","................"]))
S('gloom_fang',gem(P['stem'][:4]+[hx('#9fe8c8'),hx('#e8fff4')],["................","...........oo...","..........o35o..",".........o345o..","........o2345o..",".......o2344o...","......o2344o....",".....o2344o.....",".....o234o......","....o2344o......","....o234o.......","....o24o........","....o5o.........","....oo..........","................","................"]))
S('celestial_key',gem(gd,["................","....ooooo.......","...o34443o......","..o3ooooo3o.....","..o4oABAo3o.....","..o4oBCBo3o.....","..o3oABAo2o.....","..o3ooooo2o.....","...o33322oo.....","....ooooo34o....",".........o34o...","..........o34oo.","..........o3423o","...........o3o2o","............o.o.","................"],{'A':st[1],'B':st[3],'C':st[4]}))
S('eclipse_core',gem([hx('#05030a'),hx('#0d0818'),hx('#a8331a'),hx('#ff7a2a'),hx('#ffc45a'),hx('#fff4c8')],["................",".....333333.....","...3344444433...","..344555555443..","..345511115543..".replace('1','0'),".34551000015543.",".34510000001543.",".34510000001543.",".34510000001543.",".34510000001543.",".34551000015543.","..345510015543..","..344555555443..","...3344444433...",".....333333.....","................"]))
# spawn eggs
EG={'skyray':(P['azure'],P['rose'][3]),'drift_jelly':(P['rose'],P['citrine'][3]),'lumoth':(P['luneleaf'],P['gold'][3]),'glimmerhart':(P['honey'][1:]+[P['honey'][5]],P['amber'][4]),'shardling':(P['violet'],P['azure'][4]),'gloomstalker':(P['ink'][:6],P['gloom'][4]),'void_sentinel':(P['veil'],P['star'][3]),'astronomer':(P['marble']+[P['marble'][4]],P['gold'][2])}
for n,(p,s2) in EG.items():
    o=blank(); r=rng(n+'egg')
    for y in range(1,15):
        for x in range(16):
            yy=(y-8.4)/6.6; w=5.3*math.sqrt(max(0,1-yy*yy))*(1-.16*(-yy)); d=abs(x-7.5)
            if d<=w:
                t=.72-((x-5)**2+(y-5)**2)**.5/15; k=int(np.clip(1+t*5.2,1,5)); put(o,x,y,p[k] if d<=w-1 else p[0])
    for _ in range(7):
        x,y=r.integers(4,12),r.integers(4,13)
        if o[y,x,3] and tuple(o[y,x,:3])!=p[0]: put(o,x,y,s2); put(o,x+1,y,mix(s2,p[1],.25)) if o[y,x+1,3] else 0
    S(n+'_spawn_egg',o)
# -------------------------------------------------- 3D weapons
NN=32
class Canvas:
    def __init__(s,n=NN): s.n=n; s.c=blank(n); s.t=np.zeros((n,n)); s.g=np.zeros((n,n),bool)
    def px(s,x,y,c,th,gl=False):
        x,y=int(round(x)),int(round(y))
        if 0<=x<s.n and 0<=y<s.n: s.c[y,x]=(*c[:3],255); s.t[y,x]=th; s.g[y,x]=gl
    def each(s,f):
        for y in range(s.n):
            for x in range(s.n):
                X=x+.5;Y=s.n-(y+.5); t=(X+Y)/2**.5; d=(X-Y)/2**.5; q=f(t,d,x+.5,y+.5)
                if q: s.px(x,y,*q)
    def outline(s,c,th):
        a=s.c[...,3]>0; o=np.zeros_like(a)
        for dy,dx in((0,1),(1,0),(0,-1),(-1,0)):
            b=np.zeros_like(a); b[max(0,dy):s.n+min(0,dy),max(0,dx):s.n+min(0,dx)]=a[max(0,-dy):s.n+min(0,-dy),max(0,-dx):s.n+min(0,-dx)]; o|=b
        for y,x in zip(*np.where(o&~a)): s.px(x,y,c,th)
    def model(s,name,disp,extra=[]):
        S(name,s.c); n=s.n;k=16/n; used=np.zeros((n,n),bool); el=[]
        key=np.where(s.c[...,3]>0,s.t*10+s.g,-1)
        for y in range(n):
            for x in range(n):
                if key[y,x]<0 or used[y,x]: continue
                v=key[y,x]; w=1
                while x+w<n and key[y,x+w]==v and not used[y,x+w]: w+=1
                h=1
                while y+h<n and (key[y+h,x:x+w]==v).all() and not used[y+h,x:x+w].any(): h+=1
                used[y:y+h,x:x+w]=True; th=s.t[y,x]; u0,u1,v0,v1=x*k,(x+w)*k,y*k,(y+h)*k; e=.02
                f=lambda a,b,c,d:{'uv':[round(a,3),round(b,3),round(c,3),round(d,3)],'texture':'#0'}
                E={'from':[u0,round(16-v1,3),round(8-th/2,3)],'to':[u1,round(16-v0,3),round(8+th/2,3)],'faces':{'south':f(u0,v0,u1,v1),'north':f(u1,v0,u0,v1),'up':f(u0,v0,u1,v0+k),'down':f(u0,v1-k,u1,v1),'west':f(u0,v0,u0+k,v1),'east':f(u1-k,v0,u1,v1)}}
                if s.g[y,x]: E['light_emission']=15; E['shade']=False
                el.append(E)
        p=os.path.join(AS,'models/item',name+'.json'); os.makedirs(os.path.dirname(p),exist_ok=True)
        json.dump({'textures':{'0':'endupdate:item/'+name,'particle':'endupdate:item/'+name},'display':disp,'elements':el},open(p,'w')); return len(el)
def disp(s3=1.5,s1=1.0,lift=0,gui=1.0):
    k=7.0*s3-5.44
    return {'thirdperson_righthand':{'rotation':[0,-90,55],'translation':[0,round(4+k+lift,2),round(.5+k*.17,2)],'scale':[s3]*3},'thirdperson_lefthand':{'rotation':[0,90,-55],'translation':[0,round(4+k+lift,2),round(.5+k*.17,2)],'scale':[s3]*3},
     'firstperson_righthand':{'rotation':[0,-90,25],'translation':[1.13,round(7.5*s1-1.15,2),round(1.13+(s1-.68)*1.5,2)],'scale':[s1]*3},'firstperson_lefthand':{'rotation':[0,90,-25],'translation':[1.13,round(7.5*s1-1.15,2),round(1.13+(s1-.68)*1.5,2)],'scale':[s1]*3},
     'ground':{'rotation':[0,0,0],'translation':[0,2,0],'scale':[.6]*3},'gui':{'rotation':[0,0,0],'translation':[0,0,0],'scale':[gui]*3},'head':{'rotation':[0,180,0],'translation':[0,13,7]},'fixed':{'rotation':[0,180,0],'scale':[1,1,1]}}
pk=lambda pal,v: pal[int(np.clip(v,0,.999)*len(pal))]
V=P['violet'];R=P['rose'];A=P['azure']
info={}
# riftblade: two dark fangs around a burning rift
C=Canvas()
def f(t,d,x,y):
    if 1<t<13 and abs(d)<1.25: return (vb[2] if int(t*.9)%2 else vb[4]),2.0
    if t<=2.6 and abs(d)<2.1: return V[3],2.6,True
    wob=.55*math.sin(t*.55)
    if 14.5<t<44.3:
        w=3.3*(1-max(0,(t-33)/11.5)**1.5)+.5*math.sin(t*.9); gap=.95 if 17<t<38 else 0
        e=d-wob
        if abs(e)<gap: return pk([V[2],V[3],R[3],V[5]],.5+.5*math.sin(t*1.1)),.9,True
        if abs(e)<w: return pk([vb[1],vb[2],vb[3],vb[4],vb[5],hx('#b9b2f0')],abs(e)/w+(.12 if e<0 else -.05)),(1.5 if abs(e)<w*.7 else .8)
    g=14-abs(d)**1.6*.16
    if abs(d)<7 and g-1.5<t<g+1.3: return pk(gd[1:],.9-abs(d)/9),2.4
C.each(f); C.px(11,20,V[5],3.2,True)
info['riftblade']=C.model('riftblade',disp(1.5,.78))
# starcaller: staff with crescent cradle and burning star
C=Canvas(); cx,cy=23.6,8.4
def f(t,d,x,y):
    q=math.hypot(x-cx,y-cy); a=math.atan2(-(y-cy),x-cx)
    dx,dy=abs(x-cx),abs(y-cy); s=math.sqrt(dx)+math.sqrt(dy)
    if s<2.35: return pk([st[2],st[3],st[4],hx('#ffffff')],1.15-s/2.6),2.6 if q<1.6 else 1.3,True
    if 5.1<q<7.5 and abs(((a-math.pi/4+math.pi)%(2*math.pi))-math.pi)>.62: return pk(gd,1.05-(q-5)/3.2),1.6
    if t<30.3 and abs(d)<1.15+(.5 if int(t)%7==0 else 0): return (gd[2] if int(t)%7==0 else pk(P['lune'][1:5],.5-d*.5)),1.8+(.5 if int(t)%7==0 else 0)
    if t<2.5 and abs(d)<1.9: return st[2],2.4,True
C.each(f)
for x,y in((15,3),(29,16),(30,2)):
    for a0,b0 in((0,0),(1,0),(0,1),(-1,0),(0,-1)): C.px(x+a0,y+b0,st[4] if a0==b0==0 else st[2],.8,True)
info['starcaller']=C.model('starcaller',disp(1.5,.74))
# graviton maul
C=Canvas()
def f(t,d,x,y):
    if 27<t<41 and abs(d)<10.6:
        u=abs(t-34)/7; v=abs(d)/10.6; r=math.hypot((t-34),d)
        if u+v*.35>1.12: return None
        if r<2.1: return hx('#08040f'),6.4
        if r<3.3: return pk([V[3],R[3],V[5]],.5+.5*math.sin(math.atan2(t-34,d)*3)),6.6,True
        if abs(abs(d)-7.4)<.8: return (gd[3] if t>34 else gd[2]),6.4
        if abs(d)>9.4: return pk(vb,.75-u*.3),4.6
        if r<4.3: return vb[0],6.0
        return pk(vb[1:],.85-(40-t)/16+(.1 if int(t+d)%5==0 else 0)),5.6
    if t<28 and abs(d)<1.3: return (vb[4] if int(t*.8)%3 else gd[2]),2
    if t<2.8 and abs(d)<2.2: return gd[3],2.6
C.each(f); info['graviton_maul']=C.model('graviton_maul',disp(1.3,.7))
# moonring
C=Canvas()
def f(t,d,x,y):
    q=math.hypot(x-16,y-16); a=math.atan2(y-16,x-16); sp=((a*4/(2*math.pi))%1); R0=10.3+4.9*(1-sp)**2.2
    if 7.2<q<8.5: return pk([st[3],st[4]],sp),1.1,True
    if 8.5<=q<R0: return pk([P['lune'][1],P['lune'][3],P['lune'][4],P['lune'][5]],(q-8)/(R0-7.6)),(1.5 if q<10.3 else .7)
    if 6.1<q<=7.2: return gd[2] if int(a*6)%2 else gd[3],1.8
C.each(f); info['moonring']=C.model('moonring',disp(1.15,.62))
# the last eclipse: scythe whose blade is the rim of a black sun
C=Canvas(); F=[hx('#a8331a'),hx('#ff6a1f'),hx('#ffa63a'),hx('#ffe08a'),hx('#fffbe6')]; cx,cy=21.5,10.5
def f(t,d,x,y):
    q=math.hypot(x-cx,y-cy); a=math.atan2(-(y-cy),x-cx)
    if q<3.6: return hx('#050208') if q<2.6 else hx('#1a0d22'),3.2
    if q<4.9: return pk(F[1:],1-(q-3.6)/1.5),2.6,True
    # crescent blade sweeping from the head over the top and down to the left
    X,Y=x-13.5,y-14.5; o=math.hypot(X,Y); i=math.hypot(x-15.6,y-17.2)
    if o<13.4 and i>12.3 and x<24 and y<20 and x+y<33:
        w=(13.4-o); 
        if w<1.3: return pk(F[2:],.6+.4*math.sin(x*.9)),.6,True
        return pk([vb[0],vb[1],vb[2],vb[3],vb[4]],.9-w/4.5),1.6
    if t<31 and abs(d)<1.2: return ((F[1] if int(t)%8==0 else pk([hx('#120b1c'),hx('#241636'),hx('#3a2455')],.6-d*.4))),2,int(t)%8==0
    if t<3 and abs(d)<2: return F[2],2.6,True
C.each(f)
for i in range(7):
    a=i*.9+.35; C.px(cx+math.cos(a)*6.1,cy-math.sin(a)*6.1,F[2],1.2,True)
info['last_eclipse']=C.model('last_eclipse',disp(1.75,.84))
# prism bow, 4 draw states
def bow(name,pull):
    C=Canvas()
    def f(t,d,x,y):
        # bow limbs run along d, grip at t~26
        v=abs(d)/20.5; lim=27.5-v**2.1*(13+pull*3); w=2.0-v*1.0
        if v<1 and abs(t-lim)<w:
            if v<.16: return (gd[3] if int(d*1.2)%2 else gd[1]),2.6
            col=[R,V,A][int(v*7)%3]; return col[int(np.clip(2+ (t-lim+w)/w*1.6,1,5))],1.9-v*.7,True
        if v<1:
            e=27.5-1*(13+pull*3); s=e-(1-v)*pull*9.0
            if abs(t-s)<.55: return st[4],.6,True
    C.each(f)
    if pull>0:
        for i in range(26):
            t=27.5-(13+pull*3)-pull*9+i; x=t/2**.5;y=32-x; C.px(x-.5,y-.5,[st[4],R[4],V[4],A[4]][i%4],.9,True)
    dd=disp(1.35,1.0); 
    for k,s in(('right',1),('left',-1)):
        dd[f'thirdperson_{k}hand']={'rotation':[-80,260*s if s>0 else -280,-40*s],'translation':[-1 if s>0 else -1,-1,2.5],'scale':[1.25]*3}
        dd[f'firstperson_{k}hand']={'rotation':[0,-90*s,25*s],'translation':[1.13,3.2,1.13],'scale':[.7]*3}
    return C.model(name,dd)
for i,p in enumerate((0,.35,.7,1.0)): info['prism_bow%d'%i]=bow('prism_bow'+('' if i==0 else '_pulling_%d'%(i-1)),p)
if __name__=='__main__':
    print(info); import glob
    a=[Image.open(f) for f in sorted(glob.glob(AS+'/textures/item/*.png'))]; S_=Image.new('RGB',(12*104,((len(a)+11)//12)*104),(58,50,70))
    for i,im in enumerate(a): im=im.resize((96,96),0); S_.paste(im,((i%12)*104+4,(i//12)*104+4),im)
    S_.save('/tmp/items.png')
