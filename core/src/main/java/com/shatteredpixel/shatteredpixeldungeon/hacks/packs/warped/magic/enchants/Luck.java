/*
 * Shattered Lab, content pack "Warped: enchantments & glyphs".
 * Luck: from Warped Pixel Dungeon (GabriWar, GPLv3).
 * Rerolls the wielder's damage several times and keeps the best result.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.magic.enchants;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;

public class Luck extends Weapon.Enchantment {

	private static ItemSprite.Glowing GREEN = new ItemSprite.Glowing( 0x33CC66 );

	@Override
	public int proc( Weapon weapon, Char attacker, Char defender, int damage ) {
		int level = Math.max( 0, weapon.buffedLvl() );
		int dmg = damage;
		for (int i = 1; i <= level + 1; i++) {
			dmg = Math.max( dmg, reroll( weapon, attacker ) - i );
		}
		return dmg;
	}

	//a second roll of the weapon that struck, without the bonuses a whole attack of the hero adds
	public static int reroll( Weapon weapon, Char attacker ) {
		if (!(attacker instanceof Hero)) return attacker.damageRoll();
		KindOfWeapon held = ((Hero) attacker).belongings.attackingWeapon();
		return (held != null ? held : weapon).damageRoll( attacker );
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return GREEN;
	}
}
