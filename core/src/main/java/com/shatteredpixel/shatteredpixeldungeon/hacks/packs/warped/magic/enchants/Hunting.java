/*
 * Shattered Lab, content pack "Warped: enchantments & glyphs".
 * Hunting: from Warped Pixel Dungeon (GabriWar, GPLv3), ported there from Unleashed PD.
 * Bonus damage against living creatures; kills sometimes leave meat.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.magic.enchants;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.utils.Random;

public class Hunting extends Weapon.Enchantment {

	private static ItemSprite.Glowing RED = new ItemSprite.Glowing( 0xFF3333 );

	//flesh-and-blood creatures: not undead, demonic, or inorganic
	public static boolean isPrey( Char defender ) {
		return !defender.properties().contains( Char.Property.UNDEAD )
				&& !defender.properties().contains( Char.Property.DEMONIC )
				&& !defender.properties().contains( Char.Property.INORGANIC )
				&& !defender.properties().contains( Char.Property.OBJECT );
	}

	@Override
	public int proc( Weapon weapon, Char attacker, Char defender, int damage ) {
		if (!isPrey( defender )) {
			return damage;
		}
		int level = Math.max( 0, weapon.buffedLvl() );
		int bonus = Random.NormalIntRange( 0, level + 3 );
		defender.damage( bonus, this );

		//butchering a kill sometimes yields meat
		if (damage >= defender.HP) { //the bonus is already dealt
			float meatChance = (1f / (4f * (level + 5f))) * procChanceMultiplier( attacker );
			if (Random.Float() < meatChance) {
				Dungeon.level.drop( new MysteryMeat(), defender.pos ).sprite.drop();
			}
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return RED;
	}
}
