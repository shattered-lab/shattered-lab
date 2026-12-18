/*
 * Shattered Lab, content pack "Warped: enchantments & glyphs".
 * Midas: from Warped Pixel Dungeon (GabriWar, GPLv3), ported there from Unleashed PD.
 * Enemies drop gold when hit, always on a killing blow.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.magic.enchants;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

public class Midas extends Weapon.Enchantment {

	private static ItemSprite.Glowing GOLDEN = new ItemSprite.Glowing( 0xFFD700 );

	@Override
	public int proc( Weapon weapon, Char attacker, Char defender, int damage ) {
		int level = Math.max( 0, weapon.buffedLvl() );
		int goldValue = 0;

		if (damage >= defender.HP) {
			//a killing blow always pays out
			goldValue = Math.round( Random.IntRange( 1 + level, 1 + level * 5 ) * procChanceMultiplier( attacker ) );
		} else if (Random.Float() < (1f / (level + 3f)) * procChanceMultiplier( attacker )) {
			goldValue = Random.IntRange( 1, level + 2 );
		}

		if (goldValue > 0) {
			Dungeon.level.drop( new Gold( goldValue ), defender.pos ).sprite.drop();
			Sample.INSTANCE.play( Assets.Sounds.GOLD, 0.6f );
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return GOLDEN;
	}
}
