/*
 * Shattered Lab, content pack "Warped: enchantments & glyphs".
 * Mirrorimage: from Warped Pixel Dungeon (GabriWar, GPLv3).
 * Summons an allied mirror image when the wearer is struck.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.magic.glyphs;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMirrorImage;
import com.watabou.utils.Random;

public class Mirrorimage extends Armor.Glyph {

	private static ItemSprite.Glowing GLOW = new ItemSprite.Glowing( 0xE0AD2F );

	@Override
	public int proc( Armor armor, Char attacker, Char defender, int damage ) {
		int level = Math.max( 0, armor.buffedLvl() );
		// lvl 0 - 20%
		// lvl 1 - 33%
		// lvl 2 - 43%
		float procChance = (1 + level) / (float)(5 + level) * procChanceMultiplier( defender );
		float powerMulti = Math.max( 1f, procChance );
		if (Random.Float() < procChance && Party.isHero(defender)) {
			ScrollOfMirrorImage.spawnImages( (com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero) defender, (int)powerMulti );
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return GLOW;
	}
}
