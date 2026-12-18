/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (items/weapon/melee/staffs/ChickenStaff.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.Chicken;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.Minion;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class ChickenStaff extends Staff {

	{
		image = StaffSheet.CHICKEN_STAFF;
		minionType = Chicken.class;
		minionClass = Minion.MinionClass.SUPPORT;
		tier = 3;
		table = MinionBalanceTable.CHICKEN;
	}

	public static final int[] CHARGE = {33, 100, 250};

	@Override
	public int getChargeTurns(int rank){
		return CHARGE[clampRank(rank)];
	}

	//a flock: living chickens don't slow the staff down
	@Override
	protected boolean slowedByLivingMinion(){
		return false;
	}

	@Override
	protected String rankExtra(int rank){
		switch (clampRank(rank)){
			case 0: default: return "";
			case 1: return Messages.get(this, "rank_extra_cripple");
			case 2: return Messages.get(this, "rank_extra_terror");
		}
	}
}
