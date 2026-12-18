/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F items/PrisonKey): the ancient prison key, with a pale glow, opens the Battle level. The chest's holy hand
 * grenades stay there; with more than 99 mossy skeletons killed the hero leaves with 20 holy hand grenades,
 * and with more than 149 at night (20:00 to 06:59) also a full moonberry.
 * The full moonberry requires sprouted_items.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedClock;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedState;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.arcana.HolyHandGrenade;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;

import java.util.ArrayList;

public class PrisonKey extends SproutedKey {

	public static final String DROP = "prison_key";

	@Override
	public int levelDepth() {
		return SproutedBranch.BATTLE;
	}

	@Override
	protected int glowColor() {
		return 0xFFFFCC;
	}

	@Override
	protected boolean levelBound( Item item ) {
		return item instanceof BattleGrenade;
	}

	@Override
	protected void rewards( SproutedState s, ArrayList<Item> out ) {
		if (s.skeletons > 99) out.add( new HolyHandGrenade().quantity( 20 ) );
		if (s.skeletons > 149 && SproutedClock.night()) {
			Item berry = KeyHooks.later( "items.FullMoonberry" );
			if (berry != null) out.add( berry );
		}
	}
}
