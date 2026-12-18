/*
 * Shattered Lab, content pack "Warped: enchantments & glyphs".
 * Holy: from Warped Pixel Dungeon (GabriWar, GPLv3), ported there from Unleashed PD.
 * Bonus damage against undead and demonic enemies.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.magic.enchants;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.utils.Random;

public class Holy extends Weapon.Enchantment {

	private static ItemSprite.Glowing WHITE = new ItemSprite.Glowing( 0xFFFFFF );

	@Override
	public int proc( Weapon weapon, Char attacker, Char defender, int damage ) {
		int level = Math.max( 0, weapon.buffedLvl() );
		float multi = procChanceMultiplier( attacker );

		if (defender.properties().contains( Char.Property.UNDEAD )) {
			if (Random.Float() < ((level + 1f) / (level + 4f)) * multi) {
				defender.damage( Random.NormalIntRange( 0, damage + level ), this );
			}
		} else if (defender.properties().contains( Char.Property.DEMONIC )) {
			if (Random.Float() < (1f / (level + 4f)) * multi) {
				defender.damage( Random.NormalIntRange( 0, (damage + level) / 2 ), this );
			}
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return WHITE;
	}
}
