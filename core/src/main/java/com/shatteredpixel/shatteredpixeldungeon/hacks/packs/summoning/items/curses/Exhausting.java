/*
 * Shattered Lab, content pack "Summoning: items".
 * Exhausting: from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Weapon curse (it was in the game before 2.0): a hit now and then weakens the hero.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items.curses;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.utils.Random;

public class Exhausting extends Weapon.Enchantment {

	private static ItemSprite.Glowing BLACK = new ItemSprite.Glowing(0x000000);

	@Override
	public int proc(Weapon weapon, Char attacker, Char defender, int damage) {
		float procChance = 1 / 15f * procChanceMultiplier(attacker);
		if (Party.isHero(attacker) && Random.Float() < procChance) {
			Buff.affect(attacker, Weakness.class, Random.NormalIntRange(5, 20));
		}
		return damage;
	}

	@Override
	public boolean curse() {
		return true;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return BLACK;
	}
}
