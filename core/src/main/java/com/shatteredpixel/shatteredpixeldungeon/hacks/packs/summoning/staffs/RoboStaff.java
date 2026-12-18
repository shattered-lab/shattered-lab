/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (items/weapon/melee/staffs/RoboStaff.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.Minion;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.Robo;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class RoboStaff extends Staff {

	{
		image = StaffSheet.ROBO_STAFF;
		minionType = Robo.class;
		minionClass = Minion.MinionClass.DEFENSE;
		tier = 4;
		isTanky = true;
		table = MinionBalanceTable.ROBOT;
	}

	//as in the fork: the stronger robot takes longer to build
	public static final int[] CHARGE = {675, 875, 1175};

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
		return Messages.get(this, "rank_extra", Messages.decimalFormat("#.#", Robo.DELAY[clampRank(rank)]));
	}
}
