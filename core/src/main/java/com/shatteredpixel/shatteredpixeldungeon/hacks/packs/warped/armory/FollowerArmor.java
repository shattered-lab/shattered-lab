/*
 * Shattered Lab, content pack "Warped: armor, magic & bags".
 * FollowerArmor: from Warped Pixel Dungeon (GabriWar, GPLv3). Being struck may heal the wearer for a quarter of the damage.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.armory;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.watabou.utils.Random;

public class FollowerArmor extends Armor {

	{
		image = ArmorySheet.FOLLOWER_ARMOR;
	}

	public FollowerArmor(){
		super(3);
	}

	@Override
	public int proc( Char attacker, Char defender, int damage ){
		int heal = damage / 4;
		damage = super.proc( attacker, defender, damage );
		if (Random.Int( 8 ) == 0 && heal > 0){
			defender.HP = Math.min( defender.HT, defender.HP + heal );
			if (defender.sprite != null){
				defender.sprite.emitter().burst( Speck.factory( Speck.HEALING ), 1 );
			}
		}
		return damage;
	}
}
