/*
 * Shattered Lab, content pack "Re-ARranged: spellbooks & pills".
 * PillOfAwakening: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.BooksSheet;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AdrenalineSurge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Daze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;

public class PillOfAwakening extends Pill {

	{
		image = BooksSheet.PILL_AWAKENING;
		enemyAlternative = true;
		unique = true;
		bones = false;
	}

	@Override
	public int value() {
		return 25 * quantity;
	}

	@Override
	public int energyVal() {
		return 5 * quantity;
	}

	@Override
	public void useEffect( Char appliedCh ) {
		super.useEffect(appliedCh);
		if (Party.isHero(appliedCh)) {
			Buff.affect(appliedCh, AdrenalineSurge.class).reset(2, 500);
		} else {
			Buff.affect(appliedCh, Vulnerable.class, 20f);
			Buff.affect(appliedCh, Vertigo.class, 20f);
			Buff.affect(appliedCh, Weakness.class, 20f);
			Buff.affect(appliedCh, Daze.class, 20f);
		}
	}
}
