/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (items/weapon/melee/staffs/FrostElementalStaff.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.FrostElemental;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.Minion;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class FrostElementalStaff extends Staff {

	{
		image = StaffSheet.FROST_ELEMENTAL_STAFF;
		minionType = FrostElemental.class;
		minionClass = Minion.MinionClass.MELEE;
		tier = 4;
		table = MinionBalanceTable.FROST_ELEMENTAL;
	}

	@Override
	protected String statsDesc(){
		return Messages.get(this, "stats_desc");
	}
}
