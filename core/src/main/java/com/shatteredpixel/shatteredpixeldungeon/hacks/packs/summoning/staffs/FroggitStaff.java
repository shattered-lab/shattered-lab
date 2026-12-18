/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (items/weapon/melee/staffs/FroggitStaff.java). Froggit is from Undertale.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.Froggit;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.Minion;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class FroggitStaff extends Staff {

	{
		image = StaffSheet.FROGGIT_STAFF;
		minionType = Froggit.class;
		minionClass = Minion.MinionClass.MELEE;
		tier = 1;
		table = MinionBalanceTable.FROGGIT;
	}

	@Override
	protected String rankExtra(int rank){
		return Messages.get(this, "rank_extra", rank >= 2 ? 4 : 2);
	}
}
