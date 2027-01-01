/*
 * Shattered Lab, content pack "Warped: armor, magic & bags".
 * Slashing: from Warped Pixel Dungeon (GabriWar, GPLv3). Re-rolls the damage several times and keeps the best blow.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.armory.enchants;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.magic.enchants.Luck;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;

public class Slashing extends Weapon.Enchantment {

	private static ItemSprite.Glowing GREEN = new ItemSprite.Glowing( 0xAAFF00 );

	@Override
	public int proc( Weapon weapon, Char attacker, Char defender, int damage ){
		int level = Math.max( 0, weapon.buffedLvl() );
		int dmg = damage;
		for (int i = 1; i <= level + 1; i++){
			dmg = Math.max( dmg, Luck.reroll( weapon, attacker ) - i );
		}
		return dmg;
	}

	@Override
	public ItemSprite.Glowing glowing(){
		return GREEN;
	}
}
