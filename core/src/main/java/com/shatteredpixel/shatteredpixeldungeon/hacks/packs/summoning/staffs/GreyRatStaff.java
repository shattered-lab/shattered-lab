/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (items/weapon/melee/staffs/GreyRatStaff.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.GrayRat;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.Minion;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.Summon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class GreyRatStaff extends Staff {

	{
		image = StaffSheet.GREY_RAT_STAFF;
		minionType = GrayRat.class;
		minionClass = Minion.MinionClass.MELEE;
		tier = 2;
		table = MinionBalanceTable.GREY_RAT;
	}

	@Override
	protected void customizeMinion(Summon minion, int rank){
		switch (rank){
			case 0: default: minion.stats().baseDefense = 2; break;
			case 1: minion.stats().baseDefense = 8; break;
			case 2: minion.stats().baseDefense = 11; break;
		}
	}

	@Override
	protected String statsDesc(){
		return Messages.get(this, "stats_desc");
	}
}
