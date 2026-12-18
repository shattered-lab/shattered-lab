/*
 * Shattered Lab, content pack "Warped: enchantments & glyphs".
 * Crystal: from Warped Pixel Dungeon (GabriWar, GPLv3), ported there from SPS-PD.
 * Heavy blows crystallize the armor into a barrier.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.magic.glyphs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.Random;

public class Crystal extends Armor.Glyph {

	private static ItemSprite.Glowing GLOW = new ItemSprite.Glowing( 0xDDEEFF );

	@Override
	public int proc( Armor armor, Char attacker, Char defender, int damage ) {
		int level = Math.max( 0, armor.buffedLvl() );
		//only triggers on heavy blows
		if (damage < defender.HT / 10) {
			return damage;
		}
		// lvl 0 - 28.5%
		// lvl 1 - 37.5%
		// lvl 2 - 44%
		float procChance = (level + 2f) / (level + 7f) * procChanceMultiplier( defender );
		if (Random.Float() < procChance) {
			float powerMulti = Math.max( 1f, procChance );
			int shield = Math.max( 1, Math.round( damage / 4f * powerMulti ) );
			Buff.affect( defender, Barrier.class ).setShield( shield );
			defender.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( shield ), FloatingText.SHIELDING );
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return GLOW;
	}
}
