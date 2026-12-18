/*
 * Shattered Lab, content pack "Antiworld: bonus floors".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * BonusRules: the fork's numbers for its two bonus floors (BonusRegionRules), and its normal-mode counts.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus;

public final class BonusRules {

	private BonusRules(){}

	//monsters per floor (the fork's DifficultyAPI.count gives the base number in normal mode) and the
	//random chests beside the reward chests
	public static final int TANK_MOBS = 18, FLESH_MOBS = 24, EXTRA_CHESTS = 10;
	//the pulse of the Pulsating Place
	public static final int PULSE_INTERVAL = 12, GLOBAL_DAMAGE = 3, LOCAL_DAMAGE = 18, LOCAL_RADIUS = 2;
	//caustic slime, emotional damage
	public static final int SLIME_DURATION = 5, SLIME_DAMAGE = 2, MORAL_DECAY_TURNS = 8, MORAL_HIT_DENOMINATOR = 3;
	//the snail's trail (HardBestiaryRules.TRAIL_TURNS), its damage to the hero per turn
	public static final int TRAIL_TURNS = 3, TRAIL_DAMAGE = 2;

	//emotional damage on a descent: one HP per stack, never the last one
	public static int moralDamage( int hp, int stacks ){
		return Math.min( Math.max( 0, stacks ), Math.max( 0, hp - 1 ) );
	}

	//The fork's hard difficulty puts slimy snails in place of the snails of the Settling Tanks. This port has
	//no hard difficulty yet: the Antiworld "Hard mode" rule (antiworld_rules) is to switch this on.
	public static boolean hard(){
		return false;
	}
}
