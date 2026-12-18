/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F items/BookOfLife.java): the book of the living, which opens the Fortress.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

public class BookOfLife extends SproutedBook {

	{
		image = KeySheet.BOOK_LIFE;
	}

	@Override
	public int levelDepth() {
		return SproutedBranch.FORTRESS;
	}

	@Override
	protected int glowColor() {
		return 0x00FF00;
	}
}
