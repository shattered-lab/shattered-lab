/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Ring of Magic: the weight of wands and runestones among random items x1.16 per bonus point (hooks in
 * Generator.random and Generator.randomUsingDefaults).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;

public class RingOfMagic extends AntiRing {

	{
		buffClass = Magic.class;
	}

	public static final double BASE = 1.16;

	@Override
	protected int sprite(){
		return AntiSheet.RING_MAGIC;
	}

	public static int bonus( Char c ){
		return bonus( c, Magic.class );
	}

	public static double factor( Char c ){
		return Math.pow( BASE, bonus( c ) );
	}

	@Override
	protected RingBuff buff(){
		return new Magic();
	}

	public class Magic extends RingBuff {
	}
}
