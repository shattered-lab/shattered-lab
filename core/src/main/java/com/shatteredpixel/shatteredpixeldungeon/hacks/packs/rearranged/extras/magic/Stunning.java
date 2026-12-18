/*
 * Shattered Lab, content pack "Re-ARranged: trinkets, spells & katanas".
 * Stunning: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * Weapon enchantment: hits can paralyse the enemy for a turn, more often the healthier it is.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.magic;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite.Glowing;
import com.watabou.utils.Random;

public class Stunning extends Weapon.Enchantment {

	private static Glowing YELLOW = new Glowing( 0xCCAA44 );

	@Override
	public int proc( Weapon weapon, Char attacker, Char defender, int damage ) {
		int level = Math.max( 0, weapon.buffedLvl() );

		// lvl 0 - 5% * enemy's remaining HP rate
		// lvl 1 - 10% * enemy's remaining HP rate
		// lvl 2 - 14% * enemy's remaining HP rate
		float procChance = (level+1f)/(level+20f) * (defender.HP/(float)defender.HT) * procChanceMultiplier(attacker);

		float powerMulti = Math.max(1f, procChance);

		if (Random.Float() < procChance) {
			Buff.prolong( defender, Paralysis.class, 1f * powerMulti );
			if (defender.sprite != null) defender.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 12 );
		}

		return damage;
	}

	@Override
	public Glowing glowing() {
		return YELLOW;
	}
}
