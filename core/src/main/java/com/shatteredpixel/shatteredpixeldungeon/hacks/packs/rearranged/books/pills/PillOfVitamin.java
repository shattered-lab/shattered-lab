/*
 * Shattered Lab, content pack "Re-ARranged: spellbooks & pills".
 * PillOfVitamin: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.BooksSheet;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LostInventory;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing;

public class PillOfVitamin extends Pill {

	{
		image = BooksSheet.PILL_VITAMIN;
	}

	@Override
	public void useEffect( Char appliedCh ) {
		super.useEffect(appliedCh);
		for (Buff buff : appliedCh.buffs()) {
			if (buff.type == Buff.buffType.NEGATIVE
					&& !(buff instanceof AllyBuff)
					&& !(buff instanceof LostInventory)
					&& !(buff instanceof Hunger)) {
				buff.detach();
			}
		}
		Buff.affect(appliedCh, PotionOfCleansing.Cleanse.class, 10f);
	}
}
