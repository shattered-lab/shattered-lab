/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (items/weapon/melee/staffs/RoseStaff.java, the "dark rose").
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.Minion;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.RoseWraith;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class RoseStaff extends StationaryStaff {

	{
		image = StaffSheet.ROSE_STAFF;
		minionType = RoseWraith.class;
		minionClass = Minion.MinionClass.MAGIC;
		tier = 4;
		table = MinionBalanceTable.DARK_ROSE;
	}

	public static final int[] CHARGE = {400, 800, 150};

	@Override
	public int getChargeTurns(int rank){
		return CHARGE[clampRank(rank)];
	}

	@Override
	protected String statsDesc(){
		return Messages.get(this, "stats_desc");
	}

	@Override
	protected String rankExtra(int rank){
		return Messages.get(this, "rank_extra", RoseWraith.TIMING[clampRank(rank)] + 1);
	}
}
