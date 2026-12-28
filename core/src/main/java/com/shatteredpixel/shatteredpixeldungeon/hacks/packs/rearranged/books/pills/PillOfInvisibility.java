/*
 * Shattered Lab, content pack "Re-ARranged: spellbooks & pills".
 * PillOfInvisibility: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.BooksSheet;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;

public class PillOfInvisibility extends Pill {

	{
		image = BooksSheet.PILL_INVISIBILITY;
		enemyAlternative = true;
	}

	@Override
	public void useEffect( Char appliedCh ) {
		super.useEffect(appliedCh);
		if (Party.isHero(appliedCh)) {
			Buff.affect(appliedCh, Invisibility.class, 5f);
		} else {
			Buff.affect(appliedCh, Vulnerable.class, 5f);
		}
	}
}
