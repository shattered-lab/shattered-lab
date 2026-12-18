/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (items/weapon/melee/staffs/MagicMissileStaff.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.MagicMissileMinion;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.Minion;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class MagicMissileStaff extends StationaryStaff {

	{
		image = StaffSheet.MAGIC_MISSILE_STAFF;
		minionType = MagicMissileMinion.class;
		minionClass = Minion.MinionClass.RANGE;
		tier = 3;
		table = MinionBalanceTable.MAGIC_MISSILE;
	}

	@Override
	protected String statsDesc(){
		return Messages.get(this, "stats_desc");
	}

	@Override
	protected String rankExtra(int rank){
		int r = clampRank(rank);
		int side = 2 * MagicMissileMinion.RADIUS[r] + 1;
		return Messages.get(this, "rank_extra", side, MagicMissileMinion.DECAY[r]);
	}
}
