/*
 * Shattered Lab, content pack "Re-ARranged: trinkets, spells & katanas".
 * GrindStone: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * Trinket: lowers the damage reduction of every enemy and of you by a few points.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.trinkets;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.ExtrasSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Random;

public class GrindStone extends Trinket {

	{
		image = ExtrasSheet.GRINDSTONE;
	}

	@Override
	protected int upgradeEnergyCost() {
		return 6+2*level();
	}

	@Override
	public String statsDesc() {
		if (isIdentified()){
			return Messages.get(this, "stats_desc", drMin(buffedLvl()), drMax(buffedLvl()));
		} else {
			return Messages.get(this, "typical_stats_desc", drMin(0), drMax(0));
		}
	}

	public static int drMin(int level) {
		return 1+level;
	}

	public static int drMax(int level) {
		return 4*(1+level);
	}

	//the damage reduction taken off every character's armor roll (0 if not held)
	public static int drRoll(){
		return drRoll(trinketLevel(GrindStone.class));
	}

	public static int drRoll(int level) {
		if (level <= -1){
			return 0;
		} else {
			return Random.NormalIntRange(drMin(level), drMax(level));
		}
	}
}
