/*
 * Shattered Lab, content pack "Warped: enchantments & glyphs".
 * Satisfying: from Warped Pixel Dungeon (GabriWar, GPLv3).
 * A chance to restore the wearer's hunger when struck.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.magic.glyphs;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.watabou.utils.Random;

public class Satisfying extends Armor.Glyph {

	private static ItemSprite.Glowing GLOW = new ItemSprite.Glowing( 0xFFFFFF, 1.5f );

	@Override
	public int proc( Armor armor, Char attacker, Char defender, int damage ) {
		int level = Math.max( 0, armor.buffedLvl() );
		float procChance = 0.25f * procChanceMultiplier( defender );
		float powerMulti = Math.max( 1f, procChance );
		if (Random.Float() < procChance && Party.isHero(defender)) {
			Buff.affect( defender, Hunger.class ).affectHunger( Math.max( 1, Math.round( damage * 0.1 * (level + 1) ) * powerMulti ) );
			SpellSprite.show( defender, SpellSprite.FOOD );
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return GLOW;
	}
}
