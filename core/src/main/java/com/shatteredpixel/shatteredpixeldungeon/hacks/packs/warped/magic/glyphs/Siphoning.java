/*
 * Shattered Lab, content pack "Warped: enchantments & glyphs".
 * Siphoning: from Warped Pixel Dungeon (GabriWar, GPLv3), ported there from SPS-PD.
 * Drains life from attackers and gives it to the wearer.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.magic.glyphs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.Random;

public class Siphoning extends Armor.Glyph {

	private static ItemSprite.Glowing GLOW = new ItemSprite.Glowing( 0x550033 );

	@Override
	public int proc( Armor armor, Char attacker, Char defender, int damage ) {
		int level = Math.max( 0, armor.buffedLvl() );
		// lvl 0 - 10%
		// lvl 1 - 18%
		// lvl 2 - 25%
		float procChance = (level + 1f) / (level + 10f) * procChanceMultiplier( defender );
		if (attacker.alignment != defender.alignment && Random.Float() < procChance) {
			float powerMulti = Math.max( 1f, procChance );
			int drain = Random.NormalIntRange( 1, 2 + level );
			drain = Math.max( 1, Math.round( drain * powerMulti ) );
			attacker.damage( drain, this );
			attacker.sprite.emitter().burst( ShadowParticle.UP, 5 );
			int healAmt = Math.min( drain, defender.HT - defender.HP );
			if (healAmt > 0 && defender.isAlive()) {
				defender.HP += healAmt;
				defender.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( healAmt ), FloatingText.HEALING );
			}
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return GLOW;
	}
}
