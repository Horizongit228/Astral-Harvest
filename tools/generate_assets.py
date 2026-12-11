from pathlib import Path
from PIL import Image,ImageDraw
import json, math, random
R=Path(__file__).resolve().parents[1]/'src/main/resources'; A=R/'assets/astralharvest'; D=R/'data/astralharvest'; NS='astralharvest:'
def write(path,obj):
    path.parent.mkdir(parents=True,exist_ok=True); path.write_text(json.dumps(obj,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
def png(path,img):
    path.parent.mkdir(parents=True,exist_ok=True); img.save(path)
colors={'star':((19,34,58),(53,220,255),'Star','Звёздный'), 'moon':((40,25,60),(201,151,255),'Moon','Лунный'), 'tower':((52,20,42),(255,83,127),'Tower','Алый')}
en={'itemGroup.astralharvest.garden':'Astral Harvest','entity.astralharvest.guardian':'The Tower Guardian'}; ru={'itemGroup.astralharvest.garden':'Астральный урожай','entity.astralharvest.guardian':'Страж Башни'}
def lang(key,e,r): en[key]=e;ru[key]=r
def texture(kind,part,base,accent):
    frames=12 if part in ('petal','fruit','root') else 1; out=Image.new('RGBA',(32,32*frames)); rng=random.Random(kind+part)
    noise=[[rng.randrange(-9,10) for x in range(32)] for y in range(32)]
    for f in range(frames):
        im=Image.new('RGBA',(32,32)); d=ImageDraw.Draw(im); pulse=.72+.28*math.sin(2*math.pi*f/frames)
        for y in range(32):
            for x in range(32):
                n=noise[y][x]; v=1 if abs(x-15.5)<1 or (part in ('root','fruit','petal') and abs(abs(x-15.5)+abs(y-15.5)-10)<1) else 0
                col=tuple(max(0,min(255,int((base[i]+n)*(.8+.2*y/31)+v*accent[i]*pulse*.75))) for i in range(3)); im.putpixel((x,y),(*col,255))
        edge=tuple(int(a*.55) for a in accent)+(255,); bright=tuple(int(a*pulse) for a in accent)+(255,)
        d.line([(0,1),(31,1)],fill=edge);d.line([(0,30),(31,30)],fill=edge)
        for q in (5,26): d.line([(q,2),(q,10),(15,16),(q,22),(q,29)],fill=edge,width=1)
        if part in ('fruit','petal','root'):
            d.polygon([(16,5),(25,16),(16,26),(7,16)],outline=bright,width=2); d.line([(16,9),(20,16),(16,23),(12,16),(16,9)],fill=bright,width=1)
        if part=='leaf':
            for y in (5,12,19,26): d.line([(3,y),(16,y+3),(29,y)],fill=edge)
        out.paste(im,(0,f*32))
    p=A/f'textures/block/{kind}_{part}.png';png(p,out)
    if frames>1: write(Path(str(p)+'.mcmeta'),{'animation':{'frametime':3,'interpolate':True,'width':32,'height':32}})
def cube(a,b,tex='#all',rotation=None,emissive=False):
    face={'texture':tex,'uv':[0,0,16,16]}
    if emissive: face['neoforge_data']={'block_light':15,'sky_light':15}
    el={'from':a,'to':b,'faces':{k:dict(face) for k in ('north','south','east','west','up','down')}}
    if rotation: el['rotation']={'origin':[8,8,8],'axis':rotation[0],'angle':rotation[1],'rescale':False}
    return el
def model(kind,part,age=0):
    if part=='root':
        es=[cube([2,0,2],[14,2,14]),cube([4,2,4],[12,4,12]),cube([6,4,6],[10,7+age*2,10],emissive=True)]
        for x,z in [(2,2),(12,2),(2,12),(12,12)]: es.append(cube([x,2,z],[x+2,5,z+2],emissive=True))
    elif part=='stem':
        es=[cube([5,0,5],[11,16,11]),cube([3,0,3],[13,2,13]),cube([3,14,3],[13,16,13]),cube([7,2,3],[9,14,5],emissive=True),cube([7,2,11],[9,14,13],emissive=True),cube([3,2,7],[5,14,9],emissive=True),cube([11,2,7],[13,14,9],emissive=True)]
    elif part=='leaf':
        es=[cube([1,7,6],[15,9,10]),cube([3,6,3],[13,10,13],rotation=('y',45)),cube([5,5,5],[11,11,11],rotation=('y',45),emissive=True),cube([0,7,7],[16,8,9],emissive=True)]
    elif part=='petal':
        es=[cube([2,6,2],[14,10,14],rotation=('y',45)),cube([4,4,4],[12,12,12],rotation=('y',45)),cube([6,2,6],[10,14,10],rotation=('z',45),emissive=True),cube([6,2,6],[10,14,10],rotation=('x',45),emissive=True),cube([5,5,5],[11,11,11],emissive=True)]
    else:
        es=[cube([4,4,4],[12,12,12],rotation=('y',45),emissive=True),cube([5,2,5],[11,14,11],rotation=('z',45),emissive=True),cube([5,2,5],[11,14,11],rotation=('x',45),emissive=True),cube([7,0,7],[9,16,9],emissive=True)]
        for a in (2,12):
            es.extend([cube([a,6,2],[a+2,10,4]),cube([a,6,12],[a+2,10,14])])
    return {'parent':'minecraft:block/block','ambientocclusion':False,'textures':{'all':NS+f'block/{kind}_{part}','particle':NS+f'block/{kind}_{part}'},'elements':es}
def icon(name,accent,typ):
    im=Image.new('RGBA',(32,32));d=ImageDraw.Draw(im); dark=(26,20,48,255); hi=(*accent,255); pale=(230,230,255,255)
    if typ=='card':
        d.rounded_rectangle((5,2,26,29),radius=2,fill=dark,outline=hi,width=2); d.rectangle((8,5,23,26),outline=(95,77,131,255));
        if name.endswith('star'):
            pts=[(16+math.sin(i*math.pi/5)*(9 if i%2==0 else 4),15-math.cos(i*math.pi/5)*(9 if i%2==0 else 4)) for i in range(10)];d.polygon(pts,fill=hi)
        elif name.endswith('moon'): d.ellipse((9,8,23,22),fill=hi); d.ellipse((14,6,25,19),fill=dark)
        else: d.polygon([(10,24),(10,10),(14,10),(14,7),(18,7),(18,10),(22,10),(22,24)],fill=hi);d.line([(20,4),(13,15),(19,15),(13,25)],fill=pale,width=2)
        d.line((11,26,21,26),fill=hi)
    elif typ=='sword':
        d.line((4,28,25,7),fill=dark,width=7);d.polygon([(10,18),(22,4),(29,2),(27,10),(14,23)],fill=hi,outline=pale);d.line((11,21,25,6),fill=pale,width=2);d.line((5,15,17,27),fill=hi,width=3);d.line((5,27,9,23),fill=dark,width=4)
    elif typ=='fiber':
        for j in range(5): d.arc((4+j,4,25+j,28),40,310,fill=hi,width=2)
    elif typ=='dust':
        for x,y,s in [(8,10,2),(20,5,2),(24,18,3),(12,24,3),(17,14,4),(5,21,1)]:d.polygon([(x,y-s),(x+s,y),(x,y+s),(x-s,y)],fill=hi)
    else:
        d.polygon([(16,2),(25,10),(23,23),(16,30),(7,21),(7,10)],fill=dark,outline=hi,width=2);d.polygon([(16,5),(22,12),(16,26),(11,13)],fill=hi);d.line((16,5,16,26),fill=pale,width=1)
    png(A/f'textures/item/{name}.png',im);write(A/f'models/item/{name}.json',{'parent':'minecraft:item/generated','textures':{'layer0':NS+'item/'+name}})
def loot(block,item):
    write(D/f'loot_table/blocks/{block}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':NS+item}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
def recipe(name,pattern,keys,count=1):
    write(D/f'recipe/{name}.json',{'type':'minecraft:crafting_shaped','category':'misc','pattern':pattern,'key':{k:{'item':v} for k,v in keys.items()},'result':{'id':NS+name,'count':count}})
for kind,(base,accent,e,r) in colors.items():
    for part in ('root','stem','leaf','petal','fruit'):
        texture(kind,part,base,accent); b=f'{kind}_{part}'
        if part=='root':
            for age in range(4):write(A/f'models/block/{b}_{age}.json',model(kind,part,age))
            write(A/f'blockstates/{b}.json',{'variants':{f'age={age},attuned={att},awakened={aw}':{'model':NS+f'block/{b}_{age}'} for age in range(4) for att in ('false','true') for aw in ('false','true')}})
        else:
            write(A/f'models/block/{b}.json',model(kind,part));write(A/f'blockstates/{b}.json',{'variants':{'':{'model':NS+'block/'+b}}})
        loot(b,{'root':kind+'_seed','stem':'astral_fiber','leaf':'astral_fiber','petal':'constellation_dust','fruit':kind+'_crystal'}[part]);lang('block.'+NS.replace(':','.')+b,e+' '+part,r+' '+{'root':'корень','stem':'стебель','leaf':'лист','petal':'лепесток','fruit':'плод'}[part])
    icon(kind+'_seed',accent,'gem');icon('tarot_'+kind,accent,'card');icon(kind+'_crystal',accent,'gem')
    lang('item.astralharvest.'+kind+'_seed',e+' Seed',{'star':'Семя звёздного цветка','moon':'Семя лунного древа','tower':'Семя Башни'}[kind]);lang('item.astralharvest.tarot_'+kind,{'star':'Tarot • The Star','moon':'Tarot • The Moon','tower':'Tarot • The Tower'}[kind],{'star':'Таро • Звезда','moon':'Таро • Луна','tower':'Таро • Башня'}[kind]);lang('item.astralharvest.'+kind+'_crystal',e+' Crystal',r+' кристалл')
    # BlockItem normally translates via block key, so give seed display name there too.
    lang('block.astralharvest.'+kind+'_root',e+' Seed / Root',{'star':'Звёздный цветок','moon':'Лунное древо','tower':'Башня'}[kind])
for name,col,typ,e,r in [('astral_fiber',(118,203,178),'fiber','Astral Fiber','Астральное волокно'),('constellation_dust',(118,181,255),'dust','Constellation Dust','Пыль созвездий'),('guardian_heart',(255,93,145),'gem','Guardian Heart','Сердце стража'),('astral_blade',(123,220,255),'sword','Astral Blade','Астральный клинок')]:icon(name,col,typ);lang('item.astralharvest.'+name,e,r)
recipe('star_seed',[' A ',' S ','   '],{'A':'minecraft:amethyst_shard','S':'minecraft:wheat_seeds'})
recipe('moon_seed',[' C ',' S ',' C '],{'C':'minecraft:calcite','S':NS+'star_seed'})
recipe('tower_seed',[' O ',' M ',' O '],{'O':'minecraft:obsidian','M':NS+'moon_crystal'})
for k,gem in [('star','minecraft:amethyst_shard'),('moon',NS+'star_crystal'),('tower',NS+'moon_crystal')]:recipe('tarot_'+k,['PGP','P P'],{'P':'minecraft:paper','G':gem})
recipe('astral_blade',[' C ',' H ',' S '],{'C':NS+'tower_crystal','H':NS+'guardian_heart','S':'minecraft:diamond_sword'})
msgs={'harvest_first':('Harvest the remaining plant parts first.','Сначала разберите оставшиеся части растения.'),'attuned':('The constellation is attuned.','Созвездие настроено.'),'needs_card':('Use the matching tarot card.','Примените соответствующую карту Таро.'),'mature':('Mature. Harvest by breaking each part.','Созрело. Разберите растение поблочно.'),'needs_conditions':('Stage %s/3. Growth conditions not met.','Стадия %s/3. Условия роста не выполнены.'),'blocked':('Stage %s/3. Clear the growth area.','Стадия %s/3. Освободите место для роста.'),'growing':('Stage %s/3. Drawing starlight.','Стадия %s/3. Поглощение звёздного света.'),'peaceful':('The ritual requires a non-peaceful difficulty.','Ритуал требует сложности выше мирной.'),'awakened':('The Tower Guardian awakens!','Страж Башни пробуждается!'),'spawn_blocked':('Clear a space three blocks from the root.','Освободите место в трёх блоках от корня.')}
for k,(e,r) in msgs.items():lang('message.astralharvest.'+k,e,r)
write(A/'lang/en_us.json',en);write(A/'lang/ru_ru.json',ru);png(A/'textures/effect/white.png',Image.new('RGBA',(2,2),(255,255,255,255)))
