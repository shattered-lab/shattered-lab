/*
 * Shattered Lab, content pack "Warped: enchantments & glyphs".
 * Phasing: from Warped Pixel Dungeon (GabriWar, GPLv3).
 * Teleports the wearer away and turns them invisible when badly hurt. Not on boss floors.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.magic.glyphs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.watabou.utils.Random;

public class Phasing extends Armor.Glyph {

	private static ItemSprite.Glowing GLOW = new ItemSprite.Glowing( 0x66AAFF );

	@Override
	public int proc( Armor armor, Char attacker, Char defender, int damage ) {
		if (Dungeon.bossLevel()) {
			return damage;
		}
		//only triggers when the wearer is below 33% HP
		if (defender.HP > defender.HT / 3f) {
			return damage;
		}
		int level = Math.max( 0, armor.buffedLvl() );
		float procChance = (0.2f + 0.08f * level) * procChanceMultiplier( defender );
		if (Random.Float() < procChance) {
			ScrollOfTeleportation.teleportChar( defender );
			Buff.affect( defender, Invisibility.class, Invisibility.DURATION );
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return GLOW;
	}
}
