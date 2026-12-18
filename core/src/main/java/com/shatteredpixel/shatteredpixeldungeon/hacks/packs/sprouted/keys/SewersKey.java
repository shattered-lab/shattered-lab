/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F items/SewersKey): the ancient sewers key, with a green glow, opens the Field. The forest darts of the
 * Field stay there; with more than 99 gnoll archers killed the hero leaves with 30 forest darts.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedState;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.missiles.ForestDart;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;

import java.util.ArrayList;

public class SewersKey extends SproutedKey {

	public static final String DROP = "sewers_key";

	@Override
	public int levelDepth() {
		return SproutedBranch.FIELD;
	}

	@Override
	protected int glowColor() {
		return 0x00FF00;
	}

	@Override
	protected boolean levelBound( Item item ) {
		return item instanceof FieldDart;
	}

	@Override
	protected void rewards( SproutedState s, ArrayList<Item> out ) {
		if (s.archers > 99) out.add( new ForestDart().quantity( 30 ) );
	}
}
