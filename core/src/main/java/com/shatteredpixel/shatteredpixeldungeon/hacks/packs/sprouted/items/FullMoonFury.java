/*
 * Shattered Lab, content pack "Sprouted: loose items".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * Full Moon Fury (F actors/buffs/FullMoonStrength), from a full moon berry. It keeps the Moon Fury going for
 * max(2, deepest floor / 5 + 3) hits, at night (20:00 to 06:59) max(8, deepest floor / 5 + 9). It has no
 * icon of its own, as in the fork: the Moon Fury icon shows the hits left.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items;

import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedClock;
import com.watabou.utils.Bundle;

public class FullMoonFury extends Buff {

	{
		type = buffType.POSITIVE;
	}

	//set when the buff is made, as the fork's field initializer (integer division, as there)
	private int hits = SproutedClock.night()
			? Math.max( 8, Statistics.deepestFloor / 5 + 9 )
			: Math.max( 2, Statistics.deepestFloor / 5 + 3 );

	public int hits() {
		return hits;
	}

	//F FullMoonStrength.detach: one hit is used, the buff ends at 0
	public void hit() {
		hits--;
		if (hits <= 0) detach();
	}

	private static final String HITS = "hits";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( HITS, hits );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		hits = bundle.getInt( HITS );
	}
}
