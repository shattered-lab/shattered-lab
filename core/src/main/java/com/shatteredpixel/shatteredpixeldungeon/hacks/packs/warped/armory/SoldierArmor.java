/*
 * Shattered Lab, content pack "Warped: armor, magic & bags".
 * SoldierArmor: from Warped Pixel Dungeon (GabriWar, GPLv3). Being struck may bless the wearer for a short time.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.armory;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.EnergyParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.watabou.utils.Random;

public class SoldierArmor extends Armor {

	{
		image = ArmorySheet.SOLDIER_ARMOR;
	}

	public SoldierArmor(){
		super(4);
	}

	@Override
	public int proc( Char attacker, Char defender, int damage ){
		damage = super.proc( attacker, defender, damage );
		if (Random.Int( 8 ) == 0){
			Buff.prolong( defender, Bless.class, 10f );
			if (defender.sprite != null){
				defender.sprite.centerEmitter().burst( EnergyParticle.FACTORY, 10 );
			}
		}
		return damage;
	}
}
