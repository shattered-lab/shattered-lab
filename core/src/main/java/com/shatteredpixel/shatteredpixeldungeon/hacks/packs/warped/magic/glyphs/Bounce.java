/*
 * Shattered Lab, content pack "Warped: enchantments & glyphs".
 * Bounce: from Warped Pixel Dungeon (GabriWar, GPLv3).
 * Knocks an adjacent attacker back.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.magic.glyphs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.Random;

public class Bounce extends Armor.Glyph {

	private static ItemSprite.Glowing GLOW = new ItemSprite.Glowing( 0x44AAFF );

	@Override
	public int proc( Armor armor, Char attacker, Char defender, int damage ) {
		int level = Math.max( 0, armor.buffedLvl() );
		// lvl 0 - 20%
		// lvl 1 - 33%
		// lvl 2 - 43%
		float procChance = (level + 1f) / (level + 5f) * procChanceMultiplier( defender );
		if (Dungeon.level.adjacent( attacker.pos, defender.pos ) && Random.Float() < procChance) {
			int oppositeHero = attacker.pos + (attacker.pos - defender.pos);
			Ballistica trajectory = new Ballistica( attacker.pos, oppositeHero, Ballistica.MAGIC_BOLT );
			WandOfBlastWave.throwChar( attacker, trajectory, 1, true, true, this );
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return GLOW;
	}
}
