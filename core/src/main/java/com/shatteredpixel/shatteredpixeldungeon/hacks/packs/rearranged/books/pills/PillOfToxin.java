/*
 * Shattered Lab, content pack "Re-ARranged: spellbooks & pills".
 * PillOfToxin: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.BooksSheet;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;

public class PillOfToxin extends Pill {

	{
		image = BooksSheet.PILL_TOXIN;
		dangerous = true;
	}

	@Override
	public void useEffect( Char appliedCh ) {
		super.useEffect(appliedCh);
		Buff.affect(appliedCh, Poison.class).set(5 + Math.round(Dungeon.depth / 2f));
	}
}
