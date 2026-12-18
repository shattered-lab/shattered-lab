/*
 * Shattered Lab, content pack "RKPD2: Rat King".
 * Ported from Rat King Pixel Dungeon (rkpd2) by Zrp200 (GPLv3), based on Shattered Pixel Dungeon by Evan
 * Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The Rat King's class armor, a crown (the king's crown turns his armor into it). He can use its ability
 * without wearing it, and with too little charge it supercharges instead of failing (RatKing.supercharge).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rkpd2.ratking;

import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;

public class RatKingArmor extends ClassArmor {

	{
		image = RatKingSheet.ARMOR_RAT_KING;
	}
}
