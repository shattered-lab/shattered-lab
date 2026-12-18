/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (items/weapon/melee/staffs/GooStaff.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.GooMinion;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.Minion;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.Summon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class GooStaff extends Staff {

	{
		image = StaffSheet.GOO_STAFF;
		minionType = GooMinion.class;
		minionClass = Minion.MinionClass.MELEE;
		tier = 5;
		table = MinionBalanceTable.GOO;
	}

	@Override
	protected void customizeMinion(Summon minion, int rank){
		minion.stats().baseDefense = 10 + 10 * clampRank(rank);
	}

	@Override
	protected String statsDesc(){
		return Messages.get(this, "stats_desc");
	}

	@Override
	protected String rankExtra(int rank){
		int r = clampRank(rank);
		return Messages.get(this, "rank_extra", GooMinion.PUMP_TURNS[r], GooMinion.BLAST_MIN[r], GooMinion.BLAST_MAX[r]);
	}
}
