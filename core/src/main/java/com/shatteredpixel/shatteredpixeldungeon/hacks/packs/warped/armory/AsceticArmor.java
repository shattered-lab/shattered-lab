/*
 * Shattered Lab, content pack "Warped: armor, magic & bags".
 * AsceticArmor: from Warped Pixel Dungeon (GabriWar, GPLv3). Being struck may hasten the wearer.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.armory;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.watabou.utils.Random;

public class AsceticArmor extends Armor {

	{
		image = ArmorySheet.ASCETIC_ARMOR;
	}

	public AsceticArmor(){
		super(3);
	}

	@Override
	public int proc( Char attacker, Char defender, int damage ){
		damage = super.proc( attacker, defender, damage );
		if (Random.Int( 8 ) == 0){
			Buff.prolong( defender, Haste.class, 10f );
		}
		return damage;
	}
}
