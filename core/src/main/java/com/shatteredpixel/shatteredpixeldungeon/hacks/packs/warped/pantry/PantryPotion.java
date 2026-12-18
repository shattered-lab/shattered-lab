/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * PantryPotion: base of the pack's stand-alone potions, which have a fixed look and are always known
 * (they are not part of the random potion colours).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.Elixir;

//it extends Elixir so the game's transmutation and recycling skip it: they only know the vanilla potions
public abstract class PantryPotion extends Elixir {

	protected abstract int sprite();

	@Override
	public void reset() {
		super.reset();
		image = sprite();
	}

	@Override
	public boolean isKnown() {
		return true;
	}
}
