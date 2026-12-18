/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F items/CavesKey): the ancient caves key, with a dark glow, opens the fishing cave. The fishing bombs stay
 * there; with more than 99 albino piranhas killed the hero leaves with 10 each of moonberries, cloud berries,
 * blue berries and black berries, and at night (20:00 to 06:59) also a full moonberry.
 * Both types of moonberry require sprouted_items.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedClock;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedState;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.Blackberry;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.Blueberry;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.Cloudberry;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;

import java.util.ArrayList;

public class CavesKey extends SproutedKey {

	public static final String DROP = "caves_key";

	@Override
	public int levelDepth() {
		return SproutedBranch.FISHING;
	}

	@Override
	protected int glowColor() {
		return 0x000000;
	}

	@Override
	protected boolean levelBound( Item item ) {
		return item instanceof FishingBomb;
	}

	@Override
	protected void rewards( SproutedState s, ArrayList<Item> out ) {
		if (s.albinos <= 99) return;
		Item moon = KeyHooks.later( "items.Moonberry" );
		if (moon != null) out.add( moon.quantity( 10 ) );
		out.add( new Cloudberry().quantity( 10 ) );
		out.add( new Blueberry().quantity( 10 ) );
		out.add( new Blackberry().quantity( 10 ) );
		if (SproutedClock.night()) {
			Item full = KeyHooks.later( "items.FullMoonberry" );
			if (full != null) out.add( full );
		}
	}
}
