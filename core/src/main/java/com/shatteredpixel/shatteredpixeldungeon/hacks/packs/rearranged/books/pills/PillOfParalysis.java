/*
 * Shattered Lab, content pack "Re-ARranged: spellbooks & pills".
 * PillOfParalysis: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.BooksSheet;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;

public class PillOfParalysis extends Pill {

	{
		image = BooksSheet.PILL_PARALYSIS;
		dangerous = true;
	}

	@Override
	public void useEffect( Char appliedCh ) {
		super.useEffect(appliedCh);
		Buff.affect(appliedCh, Paralysis.class, 5f);
	}
}
