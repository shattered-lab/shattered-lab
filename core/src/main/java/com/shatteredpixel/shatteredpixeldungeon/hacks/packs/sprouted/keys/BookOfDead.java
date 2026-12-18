/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F items/BookOfDead.java): the book of the dead, which opens the Catacomb.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

public class BookOfDead extends SproutedBook {

	{
		image = KeySheet.BOOK_DEAD;
	}

	@Override
	public int levelDepth() {
		return SproutedBranch.CATACOMB;
	}

	@Override
	protected int glowColor() {
		return 0x000000;
	}
}
