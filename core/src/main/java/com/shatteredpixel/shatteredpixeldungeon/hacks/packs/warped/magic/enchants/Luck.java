/*
 * Shattered Lab, content pack "Warped: enchantments & glyphs".
 * Luck: from Warped Pixel Dungeon (GabriWar, GPLv3).
 * Rerolls the wielder's damage several times and keeps the best result.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.magic.enchants;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;

public class Luck extends Weapon.Enchantment {

	private static ItemSprite.Glowing GREEN = new ItemSprite.Glowing( 0x33CC66 );

	@Override
	public int proc( Weapon weapon, Char attacker, Char defender, int damage ) {
		int level = Math.max( 0, weapon.buffedLvl() );
		int dmg = damage;
		for (int i = 1; i <= level + 1; i++) {
			dmg = Math.max( dmg, attacker.damageRoll() - i );
		}
		return dmg;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return GREEN;
	}
}
