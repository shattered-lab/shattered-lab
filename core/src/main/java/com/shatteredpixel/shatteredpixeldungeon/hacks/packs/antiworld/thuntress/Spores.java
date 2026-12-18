/* Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.thuntress;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

public class Spores extends Buff {
	private int elapsed;
	{ type = buffType.NEGATIVE; }

	@Override public boolean act() {
		if (!target.isAlive()) {
			detach();
			return true;
		}
		if (++elapsed >= Colony.interval()) {
			elapsed = 0;
			target.damage(Colony.sporeDamage(), this);
		}
		spend(TICK);
		return true;
	}

	@Override public void detach() {
		if (target != null && target.isAlive() && Actor.chars().contains(target)) return;
		super.detach();
	}

	@Override public int icon() {
		return BuffIndicator.POISON;
	}

	@Override public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("elapsed", elapsed);
	}

	@Override public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		elapsed = bundle.getInt("elapsed");
	}
}
