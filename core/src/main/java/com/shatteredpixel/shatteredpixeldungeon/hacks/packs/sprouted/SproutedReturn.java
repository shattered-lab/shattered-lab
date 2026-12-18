/*
 * Shattered Lab, shared code of the Sprouted packs.
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c.
 *
 * Where the hero came from before a Sprouted portal item (key, book, trophy) took them away: the depth, the
 * branch and the cell. The fork kept this on each portal item (returnDepth, returnPos); here it is one hero
 * buff with no icon, read by SproutedPortal.back().
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.watabou.utils.Bundle;

public class SproutedReturn extends Buff {

	{
		type = buffType.NEUTRAL;
		revivePersists = true;
	}

	public int depth, branch, pos = -1;

	public void set(int depth, int branch, int pos){
		this.depth = depth;
		this.branch = branch;
		this.pos = pos;
	}

	@Override
	public boolean act() {
		diactivate();
		return true;
	}

	private static final String DEPTH = "depth", BRANCH = "branch", POS = "pos";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(DEPTH, depth);
		bundle.put(BRANCH, branch);
		bundle.put(POS, pos);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		depth = bundle.getInt(DEPTH);
		branch = bundle.getInt(BRANCH);
		pos = bundle.getInt(POS);
	}
}
