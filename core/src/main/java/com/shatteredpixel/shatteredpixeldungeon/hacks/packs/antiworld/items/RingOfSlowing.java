/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Ring of Slowing: every enemy's speed x0.98 per bonus point (hook in Char.spend).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;

public class RingOfSlowing extends AntiRing {

	{
		buffClass = Slowing.class;
	}

	public static final double BASE = 0.98;

	@Override
	protected int sprite(){
		return AntiSheet.RING_SLOWING;
	}

	public static int bonus( Char c ){
		return bonus( c, Slowing.class );
	}

	public static double factor( Char c ){
		return Math.pow( BASE, bonus( c ) );
	}

	@Override
	protected RingBuff buff(){
		return new Slowing();
	}

	public class Slowing extends RingBuff {
	}
}
