/*
 * Shattered Lab, content pack "Summoning: items".
 * Fragile: from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Weapon curse (it was in the game before 2.0): the weapon loses damage with every hit, down to a quarter.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items.curses;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.utils.Bundle;

public class Fragile extends Weapon.Enchantment {

	private static ItemSprite.Glowing BLACK = new ItemSprite.Glowing(0x000000);
	private int hits = 0;

	@Override
	public int proc(Weapon weapon, Char attacker, Char defender, int damage) {
		//degrades from 100% to 25% damage over 150 hits
		damage *= (1f - hits * 0.005f);
		if (hits < 150) hits++;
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

	private static final String HITS = "hits";

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		hits = bundle.getInt(HITS);
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(HITS, hits);
	}
}
