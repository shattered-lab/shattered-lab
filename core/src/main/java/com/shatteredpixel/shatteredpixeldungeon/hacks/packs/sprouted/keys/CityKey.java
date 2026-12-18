/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F items/CityKey): the ancient city key, with a golden glow, opens the gold vault. With more than 99 kills of
 * each of the four (gnoll archers, mossy skeletons, albino piranhas, gold thieves) the hero leaves with a
 * golden dungeon nut.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedState;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.GoldenNut;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;

import java.util.ArrayList;

public class CityKey extends SproutedKey {

	public static final String DROP = "city_key";

	@Override
	public int levelDepth() {
		return SproutedBranch.VAULT;
	}

	@Override
	protected int glowColor() {
		return 0xCCAA44;
	}

	@Override
	protected void rewards( SproutedState s, ArrayList<Item> out ) {
		if (s.goldThieves > 99 && s.skeletons > 99 && s.albinos > 99 && s.archers > 99) out.add( new GoldenNut() );
	}
}
