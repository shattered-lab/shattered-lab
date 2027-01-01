/*
 * Shattered Lab, content pack "Warped: enchantments & glyphs".
 * Purity: from Warped Pixel Dungeon (GabriWar, GPLv3), ported there from SPS-PD.
 * Washes away all harmful effects when the wearer is struck.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.magic.glyphs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LostInventory;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing;
import com.watabou.utils.Random;

public class Purity extends Armor.Glyph {

	private static ItemSprite.Glowing GLOW = new ItemSprite.Glowing( 0xFFFFCC );

	@Override
	public int proc( Armor armor, Char attacker, Char defender, int damage ) {
		int level = Math.max( 0, armor.buffedLvl() );
		// lvl 0 - 10%
		// lvl 1 - 18%
		// lvl 2 - 25%
		float procChance = (level + 1f) / (level + 10f) * procChanceMultiplier( defender );
		if (Random.Float() < procChance) {
			float powerMulti = Math.max( 1f, procChance );
			//cleanses all debuffs, plus a short period of debuff immunity
			cleanseHarms( defender, Math.round( powerMulti ) );
			defender.sprite.emitter().start( Speck.factory( Speck.LIGHT ), 0.2f, 3 );
		}
		return damage;
	}

	//PotionOfCleansing.cleanse, but it is no meal
	private static void cleanseHarms( Char ch, float duration ) {
		for (Buff b : ch.buffs()) {
			if (b.type == Buff.buffType.NEGATIVE && !(b instanceof AllyBuff) && !(b instanceof LostInventory)) {
				b.detach();
			}
		}
		Buff.prolong( ch, PotionOfCleansing.Cleanse.class, duration );
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return GLOW;
	}
}
