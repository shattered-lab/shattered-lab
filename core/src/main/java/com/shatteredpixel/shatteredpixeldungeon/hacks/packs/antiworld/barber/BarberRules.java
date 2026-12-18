/*
 * Shattered Lab, content pack "Antiworld: Barber Catacombs".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * BarberRules: the Barber's numbers (the fork's BarberRules), with no phases: everything moves smoothly with his
 * health. 600 HP; a thrown knife is marked two turns ahead. His lines come in three groups by how many times the
 * player has met him: the first meeting (2 greetings, 13 lines), the 2nd to 5th (1 and 6), later ones (1 and 6).
 * A line is due every third turn of the fight, or sooner as his health drops, so all are said by his death.
 * Knife: 12% a turn at full health up to 30% near death; invisibility: 5% up to 20%; between two teleports to the
 * hero: 13 turns at full health down to 8.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.barber;

public final class BarberRules {

	public static final int HP = 600, KNIFE_WARNING = 2;

	private BarberRules(){}

	public static int group( int encounter ){
		return encounter <= 1 ? 1 : encounter <= 5 ? 2 : 3;
	}

	public static int introCount( int group ){
		return group == 1 ? 2 : 1;
	}

	public static int lineCount( int group ){
		return group == 1 ? 13 : 6;
	}

	public static int dueLines( int group, int turn, int hp, int ht ){
		int n = lineCount( group );
		return Math.min( n, Math.max( 1 + turn / 3, (int) Math.floor( n * (1 - Math.max( 0, hp ) / (double) Math.max( 1, ht )) ) ) );
	}

	public static int knifeChance( int hp, int ht ){
		return 12 + (int) (18 * (1 - hp / (double) ht));
	}

	public static int invisChance( int hp, int ht ){
		return 5 + (int) (15 * (1 - hp / (double) ht));
	}

	public static int teleportCooldown( int hp, int ht ){
		return 8 + (int) (5 * hp / (double) ht);
	}
}
