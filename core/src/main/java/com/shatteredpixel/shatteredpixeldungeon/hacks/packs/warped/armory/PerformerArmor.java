/*
 * Shattered Lab, content pack "Warped: armor, magic & bags".
 * PerformerArmor: from Warped Pixel Dungeon (GabriWar, GPLv3). Attackers may be charmed by the show.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.armory;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.watabou.utils.Random;

public class PerformerArmor extends Armor {

	{
		image = ArmorySheet.PERFORMER_ARMOR;
	}

	public PerformerArmor(){
		super(2);
	}

	@Override
	public int proc( Char attacker, Char defender, int damage ){
		damage = super.proc( attacker, defender, damage );
		if (Random.Int( 8 ) == 0 && attacker.isAlive()){
			Buff.affect( attacker, Charm.class, 3f ).object = defender.id();
		}
		return damage;
	}
}
