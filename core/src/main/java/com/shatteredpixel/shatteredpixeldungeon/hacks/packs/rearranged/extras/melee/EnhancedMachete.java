/*
 * Shattered Lab, content pack "Re-ARranged: trinkets, spells & katanas".
 * EnhancedMachete: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * The Adventurer's machete made much better: tier 5, everything else as the machete.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.ExtrasSheet;

public class EnhancedMachete extends Machete {

	{
		image = ExtrasSheet.ENHANCED_MACHETE;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1.1f;

		tier = 5;
	}
}
