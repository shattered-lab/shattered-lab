/*
 * Shattered Lab, content pack "Re-ARranged: trinkets, spells & katanas".
 * SuspiciousKey: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * Trinket: more secret rooms, and some ordinary doors are hidden. The fork planned the extra rooms per five floors for the whole run and kept the plan in static arrays; here each floor rolls its own share, which averages out the same and needs no saved state.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.trinkets;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.ExtrasSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Random;

public class SuspiciousKey extends Trinket {

	{
		image = ExtrasSheet.SUSPICIOUS_KEY;
	}

	@Override
	protected int upgradeEnergyCost() {
		return 6+2*level();
	}

	@Override
	public String statsDesc() {
		if (isIdentified()){
			return Messages.get(this, "stats_desc", Messages.decimalFormat("#.#", secretRoomChance(buffedLvl())), (int)(100*doorHideChance(buffedLvl())));
		} else {
			return Messages.get(this, "typical_stats_desc", Messages.decimalFormat("#.#", secretRoomChance(buffedLvl())), (int)(100*doorHideChance(buffedLvl())));
		}
	}

	//extra secret rooms to build on the floor about to be made (hook in SecretRoom.secretsForFloor)
	public static int additionalSecretRooms() {
		int level = trinketLevel(SuspiciousKey.class);
		if (level == -1) return 0;
		float perFloor = secretRoomChance(level) / 5f;
		int rooms = (int)perFloor;
		if (Random.Float() < perFloor - rooms) rooms++;
		return rooms;
	}

	//extra secret rooms per five floors
	public static float secretRoomChance(int level){
		switch (level) {
			default:
				return 0;
			case 0:
				return 0.6f;
			case 1:
				return 1.2f;
			case 2:
				return 1.8f;
			case 3:
				return 2.4f;
		}
	}

	//the chance that an ordinary door is hidden (hook in RegularPainter)
	public static float doorHideChance() {
		return doorHideChance(trinketLevel(SuspiciousKey.class));
	}

	public static float doorHideChance( int level ){
		return level == -1 ? 0f : 0.1f + 0.1f*level;
	}
}
