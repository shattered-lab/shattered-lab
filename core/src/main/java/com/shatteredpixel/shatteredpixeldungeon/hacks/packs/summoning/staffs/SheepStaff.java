/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (items/weapon/melee/staffs/SheepStaff.java, the "wooly stick").
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.Minion;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.Sheep;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.Summon;

public class SheepStaff extends Staff {

	{
		image = StaffSheet.SHEEP_STAFF;
		minionType = Sheep.class;
		minionClass = Minion.MinionClass.DEFENSE;
		tier = 2;
		isTanky = true;
		chargeTurns = 500;
		table = MinionBalanceTable.SHEEP;
	}

	@Override
	protected void customizeMinion(Summon minion, int rank){
		minion.stats().baseDefense = 6 + rank * 6;
	}
}
