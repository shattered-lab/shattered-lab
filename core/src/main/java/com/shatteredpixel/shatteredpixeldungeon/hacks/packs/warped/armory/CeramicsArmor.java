/*
 * Shattered Lab, content pack "Warped: armor, magic & bags".
 * CeramicsArmor: from Warped Pixel Dungeon (GabriWar, GPLv3). High base defense, but upgrades add less.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.armory;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;

import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;

public class CeramicsArmor extends Armor {

	{
		image = ArmorySheet.CERAMICS_ARMOR;
	}

	public CeramicsArmor(){
		super(3);
	}

	@Override
	public int DRMax( int lvl ){
		//+3 base defense, but upgrades give 1 less max defense than usual
		return Math.max( super.DRMax( lvl ) + 3 - lvl, lvl );
	}
}
