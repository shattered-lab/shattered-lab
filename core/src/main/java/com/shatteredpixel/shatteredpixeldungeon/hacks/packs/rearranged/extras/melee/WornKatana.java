/*
 * Shattered Lab, content pack "Re-ARranged: trinkets, spells & katanas".
 * WornKatana: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * Katana of tier 1; Flash Slash gives 0.6 weapon charges on a kill.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.melee;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.ExtrasSheet;

public class WornKatana extends Katana {

	{
		image = ExtrasSheet.WORN_KATANA;

		tier = 1;
	}

	@Override
	protected float flashEnergy() {
		return 0.6f;
	}
}
