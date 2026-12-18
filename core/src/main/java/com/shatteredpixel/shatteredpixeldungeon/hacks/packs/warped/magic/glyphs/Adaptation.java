/*
 * Shattered Lab, content pack "Warped: enchantments & glyphs".
 * Adaptation: from Warped Pixel Dungeon (GabriWar, GPLv3), ported there from SPS-PD.
 * When struck, draws power from the terrain underfoot. Earth imbue (not in 4.0.2) is replaced by barkskin.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.magic.glyphs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FireImbue;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Recharging;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.watabou.utils.Random;

public class Adaptation extends Armor.Glyph {

	private static ItemSprite.Glowing GLOW = new ItemSprite.Glowing( 0x006633 );

	@Override
	public int proc( Armor armor, Char attacker, Char defender, int damage ) {
		int level = Math.max( 0, armor.buffedLvl() );
		// lvl 0 - 25%
		// lvl 1 - 33%
		// lvl 2 - 40%
		float procChance = (level + 2f) / (level + 8f) * procChanceMultiplier( defender );
		if (Random.Float() < procChance) {
			float powerMulti = Math.max( 1f, procChance );
			float duration = Math.round( 5f * powerMulti );
			switch (Dungeon.level.map[defender.pos]) {
				case Terrain.GRASS:
					Barkskin.conditionallyAppend( defender, 2 + level / 2, Math.round( duration ) );
					break;
				case Terrain.WATER:
					Buff.prolong( defender, Haste.class, duration );
					break;
				case Terrain.HIGH_GRASS:
				case Terrain.FURROWED_GRASS:
					Buff.prolong( defender, Invisibility.class, duration );
					break;
				case Terrain.EMBERS:
					Buff.affect( defender, FireImbue.class ).set( duration );
					break;
				case Terrain.INACTIVE_TRAP:
					Buff.prolong( defender, Recharging.class, duration );
					break;
			}
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return GLOW;
	}
}
