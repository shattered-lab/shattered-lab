/*
 * Shattered Lab, content pack "Antiworld: archaeologist".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The numbers of the Archaeologist's well.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.archaeologist;

public final class ArchaeologistRules {

	private ArchaeologistRules(){}

	public static int capacity(boolean petrified, int bewitchment, int pool){
		return (petrified ? 32 : 8) + clamp(bewitchment, 4) + 2 * clamp(pool, 2);
	}

	//whether losing this much health makes the well burst
	public static boolean damageTriggers(boolean petrified, boolean perfected, int damage, int maxHP){
		return !petrified && damage > 0 && (perfected || 4L * damage >= maxHP);
	}

	//art of magic: how many of count effects stay in the well after a burst
	public static int retention(int count, int points){
		return points <= 0 ? 0 : count * (5 + 5 * Math.min(3, points)) / 100;
	}

	//percent
	public static int demonismChance(int points){
		return 10 * clamp(points, 2);
	}

	//percent, for steadfast rock and lazy computation
	public static int trialChance(int points){
		return 10 * clamp(points, 3);
	}

	private static int clamp(int n, int max){
		return Math.max(0, Math.min(max, n));
	}
}
