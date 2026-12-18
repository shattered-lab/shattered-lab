/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F actors/mobs/SkeletonHand2.java): the Skeleton King's rooting hand, the burning hand's twin. Half of its
 * hits on the hero root the hero for 20 turns and send the hand away until the roots let go. It has the
 * burning hand's picture without the flames (the fork has none of its own).
 * Port note: the fork named it "skeleton king", a slip: it is a skeleton hand.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;

public class SkeletonHand2 extends SkeletonHand1 {

	{
		spriteClass = BossSprites.SkeletonHandRoots.class;
	}

	@Override
	protected boolean marked( Char enemy ) {
		return enemy.buff( Roots.class ) != null;
	}

	@Override
	protected void mark( Char enemy ) {
		Buff.prolong( enemy, Roots.class, 20 );
	}
}
