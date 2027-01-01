package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tmage;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tainted.TaintedClass;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;
import java.util.*;

public final class MageClass extends TaintedClass {
    private final ContentPack pack;
    MageClass(ContentPack pack){this.pack=pack;}
    @Override public ContentPack pack(){return pack;}
    @Override public HeroClass cls(){return HeroClass.TAINTED_MAGE;}
    @Override public HeroClass base(){return HeroClass.MAGE;}
    @Override public int iconBase(){return 9000;}
    @Override protected double expFactor(){return 1.15;}
    @Override public int heroicEnergyIcon(){return 9000;}
    @Override public String spritesheet(){return MageSheet.DIR+"tainted_mage.png";}
    //he wears no armor: his crown ability shows as the class armor
    @Override public int costume(Hero h){return h.armorAbility!=null?6:-1;}
    @Override public String avatar(){return MageSheet.DIR+"avatar.png";}
    @Override public String talentIcons(){return MageSheet.DIR+"talent_icons.png";}
    @Override public String heroIcons(){return MageSheet.DIR+"hero_icons.png";}
    @Override public Image icon(){return new Image(MageSheet.DIR+"emblem.png");}
    @Override public Image tabIcon(){return new ItemSprite(MageSheet.BREWER,null);}
    @Override public Image[] infoIcons(){return new Image[]{tabIcon(),new ItemSprite(MageSheet.GUN,null)};}
    @Override public com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility[] armorAbilities(){return new com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility[]{new MageCrown.VespeneSource(),new MageCrown.DemonSlaying(),new MageCrown.ShadowTablet()};}
    @Override public com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor classArmor(){return null;}
    @Override public void initHero(Hero h){
        bareKit(h);
        for(Class<?> c:Generator.Category.POTION.classes)((Potion)Reflection.newInstance(c)).setKnown();
        for(Class<?> c:Generator.Category.SCROLL.classes)((Scroll)Reflection.newInstance(c)).setKnown();
        SuperBrewer brewer=new SuperBrewer();brewer.identify();
        MageSlots.initialize(h,brewer);Dungeon.hero().quickslot.setSlot(0,brewer);
        Food food=new Food();if(!Challenges.isItemBlocked(food))MageHooks.give(h,food);
        for(int i=0;i<3;i++){Item potion=Generator.randomUsingDefaults(Generator.Category.POTION);if(!Challenges.isItemBlocked(potion))MageHooks.give(h,potion);}
        MageHooks.give(h,Generator.randomUsingDefaults(Generator.Category.SCROLL));
        MageHooks.give(h,Reflection.newInstance(Random.element(ExoticScroll.regToExo.values())));
        Ring starter=(Ring)Generator.randomUsingDefaults(Generator.Category.RING);
        starter.level(0);starter.cursed=false;starter.identify();
        h.belongings.ring=starter;starter.activate(h);h.updateHT(true);
    }
    @Override public void classTalents(int tier,ArrayList<Talent> out){
        if(tier==1)Collections.addAll(out,Talent.MAGIC_BLOOD,Talent.MAGIC_LUNCH,Talent.CONSTANT_SUPPLY);
        if(tier==2)Collections.addAll(out,Talent.IMPROVED_SNACK,Talent.MIRACLE_SPELLS,Talent.MAGIC_SMOLDER,Talent.RESIN_BREWING,Talent.LIQUID_CHARGES);
    }
    @Override public void subclassTalents(HeroSubClass sub,ArrayList<Talent> out){
        if(sub==HeroSubClass.JEWELER)Collections.addAll(out,Talent.MANA_FROM_ARTIFACTS,Talent.ARTIFACT_POWER,Talent.POWER_FROM_ARTIFACT);
        if(sub==HeroSubClass.ALCHEMIST)Collections.addAll(out,Talent.ALCHEMICAL_TRIAD,Talent.DEADLY_POTIONS,Talent.GAS_WORKER);
    }
    @Override public float accuracy(Hero h,Char target,float acc){return is(h)?acc*TaintedMageRules.ACCURACY:acc;}
    @Override public float speed(Hero h,float speed){return is(h)?speed*TaintedMageRules.MOVE_SPEED:speed;}
    @Override public float attackSpeed(Hero h){return is(h)?TaintedMageRules.ATTACK_SPEED:1f;}
    @Override public int attackProc(Hero h,Char target,int damage){MageHooks.unstableBlood(h,target);return damage;}
    @Override public int damageRoll(Hero h,KindOfWeapon w,int damage){
        if(!is(h))return damage;
        if(h.buff(MageCrown.ShadowBlade.class)!=null)damage+=5+Math.max(1,h.lvl);
        if(!MageHooks.jeweler(h))return damage;
        int count=0;for(Artifact i:h.belongings.getAllItems(Artifact.class))if(!(i instanceof SuperBrewer)&&i.isEquipped(h))count++;
        return Math.round(damage*TaintedMageRules.damage(count,h.pointsInTalent(Talent.POWER_FROM_ARTIFACT)));
    }
    @Override public float lootFactor(Hero h,com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob mob){return is(h)&&h.buff(MageCrown.ShadowBlade.class)!=null?1.5f:1f;}
    @Override public void onSpend(Hero h,float time){
        MageSlots s=MageSlots.state(h);if(s!=null&&Dungeon.level!=null)s.turn(time);
    }
    @Override public void onTalentUpgraded(Hero h,Talent t){
        if(!is(h))return;
        AlchemistGunAPI.talentUpgraded(h,t);
        if(t==Talent.MAGIC_SMOLDER&&h.pointsInTalent(t)==1)MageHooks.give(h,new TrinketCatalyst());
        if(t==Talent.ARTIFACT_POWER&&h.pointsInTalent(t)>=2){
            Artifact a=Generator.randomArtifact();if(a!=null){a.cursed=false;MageHooks.give(h,a.identify());}
        }
    }
}
