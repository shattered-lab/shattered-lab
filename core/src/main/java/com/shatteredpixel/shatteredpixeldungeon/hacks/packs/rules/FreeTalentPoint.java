/*
 * Shattered Lab
 * Mod rule from Rat King Pixel Dungeon (Zrp200, GPLv3): "shifted" talent points, as a simple rule. Each talent
 * of a list of 26 simple ones (tier 1 and 2 talents whose effect only grows with points: the meal talents, Provoked
 * Anger, Iron Stomach, Lethal Momentum, Improvised Projectiles, Lingering Magic, Arcane Vision, Silent Steps,
 * Wide Search, Sucker Punch, Nature's Bounty, Rejuvenating Steps, Heightened Senses, Durable Projectiles,
 * Weapon Recharging, Lethal Haste, Swift Equip, Patient Strike, Satiated Spells and the rest, see LIST) works
 * as if it had one more point than the hero put in it, never above its maximum, so it is active already
 * at 0 points. Only talents the hero can have are affected. The talent window shows the points actually spent.
 * The fork also retuned each talent for the shift; here the numbers of the game's own talents are used.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;

import java.util.EnumSet;

public class FreeTalentPoint extends ModRule {

	public static final String ID = "rkpd2_free_talent_point";

	public static final EnumSet<Talent> LIST = EnumSet.of(
			Talent.HEARTY_MEAL, Talent.PROVOKED_ANGER, Talent.IRON_STOMACH, Talent.LETHAL_MOMENTUM, Talent.IMPROVISED_PROJECTILES,
			Talent.EMPOWERING_MEAL, Talent.LINGERING_MAGIC, Talent.ENERGIZING_MEAL, Talent.ARCANE_VISION,
			Talent.MYSTICAL_MEAL, Talent.SILENT_STEPS, Talent.WIDE_SEARCH, Talent.SUCKER_PUNCH,
			Talent.NATURES_BOUNTY, Talent.INVIGORATING_MEAL, Talent.REJUVENATING_STEPS, Talent.HEIGHTENED_SENSES, Talent.DURABLE_PROJECTILES,
			Talent.STRENGTHENING_MEAL, Talent.FOCUSED_MEAL, Talent.WEAPON_RECHARGING, Talent.LETHAL_HASTE, Talent.SWIFT_EQUIP, Talent.PATIENT_STRIKE,
			Talent.SATIATED_SPELLS, Talent.ENLIGHTENING_MEAL);

	@Override
	public String id(){
		return ID;
	}

	@Override
	public String[] conflicts(){
		return new String[0];
	}

	//Hero.pointsInTalent: the points a talent works with
	public static int points(Talent talent, int spent){
		if (spent >= talent.maxPoints() || !LIST.contains(talent) || !ModRules.on(ID)) return spent;
		return spent + 1;
	}
}
