/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The four Antiworld rings (the fork's Walking Castle rewards): each multiplies one number of the game by
 * base^bonus, where bonus is the usual ring bonus (level + 1, less when cursed). They have a fixed look and
 * are always known: pack rings take no part in the random gem handler. Their effects are hooks in
 * AntiworldItems.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;

public abstract class AntiRing extends Ring {

	protected abstract int sprite();

	@Override
	public void reset(){
		super.reset();
		image = sprite();
	}

	@Override
	public boolean isKnown(){
		return true;
	}

	@Override
	public void setKnown(){
	}

	static int bonus( Char c, Class<? extends RingBuff> type ){
		return c == null ? 0 : getBuffedBonus( c, type );
	}
}
