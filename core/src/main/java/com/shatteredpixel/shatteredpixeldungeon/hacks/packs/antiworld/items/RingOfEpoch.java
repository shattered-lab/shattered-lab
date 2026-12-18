/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Ring of Epoch: the chance of a new item being cursed x0.88 per bonus point (hooks where weapons,
 * armor, missiles, wands, rings and artifacts roll their curse).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;

public class RingOfEpoch extends AntiRing {

	{
		buffClass = Epoch.class;
	}

	public static final double BASE = 0.88;

	@Override
	protected int sprite(){
		return AntiSheet.RING_EPOCH;
	}

	public static int bonus( Char c ){
		return bonus( c, Epoch.class );
	}

	public static double factor( Char c ){
		return Math.pow( BASE, bonus( c ) );
	}

	@Override
	protected RingBuff buff(){
		return new Epoch();
	}

	public class Epoch extends RingBuff {
	}
}
