/*
 * Shattered Lab
 * Cheat toggles. Stored as an invisible hero buff, so they are saved with the run.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Bundle;

public class HackCheats extends Buff {

	{
		revivePersists = true;
	}

	public boolean god;
	public boolean oneShot;
	public boolean noHunger;
	public boolean revealMap;
	public boolean infCharges;
	public boolean infTalents;
	//whether cheats were used in the run (for the rankings mark)
	public boolean used;

	//every hero has their own switches, set in their own grimoire
	public static HackCheats of(Char hero){
		return hero instanceof Hero ? hero.buff(HackCheats.class) : null;
	}

	public static HackCheats get(){
		return of(Dungeon.hero());
	}

	public static HackCheats getOrCreate(){
		HackCheats c = get();
		if (c == null && Dungeon.hero() != null) c = Buff.affect(Dungeon.hero(), HackCheats.class);
		return c;
	}

	public static boolean god(Char hero){        HackCheats c = of(hero); return c != null && c.god; }
	public static boolean oneShot(Char hero){    HackCheats c = of(hero); return c != null && c.oneShot; }
	public static boolean noHunger(Char hero){   HackCheats c = of(hero); return c != null && c.noHunger; }
	public static boolean infCharges(Char hero){ HackCheats c = of(hero); return c != null && c.infCharges; }
	public static boolean infTalents(Char hero){ HackCheats c = of(hero); return c != null && c.infTalents; }

	public static boolean god(){        return god(Dungeon.hero()); }
	public static boolean oneShot(){    return oneShot(Dungeon.hero()); }
	public static boolean noHunger(){   return noHunger(Dungeon.hero()); }
	public static boolean infTalents(){ return infTalents(Dungeon.hero()); }

	//the map and the rankings mark belong to the whole party
	public static boolean revealMap(){  return Party.anyHero(h -> of(h) != null && of(h).revealMap); }
	public static boolean used(){       return Party.anyHero(h -> of(h) != null && of(h).used); }

	public static void markUsed(){
		HackCheats c = getOrCreate();
		if (c != null) c.used = true;
	}

	//damage with cheats applied: called from Char.damage
	public static int modifyDamage(Char target, int dmg, Object src){
		if (Party.isHero(target)) return god(target) ? 0 : dmg;
		if (target.alignment != Char.Alignment.ALLY && fromHero(src) && oneShot(culprit(src))) {
			return Math.max(dmg, target.HP + target.shielding());
		}
		return dmg;
	}

	private static boolean fromHero(Object src){
		if (src == null) return false;
		if (Party.isHero(src) || src instanceof Item) return true;
		return src.getClass().getName().contains(".actors.hero.");
	}

	private static Hero culprit(Object src){
		Hero hero = Party.sourceHero(src);
		return hero != null ? hero : Dungeon.hero();
	}

	//whole floor map revealed
	public static void reveal(Level level){
		if (level == null) return;
		for (int i = 0; i < level.length(); i++){
			if (level.discoverable[i]) level.mapped[i] = true;
		}
	}

	public static void onLevelSwitch(Level level){
		for (Hero h : Party.heroes) HackSafety.restoreWandCharging(h);
		if (revealMap()) reveal(level);
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush.onLevelSwitch(level);
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedHooks.onLevelSwitch(level);
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel.onLevelSwitch(level);
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus.AntiworldBonus.onLevelSwitch(level);
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.thuntress.Colony.arrive(level);
	}

	@Override
	public boolean act() {
		if (infCharges && target instanceof Hero){
			refill((Hero) target);
		}
		spend(TICK);
		return true;
	}

	public static void refill(Hero hero){
		for (Item item : hero.belongings){
			if (item instanceof Wand){
				Wand w = (Wand) item;
				if (w.curCharges < w.maxCharges){
					w.curCharges = w.maxCharges;
					Item.updateQuickslot();
				}
			} else if (item instanceof MagesStaff){
				((MagesStaff) item).gainCharge(100f);
			} else if (item instanceof Artifact){
				((Artifact) item).shdFillCharge();
			} else if (item instanceof ClassArmor){
				((ClassArmor) item).charge = 100;
			}
		}
		MeleeWeapon.Charger charger = hero.buff(MeleeWeapon.Charger.class);
		if (charger != null && charger.charges < charger.chargeCap()){
			charger.charges = charger.chargeCap();
		}
	}

	public void applyReveal(){
		if (revealMap && Dungeon.level != null){
			reveal(Dungeon.level);
			GameScene.updateFog();
		}
	}

	private static final String GOD = "god", ONESHOT = "oneshot", HUNGER = "nohunger",
			MAP = "revealmap", CHARGES = "infcharges", TALENTS = "inftalents", USED = "used";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(GOD, god);
		bundle.put(ONESHOT, oneShot);
		bundle.put(HUNGER, noHunger);
		bundle.put(MAP, revealMap);
		bundle.put(CHARGES, infCharges);
		bundle.put(TALENTS, infTalents);
		bundle.put(USED, used);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		god = bundle.getBoolean(GOD);
		oneShot = bundle.getBoolean(ONESHOT);
		noHunger = bundle.getBoolean(HUNGER);
		revealMap = bundle.getBoolean(MAP);
		infCharges = bundle.getBoolean(CHARGES);
		infTalents = bundle.getBoolean(TALENTS);
		used = bundle.getBoolean(USED);
	}
}
