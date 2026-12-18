/*
 * Shattered Lab, content pack "Antiworld: arms".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The barber's scissors: sai that strike twice in one attack (Hero.attack, a //SHD line), each blow weak.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.arms;

import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sai;

public class BarberScissors extends Sai {

	{
		image = ArmsSheet.BARBER_SCISSORS;
		DLY = 1f;
	}

	@Override
	public int min( int lvl ){
		return Math.max( 1, 2 + lvl );
	}

	@Override
	public int max( int lvl ){
		return Math.max( 1, 9 + 2 * lvl );
	}
}
