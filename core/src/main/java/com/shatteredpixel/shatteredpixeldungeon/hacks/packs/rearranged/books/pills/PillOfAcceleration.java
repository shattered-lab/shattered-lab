/*
 * Shattered Lab, content pack "Re-ARranged: spellbooks & pills".
 * PillOfAcceleration: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.BooksSheet;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;

public class PillOfAcceleration extends Pill {

	{
		image = BooksSheet.PILL_ACCELERATION;
	}

	@Override
	public void useEffect( Char appliedCh ) {
		super.useEffect(appliedCh);
		Buff.affect(appliedCh, Swiftthistle.TimeBubble.class).reset();
	}
}
