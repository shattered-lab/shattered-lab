/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F items/BookOfTranscendence.java): the book of the heavens, which opens the Chasm.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

public class BookOfTranscendence extends SproutedBook {

	{
		image = KeySheet.BOOK_TRANSCEND;
	}

	@Override
	public int levelDepth() {
		return SproutedBranch.CHASM;
	}

	@Override
	protected int glowColor() {
		return 0xFFFFCC;
	}
}
