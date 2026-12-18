/*
 * Shattered Lab, content pack "Re-ARranged: trinkets, spells & katanas".
 * BrokenMagnifyingGlass: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * Trinket: hidden doors are noticed more often and hidden traps less often while you search without trying.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.trinkets;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.ExtrasSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class BrokenMagnifyingGlass extends Trinket {

	{
		image = ExtrasSheet.MAGNIFYING_GLASS;
	}

	@Override
	protected int upgradeEnergyCost() {
		return 6+2*level();
	}

	@Override
	public String statsDesc() {
		if (isIdentified()){
			return Messages.get(this, "stats_desc", (int)(100*doorNoticeChance(buffedLvl())), (int)(100*trapNoticeChance(buffedLvl())));
		} else {
			return Messages.get(this, "typical_stats_desc", (int)(100*doorNoticeChance(buffedLvl())), (int)(100*trapNoticeChance(buffedLvl())));
		}
	}

	//the chance of an unintentional search finding a secret trap; normal is the game's own value, kept
	//when the trinket isn't held
	public static float trapNoticeChance( float normal ) {
		int level = trinketLevel(BrokenMagnifyingGlass.class);
		return level == -1 ? normal : trapNoticeChance(level);
	}

	public static float trapNoticeChance(int level) {
		switch (level) {
			default:
				return 0.4f - (Dungeon.depth / 250f);
			case 0:
				return 0.3f;
			case 1:
				return 0.2f;
			case 2:
				return 0.05f;
			case 3:
				return 0f;
		}
	}

	public static float doorNoticeChance( float normal ) {
		int level = trinketLevel(BrokenMagnifyingGlass.class);
		return level == -1 ? normal : doorNoticeChance(level);
	}

	public static float doorNoticeChance(int level) {
		switch (level) {
			default:
				return 0.2f - (Dungeon.depth / 100f);
			case 0:
				return 0.2f;
			case 1:
				return 0.3f;
			case 2:
				return 0.7f;
			case 3:
				return 1f;
		}
	}
}
