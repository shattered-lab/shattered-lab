/*
 * Shattered Lab. Tainted Rogue logic adapted from Antiworld Pixel Dungeon by artstrnv-code
 * (GPL-3.0-or-later), based on Shattered Pixel Dungeon.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.trogue;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.items.HackerGrimoire;
import com.shatteredpixel.shatteredpixeldungeon.hacks.items.LibraryCard;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.food.*;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** Saved form and first-hit state, independent of the currently enabled content packs. */
public final class RogueForm {
	private RogueForm(){}
	public static boolean rogue(Hero h){return h != null && h.heroClass == HeroClass.TAINTED_ROGUE;}
	public static boolean bloodied(Hero h){return rogue(h) && h.subClass == HeroSubClass.BLOODIED;}
	public static boolean possible(Hero h){return rogue(h) && h.subClass == HeroSubClass.POSSIBLE;}
	public static boolean rider(Hero h){return possible(h) && h.hasTalent(Talent.GHOST_RIDER);}
	public static boolean ghost(Char c){return c instanceof Hero && c.buff(Ghost.class) != null;}
	public static boolean invulnerable(Char c){return ghost(c) && !rider((Hero)c);}
	public static boolean canInteract(Hero h){return !ghost(h) || possible(h);}
	public static boolean canAttack(Hero h){return !ghost(h) || possible(h);}
	public static boolean canEat(Hero h){return !ghost(h) || rider(h);}
	public static boolean allowed(Hero h, Item i){return !ghost(h) || i instanceof PoundOfFlesh || i instanceof HackerGrimoire || i instanceof LibraryCard || rider(h) && i instanceof Food
			|| rogue(h) && (i instanceof KingsCrown || i instanceof ClassArmor && i.isEquipped(h) && h.armorAbility instanceof RogueCrown);}
	public static boolean negative(Hero h){
		for (Buff b : h.buffs()) if (b.type == Buff.buffType.NEGATIVE && !(b instanceof Hunger)) return true;
		return false;
	}
	public static void hungerCost(Hero h, int cost){if (ghost(h) && possible(h)) Buff.affect(h, Hunger.class).affectHunger(-cost, true);}
	public static float hungerFactor(Hero h){return possible(h) ? 1f + .25f*h.pointsInTalent(Talent.DEVOURER) : 1f;}
	public static float foodFactor(Hero h, Food f){
		int n = possible(h) ? h.pointsInTalent(Talent.MEAT_LOVER) : 0;
		return n > 0 && (f instanceof MysteryMeat || f instanceof ChargrilledMeat || f instanceof FrozenCarpaccio
				|| f instanceof StewedMeat || f instanceof MeatPie) ? 1.15f+.05f*n : 1f;
	}
	public static float evasion(Hero h){return ghost(h) && rider(h) ? 4f : 1f;}
	public static int ringBonus(Ring r){
		Hero h = Party.holder(r);
		int n = rogue(h) ? h.pointsInTalent(Talent.LORD_RINGS) : 0;
		return (n >= 1 && h.belongings.ring() == r) || (n >= 2 && r.isEquipped(h)) ? 1 : 0;
	}
	public static boolean quiet(Mob mob,Char c){
		if (!(c instanceof Hero) || !rogue((Hero)c)) return false;
		int n=((Hero)c).pointsInTalent(Talent.QUIET_STEPS);
		return n>0 && mob.distance(c)>(n==1?5:1);
	}
	public static int meatRoll(Hero hero){
		int n=possible(hero)?hero.pointsInTalent(Talent.MEAT_LOVER):0;
		return n>0&&Random.Float()<.10f*n?Random.Int(4):Random.Int(5);
	}
	public static void perkMeat(Hero hero,Food f){
		int n=possible(hero)?hero.pointsInTalent(Talent.MEAT_LOVER):0;
		if (n>0 && !(f instanceof FrozenCarpaccio) && foodFactor(hero,f)>1f && Random.Float()<.10f*n) FrozenCarpaccio.effect(hero);
	}
	public static boolean permanentFloorFood(){return Party.anyHero(RogueForm::rider) && Random.Float() < .35f;}
	public static void enter(Hero h, float turns, boolean forced){
		if (!forced && negative(h)) return;
		Ghost g = h.buff(Ghost.class);
		if (g == null){
			g = new Ghost();
			g.hp = h.HP;
			g.oldFlying = h.flying && h.buff(Levitation.class)==null;
			g.attachTo(h);
		}
		g.turns = turns;
		Physical physical = h.buff(Physical.class);
		if (physical != null) physical.detach();
		refresh(h);
	}
	public static boolean leave(Hero h){
		Ghost g = h.buff(Ghost.class);
		if (g == null) return true;
		if (Dungeon.level != null && (Dungeon.level.pit[h.pos] || Dungeon.level.solid[h.pos])) return false;
		g.detach();
		if (rogue(h)) Buff.affect(h, Physical.class).first = true;
		refresh(h);
		return true;
	}
	/** Almost nothing works as a ghost: says so, and how to get a body, instead of ignoring the player. */
	public static void refused(Hero h){
		if (!ghost(h)) return;
		PoundOfFlesh f = rogue(h) ? h.belongings.getItem(PoundOfFlesh.class) : null;
		GLog.only(h, GLog.WARNING + (f == null ? Messages.get(RogueForm.class,"refused")
				: Messages.get(RogueForm.class, f.charges() > 0 ? "refused_form" : "refused_wait", f.name())));
	}
	/** Coop: back on their feet, a ghost keeps the health it got instead of the 0 it fell with. */
	public static void revived(Hero h){
		Ghost g = h.buff(Ghost.class);
		if (g != null) g.hp = h.HP;
	}
	private static void refresh(Hero h){
		if (h.sprite instanceof HeroSprite && Party.isHero(h)) ((HeroSprite)h.sprite).setRogueFormTexture();
		if (Party.isHero(h) && Dungeon.level != null && h.sprite != null) Dungeon.observe();
	}
	public static String texture(Hero h){
		String winter = com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.christmas.XmasLook.texture(h);
		if (winter != null) return winter;
		return rogue(h) && ghost(h) ? RogueArt.GHOST : h.heroClass.spritesheet();
	}
	public static float spriteAlpha(Hero h){return ghost(h) ? (rogue(h)?1f:.4f) : (h.invisible>0?.4f:1f);}
	public static void maintain(Hero h){
		Ghost g = h.buff(Ghost.class);
		if (g != null){
			h.HP = Math.min(h.HP,g.hp);
			if (h.invisible == 0) h.invisible = 1;
			h.flying = true;
			if (!rogue(h) && g.turns <= 0) leave(h);
		}
	}
	public static void spend(Hero h, float time){
		if (time <= 0) return;
		Ghost g = h.buff(Ghost.class);
		if (g != null){
			maintain(h);
			if (g.turns > 0) g.turns = Math.max(0,g.turns-time);
			if (!rogue(h) && g.turns <= 0) leave(h);
		}
		Physical p = h.buff(Physical.class);
		if (p != null) p.turns = Math.min(5,p.turns+time);
		RogueCrown.MeatForm m = h.buff(RogueCrown.MeatForm.class);
		if (m != null && (m.turns -= time) <= 0){m.detach();enter(h,0,true);}
	}
	public static void afterDamage(Hero h,int dmg,Object src){
		Ghost g=h.buff(Ghost.class);
		if (g==null) return;
		// 4.0.2 clamps HP to zero, which would otherwise let a Bloodied ghost resist starvation.
		if (g.hp==0 && h.HP<=0 && dmg>0 && src instanceof Hunger){g.hp=-1;h.die(src);return;}
		g.hp=Math.min(g.hp,h.HP);
	}
	public static void finishAttack(Hero h){
		Physical p=rogue(h)?h.buff(Physical.class):null;
		if(p!=null) p.first=false;
		hungerCost(h,15);
	}
	public static boolean aliveAtZero(Hero h){Ghost g = h.buff(Ghost.class); return g != null && g.hp == 0;}
	public static boolean survives(Hero h, Object cause){
		if (cause instanceof Hunger){Ghost g=h.buff(Ghost.class); if (g != null) g.hp=-1; return false;}
		if (invulnerable(h)){
			//not left without health and without being dead: such a hero could never act again
			Ghost g = h.buff(Ghost.class);
			if (h.HP <= 0) h.HP = g.hp = 0;
			return true;
		}
		int n = bloodied(h) ? h.pointsInTalent(Talent.SELF_DESTRUCTION) : 0;
		if (n > 0 && Random.Float() < .10f*n){
			h.HP = 0;
			for (Buff b : h.buffs()) if (b.type == Buff.buffType.NEGATIVE && !(b instanceof Hunger)) b.detach();
			enter(h,0,true);
			return true;
		}
		return false;
	}
	public static float enchant(Char c){
		if (!(c instanceof Hero) || !rogue((Hero)c)) return 1f;
		Hero h=(Hero)c; Physical p=h.buff(Physical.class);
		return p!=null && p.first && h.pointsInTalent(Talent.CURSED_DAGGER)>=2 ? 2f : 1f;
	}
	public static void fear(Hero h, Char c){Buff.prolong(c,Terror.class,5f).object=h.id();}
	public static void recharge(Hero h){
		PoundOfFlesh f=h.belongings.getItem(PoundOfFlesh.class);
		if (f != null) f.directCharge(1);
	}
	public static void debuff(Char target, Buff buff){
		Hero h=Dungeon.hero();
		if (!rogue(h) || Dungeon.level==null || target.alignment!=Char.Alignment.ENEMY) return;
		int n=h.pointsInTalent(Talent.FRIGHTENING_CLOAK);
		if (n>0 && (buff instanceof Terror || n>=2 && (buff instanceof Weakness || buff instanceof Cripple
				|| buff instanceof Hex || buff instanceof Blindness)) && Random.Float()<.1f) recharge(h);
	}
	public static void materialized(Hero h){
		if (Dungeon.level==null) return;
		int n=h.pointsInTalent(Talent.DEMONIC_ENTITY), m=h.pointsInTalent(Talent.BLOOD_MAGIC);
		if (m>0) for (Char c : new ArrayList<>(Actor.chars())){
			if (c.alignment==Char.Alignment.ENEMY && Dungeon.level.distance(c.pos,h.pos)<=3 && Random.Float()<.05f+.05f*m) fear(h,c);
		}
		if (Random.Float()<.15f+.10f*n){
			ArrayList<Integer> cells=new ArrayList<>();
			for (int off : PathFinder.NEIGHBOURS8){
				int p=h.pos+off;
				if (Dungeon.level.insideMap(p) && Dungeon.level.passable[p] && Actor.findChar(p)==null) cells.add(p);
			}
			for (int i=0;i<(n>=3?2:1) && !cells.isEmpty();i++){
				Mob mob=Dungeon.level.createMob();
				if (mob==null) break;
				mob.pos=cells.remove(Random.Int(cells.size()));
				mob.state=mob.HUNTING; GameScene.add(mob); mob.beckon(h.pos);
				if (n>0){
					mob.EXP=Math.round(mob.EXP*1.5f);
					switch(Random.Int(4)){
						case 0: fear(h,mob); break;
						case 1: Buff.prolong(mob,Weakness.class,5); break;
						case 2: Buff.prolong(mob,Blindness.class,5); break;
						default: Buff.prolong(mob,Hex.class,5);
					}
				}
			}
		}
		if (Random.Float()<.02f) for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])){
			mob.beckon(h.pos);
			if (mob.alignment!=Char.Alignment.ALLY && Dungeon.level.heroFOV[mob.pos]) Buff.prolong(mob,Amok.class,5);
		}
	}
	public static final class Ghost extends Buff {
		private boolean oldFlying;
		private int hp;
		private float turns;
		{ type=buffType.NEUTRAL; }
		@Override public boolean attachTo(Char ch){
			if (!super.attachTo(ch)) return false;
			ch.invisible++; ch.flying=true;
			return true;
		}
		@Override public void detach(){
			target.invisible=Math.max(0,target.invisible-1);
			target.flying=oldFlying || target.buff(Levitation.class)!=null;
			super.detach();
		}
		@Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("oldFlying",oldFlying);b.put("hp",hp);b.put("turns",turns);}
		@Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);oldFlying=b.getBoolean("oldFlying");hp=b.getInt("hp");turns=b.getFloat("turns");}
	}
	public static final class Physical extends Buff {
		float turns;
		boolean first,dodge;
		{ type=buffType.NEUTRAL; }
		@Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("turns",turns);b.put("first",first);b.put("dodge",dodge);}
		@Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);turns=b.getFloat("turns");first=b.getBoolean("first");dodge=b.getBoolean("dodge");}
	}
}
