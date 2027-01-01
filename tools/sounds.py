"""Synthesizes every sound and every piece of music in the mod."""
import numpy as np,os,subprocess,json
from scipy.signal import fftconvolve,butter,sosfilt
from scipy.io import wavfile
SR=44100; AS=os.path.join(os.path.dirname(os.path.abspath(__file__)),'..','src','main','resources','assets','endupdate'); r=np.random.default_rng(5)
T=lambda d:np.arange(int(SR*d))/SR
def lp(x,f,o=2): return sosfilt(butter(o,min(f,SR*.45),'low',fs=SR,output='sos'),x)
def hp(x,f,o=2): return sosfilt(butter(o,f,'high',fs=SR,output='sos'),x)
def bp(x,a,b): return hp(lp(x,b),a)
def noise(n): return r.standard_normal(n)
def env(n,a,rel,curve=3): 
    e=np.ones(n); A=max(1,int(a*SR)); e[:A]=np.linspace(0,1,A)**1.5; t=np.arange(n)/SR; return e*np.exp(-np.maximum(0,t-a)*curve/rel)
def osc(f,n,ph=0): 
    f=np.broadcast_to(f,(n,)); return np.sin(2*np.pi*np.cumsum(f)/SR+ph)
def verb(x,d=2.5,wet=.35,dark=5000,st=False):
    n=int(SR*d); t=np.arange(n)/SR; out=[]
    for ch in range(2 if st else 1):
        ir=lp(noise(n),dark)*np.exp(-t*5.5/d); ir[:int(.012*SR)]*=.2; ir/=np.sqrt((ir**2).sum()); s=x if x.ndim==1 else x[:,ch]; y=fftconvolve(np.pad(s,(0,n)),ir)[:len(s)+n]; out.append(np.pad(s,(0,n))*(1-wet)+y*wet*1.4)
    return np.stack(out,1) if st else out[0]
def save(n,x,peak=.85,q=4,loop=False):
    x=x/np.abs(x).max()*peak; f=int(.03*SR); 
    if not loop: x[-f:]*=np.linspace(1,0,f) if x.ndim==1 else np.linspace(1,0,f)[:,None]
    p=f'{AS}/sounds/{n}.ogg'; os.makedirs(os.path.dirname(p),exist_ok=True); wavfile.write('/tmp/s.wav',SR,(x*32767).astype(np.int16)); subprocess.run(['ffmpeg','-y','-loglevel','error','-i','/tmp/s.wav','-c:a','libvorbis','-q:a',str(q),p],check=True)
def bell(f,d=2.,br=1.):
    t=T(d); n=len(t); o=np.zeros(n)
    for m,a,dc in((1,1,1),(2.01,.5,.7),(2.99,.32*br,.5),(4.18,.22*br,.35),(5.43,.14*br,.22)): o+=a*np.sin(2*np.pi*f*m*t)*np.exp(-t*4/(d*dc))
    o[:60]*=np.linspace(0,1,60); return o
def mixin(buf,x,at,g=1.):
    i=int(at*SR); e=min(len(buf),i+len(x)); 
    if e>i: buf[i:e]+=x[:e-i]*(g if np.ndim(x)==np.ndim(buf) else 1)
# ---------------------------------------------------------------- effects
def sfx():
    n=int(.7*SR);t=T(.7); s=bp(noise(n),300,6000)*np.exp(-((t-.12)/.07)**2)*1.2+osc(900*np.exp(-t*7)+110,n)*env(n,.005,.35)*.8+osc(1500*np.exp(-t*9)+300,n)*env(n,.01,.2)*.35; save('rift_dash',verb(s,1.,.35))
    b=np.zeros(int(1.8*SR))
    for i,f in enumerate((659,784,988,1319,1568)): mixin(b,bell(f,1.4)*.5,i*.07)
    save('star_call',verb(b,2.,.45))
    for k in range(2):
        n=int(1.6*SR);t=T(1.6); s=lp(noise(n),2600*(1+k*.3))*env(n,.002,.35)*1.3+osc(150*np.exp(-t*7)+36,n)*env(n,.002,.8)*1.6; mixin(s,bell(1760+k*300,1.)*.25,.02); mixin(s,bell(2637,.8)*.15,.06); save(f'star_impact{k+1}',verb(np.tanh(s*1.5),1.8,.3))
    n=int(.55*SR);t=T(.55); s=bp(noise(n),900,5200)*(.5+.5*np.sin(2*np.pi*17*t))*np.exp(-((t-.15)/.14)**2)+osc(1250+300*np.sin(2*np.pi*17*t),n)*np.exp(-((t-.12)/.12)**2)*.3; save('ring_throw',verb(s,.8,.25))
    n=int(.6*SR);t=T(.6); s=osc(2200*np.exp(-t*8)+500,n)*env(n,.002,.25)*.6; [mixin(s,bell(f,.5)*.3,.0) for f in(1318,1661,1976)]; s+=hp(noise(n),4000)*env(n,.001,.05)*.3; save('prism_shot',verb(s,1.,.35))
    n=int(3.*SR);t=T(3.); s=osc(44+9*np.sin(t*3),n)*.9+osc(66+6*np.sin(t*4.1),n)*.5+lp(noise(n),500)*.35*(.6+.4*np.sin(t*9)); s=np.tanh(s*1.6)*np.clip(t/.4,0,1)*np.clip((3-t)/.7,0,1)+osc(1400*np.exp(-t*1.1)+90,n)*env(n,.3,1.5)*.25; save('singularity',verb(s,1.5,.3))
    n=int(3.*SR);t=T(3.); s=lp(noise(n),5200*np.exp(0))*env(n,.004,.5)*1.2+lp(noise(n),240)*env(n,.01,1.8)*3+osc(90*np.exp(-t*3)+27,n)*env(n,.003,1.9)*2; save('nova',verb(np.tanh(s*1.4),3.,.4))
    n=int(1.1*SR);t=T(1.1); s=bp(noise(n),250,3000)*np.exp(-((t-.22)/.2)**2)*(1+.3*np.sin(t*60))+osc(300+700*t,n)*np.exp(-((t-.2)/.18)**2)*.25; save('updraft',verb(s,1.2,.35))
    b=np.zeros(int(2.5*SR)); [mixin(b,bell(f,2.2,.4)*.5,i*.11) for i,f in enumerate((330,494,659,880,1319))]; t=T(2.5); b+=bp(noise(len(t)),400,2400)*np.exp(-((t-.3)/.3)**2)*.3; save('void_grace',verb(b,2.8,.5))
    for k,(c0,dp) in enumerate(((210,60),(175,80),(240,50))):
        d=2.6;n=int(d*SR);t=T(d); f=c0+dp*np.sin(2*np.pi*(.34+.05*k)*t+k)+18*np.sin(2*np.pi*.9*t); s=(osc(f,n)+.45*osc(f*2,n)+.22*osc(f*3.01,n)+.1*osc(f*5,n))*np.sin(np.pi*t/d)**1.2; save(f'skyray_song{k+1}',verb(lp(s,2600),3.2,.55,3000))
    for k in range(2):
        n=int(.8*SR);t=T(.8); f=300+k*60+240*np.exp(-t*9)-90*t; s=osc(f,n)*env(n,.02,.3)+.4*osc(f*1.5,n)*env(n,.03,.2)+bp(noise(n),400,1400)*env(n,.02,.1)*.25; save(f'jelly{k+1}',verb(s,1.4,.4,2500))
    for k in range(2):
        n=int(.9*SR);t=T(.9); s=bp(noise(n),500,3800)*(np.maximum(0,np.sin(2*np.pi*(17+k*3)*t))**3)*np.sin(np.pi*t/.9)*.8+osc(2100+200*np.sin(t*40),n)*np.sin(np.pi*t/.9)**4*.12; save(f'lumoth{k+1}',verb(s,.7,.2))
    for k in range(2):
        d=1.5;n=int(d*SR);t=T(d); f=(430+k*50)*(1+.55*np.sin(np.pi*np.clip(t/d*1.15,0,1)))+8*np.sin(t*38); s=(osc(f,n)+.5*osc(f*2,n)+.28*osc(f*3,n)+.08*noise(n))*np.sin(np.pi*t/d)**.8; save(f'hart{k+1}',verb(bp(s,300,4200),2.6,.45))
    for k in range(3):
        b=np.zeros(int(.8*SR)); [mixin(b,bell(f*(1+.03*k),.5,1.4)*g,a) for f,g,a in((2093,.5,0),(2794,.4,.03+k*.01),(3520,.35,.07),(4186,.2,.1))]; b+=hp(noise(len(b)),5000)*env(len(b),.001,.06)*.2; save(f'shard{k+1}',verb(b,1.,.3))
    for k in range(2):
        d=1.3;n=int(d*SR);t=T(d); f=62+k*9+14*np.sin(t*5)+lp(noise(n),30)*40; s=np.tanh((np.sign(osc(f,n))*.5+osc(f*.5,n)+lp(noise(n),900)*.5)*1.5)*np.sin(np.pi*t/d)**.7*(.7+.3*np.sin(2*np.pi*27*t)); save(f'stalker{k+1}',verb(lp(s,1700),1.2,.3))
    for k in range(2):
        d=1.5;n=int(d*SR);t=T(d); s=sum(a*osc(f*(1+.01*np.sin(t*3)),n) for f,a in((92+k*12,1),(139+k*17,.6),(277,.25),(523,.12)))*np.sin(np.pi*t/d); mixin(s,bell(310+k*40,1.2,1.6)*.35,.05); s+=bp(noise(n),1500,5000)*env(n,.01,.2)*.15; save(f'sentinel{k+1}',verb(np.tanh(s),2.2,.4))
    for k in range(2): n=int(.4*SR);t=T(.4); f=520-k*80-500*t; s=(osc(f,n)+.4*osc(f*2.02,n)+.2*noise(n))*env(n,.005,.16); save(f'soft_hurt{k+1}',verb(lp(s,3000),.7,.2))
    def choir(f,d,vib=5.,br=.12):
        n=int(d*SR);t=T(d);o=np.zeros(n)
        for det in(-.006,-.002,.003,.007):
            ff=f*(1+det)*(1+.005*np.sin(2*np.pi*vib*t+det*900)); ph=r.random()*6; s=sum(osc(ff*h,n,ph*h)/h**1.1 for h in range(1,11) if f*h<9000); o+=s
        o+=noise(n)*br; return bp(o,500,1150)*1.1+bp(o,1900,2900)*.45+lp(o,420)*.6
    for k,(f0,f1) in enumerate(((98,147),(110,165),(87,131))):
        d=2.3; t=T(d); e=np.sin(np.pi*t/d)**.8; s=(choir(f0,d)+choir(f1,d)*.7+choir(f0*.5,d)*.8)*e; save(f'astronomer_voice{k+1}',verb(s,3.,.45))
    d=.8;t=T(d); save('astronomer_hurt1',verb(choir(165,d)*env(len(t),.01,.4)+0,1.6,.35)); save('astronomer_hurt2',verb(choir(147,d)*env(len(t),.01,.4),1.6,.35))
    d=4.5;n=int(d*SR);t=T(d); g=2**(-t/2.6); s=(choir(196,d)*.0+sum((osc(f*g,n)+.5*osc(f*2*g,n)+.3*osc(f*3*g,n)) for f in(98,147,233,277))*.3+lp(noise(n),900)*.3)*np.sin(np.pi*np.clip(t/d,0,1))**.6; [mixin(s,bell(f,2.)*.3,a) for f,a in((1319,.2),(1047,.7),(784,1.3),(523,2.),(392,2.9))]; save('astronomer_death',verb(s,4.,.5))
    return choir
choir=sfx()
# ---------------------------------------------------------------- music
NT={n:i for i,n in enumerate(('C','C#','D','D#','E','F','F#','G','G#','A','A#','B'))}
def hz(n): return 440*2**((NT[n[:-1]]+12*(int(n[-1])+1)-69)/12)
def pad(f,d,bright=1400,a=2.):
    n=int(d*SR);t=T(d);o=np.zeros((n,2))
    for k,det in enumerate((-.0045,-.0015,.002,.005)):
        s=sum(osc(f*(1+det),n,r.random()*6)*0+np.sin(2*np.pi*f*(1+det)*h*t+r.random()*6)/h**1.35 for h in range(1,9)); p=.25+.5*(k%2); o[:,0]+=s*(1-p); o[:,1]+=s*p
    e=np.clip(t/a,0,1)**1.3*np.clip((d-t)/a,0,1)**1.3*(1+.12*np.sin(2*np.pi*.17*t)); return np.stack([lp(o[:,c],bright)*e for c in(0,1)],1)
def pan(x,p): return np.stack([x*np.sqrt(1-p),x*np.sqrt(p)],1)
def pluck(f,d=1.6):
    t=T(d); return (np.sin(2*np.pi*f*t)+.4*np.sin(4*np.pi*f*t)*np.exp(-t*5)+.18*np.sin(6.02*np.pi*f*t)*np.exp(-t*9))*np.exp(-t*3.2)*np.clip(t/.004,0,1)
def piece(name,chords,scale,bar,mel,seed,bright,bass=True,bells=.16,texture=None,leadf=bell,q=3):
    global r; r=np.random.default_rng(seed); L=bar*len(chords)+6; b=np.zeros((int(L*SR),2))
    for i,c in enumerate(chords):
        for j,nn in enumerate(c): mixin(b,pad(hz(nn),bar+3.2,bright*(1+.3*(j==len(c)-1))),i*bar,.16 if j else .2)
        if bass: mixin(b,pan(lp(pluck(hz(c[0])/2,bar*.95),500),.5),i*bar,.5)
        st=bar/8
        for k in range(8):
            if r.random()<mel: nn=scale[int(np.clip(r.normal(len(scale)*.5+2.2*np.sin(i*1.1+k*.4),1.7),0,len(scale)-1))]; x=leadf(hz(nn),2.8)*.5; mixin(b,pan(x,r.uniform(.2,.8)),i*bar+k*st+r.uniform(0,.03),bells*(1.25 if k%4==0 else .85))
    if texture: texture(b,bar,chords)
    y=verb(b,4.5,.42,4200,True); f=int(3*SR); y[:f]*=np.linspace(0,1,f)[:,None]**1.2; y[-f:]*=np.linspace(1,0,f)[:,None]; save('music/'+name,y,.72,q)
piece('grove',[('A3','E4','B4'),('F3','C4','A4'),('D3','A3','F4'),('E3','B3','G4'),('A3','E4','C5'),('F3','C4','G4'),('C3','G3','E4'),('G3','D4','B4')]*2,['A4','B4','C5','E5','G5','A5','B5','C6','E6'],5.6,.42,11,1300)
def wind(b,bar,ch): n=len(b);t=np.arange(n)/SR; w=bp(noise(n),220,900)*(.5+.5*np.sin(2*np.pi*.07*t))*.05; b[:,0]+=w; b[:,1]+=np.roll(w,900)
piece('steppe',[('D3','A3','F#4'),('G3','D4','B4'),('B2','F#3','D4'),('A3','E4','C#5'),('D3','A3','E4'),('G3','D4','A4'),('E3','B3','G4'),('A3','D4','E4')]*2,['D4','E4','F#4','A4','B4','D5','E5','F#5','A5'],5.2,.5,12,1700,leadf=pluck,bells=.26,texture=wind)
piece('prism',[('E3','B3','G#4'),('C#3','G#3','E4'),('A2','E3','C#4'),('B2','F#3','D#4'),('E3','G#3','D#4'),('C3','G3','E4'),('A2','E3','B3'),('B2','F#3','A3')]*2,['E5','F#5','G#5','B5','C#6','D#6','E6','G#6'],5.,.62,13,2200,bells=.13)
def drip(b,bar,ch):
    n=len(b);t=np.arange(n)/SR; d=lp(noise(n),140)*.5*(.6+.4*np.sin(t*.4)); b[:,0]+=d*.35; b[:,1]+=np.roll(d,4000)*.35
    for _ in range(26): f=r.uniform(500,1500);k=int(.25*SR);tt=np.arange(k)/SR; mixin(b,pan(np.sin(2*np.pi*f*(1+tt*2.2)*tt)*np.exp(-tt*22),r.random()),r.uniform(1,n/SR-3),.12)
piece('inkfen',[('D3','F3','C4'),('A#2','F3','D4'),('G2','D3','A#3'),('A2','D#3','G3'),('D3','A3','F4'),('C#3','G3','E4'),('A#2','F3','C4'),('A2','E3','G3')]*2,['D4','F4','G4','A4','C5','D5','F5'],6.,.2,14,700,texture=drip,bells=.15)
def whales(b,bar,ch):
    for k in range(7): d=4.;t=T(d);f=220+70*np.sin(2*np.pi*.22*t+k)+k*9; mixin(b,pan(lp(osc(f,len(t))+.4*osc(2*f,len(t)),1400)*np.sin(np.pi*t/d)**1.5,r.uniform(.2,.8)),4+k*12.,.13)
piece('reef',[('F3','C4','A4'),('G3','D4','B4'),('E3','B3','G4'),('A3','E4','C5'),('F3','C4','E4'),('D3','A3','F4'),('G3','C4','D4'),('C3','G3','E4')]*2,['C5','D5','E5','G5','A5','B5','C6','E6'],5.4,.45,15,1500,texture=whales)
# boss theme: 7/8 drive, choir, falling bells
def boss():
    global r; r=np.random.default_rng(99); bpm=132; e8=60/bpm/2; bar=7*e8; prog=[('D','F','A'),('D','F','A'),('A#','D','F'),('C','E','G'),('D','F','A'),('G','A#','D'),('D#','G','A#'),('A','C#','E')]; rep=5; L=bar*len(prog)*2*rep/1.0; nb=len(prog)*2*2; b=np.zeros((int((bar*nb+4)*SR),2))
    def kick(): t=T(.45); return np.tanh((np.sin(2*np.pi*(48*t+95*(1-np.exp(-t*26))/26))*np.exp(-t*7.5))*2.2)
    def tom(f): t=T(.5); return np.sin(2*np.pi*(f*t+60*(1-np.exp(-t*18))/18))*np.exp(-t*8)+.2*lp(noise(len(t)),1800)*np.exp(-t*25)
    def snare(): t=T(.35); return bp(noise(len(t)),900,7500)*np.exp(-t*15)+np.sin(2*np.pi*190*t)*np.exp(-t*20)*.6
    def saw(f,d,c): n=int(d*SR);t=T(d); s=sum(((t*f*k+.3*i)%1-.5) for i,k in enumerate((1,1.006,.994))); return lp(s,c)*np.clip(t/.005,0,1)*np.exp(-t*3.4/d)
    K,S=kick(),snare()
    for i in range(nb):
        c=prog[(i//2)%len(prog)]; t0=i*bar; full=i>=4; big=i>=16
        root=hz(c[0]+'2'); 
        for s,acc in enumerate((1,.5,.6,.9,.5,.85,.5)):
            mixin(b,pan(saw(root*(2 if s in(3,5) else 1),e8*1.1,520+700*acc+(500 if big else 0)),.5),t0+s*e8,.34*acc)
            if full and s in(0,3): mixin(b,pan(K,.5),t0+s*e8,.95)
            if full and s==5: mixin(b,pan(S,.55),t0+s*e8,.42)
            if big and s in(2,4,6): mixin(b,pan(tom(85+s*14),.25+s*.09),t0+s*e8,.5)
            if full: h=hp(noise(int(.05*SR)),7000)*np.exp(-T(.05)*90)[:int(.05*SR)]; mixin(b,pan(h,.7),t0+s*e8,.1*acc)
        if i%2==0:
            for j,nn in enumerate(c): mixin(b,pad(hz(nn+('3' if j<2 else '4')),bar*2+.6,1500+(900 if big else 0),.25),t0,.15)
            if i>=8:
                for j,nn in enumerate(c): d=bar*2; ch=choir(hz(nn+'4')/(1 if j==0 else 1),d,5.5,.05); tt=T(d); mixin(b,pan(ch[:len(tt)]*np.clip(tt/.15,0,1)*np.clip((d-tt)/.3,0,1),.3+.2*j),t0,.036 if not big else .05)
        arp=[c[0]+'5',c[1]+'5',c[2]+'5',c[1]+'6',c[2]+'5',c[0]+'6',c[1]+'5']
        for s in range(7):
            if full or s%2==0: mixin(b,pan(bell(hz(arp[(s+i)%7]),.9,1.2),.2+.6*((s*3)%7)/7),t0+s*e8,.085 if not big else .12)
        if big and i%4==0:
            d=bar*4; lead=[c[2]+'5',c[0]+'6',c[1]+'5',c[2]+'5']
            for k,nn in enumerate(lead): mixin(b,pan(saw(hz(nn),bar*.98,3200),.45),t0+k*bar,.16)
    y=verb(b,2.2,.24,5000,True); y=np.tanh(y/np.abs(y).max()*1.9); save('music/boss_theme',y,.85,4); print('boss',len(y)/SR)
boss()
# ---------------------------------------------------------------- sounds.json
V=dict(rift_dash=1,star_call=1,star_impact=2,ring_throw=1,prism_shot=1,singularity=1,nova=1,updraft=1,void_grace=1,skyray_song=3,jelly=2,lumoth=2,hart=2,shard=3,stalker=2,sentinel=2,soft_hurt=2,astronomer_voice=3,astronomer_hurt=2,astronomer_death=1)
far={'nova':48,'star_impact':40,'singularity':40,'skyray_song':40,'astronomer_voice':48,'astronomer_death':64}
def e(n,**k): return {'name':'endupdate:'+n,**k}
o={k:{'sounds':[e(k+(str(i+1) if c>1 else ''),**({'attenuation_distance':far[k]} if k in far else {})) for i in range(c)],'subtitle':'subtitles.endupdate.'+k} for k,c in V.items()}
for m in('grove','steppe','prism','inkfen','reef'): o['music.'+m]={'sounds':[e('music/'+m,stream=True)]}
o['boss_theme']={'sounds':[e('music/boss_theme',stream=True,attenuation_distance=96)],'subtitle':'subtitles.endupdate.boss_theme'}
json.dump(o,open(f'{AS}/sounds.json','w'),indent=1)
