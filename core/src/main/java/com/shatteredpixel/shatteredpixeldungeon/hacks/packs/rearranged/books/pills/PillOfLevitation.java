/*
 * Shattered Lab, content pack "Re-ARranged: spellbooks & pills".
 * PillOfLevitation: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.BooksSheet;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;

public class PillOfLevitation extends Pill {

	{
		image = BooksSheet.PILL_LEVITATION;
		enemyAlternative = true;
	}

	@Override
	public void useEffect( Char appliedCh ) {
		super.useEffect(appliedCh);
		if (Party.isHero(appliedCh)) {
			Buff.affect(appliedCh, Levitation.class, 5f);
		} else {
			Buff.affect(appliedCh, Vertigo.class, 5f);
		}
	}
}
