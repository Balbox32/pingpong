"""Everything that is JSON: models, loot, recipes, tags, biomes, terrain, advancements, languages."""
from texlib import *
from blocks_tex import P
import json,re,shutil
V='/home/claude/ref/assets/assets/minecraft/'; NS='endupdate:'
def w(base,path,o):
    p=os.path.join(base,path+'.json'); os.makedirs(os.path.dirname(p),exist_ok=True); json.dump(o,open(p,'w',encoding='utf8'),separators=(',',':'),ensure_ascii=False)
A=lambda p,o:w(AS,p,o)
D=lambda p,o:w(DA,p,o)
MC=lambda p,o:w(os.path.join(ROOT,'data','minecraft'),p,o)
b=lambda n:NS+'block/'+n
def model(n,parent,**t): A('models/block/'+n,{'parent':parent,'textures':t})
def item(n,m=None): A('items/'+n,{'model':{'type':'minecraft:model','model':m or NS+'item/'+n}})
def flat(n,tex=None,parent='minecraft:item/generated'): A('models/item/'+n,{'parent':parent,'textures':{'layer0':tex or NS+'item/'+n}}); item(n)
def single(n,m=None): A('blockstates/'+n,{'variants':{'':{'model':m or b(n)}}})
def rot(n): A('blockstates/'+n,{'variants':{'':[{'model':b(n)}]+[{'model':b(n),'y':k} for k in(90,180,270)]}})
ROTATE={'veilstone','pearlsand','pearlstone','inkstone','honeystone','glasslith'}
# ------------------------------------------------------------ cubes
CUBES='veilstone polished_veilstone veilstone_bricks chiseled_veilstone starmarble polished_starmarble starmarble_bricks gilded_starmarble honeystone glasslith inkstone pearlstone pearlstone_bricks pearlsand lune_planks ember_planks gloom_planks gloomcap gloomcap_gills rose_coral_block azure_coral_block citrine_coral_block stellarite_block void_opal_block sunamber_block star_lantern beacon_lens lune_leaves ember_leaves'.split()
for n in CUBES: model(n,'minecraft:block/cube_all',all=b(n)); (rot if n in ROTATE else single)(n); item(n,b(n))
for n in('rose_prism','azure_prism','violet_prism','amber_crystal','starglass'): model(n,'minecraft:block/cube_all',all=b(n)); single(n); item(n,b(n))
def over(n,side,top,bottom,gs,gt=None,axis=False):
    f=lambda t:{d:{'texture':t,'cullface':d} for d in('north','south','west','east')}
    el=[{'from':[0,0,0],'to':[16,16,16],'faces':{**f('#side'),'up':{'texture':'#top','cullface':'up'},'down':{'texture':'#bottom','cullface':'down'}}}]
    g={}
    if gs: g.update(f('#gs'))
    if gt: g['up']={'texture':'#gt','cullface':'up'}; 
    if gs and not axis and gt==gs: g['down']={'texture':'#gs','cullface':'down'}
    el.append({'from':[0,0,0],'to':[16,16,16],'light_emission':15,'shade':False,'faces':g})
    t={'side':side,'top':top,'bottom':bottom,'particle':side}
    if gs: t['gs']=gs
    if gt: t['gt']=gt
    A('models/block/'+n,{'parent':'minecraft:block/block','textures':t,'elements':el})
for n in('veilstone_stellarite_ore','end_stellarite_ore','void_opal_ore','sunamber_ore','rune_veilstone'): over(n,b(n),b(n),b(n),b(n+'_glow'),b(n+'_glow')); single(n); item(n,b(n))
over('astral_altar',b('astral_altar_side'),b('astral_altar_top'),b('polished_starmarble'),None,b('astral_altar_glow')); single('astral_altar'); item('astral_altar',b('astral_altar'))
for n,bot in(('moonmoss','veilstone'),('amber_turf','honeystone'),('ink_turf','inkstone')): model(n,'minecraft:block/cube_bottom_top',top=b(n+'_top'),side=b(n+'_side'),bottom=b(bot)); rot(n); item(n,b(n))
model('updraft_bloom','minecraft:block/cube_bottom_top',top=b('updraft_bloom_top'),side=b('updraft_bloom_side'),bottom=b('pearlstone')); single('updraft_bloom'); item('updraft_bloom',b('updraft_bloom'))
AX=lambda n:A('blockstates/'+n,{'variants':{'axis=x':{'model':b(n),'x':90,'y':90},'axis=y':{'model':b(n)},'axis=z':{'model':b(n),'x':90}}})
for n in('lune_log','ember_log'): over(n,b(n),b(n+'_top'),b(n+'_top'),b(n+'_glow'),axis=True); AX(n); item(n,b(n))
model('gloom_stem','minecraft:block/cube_column',side=b('gloom_stem'),end=b('gloom_stem_top')); AX('gloom_stem'); item('gloom_stem',b('gloom_stem'))
model('starmarble_pillar','minecraft:block/cube_column',side=b('starmarble_pillar'),end=b('starmarble_pillar_top')); AX('starmarble_pillar'); item('starmarble_pillar',b('starmarble_pillar'))
# ------------------------------------------------------------ shapes cloned from the vanilla layout
def clone(new,old,tex):
    """tex: vanilla texture -> ours"""
    s=open(V+f'blockstates/{old}.json').read(); names=sorted(set(re.findall(r'minecraft:block/([a-z_]+)',s)),key=len,reverse=True)
    extra=[x for x in(old+'_inventory',) if os.path.exists(V+f'models/block/{x}.json')]
    for m in names+extra:
        q=json.load(open(V+f'models/block/{m}.json'))
        if 'textures' not in q or m in tex.get('_keep',{}): continue
        q['textures']={k:tex.get(v.replace('minecraft:block/',''),v) for k,v in q['textures'].items()}; A('models/block/'+m.replace(old,new),q)
    st=json.loads(s)
    def sub(o):
        if isinstance(o,dict): return {k:(tex['_keep'].get(v.replace('minecraft:block/',''),NS+v.replace('minecraft:','').replace(old,new)) if k=='model' else sub(v)) for k,v in o.items()}
        if isinstance(o,list): return [sub(x) for x in o]
        return o
    A('blockstates/'+new,sub(st))
for new,base in(('veilstone_brick','veilstone_bricks'),('starmarble_brick','starmarble_bricks'),('lune','lune_planks'),('ember','ember_planks'),('gloom','gloom_planks')):
    t={'oak_planks':b(base),'stone_bricks':b(base),'_keep':{'oak_planks':b(base)}}
    clone(new+'_stairs','oak_stairs',t); item(new+'_stairs',b(new+'_stairs')); clone(new+'_slab','oak_slab',t); item(new+'_slab',b(new+'_slab'))
    if 'brick' in new: clone(new+'_wall','stone_brick_wall',t); item(new+'_wall',b(new+'_wall_inventory'))
    else:
        clone(new+'_fence','oak_fence',t); item(new+'_fence',b(new+'_fence_inventory')); clone(new+'_fence_gate','oak_fence_gate',t); item(new+'_fence_gate',b(new+'_fence_gate'))
        t.update({'oak_door_bottom':b(new+'_door_bottom'),'oak_door_top':b(new+'_door_top'),'oak_trapdoor':b(new+'_trapdoor')})
        clone(new+'_door','oak_door',t); clone(new+'_trapdoor','oak_trapdoor',t); item(new+'_trapdoor',b(new+'_trapdoor_bottom'))
        im=blank(); up=np.array(Image.open(AS+f'/textures/block/{new}_door_top.png')); lo=np.array(Image.open(AS+f'/textures/block/{new}_door_bottom.png')); full=np.concatenate([up,lo]); im[:,4:12]=full[::2,::2]; save(im,f'item/{new}_door'); flat(new+'_door')
# ------------------------------------------------------------ plants
def cross(n,tex=None,glow=False):
    f=lambda a,c:{k:{'uv':[0,0,16,16],'texture':'#cross'} for k in(a,c)}
    R={'origin':[8,8,8],'axis':'y','angle':45,'rescale':True}; e={'light_emission':15} if glow else {}
    A('models/block/'+n,{'parent':'minecraft:block/block','ambientocclusion':False,'textures':{'cross':b(tex or n),'particle':'#cross'},'elements':[{'from':[.8,0,8],'to':[15.2,16,8],'rotation':R,'shade':False,'faces':f('north','south'),**e},{'from':[8,0,.8],'to':[8,16,15.2],'rotation':R,'shade':False,'faces':f('west','east'),**e}]})
GLOWP={'starbell','sunspike','inkshroom','voidlily','pearl_anemone','rose_coral_fan','azure_coral_fan','citrine_coral_fan','ink_roots'}
for n in('lunegrass','starbell','amber_grass','sunspike','ink_roots','inkshroom','voidlily','pearl_anemone','rose_coral_fan','azure_coral_fan','citrine_coral_fan','lune_sapling','ember_sapling'): cross(n,glow=n in GLOWP); single(n); flat(n,b(n))
cross('amber_reeds_top'); cross('amber_reeds_bottom'); A('blockstates/amber_reeds',{'variants':{'half=lower':{'model':b('amber_reeds_bottom')},'half=upper':{'model':b('amber_reeds_top')}}}); flat('amber_reeds',b('amber_reeds_top'))
for n in('lune_vine','gloom_tendril'): cross(n,glow=True); cross(n+'_tip',glow=True); A('blockstates/'+n,{'variants':{'tip=false':{'model':b(n)},'tip=true':{'model':b(n+'_tip')}}}); flat(n,b(n+'_tip'))
for n in('rose_cluster','azure_cluster','violet_cluster','amber_cluster'):
    cross(n,glow=True); st=json.loads(open(V+'blockstates/amethyst_cluster.json').read().replace('minecraft:block/amethyst_cluster',b(n))); A('blockstates/'+n,st); flat(n,b(n))
# ------------------------------------------------------------ items
for n in 'raw_stellarite stellarite_ingot void_opal sunamber prism_shard lumoth_dust gloom_fang amberfruit reef_jelly celestial_key eclipse_core stellarite_helmet stellarite_chestplate stellarite_leggings stellarite_boots'.split(): flat(n)
MOBS='skyray drift_jelly lumoth glimmerhart shardling gloomstalker void_sentinel astronomer'.split()
for n in MOBS: flat(n+'_spawn_egg')
for n in 'sword pickaxe axe shovel hoe'.split(): flat('stellarite_'+n,parent='minecraft:item/handheld')
flat('stellarite_spear'); big=np.array(Image.open(AS+'/textures/item/stellarite_spear.png').resize((32,32),0)); save(big,'item/stellarite_spear_in_hand'); A('models/item/stellarite_spear_in_hand',{'parent':'minecraft:item/spear_in_hand','textures':{'layer0':NS+'item/stellarite_spear_in_hand'}})
A('items/stellarite_spear',{'model':{'type':'minecraft:select','cases':[{'model':{'type':'minecraft:model','model':NS+'item/stellarite_spear'},'when':['gui','ground','fixed','on_shelf']}],'fallback':{'type':'minecraft:model','model':NS+'item/stellarite_spear_in_hand'},'property':'minecraft:display_context'},'swap_animation_scale':1.95})
for n in 'riftblade starcaller graviton_maul moonring last_eclipse'.split(): item(n)
bw=json.load(open(V+'items/bow.json')); A('items/prism_bow',json.loads(json.dumps(bw).replace('minecraft:item/bow',NS+'item/prism_bow')))
import glob
for f in glob.glob(AS+'/models/item/*.json'):
    q=json.load(open(f))
    if 'elements' in q and 'gui_light' not in q: q={'gui_light':'front',**q}; json.dump(q,open(f,'w'),separators=(',',':'))
# ------------------------------------------------------------ armor on the body
def armor(leg):
    o=blank(64,32); st=P['star']; gd=P['gold']; n=rng('armor%d'%leg).random((32,64)); m=fbm(rng('am%d'%leg),64,10,2)[:32]
    def box(u,v,w_,h,d,f):
        F={'top':(u+d,v,w_,d),'bot':(u+d+w_,v,w_,d),'r':(u,v+d,d,h),'f':(u+d,v+d,w_,h),'l':(u+d+w_,v+d,d,h),'b':(u+2*d+w_,v+d,w_,h)}
        for k,(U,Vv,W_,H) in F.items():
            for y in range(H):
                for x in range(W_):
                    c=f(k,x,y,W_,H)
                    if c is not None: o[Vv+y,U+x]=(*c,255)
    def steel(k,x,y,W_,H,base=.5): return st[int(np.clip(base+{'top':.25,'bot':-.3,'f':.08,'b':-.02}.get(k,0)+(n[y,x]-.5)*.2+(m[y,x]-.5)*.35-(y/max(1,H)-.5)*.3,0,.999)*5)]
    if not leg:
        def helm(k,x,y,W_,H):
            if k=='f':
                if 3<=y and 1<=x<=6 and not(x in(3,4) and y<6): return None
                if y==2: return gd[3]
            if k in 'rlb' and y==H-1: return gd[2]
            if k=='bot': return None
            if x in(3,4) and k in('top','b'): return gd[3] if (x+y)%3 else gd[4]
            return steel(k,x,y,W_,H)
        box(0,0,8,8,8,helm)
        def crest(k,x,y,W_,H): return (P['violet'][3] if k=='f' and y in(1,) and x in(3,4) else None) or (gd[3] if k=='f' and y==0 and 2<=x<=5 else None) or (gd[2] if k in 'rl' and 1<=y<=2 and 2<=x<=6 else None)
        box(32,0,8,8,8,crest)
        def chest(k,x,y,W_,H):
            if k=='bot': return None
            if k=='f' and abs(x-3.5)+abs(y-3.5)<2.2: return P['violet'][4 if abs(x-3.5)<1 else 2]
            if k=='f' and abs(x-3.5)+abs(y-3.5)<3.2: return gd[3]
            if y in(0,H-1): return gd[2 if y else 3]
            return steel(k,x,y,W_,H)
        box(16,16,8,12,4,chest)
        def arm(k,x,y,W_,H):
            if k=='bot' or (k!='top' and y>7): return None
            if k!='top' and y in(3,7): return gd[3 if y==3 else 2]
            return steel(k,x,y,W_,H,.55)
        box(40,16,4,12,4,arm)
        def boot(k,x,y,W_,H):
            if k=='top' or (k!='bot' and y<6): return None
            if k!='bot' and y==6: return gd[3]
            return steel(k,x,y,W_,H,.45)
        box(0,16,4,12,4,boot)
    else:
        box(16,16,8,12,4,lambda k,x,y,W_,H:None if k in('top','bot') or y<7 else gd[3] if y==8 else steel(k,x,y,W_,H,.45))
        box(0,16,4,12,4,lambda k,x,y,W_,H:None if k=='bot' or (k!='top' and y>9) else gd[2] if k!='top' and y==4 else steel(k,x,y,W_,H,.45))
    return o
save(armor(0),'entity/equipment/humanoid/stellarite'); save(armor(1),'entity/equipment/humanoid_leggings/stellarite'); A('equipment/stellarite',{'layers':{'humanoid':[{'texture':NS+'stellarite'}],'humanoid_leggings':[{'texture':NS+'stellarite'}]}})
# ------------------------------------------------------------ particles
def part(name,frames):
    for i,f in enumerate(frames): save(f,f'particle/{name}_{i}')
    A('particles/'+name,{'textures':[NS+f'{name}_{i}' for i in range(len(frames))]})
def dot(pal,R=3.2,n=8,soft=True):
    o=blank(n); c=(n-1)/2
    for y in range(n):
        for x in range(n):
            d=np.hypot(x-c,y-c)
            if d<R: k=1-d/R; o[y,x]=(*pal[int(np.clip(k*len(pal),0,len(pal)-1))],int(90+165*min(1,k*1.6)) if soft else 255)
    return o
def spark(pal,n=9):
    o=blank(n); c=n//2
    for i in range(-c,c+1):
        k=1-abs(i)/(c+1); col=pal[int(np.clip(k*len(pal),0,len(pal)-1))]; put(o,c+i,c,col,int(255*k**.6)); put(o,c,c+i,col,int(255*k**.6))
    for a0,b0 in((1,1),(-1,1),(1,-1),(-1,-1)): put(o,c+a0,c+b0,pal[1],150)
    put(o,c,c,(255,255,255)); return o
def petal(pal,rows): return art(rows,{str(i):c for i,c in enumerate(pal)})
LF=P['luneleaf'];EL=P['emberleaf']
part('lune_petal',[petal(LF,["..34..",".3455.","34554.",".343..","..2..."]),petal(LF,[".45...","3455..",".3454.","..343."]),petal(LF,["..5.",".454","344.",".3.."])])
part('ember_leaf',[petal(EL,["..4...",".345..","23454.",".234..","..1..."]),petal(EL,[".34..","2345.",".2343","..12."])])
part('amber_mote',[dot(P['amber'][3:]),dot(P['amber'][3:],2.2)]); part('ink_spore',[dot(P['gloom'][3:]),dot(P['gloom'][2:6],2.4)])
part('prism_glint',[spark(P['rose'][2:]),spark(P['azure'][2:]),spark(P['violet'][2:])]); part('star_spark',[spark(P['star'][1:]),spark(P['star'][1:],7)])
def bub(pal):
    o=blank(9)
    for y in range(9):
        for x in range(9):
            d=np.hypot(x-4,y-4)
            if 3<d<4.3: o[y,x]=(*pal[4],220)
            elif d<=3: o[y,x]=(*pal[3],50)
    o[2,3]=o[3,2]=(255,255,255,255); return o
part('reef_bubble',[bub(P['azure']),bub(P['rose'])])
part('rift',[spark(P['violet'][1:]),petal(P['violet'],["....5.","...54.","..543.",".543..","543...","4....."]),dot(P['violet'][2:],3)])
FL=[hx('#a8331a'),hx('#ff6a1f'),hx('#ffa63a'),hx('#ffe08a'),hx('#fffbe6')]; part('eclipse_ember',[dot(FL,3.4),spark(FL),dot(FL,2.3)])
u=blank(4,10)
for y in range(10): put(u,1,y,P['azure'][4],int(255*np.sin(np.pi*(y+.5)/10))); put(u,2,y,P['azure'][5],int(180*np.sin(np.pi*(y+.5)/10)))
part('updraft',[np.pad(u,((0,0),(3,3),(0,0)))])
# ------------------------------------------------------------ loot
def one(n,**k): return {'type':'minecraft:item','name':n if ':' in n else NS+n,**k}
def cnt(a,c): return {'function':'minecraft:set_count','add':False,'count':{'type':'minecraft:uniform','min':float(a),'max':float(c)}}
SILK={'condition':'minecraft:match_tool','predicate':{'predicates':{'minecraft:enchantments':[{'enchantments':'minecraft:silk_touch','levels':{'min':1}}]}}}
SHEAR={'condition':'minecraft:any_of','terms':[{'condition':'minecraft:match_tool','predicate':{'items':'minecraft:shears'}},SILK]}
def bl(n,pools): D('loot_table/blocks/'+n,{'type':'minecraft:block','pools':pools,'random_sequence':NS+'blocks/'+n})
def pool(*e,**k): return {'rolls':1.0,'bonus_rolls':0.0,'entries':list(e),**k}
EX=[{'condition':'minecraft:survives_explosion'}]
java=open(os.path.join(ROOT,'..','java','endupdate','ModBlocks.java')).read(); BLOCKS=re.findall(r'Block [A-Z_]+ = (?:trans\()?\w+\("([a-z_]+)"',java); print(len(BLOCKS),'blocks')
ORES={'end_stellarite_ore':'raw_stellarite','veilstone_stellarite_ore':'raw_stellarite','void_opal_ore':'void_opal','sunamber_ore':'sunamber'}
FORT=[{'function':'minecraft:apply_bonus','enchantment':'minecraft:fortune','formula':'minecraft:ore_drops'},{'function':'minecraft:explosion_decay'}]
TURF={'moonmoss':'veilstone','amber_turf':'honeystone','ink_turf':'inkstone'}
for n in BLOCKS:
    if n in ORES: bl(n,[pool({'type':'minecraft:alternatives','children':[one(n,conditions=[SILK]),one(ORES[n],functions=([cnt(2,5)] if n=='sunamber_ore' else [])+FORT)]})])
    elif n in TURF: bl(n,[pool({'type':'minecraft:alternatives','children':[one(n,conditions=[SILK]),one(TURF[n],conditions=EX)]})])
    elif n.endswith('_slab'): bl(n,[pool(one(n,functions=[{'function':'minecraft:set_count','add':False,'count':2.0,'conditions':[{'condition':'minecraft:block_state_property','block':NS+n,'properties':{'type':'double'}}]},{'function':'minecraft:explosion_decay'}]))])
    elif n.endswith('_door') : bl(n,[pool(one(n,conditions=[{'condition':'minecraft:block_state_property','block':NS+n,'properties':{'half':'lower'}}]),conditions=EX)])
    elif n=='amber_reeds': bl(n,[pool(one(n,conditions=[{'condition':'minecraft:block_state_property','block':NS+n,'properties':{'half':'lower'}},SHEAR]))])
    elif n.endswith('_leaves'):
        k=n[:-7]; p=[pool({'type':'minecraft:alternatives','children':[one(n,conditions=[SHEAR]),one(k+'_sapling',conditions=EX+[{'condition':'minecraft:table_bonus','enchantment':'minecraft:fortune','chances':[.05,.0625,.083,.1]}])]})]
        if k=='ember': p.append(pool(one('amberfruit',conditions=EX+[{'condition':'minecraft:table_bonus','enchantment':'minecraft:fortune','chances':[.03,.04,.05,.07]}]),conditions=[{'condition':'minecraft:inverted','term':SHEAR}]))
        bl(n,p)
    elif n.endswith('_cluster'):
        d='sunamber' if n.startswith('amber') else 'prism_shard'; bl(n,[pool({'type':'minecraft:alternatives','children':[one(n,conditions=[SILK]),one(d,functions=[cnt(1,3)]+FORT)]})])
    elif n.endswith('_prism') or n=='amber_crystal': d='sunamber' if n=='amber_crystal' else 'prism_shard'; bl(n,[pool({'type':'minecraft:alternatives','children':[one(n,conditions=[SILK]),one(d,functions=[cnt(0,1)])]})])
    elif n in('lunegrass','amber_grass','ink_roots','lune_vine','gloom_tendril'): bl(n,[pool(one(n,conditions=[SHEAR]))])
    elif n in('gloomcap','gloomcap_gills'): bl(n,[pool({'type':'minecraft:alternatives','children':[one(n,conditions=[SILK]),one('inkshroom',functions=[cnt(0,1)])]})])
    else: bl(n,[pool(one(n),conditions=EX)])
LO={'function':'minecraft:enchanted_count_increase','enchantment':'minecraft:looting','count':{'type':'minecraft:uniform','min':0.0,'max':1.0}}
def ent(n,*pools): D('loot_table/entities/'+n,{'type':'minecraft:entity','pools':list(pools),'random_sequence':NS+'entities/'+n})
def drop(n,a,c,chance=None): return pool(one(n,functions=[cnt(a,c),LO]),**({'conditions':[{'condition':'minecraft:random_chance','chance':chance}]} if chance else {}))
ent('skyray',drop('void_opal',0,1),drop('minecraft:leather',1,3)); ent('drift_jelly',drop('reef_jelly',1,2)); ent('lumoth',drop('lumoth_dust',0,2)); ent('glimmerhart',drop('sunamber',1,3),drop('minecraft:leather',0,2)); ent('shardling',drop('prism_shard',1,3),drop('void_opal',1,1,.06)); ent('gloomstalker',drop('gloom_fang',0,2)); ent('void_sentinel',drop('raw_stellarite',1,3),drop('minecraft:ender_pearl',0,1),drop('celestial_key',1,1,.08))
ent('astronomer',pool(one('eclipse_core')),drop('stellarite_ingot',6,10),drop('void_opal',4,7),pool(one('starglass',functions=[cnt(8,16)])))
def chest(n,rolls,rows,guar=[]):
    D('loot_table/chests/'+n,{'type':'minecraft:chest','pools':[{'rolls':{'type':'minecraft:uniform','min':float(rolls[0]),'max':float(rolls[1])},'bonus_rolls':0.0,'entries':[one(r[0],weight=r[1],functions=([cnt(r[2],r[3])] if r[2] else [])+([{'function':'minecraft:enchant_with_levels','levels':{'type':'minecraft:uniform','min':20.0,'max':39.0},'options':'#minecraft:on_random_loot'}] if len(r)>4 else [])) for r in rows]}]+[pool(one(g[0],functions=[cnt(g[1],g[2])])) for g in guar],'random_sequence':NS+'chests/'+n})
COMMON=[('raw_stellarite',14,1,4),('sunamber',16,2,7),('prism_shard',16,2,8),('lumoth_dust',12,2,6),('minecraft:ender_pearl',14,2,5),('amberfruit',12,2,5),('minecraft:gold_ingot',12,3,8),('minecraft:diamond',6,1,3),('minecraft:chorus_fruit',10,3,9)]
chest('ruins',(4,7),COMMON+[('void_opal',4,1,2),('celestial_key',2,1,1)])
chest('treasure',(6,10),COMMON+[('void_opal',10,1,4),('stellarite_ingot',9,1,4),('minecraft:diamond_chestplate',5,0,0,1),('minecraft:diamond_sword',5,0,0,1),('stellarite_pickaxe',3,0,0,1),('stellarite_boots',3,0,0,1),('stellarite_helmet',3,0,0,1),('minecraft:golden_apple',6,1,3),('moonring',2,0,0)],[('celestial_key',0,1)])
chest('observatory',(7,11),COMMON+[('void_opal',14,2,5),('stellarite_ingot',14,2,6),('stellarite_sword',4,0,0,1),('stellarite_chestplate',3,0,0,1),('stellarite_leggings',3,0,0,1),('starcaller',2,0,0),('prism_bow',2,0,0),('minecraft:enchanted_golden_apple',3,1,1)],[('celestial_key',1,1)])
# ------------------------------------------------------------ recipes
R=lambda n,o:D('recipe/'+n,o)
def I(x): return x if ':' in x else NS+x
def shaped(n,pat,key,count=1,cat='misc',name=None): R(name or n,{'type':'minecraft:crafting_shaped','category':cat,'key':{k:I(v) if not v.startswith('#') else v for k,v in key.items()},'pattern':pat,'result':{'count':count,'id':I(n)}})
def less(n,ing,count=1,cat='misc',name=None): R(name or n,{'type':'minecraft:crafting_shapeless','category':cat,'ingredients':[I(i) for i in ing],'result':{'count':count,'id':I(n)}})
def cut(n,src,count=1): R(f'{n}_from_{src}_stonecutting',{'type':'minecraft:stonecutting','ingredient':I(src),'result':{'count':count,'id':I(n)}})
for k in('smelting','blasting'): R('stellarite_ingot_'+k,{'type':'minecraft:'+k,'category':'misc','cookingtime':200 if k=='smelting' else 100,'experience':1.5,'ingredient':I('raw_stellarite'),'result':{'id':I('stellarite_ingot')}})
for bk,it in(('stellarite_block','stellarite_ingot'),('void_opal_block','void_opal'),('sunamber_block','sunamber')): shaped(bk,['###']*3,{'#':it},1,'building'); less(it,[bk],9,name=it+'_from_block')
S_='stellarite_ingot'; T='minecraft:stick'
for n,p in(('sword',['X','X','#']),('pickaxe',['XXX',' # ',' # ']),('axe',['XX','X#',' #']),('shovel',['X','#','#']),('hoe',['XX',' #',' #']),('spear',['  X',' # ','#  '])): shaped('stellarite_'+n,p,{'X':S_,'#':T},1,'equipment')
for n,p in(('helmet',['XXX','X X']),('chestplate',['X X','XXX','XXX']),('leggings',['XXX','X X','X X']),('boots',['X X','X X'])): shaped('stellarite_'+n,p,{'X':S_},1,'equipment')
shaped('riftblade',[' OS','POS','GP '],{'O':'void_opal','S':S_,'P':'minecraft:ender_pearl','G':'gloom_fang'},1,'equipment')
shaped('starcaller',[' SB',' LS','L  '],{'S':'lumoth_dust','B':'stellarite_block','L':'lune_log'},1,'equipment')
shaped('moonring',['CSC','SOS','CSC'],{'C':'lumoth_dust','S':S_,'O':'void_opal'},1,'equipment')
shaped('graviton_maul',['BOB','BFB',' F '],{'B':'stellarite_block','O':'void_opal_block','F':'gloom_fang'},1,'equipment')
shaped('prism_bow',[' PX','O X',' PX'],{'P':'prism_shard','X':'minecraft:string','O':'void_opal'},1,'equipment')
shaped('last_eclipse',['SSE',' OS','O  '],{'S':'stellarite_block','E':'eclipse_core','O':'void_opal_block'},1,'equipment')
shaped('celestial_key',[' GO',' SG','A  '],{'G':'minecraft:gold_ingot','O':'void_opal','S':S_,'A':'sunamber'})
for wd in('lune','ember','gloom'):
    lg=wd+('_stem' if wd=='gloom' else '_log'); pl=wd+'_planks'; less(pl,[lg],4,'building'); shaped(wd+'_stairs',['#  ','## ','###'],{'#':pl},4,'building'); shaped(wd+'_slab',['###'],{'#':pl},6,'building'); shaped(wd+'_fence',['#T#','#T#'],{'#':pl,'T':T},3); shaped(wd+'_fence_gate',['T#T','T#T'],{'#':pl,'T':T},1,'redstone'); shaped(wd+'_door',['##','##','##'],{'#':pl},3,'redstone'); shaped(wd+'_trapdoor',['###','###'],{'#':pl},2,'redstone')
for st,br in(('veilstone','veilstone_brick'),('starmarble','starmarble_brick')):
    shaped('polished_'+st,['##','##'],{'#':st},4,'building'); shaped(br+'s',['##','##'],{'#':'polished_'+st},4,'building'); shaped(br+'_stairs',['#  ','## ','###'],{'#':br+'s'},4,'building'); shaped(br+'_slab',['###'],{'#':br+'s'},6,'building'); shaped(br+'_wall',['###','###'],{'#':br+'s'},6,'building')
    for src in(st,'polished_'+st,br+'s'):
        for n,c in((br+'_stairs',1),(br+'_slab',2),(br+'_wall',1)): cut(n,src,c)
    cut('polished_'+st,st); cut(br+'s',st); cut(br+'s','polished_'+st)
shaped('chiseled_veilstone',['#','#'],{'#':'veilstone_brick_slab'},1,'building'); less('rune_veilstone',['polished_veilstone','lumoth_dust'],1,'building'); less('gilded_starmarble',['polished_starmarble','minecraft:gold_nugget'],1,'building'); shaped('starmarble_pillar',['#','#'],{'#':'polished_starmarble'},2,'building')
shaped('starmarble',['#Q#','Q#Q','#Q#'],{'#':'pearlstone','Q':'minecraft:quartz'},8,'building'); shaped('pearlstone_bricks',['##','##'],{'#':'pearlstone'},4,'building'); cut('pearlstone_bricks','pearlstone'); shaped('pearlstone',['##','##'],{'#':'pearlsand'},1,'building')
shaped('starglass',['###','#D#','###'],{'#':'minecraft:glass','D':'lumoth_dust'},8,'building'); shaped('star_lantern',['GDG','DSD','GDG'],{'G':'minecraft:gold_nugget','D':'lumoth_dust','S':'starglass'},4,'building'); shaped('beacon_lens',['PPP','PLP','PPP'],{'P':'prism_shard','L':'star_lantern'},4,'building')
shaped('updraft_bloom',['FPF','PJP','FPF'],{'F':'minecraft:feather','P':'prism_shard','J':'reef_jelly'},2)
for c in('rose','azure','violet'): shaped(c+'_prism',['##','##'],{'#':c+'_cluster'},2,'building')
shaped('amber_crystal',['##','##'],{'#':'sunamber'},2,'building')
# ------------------------------------------------------------ tags
def tag(path,vals,mc=False): (MC if mc else D)('tags/'+path,{'values':[v if v.startswith('#') or ':' in v else NS+v for v in vals]})
G_='moonmoss amber_turf ink_turf pearlsand pearlstone glasslith honeystone inkstone veilstone'.split()
tag('block/end_ground',G_+['minecraft:end_stone']); tag('block/plant_ground',G_+['minecraft:end_stone','rose_coral_block','azure_coral_block','citrine_coral_block'])
wood=[n for n in BLOCKS if re.match(r'(lune|ember|gloom)_(log|stem|planks|stairs|slab|fence|fence_gate|door|trapdoor)$',n)]
leafy=[n for n in BLOCKS if 'leaves' in n]; soft=[n for n in BLOCKS if n in('pearlsand',)]
tag('block/mineable/axe',wood,True); tag('block/mineable/hoe',leafy+['gloomcap','gloomcap_gills','updraft_bloom'],True); tag('block/mineable/shovel',soft,True)
pick=[n for n in BLOCKS if re.search('stone|marble|lith|turf|moss|_ore|_block|prism|cluster|crystal|glass|lantern|lens|altar',n)]; tag('block/mineable/pickaxe',pick,True)
tag('block/needs_diamond_tool',list(ORES)+['stellarite_block','void_opal_block','astral_altar'],True)
for reg_ in('block','item'):
    tag(reg_+'/lune_logs',['lune_log']); 
    for t_,f in(('logs',['lune_log','ember_log','gloom_stem']),('planks',['lune_planks','ember_planks','gloom_planks']),('leaves',leafy),('saplings',['lune_sapling','ember_sapling']),('wooden_stairs',['lune_stairs','ember_stairs','gloom_stairs']),('wooden_slabs',['lune_slab','ember_slab','gloom_slab']),('wooden_fences',['lune_fence','ember_fence','gloom_fence']),('fence_gates',['lune_fence_gate','ember_fence_gate','gloom_fence_gate']),('wooden_doors',['lune_door','ember_door','gloom_door']),('wooden_trapdoors',['lune_trapdoor','ember_trapdoor','gloom_trapdoor']),('walls',['veilstone_brick_wall','starmarble_brick_wall']),('stairs',['veilstone_brick_stairs','starmarble_brick_stairs']),('slabs',['veilstone_brick_slab','starmarble_brick_slab'])): tag(f'{reg_}/{t_}',f,True)
tag('block/beacon_base_blocks',['stellarite_block'],True); tag('item/beacon_payment_items',['stellarite_ingot'],True); tag('block/dragon_immune',['astral_altar'],True); tag('item/repairs_stellarite',['stellarite_ingot'])
SW=['riftblade','starcaller','moonring','graviton_maul','last_eclipse','stellarite_sword']
for t_,f in(('swords',SW),('spears',['stellarite_spear']),('pickaxes',['stellarite_pickaxe']),('axes',['stellarite_axe']),('shovels',['stellarite_shovel']),('hoes',['stellarite_hoe']),('head_armor',['stellarite_helmet']),('chest_armor',['stellarite_chestplate']),('leg_armor',['stellarite_leggings']),('foot_armor',['stellarite_boots']),('enchantable/durability',['prism_bow']),('enchantable/vanishing',['prism_bow'])): tag('item/'+t_,f,True)
BI='lunewood_grove amber_steppe prism_wastes inkfen astral_reef'.split(); tag('worldgen/biome/is_end',BI,True); tag('worldgen/biome/outer',BI); tag('worldgen/biome/has_structure/end_city',['prism_wastes','lunewood_grove'],True)
tag('entity_type/fall_damage_immune',['void_sentinel','astronomer','skyray','drift_jelly','lumoth'],True); tag('entity_type/followable_friendly_mobs',['glimmerhart'],True)
# ------------------------------------------------------------ worldgen: features
CF=lambda n,o:D('worldgen/configured_feature/'+n,o)
def PF(n,pl,feat=None): D('worldgen/placed_feature/'+n,{'feature':NS+(feat or n),'placement':pl+[{'type':'minecraft:biome'}]})
ALL=lambda c:[{'type':'minecraft:count_on_every_layer','count':c}]
def few(avg): return [{'type':'minecraft:rarity_filter','chance':avg},{'type':'minecraft:count_on_every_layer','count':1}]
SCULPT=dict(lune_tree=ALL(1),great_lune_tree=few(9),ember_tree=few(2),gloom_mushroom=ALL(1),great_gloom_mushroom=few(3),amber_spire=few(5),prism_spire=few(2),great_prism_spire=few(6),crystal_scatter=ALL(1),coral=ALL(2),coral_arch=few(6),updraft_vent=few(4))
for n,pl in SCULPT.items(): CF(n,{'type':NS+n,'config':{}}); PF(n,pl)
def patch(n,states,tries,spread,count,tall=False):
    st=lambda s:{'Name':NS+s[0],**({'Properties':{'half':'lower'}} if tall else {})}
    prov={'type':'minecraft:simple_state_provider','state':st(states[0])} if len(states)==1 else {'type':'minecraft:weighted_state_provider','entries':[{'data':st(s),'weight':s[1]} for s in states]}
    CF(n,{'type':'minecraft:random_patch','config':{'tries':tries,'xz_spread':spread,'y_spread':3,'feature':{'feature':{'type':'minecraft:simple_block','config':{'to_place':prov}},'placement':[{'type':'minecraft:block_predicate_filter','predicate':{'type':'minecraft:all_of','predicates':[{'type':'minecraft:matching_blocks','blocks':'minecraft:air'},{'type':'minecraft:matching_block_tag','offset':[0,-1,0],'tag':NS+'plant_ground'}]}}]}}}); PF(n,count)
patch('grove_plants',[('lunegrass',14),('starbell',2)],80,7,ALL(5)); patch('steppe_plants',[('amber_grass',22),('sunspike',1)],110,7,ALL(9)); patch('steppe_reeds',[('amber_reeds',1)],60,5,ALL(3),True)
patch('fen_plants',[('ink_roots',9),('inkshroom',4),('voidlily',1)],80,7,ALL(6)); patch('reef_plants',[('rose_coral_fan',3),('azure_coral_fan',3),('citrine_coral_fan',3),('pearl_anemone',4)],34,7,ALL(4))
def ore(n,size,count,targets,lo,hi,air=0.0):
    CF(n,{'type':'minecraft:ore','config':{'size':size,'discard_chance_on_air_exposure':air,'targets':[{'target':{'predicate_type':'minecraft:block_match','block':I(a)},'state':{'Name':NS+c}} for a,c in targets]}})
    PF(n,[{'type':'minecraft:count','count':count},{'type':'minecraft:in_square'},{'type':'minecraft:height_range','height':{'type':'minecraft:uniform','min_inclusive':{'absolute':lo},'max_inclusive':{'absolute':hi}}}])
HOST=[('minecraft:end_stone','end_stellarite_ore'),('veilstone','veilstone_stellarite_ore'),('inkstone','veilstone_stellarite_ore')]
ore('stellarite_ore',7,9,HOST,10,120); ore('void_opal_ore',4,4,[('veilstone','void_opal_ore'),('minecraft:end_stone','void_opal_ore'),('inkstone','void_opal_ore')],6,60); ore('sunamber_ore',9,10,[('honeystone','sunamber_ore')],20,130)
# ------------------------------------------------------------ worldgen: biomes
def biome(n,fog,sky,part,prob,veg,mon,crea,amb,fogd,water,light,ores=('stellarite_ore','void_opal_ore')):
    sp=lambda l:[{'type':NS+a if ':' not in a else a,'weight':w_,'minCount':lo,'maxCount':hi} for a,w_,lo,hi in l]
    D('worldgen/biome/'+n,{'has_precipitation':False,'temperature':.5,'downfall':.5,'effects':{'water_color':water},'attributes':{'minecraft:visual/fog_color':fog,'minecraft:visual/sky_color':sky,'minecraft:visual/sky_light_factor':light[1],'minecraft:visual/sky_light_color':light[0],'minecraft:visual/fog_start_distance':float(fogd[0]),'minecraft:visual/fog_end_distance':float(fogd[1]),'minecraft:visual/ambient_particles':[{'particle':{'type':NS+part},'probability':prob}],'minecraft:audio/background_music':{'default':{'sound':NS+'music.'+{'lunewood_grove':'grove','amber_steppe':'steppe','prism_wastes':'prism','inkfen':'inkfen','astral_reef':'reef'}[n],'min_delay':1200,'max_delay':4800,'replace_current_music':False}}},
     'carvers':[],'creature_spawn_probability':.05,'spawn_costs':{},'spawners':{'monster':sp(mon),'creature':sp(crea),'ambient':sp(amb),'axolotls':[],'misc':[],'underground_water_creature':[],'water_ambient':[],'water_creature':[]},
     'features':[[],[],[],[],['minecraft:end_gateway_return'],[],[NS+o for o in ores],[],[],[NS+v for v in veg]]})
EN='minecraft:enderman'
biome('lunewood_grove','#16324f','#0b1a33','lune_petal',.004,['great_lune_tree','lune_tree','grove_plants'],[(EN,10,1,3)],[('skyray',1,1,1)],[('lumoth',10,1,3)],(8,230),'#5ed6d0',('#a9c8ff',.62))
biome('amber_steppe','#5a3115','#2b1408','amber_mote',.006,['amber_spire','ember_tree','crystal_scatter','steppe_reeds','steppe_plants'],[(EN,10,1,3)],[('glimmerhart',12,2,4),('skyray',1,1,1)],[],(10,260),'#f0a040',('#ffd9a0',.78),ores=('stellarite_ore','void_opal_ore','sunamber_ore'))
biome('prism_wastes','#3d1f55','#1b0d30','prism_glint',.003,['great_prism_spire','prism_spire','crystal_scatter'],[(EN,6,1,2),('shardling',34,2,4)],[],[],(10,250),'#c070f0',('#e6c4ff',.68))
biome('inkfen','#06161a','#030a10','ink_spore',.012,['great_gloom_mushroom','gloom_mushroom','fen_plants'],[(EN,6,1,2),('gloomstalker',34,1,3)],[],[('drift_jelly',3,1,2)],(4,150),'#14584c',('#86e0c4',.40))
biome('astral_reef','#1d3f63','#102040','reef_bubble',.006,['coral_arch','coral','updraft_vent','reef_plants'],[(EN,6,1,2)],[('skyray',4,1,1)],[('drift_jelly',12,2,4)],(10,260),'#58c8ff',('#cfe6ff',.80))
# ------------------------------------------------------------ worldgen: terrain
def noise(n,o,a): D('worldgen/noise/'+n,{'firstOctave':o,'amplitudes':a})
noise('hills',-8,[1.0,1.0,.5,.25]); noise('cliffs',-7,[1.0,.6,.3]); noise('shards',-6,[1.0,.6,.35]); noise('veins',-6,[1.0,1.0])
f=lambda t,**k:{'type':'minecraft:'+t,**k}
add=lambda a,c:f('add',argument1=a,argument2=c); mul=lambda a,c:f('mul',argument1=a,argument2=c); gr=lambda y0,y1,v0,v1:f('y_clamped_gradient',from_y=y0,to_y=y1,from_value=v0,to_value=v1)
clamp=lambda a,lo,hi:f('clamp',input=a,min=lo,max=hi); nz=lambda n,xz=1.0,y=0.0:f('noise',noise=NS+n,xz_scale=xz,y_scale=y)
OUT={'type':NS+'outer'}; ISL=clamp(mul(3.0,f('end_islands')),0.0,1.0)
D('worldgen/density_function/land',f('cache_2d',argument=mul(OUT,ISL)))
D('worldgen/density_function/relief',f('cache_2d',argument=mul(NS+'land',add(mul(11.0,f('max',argument1=0.0,argument2=add(nz('hills'),.02))),mul(1.5,clamp(mul(10.0,add(nz('cliffs'),-.06)),0.0,1.0))))))
D('worldgen/density_function/shards',add(add(mul(1.7,nz('shards',1.0,1.9)),-.64),add(add(gr(98,122,-1.0,0.0),gr(166,205,0.0,-1.6)),mul(-3.0,add(1.0,mul(-1.0,NS+'land'))))))
ns=json.load(open('/home/claude/ref/data/data/minecraft/worldgen/noise_settings/end.json'))
SC=add('minecraft:end/sloped_cheese',mul(gr(40,62,0.0,1.0),NS+'relief'))
van=add(-.234375,mul(gr(4,32,0.0,1.0),add(.234375,add(-23.4375,mul(gr(56,312,1.0,0.0),add(23.4375,SC))))))
ns['noise_router']['final_density']=f('squeeze',argument=mul(.64,f('interpolated',argument=f('blend_density',argument=f('max',argument1=van,argument2=NS+'shards')))))
ns['noise']['height']=256; ns['disable_mob_generation']=False
blk=lambda n:{'type':'minecraft:block','result_state':{'Name':I(n)}}
seq=lambda *s:{'type':'minecraft:sequence','sequence':list(s)}
cond=lambda c,t:{'type':'minecraft:condition','if_true':c,'then_run':t}
depth=lambda off,sd=False:{'type':'minecraft:stone_depth','surface_type':'floor','offset':off,'add_surface_depth':sd,'secondary_depth_range':0}
thr=lambda n,a,c:{'type':'minecraft:noise_threshold','noise':n,'min_threshold':a,'max_threshold':c}
def skin(n,top,sub,deep): return cond({'type':'minecraft:biome','biome_is':[NS+n]},seq(cond(depth(0),top),cond(depth(1,True),sub),cond(depth(7,True),deep)))
ns['surface_rule']=seq(
 skin('lunewood_grove',seq(cond(thr(NS+'veins',.62,9.0),blk('veilstone')),blk('moonmoss')),blk('veilstone'),blk('veilstone')),
 skin('amber_steppe',seq(cond(thr(NS+'veins',.7,9.0),blk('honeystone')),blk('amber_turf')),blk('honeystone'),blk('honeystone')),
 skin('prism_wastes',seq(cond(thr(NS+'veins',-9.0,-.45),blk('veilstone')),blk('glasslith')),blk('glasslith'),blk('glasslith')),
 skin('inkfen',seq(cond(thr(NS+'veins',.6,9.0),blk('inkstone')),blk('ink_turf')),blk('inkstone'),blk('inkstone')),
 skin('astral_reef',seq(cond(thr(NS+'veins',.55,9.0),blk('pearlstone')),blk('pearlsand')),blk('pearlsand'),blk('pearlstone')),
 cond({'type':'minecraft:biome','biome_is':[NS+x for x in BI]},seq(cond({'type':'minecraft:vertical_gradient','random_name':NS+'veil','true_at_and_below':{'absolute':26},'false_at_and_above':{'absolute':42}},blk('veilstone')),cond(thr(NS+'veins',-.16,.16),blk('veilstone')))),
 blk('minecraft:end_stone'))
MC('worldgen/noise_settings/end',ns)
# ------------------------------------------------------------ worldgen: structures
def site(n,biomes,offset=0,slope=9,adapt='beard_thin'): D('worldgen/structure/'+n,{'type':NS+'site','biomes':[NS+x for x in biomes],'spawn_overrides':{},'step':'surface_structures','terrain_adaptation':adapt,'template':NS+n,'offset':offset,'max_slope':slope})
site('observatory',BI,0,18,'beard_box'); site('leviathan',['astral_reef','prism_wastes','amber_steppe'],-3,17); site('void_lighthouse',BI,0,12); site('halo_gate',BI,-1,15); site('prism_vault',['prism_wastes','astral_reef','lunewood_grove'],-7,14); site('wayfarer_shrine',BI,0,8)
# The big sites share one grid, so two of them never land on the same shelf.
D('worldgen/structure_set/great_sites',{'structures':[{'structure':NS+n,'weight':k} for n,k in(('observatory',4),('halo_gate',3),('void_lighthouse',4),('leviathan',4),('prism_vault',4))],'placement':{'type':'minecraft:random_spread','spacing':17,'separation':9,'salt':771001}})
D('worldgen/structure_set/wayfarer_shrines',{'structures':[{'structure':NS+'wayfarer_shrine','weight':1}],'placement':{'type':'minecraft:random_spread','spacing':9,'separation':4,'salt':771006,'exclusion_zone':{'other_set':NS+'great_sites','chunk_count':5}}})
# ------------------------------------------------------------ advancements
def adv(n,parent,icon,crit,frame='task',hidden=False,xp=0,bg=False):
    o={'criteria':crit if 'trigger' not in crit else {'done':crit},'display':{'icon':{'count':1,'id':I(icon)},'title':{'translate':f'advancement.endupdate.{n}'},'description':{'translate':f'advancement.endupdate.{n}.desc'},'frame':frame,**({'hidden':True} if hidden else {})}}
    if parent: o['parent']=NS+parent
    if bg: o['display']['background']=NS+'block/veilstone_bricks'; o['display'].update(show_toast=False,announce_to_chat=False)
    if xp: o['rewards']={'experience':xp}
    o['requirements']=[[k] for k in o['criteria']]; D('advancement/'+n,o)
inv=lambda *i:{'trigger':'minecraft:inventory_changed','conditions':{'items':[{'items':I(x)} for x in i]}}
loc=lambda **k:{'trigger':'minecraft:location','conditions':{'player':[{'condition':'minecraft:entity_properties','entity':'this','predicate':{'location':k}}]}}
kill=lambda m:{'trigger':'minecraft:player_killed_entity','conditions':{'entity':[{'condition':'minecraft:entity_properties','entity':'this','predicate':{'type':I(m)}}]}}
adv('root',None,'star_lantern',loc(dimension='minecraft:the_end'),bg=True)
adv('awake','root','lune_sapling',{'trigger':'minecraft:location','conditions':{'player':[{'condition':'minecraft:entity_properties','entity':'this','predicate':{'location':{'biomes':'#endupdate:outer'}}}]}})
adv('all_biomes','awake','voidlily',{x:loc(biomes=I(x)) for x in BI},'challenge',xp=150)
adv('ray','awake','skyray_spawn_egg',{'trigger':'minecraft:tame_animal','conditions':{'entity':[{'condition':'minecraft:entity_properties','entity':'this','predicate':{'type':I('skyray')}}]}},'goal')
adv('moth','awake','lumoth_dust',inv('lumoth_dust')); adv('stellarite','root','raw_stellarite',inv('raw_stellarite')); adv('armor','stellarite','stellarite_chestplate',inv('stellarite_helmet','stellarite_chestplate','stellarite_leggings','stellarite_boots'),'goal',xp=60)
adv('opal','stellarite','void_opal',inv('void_opal')); adv('rift','opal','riftblade',inv('riftblade'))
adv('arsenal','rift','prism_bow',{x:inv(x) for x in('riftblade','starcaller','moonring','graviton_maul','prism_bow')},'challenge',xp=200)
adv('sentinel','awake','chiseled_veilstone',kill('void_sentinel')); adv('observatory','sentinel','starglass',{'trigger':'minecraft:location','conditions':{'player':[{'condition':'minecraft:entity_properties','entity':'this','predicate':{'location':{'structures':I('observatory')}}}]}},'goal')
adv('key','observatory','celestial_key',inv('celestial_key')); adv('astronomer','key','eclipse_core',kill('astronomer'),'challenge',xp=300); adv('eclipse','astronomer','last_eclipse',inv('last_eclipse'),'challenge',hidden=True,xp=500)
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'lang.py'),encoding='utf8').read())
