/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (items/weapon/melee/staffs/ImpQueenStaff.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.ImpQueen;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.Minion;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class ImpQueenStaff extends Staff {

	{
		image = StaffSheet.IMP_QUEEN_STAFF;
		minionType = ImpQueen.class;
		minionClass = Minion.MinionClass.MAGIC;
		tier = 5;
		isTanky = true;
		chargeTurns = 750;
		table = MinionBalanceTable.IMP_QUEEN;
	}

	@Override
	protected String statsDesc(){
		return Messages.get(this, "stats_desc");
	}

	@Override
	protected String rankExtra(int rank){
		int r = clampRank(rank);
		if (r >= 2) return Messages.get(this, "rank_extra_no_imp", ImpQueen.COOLDOWN[r]);
		return Messages.get(this, "rank_extra", ImpQueen.COOLDOWN[r],
				ImpQueen.IMP_DAMAGE[r][0], ImpQueen.IMP_DAMAGE[r][1], ImpQueen.IMP_HP[r]);
	}
}
