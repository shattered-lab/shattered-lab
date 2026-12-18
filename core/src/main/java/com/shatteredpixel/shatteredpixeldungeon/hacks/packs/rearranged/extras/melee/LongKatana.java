/*
 * Shattered Lab, content pack "Re-ARranged: trinkets, spells & katanas".
 * LongKatana: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * Katana of tier 4; Flash Slash gives 0.45 weapon charges on a kill.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.melee;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.ExtrasSheet;

public class LongKatana extends Katana {

	{
		image = ExtrasSheet.LONG_KATANA;

		tier = 4;
	}

	@Override
	protected float flashEnergy() {
		return 0.45f;
	}
}
