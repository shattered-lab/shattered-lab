/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (items/weapon/melee/staffs/SkeletonStaff.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.Minion;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.Skele;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class SkeletonStaff extends Staff {

	{
		image = StaffSheet.SKELETON_STAFF;
		minionType = Skele.class;
		minionClass = Minion.MinionClass.DEFENSE;
		tier = 3;
		chargeTurns = 600;
		table = MinionBalanceTable.SKELETON;
	}

	@Override
	protected String statsDesc(){
		return Messages.get(this, "stats_desc");
	}

	@Override
	protected String rankExtra(int rank){
		return Messages.get(this, "rank_extra", Math.round(Skele.BLEED[clampRank(rank)] * 100));
	}
}
