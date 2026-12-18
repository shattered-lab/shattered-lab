/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Ring of Nature: seed drops from grass and monsters x1.37 per bonus point (hooks in HighGrass and
 * Mob.lootChance).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;

public class RingOfNature extends AntiRing {

	{
		buffClass = Nature.class;
	}

	public static final double BASE = 1.37;

	@Override
	protected int sprite(){
		return AntiSheet.RING_NATURE;
	}

	public static int bonus( Char c ){
		return bonus( c, Nature.class );
	}

	public static double factor( Char c ){
		return Math.pow( BASE, bonus( c ) );
	}

	@Override
	protected RingBuff buff(){
		return new Nature();
	}

	public class Nature extends RingBuff {
	}
}
