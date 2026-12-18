/*
 * Shattered Lab, content pack "Re-ARranged: trinkets, spells & katanas".
 * LargeKatana: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * Katana of tier 5; Flash Slash gives 0.4 weapon charges on a kill.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.melee;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.ExtrasSheet;

public class LargeKatana extends Katana {

	{
		image = ExtrasSheet.LARGE_KATANA;

		tier = 5;
	}

	@Override
	protected float flashEnergy() {
		return 0.4f;
	}
}
