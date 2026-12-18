/*
 * Shattered Lab, content pack "Warped: enchantments & glyphs".
 * Paralysis: from Warped Pixel Dungeon (GabriWar, GPLv3).
 * A chance to paralyze the target for a moment.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.magic.enchants;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.utils.Random;

public class Paralysis extends Weapon.Enchantment {

	private static ItemSprite.Glowing YELLOW = new ItemSprite.Glowing( 0xCCAA44 );

	@Override
	public int proc( Weapon weapon, Char attacker, Char defender, int damage ) {
		int level = Math.max( 0, weapon.buffedLvl() );
		// lvl 0 - 13%
		// lvl 1 - 22%
		// lvl 2 - 30%
		float procChance = (level + 1f) / (level + 8f) * procChanceMultiplier( attacker );
		if (Random.Float() < procChance) {
			Buff.prolong( defender, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis.class, Random.Float( 1, 1.5f + level ) );
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return YELLOW;
	}
}
