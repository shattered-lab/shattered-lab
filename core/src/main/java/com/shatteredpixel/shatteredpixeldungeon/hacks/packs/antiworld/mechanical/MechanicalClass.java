/* Adapted from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mechanical;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tainted.TaintedClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryLevel;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.*;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;
import java.util.*;
import static com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mechanical.MechanicalHunterAPI.*;
public final class MechanicalClass extends TaintedClass {
    private final ContentPack pack;
    public MechanicalClass(ContentPack p){pack=p;}
    @Override public HeroClass cls(){return HeroClass.TAINTED_DUELIST;}
    @Override public HeroClass base(){return HeroClass.DUELIST;}
    @Override public ContentPack pack(){return pack;}
    @Override public int iconBase(){return 12000;}
    @Override public void initHero(Hero h){bareKit(h);init(h);}
    @Override public ArmorAbility[] armorAbilities(){return new ArmorAbility[]{new RobotCrown.SpringCharge(),new RobotCrown.InfernalHeat(),new RobotCrown.RapidModification()};}
    @Override public ClassArmor classArmor(){return new DuelistArmor();}
    @Override public void classTalents(int t,ArrayList<Talent> out){
        if(t==1)Collections.addAll(out,Talent.ROBOTO_JUMP,Talent.STEEL_HOOVES,Talent.COMBAT_CLEAVER);
        if(t==2)Collections.addAll(out,Talent.CHOP_CABBAGE,Talent.BURN,Talent.BYTECODE);
    }
    @Override public void subclassTalents(HeroSubClass s,ArrayList<Talent> out){
        if(s==HeroSubClass.TANK)Collections.addAll(out,Talent.AMMUNITION,Talent.DESTRUCTION,Talent.SLOW_TICKING);
        if(s==HeroSubClass.VIAL_MASTER)Collections.addAll(out,Talent.BLACK_PANTHER,Talent.POGO,Talent.SELF_HEALING);
    }
    @Override public int heroicEnergyIcon(){return iconBase()+12;}
    @Override public String spritesheet(){return MechanicalSheet.DIR+"hero.png";}
    //rusty at first, cleaner with each of his first five levels; the class armor has its own row
    @Override public int costume(Hero h){return h.belongings.armor() instanceof ClassArmor?-1:Math.max(0,Math.min(5,h.lvl-1));}
    @Override public String avatar(){return MechanicalSheet.DIR+"avatar.png";}
    @Override public String talentIcons(){return MechanicalSheet.DIR+"talents.png";}
    @Override public String heroIcons(){return MechanicalSheet.DIR+"icons.png";}
    @Override public Image icon(){return new Image(MechanicalSheet.DIR+"emblem.png");}
    @Override public Image[] infoIcons(){return new Image[]{new ItemSprite(new Mechaspring()),new ItemSprite(new SolderingIron()),icon()};}
    @Override public boolean noHunger(Hero h){return robot(h);}
    @Override public int htBonus(Hero h){return health(h);}
    @Override public float accuracy(Hero h,Char target,float base){return robot(h)?base*MechanicalHunterAPI.accuracy(h,target):base;}
    @Override public int drRoll(Hero h,int dr){return robot(h)?defense(h):dr;}
    @Override public int defenseProc(Hero h,Char enemy,int damage){return robot(h)?armorProc(h,enemy,damage):damage;}
    @Override public int attackProc(Hero h,Char enemy,int damage){
        if(!robot(h))return damage;
        State s=state(h);if(s.cleaver){s.cleaver=false;damage=Math.round(damage*(1f+.25f*h.pointsInTalent(Talent.COMBAT_CLEAVER)));}
        return proc(h,enemy,damage);
    }
    @Override public float attackSpeed(Hero h){
        return robot(h) && active(h)!=null ? 1f/(MechanicalHunterAPI.delay(h)*com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfFuror.attackSpeedMultiplier(h)):1f;
    }
    @Override public void afterAttack(Hero h,Char enemy,boolean hit){
        if(!robot(h))return;
        MechanicalHunterAPI.afterAttack(h,enemy,active(h),hit);
        State s=state(h);if(s.stealth>0){Buff.prolong(h,Invisibility.class,s.stealth);s.stealth=0;}
        advance(h);
    }
    @Override public void act(Hero h){
        if(!robot(h))return;
        State s=state(h);
        if(tank(h) && !s.cannonGranted && Dungeon.level!=null){s.cannonGranted=true;onSubclass(h);}
    }
    @Override public void onSpend(Hero h,float time){
        if(!robot(h) || time<=0)return;
        if(!h.flying)wet(h);
        State s=state(h);
        if(h.armorAbility instanceof RobotCrown && com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Regeneration.regenOn())
            s.crownCharge=Math.min(100,s.crownCharge+time*.2f*com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEnergy.rechargeSpeedMultiplier(h));
        int rank=h.pointsInTalent(Talent.BYTECODE);
        if(rank>0){
            if(rank!=s.loreRank || s.loreLeft<=0){s.loreRank=rank;s.loreLeft=interval(rank,s.loreCount);}
            s.loreLeft-=time;
            if(s.loreLeft<=0){GLog.i(Messages.get(MechanicalClass.class,"lore"+(s.loreCount%18)));s.loreLeft+=interval(rank,++s.loreCount);}
        }
    }
    private static int interval(int rank,int count){
        int lo=rank>1?12:30,hi=rank>1?58:110;
        return lo+new java.util.Random(Dungeon.seed ^ count ^ 0x42595445L).nextInt(hi-lo+1);
    }
    @Override public void onKill(Hero h,Mob m){
        if(!robot(h) || Dungeon.level==null || Dungeon.level instanceof LibraryLevel)return;
        Mechaspring spring=Mechaspring.find(h);if(spring!=null)spring.kill();
        loot(Dungeon.level,m.pos,.65f);

    }
    static void jumpDamage(Hero h,int cell,int level,boolean start){
        if(h.pointsInTalent(Talent.ROBOTO_JUMP)<(start?2:1))return;
        for(Char c:new ArrayList<>(Actor.chars()))if(c.isAlive()&&c.alignment==Char.Alignment.ENEMY&&Dungeon.level.distance(cell,c.pos)<=1)c.damage(2+level,h);
    }
    public static boolean reaches(Hero h,Char target){
        return Dungeon.level.distance(h.pos,target.pos)<=reach(h) &&
            new Ballistica(h.pos,target.pos,Ballistica.STOP_TARGET|Ballistica.STOP_SOLID).collisionPos==target.pos;
    }
    public static boolean blockUse(Hero h){
        if(!robot(h))return false;
        GLog.w(Messages.get(MechanicalClass.class,"restricted"));return true;
    }
    @Override public void onTalentUpgraded(Hero h,Talent t){
        if(!robot(h))return;
        int n=h.pointsInTalent(t);
        switch(t){
            case STEEL_HOOVES: giveParts(h,n==1?3:5);break;
            case CHOP_CABBAGE:
                if(n==1){MeleeWeapon w=Generator.randomWeapon(true);give(h,w!=null&&w.STRReq()<=h.STR()?w:new WornShortsword());}
                else give(h,new WeldingBadge());break;
            case BLACK_PANTHER:if(n==1)give(h,Generator.randomUsingDefaults(Generator.Category.RING));else giveParts(h,16);break;
            case SELF_HEALING:h.HP=n==1?Math.min(h.HT,h.HP+(h.HT+1)/2):h.HT;break;
            default:break;
        }
    }
    private void giveParts(Hero h,int n){for(int i=0;i<n;i++)give(h,RobotPart.make(Random.Int(4),1));}
    private void give(Hero h,Item i){if(i!=null&&!i.collect(h.belongings.backpack)&&Dungeon.level!=null)Dungeon.level.drop(i,h.pos).sprite.drop();}
    public static boolean slowFuse(){
        return Party.anyHero(h->tank(h)&&h.hasTalent(Talent.SLOW_TICKING));
    }
    public static float fuseRate(int cell){return Math.min(2f,.5f+.25f*Dungeon.level.distance(Party.nearestOrFirst(cell).pos,cell));}
    public static void blastTerrain(int center,int radius){
        Hero h=Party.one(o->tank(o)&&o.hasTalent(Talent.DESTRUCTION));
        if(h==null||!tank(h)||!h.hasTalent(Talent.DESTRUCTION))return;
        com.shatteredpixel.shatteredpixeldungeon.levels.Level level=Dungeon.level;
        for(int c=0;c<level.length();c++){
            if(!level.insideMap(c)||level.distance(c,center)>radius||level.getTransition(c)!=null)continue;
            int t=level.map[c];
            if(t==com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.DOOR||t==com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.OPEN_DOOR
                    ||t==com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.WATER
                    ||(h.pointsInTalent(Talent.DESTRUCTION)>=2&&!Dungeon.bossLevel()
                    &&level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel
                    &&t==com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.WALL&&Random.Float()<.20f)){
                com.shatteredpixel.shatteredpixeldungeon.levels.Level.set(c,com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.EMPTY,level);
                com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.updateMap(c);
            }
        }
        Dungeon.observe();
    }
    @Override public void itemActions(Hero h,Item item,ArrayList<String> actions){
        if(!robot(h))return;
        actions.removeAll(Arrays.asList("EQUIP","EAT","DRINK","READ","ZAP"));
        if(item instanceof Food && h.hasTalent(Talent.BURN))actions.add("BURN");
    }
    @Override public void itemExecute(Hero h,Item item,String action){
        if(!robot(h)||!"BURN".equals(action)||!(item instanceof Food)||!h.hasTalent(Talent.BURN)||!h.ready||!h.belongings.contains(item)||item.detach(h.belongings.backpack)==null)return;
        for(int cell=0;cell<Dungeon.level.length();cell++)if(Dungeon.level.distance(h.pos,cell)<=1&&!Dungeon.level.solid[cell])
            com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.add(com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob.seed(cell,4,RobotSteam.class));
        h.sprite.operate(h.pos);h.spendAndNext(1f);
    }
}
