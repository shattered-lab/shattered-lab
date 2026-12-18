/*
 * Shattered Lab, content pack "Re-ARranged: trinkets, spells & katanas".
 * ShortKatana: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * Katana of tier 2; Flash Slash gives 0.55 weapon charges on a kill.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.melee;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.ExtrasSheet;

public class ShortKatana extends Katana {

	{
		image = ExtrasSheet.SHORT_KATANA;

		tier = 2;
	}

	@Override
	protected float flashEnergy() {
		return 0.55f;
	}
}
