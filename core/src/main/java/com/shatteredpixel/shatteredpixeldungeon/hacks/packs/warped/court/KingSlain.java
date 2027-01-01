/*
 * Shattered Lab, content pack "Warped: the Rat King's court".
 * KingSlain: remembers on each hero that the Rat King fell, so he asks for the amulet no more (the fork keeps
 * it in its run statistics).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.court;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;

public class KingSlain extends Buff {
	{
		revivePersists = true;
	}

	@Override
	public boolean act() {
		diactivate();
		return true;
	}
}
