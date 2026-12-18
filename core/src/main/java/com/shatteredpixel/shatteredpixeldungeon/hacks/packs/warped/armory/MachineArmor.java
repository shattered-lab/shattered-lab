/*
 * Shattered Lab, content pack "Warped: armor, magic & bags".
 * MachineArmor: from Warped Pixel Dungeon (GabriWar, GPLv3). Massive defense, but dodging is much harder.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.armory;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;

import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;

public class MachineArmor extends Armor {

	{
		image = ArmorySheet.MACHINE_ARMOR;
	}

	public MachineArmor(){
		super(5);
	}

	@Override
	public int DRMax( int lvl ){
		return super.DRMax( lvl ) + 5;
	}

	@Override
	public float evasionFactor( Char owner, float evasion ){
		return super.evasionFactor( owner, evasion ) * 0.75f;
	}
}
