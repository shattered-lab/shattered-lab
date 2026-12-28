/* Shattered Lab. Adapted from Antiworld Pixel Dungeon by artstrnv-code
 * (GPL-3.0-or-later), based on Shattered Pixel Dungeon. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.trogue;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.SmokeScreen;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tainted.TaintedClass;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.RogueArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dagger;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.watabou.noosa.Image;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import java.util.ArrayList;
import java.util.Collections;

public class TaintedRogueClass extends TaintedClass {
	public static final int ICONS=10000;
	private final ContentPack pack;
	public TaintedRogueClass(ContentPack pack){this.pack=pack;}
	@Override public HeroClass cls(){return HeroClass.TAINTED_ROGUE;}
	@Override public HeroClass base(){return HeroClass.ROGUE;}
	@Override public ContentPack pack(){return pack;}
	@Override public int iconBase(){return ICONS;}
	@Override protected double expFactor(){return 1.15;}
	@Override public float stomach(Hero h){return RogueForm.hungerFactor(h);}
	@Override public void initHero(Hero h){
		// The fork gives this class cloth armor, but not the common food or identify knowledge.
		var cloth=h.belongings.armor;bareKit(h);h.belongings.armor=cloth;
		(h.belongings.weapon=new Dagger()).identify();
		PoundOfFlesh flesh=new PoundOfFlesh();flesh.identify();h.belongings.artifact=flesh;
		flesh.activate(h); Dungeon.hero().quickslot.setSlot(0,flesh);RogueForm.enter(h,0,true);
	}
	@Override public ArmorAbility[] armorAbilities(){return new ArmorAbility[]{new RogueCrown.BloodInVeins(),new RogueCrown.MeatSleep(),new RogueCrown.IcyWind()};}
	@Override public ClassArmor classArmor(){return new RogueArmor();}
	@Override public void classTalents(int tier,ArrayList<Talent> out){
		switch(tier){
			case 1: Collections.addAll(out,Talent.CURSED_DAGGER,Talent.THIEF_KNOWLEDGE,Talent.HIDING_SHADOWS,Talent.FRIGHTENING_CLOAK);break;
			case 2: Collections.addAll(out,Talent.SURPRISE_EFFECT,Talent.DIVE_SHADOWS,Talent.AEROSOLS,Talent.LORD_RINGS,Talent.QUIET_STEPS);break;
			default: break;
		}
	}
	@Override public void subclassTalents(HeroSubClass sub,ArrayList<Talent> out){
		if (sub==HeroSubClass.BLOODIED) Collections.addAll(out,Talent.BLOOD_MAGIC,Talent.DEMONIC_ENTITY,Talent.SELF_DESTRUCTION);
		if (sub==HeroSubClass.POSSIBLE) Collections.addAll(out,Talent.DEVOURER,Talent.MEAT_LOVER,Talent.GHOST_RIDER);
	}
	@Override public int heroicEnergyIcon(){return ICONS+15;}
	@Override public String spritesheet(){return RogueArt.HERO;}
	@Override public String avatar(){return RogueArt.DIR+"avatar.png";}
	@Override public String talentIcons(){return RogueArt.DIR+"talents.png";}
	@Override public String heroIcons(){return RogueArt.DIR+"icons.png";}
	@Override public Image icon(){return new Image(RogueArt.DIR+"emblem.png");}
	@Override public Image[] infoIcons(){return new Image[]{new ItemSprite(RogueArt.FLESH),new ItemSprite(RogueArt.LIQUEUR),new ItemSprite(RogueArt.YOUTH)};}
	@Override public void onClassSet(Hero h,boolean gained){
		if (gained) RogueForm.enter(h,0,true);
		else {
			RogueForm.Ghost g=h.buff(RogueForm.Ghost.class);if(g!=null)g.detach();
			RogueForm.Physical p=h.buff(RogueForm.Physical.class);if(p!=null)p.detach();
		}
	}
	@Override public int drRoll(Hero h,int dr){
		if (!is(h)) return dr;
		RogueForm.Physical p=h.buff(RogueForm.Physical.class);
		return Math.round(dr*.75f)+(p==null?0:h.pointsInTalent(Talent.HIDING_SHADOWS)*(int)p.turns);
	}
	@Override public int damageRoll(Hero h,KindOfWeapon w,int dmg){return is(h)?Math.round(dmg*.75f):dmg;}
	@Override public boolean dodgesAll(Hero h){RogueForm.Physical p=is(h)?h.buff(RogueForm.Physical.class):null;return p!=null&&p.dodge;}
	@Override public void onDodge(Hero h){RogueForm.Physical p=is(h)?h.buff(RogueForm.Physical.class):null;if(p!=null)p.dodge=false;}
	@Override public int attackProc(Hero h,Char victim,int damage){
		if (!is(h)) return damage;
		int n=h.pointsInTalent(Talent.SURPRISE_EFFECT);
		RogueForm.Physical p=h.buff(RogueForm.Physical.class);
		if (n>0 && victim instanceof Mob && ((Mob)victim).surprisedBy(h)){
			if (Random.Float()<.05f) RogueForm.fear(h,victim);
			if (n>=2 && p!=null) p.dodge=true;
		}
		if (p!=null && p.first){p.first=false;if(h.hasTalent(Talent.CURSED_DAGGER)) damage++;}
		return damage;
	}
	@Override public void onThrown(Hero h,Item i,Char enemy,int cell){
		int n=is(h)&&i instanceof Potion?h.pointsInTalent(Talent.AEROSOLS):0;
		if (n>0) RogueForm.recharge(h);
		if (n>1) for (int off:PathFinder.NEIGHBOURS9){
			int p=cell+off;
			if (p>=0&&p<Dungeon.level.length()&&!Dungeon.level.solid[p]) GameScene.add(Blob.seed(p,5,SmokeScreen.class));
		}
	}
	@Override public void onItemEquipped(Hero h,Item item){if(is(h)&&item instanceof Ring&&h.hasTalent(Talent.THIEF_KNOWLEDGE))item.identify();}
	@Override public void onItemCollected(Hero h,Item item){if(is(h)&&item instanceof Ring&&h.pointsInTalent(Talent.THIEF_KNOWLEDGE)>=2)item.identify();}
	@Override public int itemBoost(Hero h,Item item){return is(h)&&item instanceof Ring?RogueForm.ringBonus((Ring)item):0;}
}
