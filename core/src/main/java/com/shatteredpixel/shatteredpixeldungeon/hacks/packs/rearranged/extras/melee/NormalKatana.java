/*
 * Shattered Lab, content pack "Re-ARranged: trinkets, spells & katanas".
 * NormalKatana: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * Katana of tier 3; Flash Slash gives 0.5 weapon charges on a kill.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.melee;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.ExtrasSheet;

public class NormalKatana extends Katana {

	{
		image = ExtrasSheet.NORMAL_KATANA;

		tier = 3;
	}

	@Override
	protected float flashEnergy() {
		return 0.5f;
	}
}
