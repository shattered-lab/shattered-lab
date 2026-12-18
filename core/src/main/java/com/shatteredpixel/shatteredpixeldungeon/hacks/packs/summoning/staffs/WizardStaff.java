/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (items/weapon/melee/staffs/WizardStaff.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.Minion;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.Wizard;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class WizardStaff extends Staff {

	{
		image = StaffSheet.WIZARD_STAFF;
		minionType = Wizard.class;
		minionClass = Minion.MinionClass.SUPPORT;
		tier = 4;
		table = MinionBalanceTable.WIZARD;
	}

	public static final int[] CHARGE = {700, 500, 300};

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
		int r = clampRank(rank);
		return Messages.get(this, "rank_extra", Wizard.DEBUFF_TURNS[r], Math.round((1f - Wizard.MAGIC_TAKEN[r]) * 100),
				Math.round(100f / Wizard.DELAY[r]));
	}
}
