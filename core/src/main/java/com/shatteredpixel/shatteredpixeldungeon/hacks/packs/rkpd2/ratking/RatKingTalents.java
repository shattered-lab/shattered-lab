/*
 * Shattered Lab, content pack "RKPD2: Rat King".
 * Ported from Rat King Pixel Dungeon (rkpd2) by Zrp200 (GPLv3), based on Shattered Pixel Dungeon by Evan
 * Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The Rat King's merged talents. Each stands for talents of the first four classes (tiers 1 and 2) or of one of
 * their subclasses (the King's tier 3), as in rkpd2. rkpd2 edited every effect in the game to ask for both
 * talents; here the game's own effects run unchanged and Hero.pointsInTalent asks this table: a Rat King has, in
 * a talent he doesn't own, the points the table gives for his points in the merged talent. The table holds
 * rkpd2's strength: where rkpd2 made an effect weaker per point than the game's talent, the Rat King gets fewer
 * points in it. Every other hero gets 0 here after one comparison and draws no random number.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rkpd2.ratking;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;

public class RatKingTalents {

	public static int extraStars(Hero hero, int tier){
		return tier == 3 && hero.heroClass == HeroClass.RAT_KING ? 4 : 0;
	}

	public static void refreshBarkskin(Hero hero){
		if (hero.heroClass == HeroClass.RAT_KING && hero.hasTalent(Talent.RK_WARDEN)
				&& Dungeon.level.map[hero.pos] == Terrain.FURROWED_GRASS){
			Barkskin.conditionallyAppend(hero, hero.lvl * hero.pointsInTalent(Talent.RK_WARDEN) / 2, 1);
		}
	}

	public static void restoreShield(Hero hero, float fraction){
		BrokenSeal.WarriorShield shield = hero.buff(BrokenSeal.WarriorShield.class);
		if (shield != null) shield.setShield(Math.round(shield.maxShield() * fraction));
	}

	public static void comboShield(Hero hero){
		restoreShield(hero, hero.pointsInTalent(Talent.RK_GLADIATOR) / 3f);
	}

	public static float sniperBonus(Hero hero, int level, int tier){
		return level * tier * hero.pointsInTalent(Talent.RK_SNIPER) * 0.025f;
	}


	private static class Alias {
		final Talent rk;
		//points in the game's talent for 1, 2, 3 points in the merged one
		final int[] points;

		Alias(Talent rk, int[] points){
			this.rk = rk;
			this.points = points;
		}
	}

	private static final EnumMap<Talent, Alias> BY_TALENT = new EnumMap<>(Talent.class);
	private static final EnumMap<Talent, List<Talent>> BY_MERGED = new EnumMap<>(Talent.class);

	//talent stands for rk: with n points in rk the hero has points[n-1] in talent
	private static void alias(Talent rk, Talent talent, int... points){
		BY_TALENT.put(talent, new Alias(rk, points));
		List<Talent> list = BY_MERGED.get(rk);
		if (list == null) BY_MERGED.put(rk, list = new ArrayList<>());
		list.add(talent);
	}

	private static final int[] SAME2 = {1, 2};
	private static final int[] SAME3 = {1, 2, 3};

	static {
		//---- tier 1 (2 points each)
		alias(Talent.ROYAL_PRIVILEGE, Talent.HEARTY_MEAL, SAME2);
		alias(Talent.ROYAL_PRIVILEGE, Talent.EMPOWERING_MEAL, SAME2);
		alias(Talent.ROYAL_PRIVILEGE, Talent.CACHED_RATIONS, SAME2);
		alias(Talent.ROYAL_PRIVILEGE, Talent.NATURES_BOUNTY, SAME2);

		alias(Talent.ROYAL_INTUITION, Talent.VETERANS_INTUITION, SAME2);
		alias(Talent.ROYAL_INTUITION, Talent.SCHOLARS_INTUITION, SAME2);
		alias(Talent.ROYAL_INTUITION, Talent.THIEFS_INTUITION, SAME2);
		alias(Talent.ROYAL_INTUITION, Talent.SURVIVALISTS_INTUITION, SAME2);

		alias(Talent.KINGS_WISDOM, Talent.PROVOKED_ANGER, SAME2);
		alias(Talent.KINGS_WISDOM, Talent.LINGERING_MAGIC, SAME2);
		alias(Talent.KINGS_WISDOM, Talent.SUCKER_PUNCH, SAME2);
		alias(Talent.KINGS_WISDOM, Talent.FOLLOWUP_STRIKE, SAME2);

		alias(Talent.NOBLE_CAUSE, Talent.IRON_WILL, SAME2);
		alias(Talent.NOBLE_CAUSE, Talent.BACKUP_BARRIER, SAME2);
		alias(Talent.NOBLE_CAUSE, Talent.PROTECTIVE_SHADOWS, SAME2);
		alias(Talent.NOBLE_CAUSE, Talent.NATURES_AID, SAME2);

		//---- tier 2 (2 points each)
		alias(Talent.ROYAL_MEAL, Talent.IRON_STOMACH, SAME2);
		alias(Talent.ROYAL_MEAL, Talent.ENERGIZING_MEAL, SAME2);
		alias(Talent.ROYAL_MEAL, Talent.MYSTICAL_MEAL, SAME2);
		alias(Talent.ROYAL_MEAL, Talent.INVIGORATING_MEAL, SAME2);

		alias(Talent.RESTORATION, Talent.LIQUID_WILLPOWER, SAME2);
		alias(Talent.RESTORATION, Talent.INSCRIBED_POWER, SAME2);
		alias(Talent.RESTORATION, Talent.INSCRIBED_STEALTH, SAME2);
		alias(Talent.RESTORATION, Talent.LIQUID_NATURE, SAME2);
		alias(Talent.RESTORATION, Talent.SHIELD_BATTERY, SAME2);

		alias(Talent.POWER_WITHIN, Talent.RUNIC_TRANSFERENCE, SAME2);
		alias(Talent.POWER_WITHIN, Talent.WAND_PRESERVATION, SAME2);
		alias(Talent.POWER_WITHIN, Talent.ROGUES_FORESIGHT, SAME2);
		alias(Talent.POWER_WITHIN, Talent.REJUVENATING_STEPS, SAME2);

		alias(Talent.KINGS_VISION, Talent.IMPROVISED_PROJECTILES, SAME2);
		alias(Talent.KINGS_VISION, Talent.ARCANE_VISION, SAME2);
		alias(Talent.KINGS_VISION, Talent.WIDE_SEARCH, SAME2);
		alias(Talent.KINGS_VISION, Talent.HEIGHTENED_SENSES, SAME2);

		alias(Talent.PURSUIT, Talent.DURABLE_PROJECTILES, SAME2);
		alias(Talent.PURSUIT, Talent.SILENT_STEPS, SAME2);
		alias(Talent.PURSUIT, Talent.LETHAL_MOMENTUM, SAME2);

		//---- the King's tier 3 (3 points each), one per subclass, with its class's tier 3 talents
		alias(Talent.RK_BERSERKER, Talent.ENDLESS_RAGE, SAME3);
		alias(Talent.RK_BERSERKER, Talent.DEATHLESS_FURY, SAME3);
		alias(Talent.RK_BERSERKER, Talent.ENRAGED_CATALYST, SAME3);
		alias(Talent.RK_BERSERKER, Talent.HOLD_FAST, SAME3);
		alias(Talent.RK_BERSERKER, Talent.STRONGMAN, SAME3);

		alias(Talent.RK_GLADIATOR, Talent.CLEAVE, 0, 1, 2); //rkpd2: 15/30/45 turns of combo after a kill, the game: 15 at no points, then 30/45/60
		alias(Talent.RK_GLADIATOR, Talent.LETHAL_DEFENSE, SAME3);
		alias(Talent.RK_GLADIATOR, Talent.ENHANCED_COMBO, SAME3);

		alias(Talent.RK_BATTLEMAGE, Talent.EMPOWERED_STRIKE, SAME3);
		alias(Talent.RK_BATTLEMAGE, Talent.MYSTICAL_CHARGE, SAME3);
		alias(Talent.RK_BATTLEMAGE, Talent.EXCESS_CHARGE, SAME3);
		alias(Talent.RK_BATTLEMAGE, Talent.DESPERATE_POWER, SAME3);

		alias(Talent.RK_WARLOCK, Talent.SOUL_EATER, SAME3);
		alias(Talent.RK_WARLOCK, Talent.SOUL_SIPHON, SAME3);
		alias(Talent.RK_WARLOCK, Talent.NECROMANCERS_MINIONS, SAME3);
		alias(Talent.RK_WARLOCK, Talent.ALLY_WARP, SAME3);

		alias(Talent.RK_ASSASSIN, Talent.ENHANCED_LETHALITY, SAME3);
		alias(Talent.RK_ASSASSIN, Talent.ASSASSINS_REACH, SAME3);
		alias(Talent.RK_ASSASSIN, Talent.BOUNTY_HUNTER, SAME3);
		alias(Talent.RK_ASSASSIN, Talent.ENHANCED_RINGS, SAME3);

		alias(Talent.RK_FREERUNNER, Talent.EVASIVE_ARMOR, SAME3);
		alias(Talent.RK_FREERUNNER, Talent.PROJECTILE_MOMENTUM, SAME3);
		alias(Talent.RK_FREERUNNER, Talent.SPEEDY_STEALTH, SAME3);
		alias(Talent.RK_FREERUNNER, Talent.LIGHT_CLOAK, SAME3);

		alias(Talent.RK_SNIPER, Talent.FARSIGHT, SAME3);
		alias(Talent.RK_SNIPER, Talent.SHARED_ENCHANTMENT, SAME3);
		alias(Talent.RK_SNIPER, Talent.SHARED_UPGRADES, SAME3);
		alias(Talent.RK_SNIPER, Talent.POINT_BLANK, SAME3);

		alias(Talent.RK_WARDEN, Talent.DURABLE_TIPS, SAME3);
		alias(Talent.RK_WARDEN, Talent.BARKSKIN, SAME3);
		alias(Talent.RK_WARDEN, Talent.SHIELDING_DEW, SAME3);
		alias(Talent.RK_WARDEN, Talent.SEER_SHOT, SAME3);
	}

	//Hero.pointsInTalent, for a talent the hero doesn't have: the points a Rat King has in it through his
	//merged talent or tracked OmniAbility summons, 0 for everyone else
	public static int points(Hero hero, Talent talent){
		if (hero.heroClass != HeroClass.RAT_KING) return 0;
		Alias a = BY_TALENT.get(talent);
		if (a != null){
			int rk = hero.pointsInTalent(a.rk);
			if (rk > 0) return Math.min(talent.maxPoints(), a.points[Math.min(rk, a.points.length) - 1]);
		}
		Integer omni = OmniAbility.findTalent(hero, talent);
		return omni != null ? omni : 0;
	}

	//the game's talents a merged talent stands for (empty for any other talent)
	public static List<Talent> standsFor(Talent merged){
		List<Talent> list = BY_MERGED.get(merged);
		return list == null ? Collections.<Talent>emptyList() : Collections.unmodifiableList(list);
	}

	//the merged talent standing for a game's talent, or null
	public static Talent mergedFor(Talent talent){
		Alias a = BY_TALENT.get(talent);
		return a == null ? null : a.rk;
	}
}
