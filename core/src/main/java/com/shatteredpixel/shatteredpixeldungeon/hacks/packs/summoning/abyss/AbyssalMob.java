/*
 * Shattered Lab, content pack "Summoning: Abyss".
 * AbyssalMob: ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3),
 * based on Shattered Pixel Dungeon by Evan Debenham (actors/mobs/AbyssalMob.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.abyss;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.utils.Bundle;

public abstract class AbyssalMob extends Mob {

	public boolean spawned = false;

	@Override
	protected boolean act() {
		if (!spawned) {
			spawned = true;
			if (abyssLevel() > 0) {
				HP = HT = Math.round(HT * 1.25f * abyssLevel());
				defenseSkill += abyssLevel() * 3;
			}
		}

		return super.act();
	}

	private static final String SPAWNED = "spawned";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(SPAWNED, spawned);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		spawned = bundle.getBoolean(SPAWNED);
	}

	public int abyssLevel() {
		return AbyssBranch.scale();
	}
}
