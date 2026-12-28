/*
 * Shattered Lab, content pack "Warped: armor, magic & bags".
 * Horror: from Warped Pixel Dungeon (GabriWar, GPLv3). Fills enemies with terror; the hero gets vertigo instead.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.armory.enchants;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.utils.Random;

public class Horror extends Weapon.Enchantment {

	private static ItemSprite.Glowing GREY = new ItemSprite.Glowing( 0x222222 );

	@Override
	public int proc( Weapon weapon, Char attacker, Char defender, int damage ){
		int level = Math.max( 0, weapon.buffedLvl() );
		// lvl 0 - 20%
		// lvl 1 - 33%
		// lvl 2 - 43%
		float procChance = (level + 1f) / (level + 5f) * procChanceMultiplier( attacker );
		if (Random.Float() < procChance){
			float powerMulti = Math.max( 1f, procChance );
			if (Party.isHero(defender)){
				Buff.affect( defender, Vertigo.class, Vertigo.DURATION * powerMulti );
			} else {
				Buff.affect( defender, Terror.class, Terror.DURATION * powerMulti ).object = attacker.id();
			}
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing(){
		return GREY;
	}
}
