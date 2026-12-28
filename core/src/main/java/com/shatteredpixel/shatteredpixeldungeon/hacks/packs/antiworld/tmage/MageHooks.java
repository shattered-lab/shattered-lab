package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tmage;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.*;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.*;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

public final class MageHooks {
    private MageHooks(){}
    public static boolean isMage(Hero h){return h!=null&&h.heroClass==HeroClass.TAINTED_MAGE;}
    public static boolean jeweler(Hero h){return isMage(h)&&h.subClass==HeroSubClass.JEWELER;}
    public static float snackTime(float base){
        Hero h=Dungeon.hero();if(!isMage(h))return base;
        int points=h.pointsInTalent(Talent.IMPROVED_SNACK);return points>=2?1f:Math.max(1f,base-points);
    }
    public static void cleanseSnack(Hero h){
        if(!isMage(h)||h.pointsInTalent(Talent.IMPROVED_SNACK)<2)return;
        java.util.ArrayList<Buff> negative=new java.util.ArrayList<>();
        for(Buff b:h.buffs())if(b.type==Buff.buffType.NEGATIVE&&!(b instanceof LostInventory))negative.add(b);
        if(!negative.isEmpty())Random.element(negative).detach();
    }
    public static void sandals(Artifact a,java.util.Set<Class<? extends com.shatteredpixel.shatteredpixeldungeon.plants.Plant.Seed>> types,
                               java.util.function.Consumer<Class<? extends com.shatteredpixel.shatteredpixeldungeon.plants.Plant.Seed>> select){
        java.util.ArrayList<Class<? extends com.shatteredpixel.shatteredpixeldungeon.plants.Plant.Seed>> seeds=new java.util.ArrayList<>(types);
        seeds.remove(com.shatteredpixel.shatteredpixeldungeon.plants.Rotberry.Seed.class);
        seeds.sort(java.util.Comparator.comparing(Class::getName));
        String[] names=seeds.stream().map(c->com.watabou.utils.Reflection.newInstance(c).name()).toArray(String[]::new);
        com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.show(new com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions(a.name(),Messages.get(a,"mode_prompt"),names){
            @Override protected void onSelect(int i){if(enhanced(a)&&i>=0&&i<seeds.size()&&!a.cursed){select.accept(seeds.get(i));Item.updateQuickslot();}}
        });
    }
    public static boolean recipeItem(Item i){
        return forbidden(Dungeon.hero(),i)||isMage(Dungeon.hero())&&(i instanceof com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items.AstronomersSnack||i instanceof com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket);
    }
    public static boolean primary(Artifact a){
        Hero h=Party.holder(a);
        return jeweler(h)&&h.belongings.artifact()==a&&h.pointsInTalent(Talent.ARTIFACT_POWER)>=3;
    }
    public static boolean forbidden(Hero h,Item i){return isMage(h)&&(i instanceof KindOfWeapon||i instanceof Armor);}
    public static boolean refuseEquip(Hero h,Item i){
        if(!forbidden(h,i))return false;
        GLog.w(Messages.get(SuperBrewer.class,"forbidden"));return true;
    }
    public static boolean wand(Hero h,Item i){return isMage(h)&&i instanceof Wand;}
    public static Item component(){
        switch(Random.Int(4)){
            case 0:return new ArcaneResin().quantity(Random.IntRange(2,4));
            case 1:return new LiquidMetal().quantity(Random.IntRange(4,8));
            case 2:return Generator.randomUsingDefaults(Generator.Category.SEED).quantity(2);
            default:return Generator.randomUsingDefaults(Generator.Category.STONE).quantity(2);
        }
    }
    public static Item substitute(Item i){return Party.allHeroes(h->wand(h,i))?component():i;}
    public static void afterGeneration(Level l){
        Hero h=Party.one(MageHooks::isMage);if(!isMage(h))return;
        boolean alone=Party.allHeroes(MageHooks::isMage); //somebody else can use the wands and the gear
        int potions=0;
        for(Heap heap:l.heaps.valueList()){
            boolean chest=heap.type==Heap.Type.CHEST||heap.type==Heap.Type.LOCKED_CHEST||heap.type==Heap.Type.CRYSTAL_CHEST;
            java.util.ListIterator<Item> it=heap.items.listIterator();
            while(it.hasNext()){
                Item i=it.next();
                if(alone&&(wand(h,i)||chest&&forbidden(h,i)))it.set(component());
                if(i instanceof Potion)potions+=i.quantity();
            }
        }
        float bonus=potions*TaintedMageRules.potionBonus(h.pointsInTalent(Talent.CONSTANT_SUPPLY));
        if(bonus<=0)return;
        int count=(int)bonus+(Random.Float()<bonus-(int)bonus?1:0);
        for(int i=0;i<count;i++){int cell=l.randomRespawnCell(h);if(cell>=0)l.drop(Generator.random(Generator.Category.POTION),cell);}
    }
    static void unstableBlood(Hero h,Char enemy){
        if(!isMage(h)||h.belongings.attackingWeapon()!=null||enemy==null||enemy==h||!enemy.isAlive()||enemy.alignment==h.alignment)return;
        switch(TaintedMageRules.bloodEffect(Random.Int(10))){
            case BURN:Buff.affect(enemy,Burning.class).reignite(enemy);break;
            case POISON:Buff.affect(enemy,Poison.class).set(3f);break;
            case CHILL:Buff.prolong(enemy,Chill.class,3f);break;
            default:break;
        }
    }
    static void give(Hero h,Item i){if(i!=null&&!i.collect(h.belongings.backpack)&&Dungeon.level!=null)Dungeon.level.drop(i,h.pos);}
    public static void artifactUsed(Hero h){
        if(!jeweler(h))return;
        if(h.hasTalent(Talent.ARTIFACT_POWER))Buff.prolong(h,Adrenaline.class,5f);
        Artifact source=Artifact.mageSource();
        float amount=TaintedMageRules.crossCharge(h.pointsInTalent(Talent.MANA_FROM_ARTIFACTS));
        if(amount<=0||!enhanced(source))return;
        java.util.ArrayList<Artifact> choices=h.belongings.getAllItems(Artifact.class);
        choices.removeIf(a->a==source||a.cursed||!a.isEquipped(h));
        if(!choices.isEmpty())Random.element(choices).mageCharge(amount);
    }
    public static boolean enhanced(Artifact a){Hero h=a==null?null:Party.holder(a);return jeweler(h)&&a.isEquipped(h);}
    public static boolean preserve(Artifact a){return enhanced(a)&&Random.Float()<.20f;}
    public static void chains(Artifact a, Hero h, Char enemy,int charge){
        if(preserve(a))Buff.affect(h,Barrier.class).incShield(3);
        if(primary(a)&&enemy!=null&&enemy.alignment==Char.Alignment.ENEMY)enemy.damage(Math.max(1,2*charge),a);
    }
    public static void horn(Artifact a,Hero h,int charges){
        if(enhanced(a))h.HP=Math.min(h.HT,h.HP+2*charges);
        if(primary(a))for(Buff b:h.buffs())if(b.type==Buff.buffType.NEGATIVE&&b instanceof FlavourBuff)((FlavourBuff)b).mageShorten(.8f);
    }
    public static void key(Artifact a){
        if(Dungeon.branch!=0||!preserve(a))return;
        com.shatteredpixel.shatteredpixeldungeon.items.keys.Key k;
        switch(Random.Int(3)){
            case 0:k=new com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey(Dungeon.depth);break;
            case 1:k=new com.shatteredpixel.shatteredpixeldungeon.items.keys.GoldenKey(Dungeon.depth);break;
            default:k=new com.shatteredpixel.shatteredpixeldungeon.items.keys.CrystalKey(Dungeon.depth);break;
        }
        com.shatteredpixel.shatteredpixeldungeon.journal.Notes.add(k);
    }
    public static float theft(Artifact a,Hero h){
        return enhanced(a)?com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfWealth.dropChanceMultiplier(h):1f;
    }
    public static int virtualLevel(Artifact a){
        Hero h=Party.holder(a);
        return jeweler(h)&&a.isEquipped(h)&&h.pointsInTalent(Talent.POWER_FROM_ARTIFACT)>=3?1:0;
    }
    public static float recharge(Char target){
        if(!Party.isHero(target)||!jeweler((Hero)target))return 1f;
        return TaintedMageRules.recharge(((Hero)target).belongings.getAllItems(Artifact.class).size(),((Hero)target).pointsInTalent(Talent.POWER_FROM_ARTIFACT));
    }
    public static int potionCost(Hero h,Recipe recipe,java.util.ArrayList<Item> ingredients){
        int cost=recipe.cost(ingredients);
        return isMage(h)&&h.pointsInTalent(Talent.MAGIC_SMOLDER)>=2&&recipe.sampleOutput(ingredients) instanceof Potion?Math.max(0,cost-1):cost;
    }
    public static void crafted(Hero h,int cost){
        if(isMage(h)&&h.hasTalent(Talent.RESIN_BREWING)&&Random.Float()<TaintedMageRules.resinChance(cost))give(h,new ArcaneResin());
    }
}
