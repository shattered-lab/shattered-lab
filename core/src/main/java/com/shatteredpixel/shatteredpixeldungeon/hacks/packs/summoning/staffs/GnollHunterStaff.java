/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (items/weapon/melee/staffs/GnollHunterStaff.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.GnollHunter;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.Minion;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class GnollHunterStaff extends Staff {

	{
		image = StaffSheet.GNOLL_HUNTER_STAFF;
		minionType = GnollHunter.class;
		minionClass = Minion.MinionClass.RANGE;
		tier = 3;
		table = MinionBalanceTable.GNOLL_HUNTER;
	}

	@Override
	protected String statsDesc(){
		return Messages.get(this, "stats_desc");
	}

	@Override
	protected String rankExtra(int rank){
		return Messages.get(this, "rank_extra", Math.round(100f / GnollHunter.DELAY[clampRank(rank)]));
	}
}
