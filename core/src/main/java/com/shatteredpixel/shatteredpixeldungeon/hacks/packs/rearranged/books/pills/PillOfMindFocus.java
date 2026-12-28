/*
 * Shattered Lab, content pack "Re-ARranged: spellbooks & pills".
 * PillOfMindFocus: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.BooksSheet;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;

public class PillOfMindFocus extends Pill {

	{
		image = BooksSheet.PILL_MIND_FOCUS;
		enemyAlternative = true;
	}

	@Override
	public void useEffect( Char appliedCh ) {
		super.useEffect(appliedCh);
		if (Party.isHero(appliedCh)) {
			Buff.affect(appliedCh, MindVision.class, 3f);
		} else {
			Buff.affect(appliedCh, Blindness.class, 8f);
		}
	}
}
