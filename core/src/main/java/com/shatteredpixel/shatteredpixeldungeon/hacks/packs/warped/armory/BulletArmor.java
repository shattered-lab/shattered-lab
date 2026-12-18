/*
 * Shattered Lab, content pack "Warped: armor, magic & bags".
 * BulletArmor: from Warped Pixel Dungeon (GabriWar, GPLv3). Extra defense at the cost of some mobility.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.armory;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;

import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;

public class BulletArmor extends Armor {

	{
		image = ArmorySheet.BULLET_ARMOR;
	}

	public BulletArmor(){
		super(5);
	}

	@Override
	public int DRMax( int lvl ){
		return super.DRMax( lvl ) + 3;
	}

	@Override
	public float evasionFactor( Char owner, float evasion ){
		return super.evasionFactor( owner, evasion ) * 0.9f;
	}
}
