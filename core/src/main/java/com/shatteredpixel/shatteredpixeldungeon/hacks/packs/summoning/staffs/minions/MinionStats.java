/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon:
 * the minion stats of the fork's Minion (actors/mobs/minions/Minion.java), shared here by the minions that
 * follow the hero (Minion, a DirectableAlly) and the ones that stay where they were summoned (StationaryMinion).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEvasion;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//what a staff gives its minion when it is summoned: damage, health (set on the mob), armor, rank,
//attunement cost, and the staff's enchantment, augment and strength requirement
public class MinionStats {

	public int minDamage = 0;
	public int maxDamage = 0;
	//armor: blocks 20% to 80% of this much damage, as in Summoning PD
	public int baseDefense = 0;
	//the staff's strength requirement: a weaker hero gives the minion less accuracy
	public int strength = 10;
	public float attunement = 1;
	//rank of the staff: 0, 1 or 2 (shown as I, II, III)
	public int lvl = 0;
	public Weapon.Enchantment enchantment;
	public Weapon.Augment augment = Weapon.Augment.NONE;
	public Minion.MinionClass minionClass = Minion.MinionClass.MELEE;

	private static final String MIN_DMG     = "min_damage";
	private static final String MAX_DMG     = "max_damage";
	private static final String DEFENSE     = "base_defense";
	private static final String STRENGTH    = "strength";
	private static final String ATTUNEMENT  = "attunement";
	private static final String LEVEL       = "rank";
	private static final String ENCHANTMENT = "enchantment";
	private static final String AUGMENT     = "augment";
	private static final String CLASS       = "minion_class";

	public void store(Bundle bundle){
		bundle.put(MIN_DMG, minDamage);
		bundle.put(MAX_DMG, maxDamage);
		bundle.put(DEFENSE, baseDefense);
		bundle.put(STRENGTH, strength);
		bundle.put(ATTUNEMENT, attunement);
		bundle.put(LEVEL, lvl);
		if (enchantment != null) bundle.put(ENCHANTMENT, enchantment);
		bundle.put(AUGMENT, augment);
		bundle.put(CLASS, minionClass);
	}

	public void restore(Bundle bundle){
		minDamage = bundle.getInt(MIN_DMG);
		maxDamage = bundle.getInt(MAX_DMG);
		baseDefense = bundle.getInt(DEFENSE);
		strength = bundle.getInt(STRENGTH);
		attunement = bundle.getFloat(ATTUNEMENT);
		lvl = bundle.getInt(LEVEL);
		enchantment = bundle.contains(ENCHANTMENT) ? (Weapon.Enchantment) bundle.get(ENCHANTMENT) : null;
		if (bundle.contains(AUGMENT)) augment = bundle.getEnum(AUGMENT, Weapon.Augment.class);
		if (bundle.contains(CLASS)) minionClass = bundle.getEnum(CLASS, Minion.MinionClass.class);
	}

	public int damageRoll(){
		return augment.damageFactor(Random.NormalIntRange(minDamage, maxDamage));
	}

	//armor after the augment: a damage augment makes a sturdier minion, a speed augment a frailer one
	public int armor(){
		return augment.damageFactor(baseDefense);
	}

	public int drRoll(){
		int def = armor();
		if (def <= 0) return 0;
		return Random.NormalIntRange(Math.round(def * 0.2f), Math.round(def * 0.8f));
	}

	//the hero's base accuracy, lowered by 1.5x for each point of strength the hero lacks for the staff
	public int attackSkill(Hero owner){
		if (owner == null) return 10;
		float acc = 9 + owner.lvl;
		int encumbrance = strength - owner.STR();
		if (encumbrance > 0) acc /= (float)Math.pow(1.5, encumbrance);
		return Math.max(1, Math.round(acc));
	}

	//the hero's base evasion with the ring of evasion; a speed augment gives more, a damage augment less
	public float evasion(Hero owner){
		if (owner == null) return 5;
		float eva = (4 + owner.lvl) * RingOfEvasion.evasionMultiplier(owner);
		return eva / augment.delayFactor(1f);
	}

	public float delayFactor(){
		return augment.delayFactor(1f);
	}

	//the staff's enchantment (or curse) on the minion's hits
	public int proc(Char attacker, Char defender, int damage){
		if (enchantment == null || attacker.buff(MagicImmune.class) != null) return damage;
		return enchantment.proc(carrier(), attacker, defender, damage);
	}

	private Carrier carrier;

	//enchantments read their power from a weapon: a stand-in of the staff's rank
	private Weapon carrier(){
		if (carrier == null) carrier = new Carrier();
		carrier.level(lvl);
		carrier.enchantment = enchantment;
		carrier.augment = augment;
		return carrier;
	}

	//a minion gets its own copy of the staff's enchantment: some enchantments keep counters
	public static Weapon.Enchantment copy(Weapon.Enchantment e){
		if (e == null) return null;
		Bundle b = new Bundle();
		b.put("e", e);
		return (Weapon.Enchantment) b.get("e");
	}

	public String name(String base){
		return enchantment != null ? enchantment.name(base) : base;
	}

	public static String rankNumeral(int lvl){
		switch (lvl){
			case 0: return "I";
			case 1: return "II";
			case 2: return "III";
			default: return Integer.toString(lvl + 1);
		}
	}

	//the stats paragraph of a minion's description
	public String describe(Mob self){
		String s = Messages.get(MinionStats.class, "stats",
				rankNumeral(lvl),
				Messages.get(Minion.class, "class_" + minionClass.name().toLowerCase()),
				augment.damageFactor(minDamage), augment.damageFactor(maxDamage),
				self.HP, self.HT,
				armor(),
				Messages.decimalFormat("#.##", attunement));
		if (enchantment != null){
			s += "\n\n" + Messages.get(Weapon.class, "enchanted", enchantment.name()) + " " + enchantment.desc();
		}
		return s;
	}

	//never saved, never in a bag: only hands the staff's rank and enchantment to Enchantment.proc
	public static class Carrier extends Weapon {
		@Override
		public String name(){
			return Messages.get(MinionStats.class, "carrier");
		}

		@Override
		public int STRReq(int lvl){
			return 10;
		}

		@Override
		public int min(int lvl){
			return 0;
		}

		@Override
		public int max(int lvl){
			return 0;
		}
	}
}
