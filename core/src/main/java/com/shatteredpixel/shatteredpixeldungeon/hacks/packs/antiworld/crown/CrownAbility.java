/*
 * Shattered Lab, Antiworld tainted heroes (packs antiworld_tainted_*).
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 *
 * Base of the tainted heroes' crown abilities (the fork's CrownAbility package, shared by all six heroes).
 * They give no tier 4 talents (the fork: "Tier IV is a later update"), cost a fixed charge, and end with
 * one turn spent. Each hero's own abilities live in its pack; texts of this class (prompt, invalid) are in
 * the bundle of the first tainted hero, antiworld_tainted_warrior.
 *
 * Attack boosts of crown buffs (the warrior's heavenly chains, the mage's shadow blade) go through
 * attackFactor, called from AntiworldItems.attackFactor (Char.attack).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.crown;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public abstract class CrownAbility extends ArmorAbility {

	private final int icon;
	private final boolean aimed;

	//cost in armor charge, the icon (a hero icon number), and whether the ability asks for a cell
	protected CrownAbility(int cost, int icon, boolean aimed){
		baseChargeUse = cost;
		this.icon = icon;
		this.aimed = aimed;
	}

	@Override
	public int icon(){
		return icon;
	}

	@Override
	public Talent[] talents(){
		return new Talent[0];
	}

	@Override
	public String targetingPrompt(){
		return aimed ? Messages.get(CrownAbility.class, "prompt") : null;
	}

	//takes the cost from the worn class armor; false if it can't be paid
	protected final boolean pay(ClassArmor armor, Hero h){
		float cost = chargeUse(h);
		if (armor == null || !armor.isEquipped(h) || armor.charge < cost) return false;
		armor.charge -= cost;
		Item.updateQuickslot();
		return true;
	}

	protected static void finish(Hero h){
		Invisibility.dispel();
		h.spendAndNext(Actor.TICK);
	}

	protected static void invalid(){
		GLog.w(Messages.get(CrownAbility.class, "invalid"));
	}

	protected static boolean visible(Hero h, int p){
		return h.fieldOfView != null && p >= 0 && p < h.fieldOfView.length && h.fieldOfView[p];
	}

	//a buff of a crown ability that multiplies its owner's attack damage
	public interface AttackBoost {
		float attackFactor();
	}

	//Char.attack (through AntiworldItems.attackFactor): the crown buffs' damage multipliers; 1 for anyone
	//without them, drawing no random numbers
	public static float attackFactor(Char c){
		float f = 1f;
		if (!(c instanceof Hero)) return f;
		for (Buff b : c.buffs()){
			if (b instanceof AttackBoost) f *= ((AttackBoost) b).attackFactor();
		}
		return f;
	}
}
