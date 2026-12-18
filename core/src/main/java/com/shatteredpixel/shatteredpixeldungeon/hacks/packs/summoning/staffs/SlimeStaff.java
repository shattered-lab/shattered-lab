/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (items/weapon/melee/staffs/SlimeStaff.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.Minion;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.Slime;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class SlimeStaff extends Staff {

	{
		image = StaffSheet.SLIME_STAFF;
		minionType = Slime.class;
		minionClass = Minion.MinionClass.SUPPORT;
		tier = 2;
		table = MinionBalanceTable.SLIME;
	}

	@Override
	protected String rankExtra(int rank){
		int r = clampRank(rank);
		return Messages.get(this, "rank_extra", Slime.CHANCE[r], Slime.DURATION[r]);
	}
}
