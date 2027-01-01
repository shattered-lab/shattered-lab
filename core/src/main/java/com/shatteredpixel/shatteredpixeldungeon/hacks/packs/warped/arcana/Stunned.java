/*
 * Shattered Lab, content pack "Warped: wands, rings, artifacts & bombs".
 * Stunned: from Warped Pixel Dungeon (GabriWar, GPLv3), originally Overgrown Pixel Dungeon's.
 * Divides movement speed by 8 (WarpedHooks.speed).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.arcana;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

public class Stunned extends FlavourBuff {

	public static final float DURATION = 10f;

	{
		type = buffType.NEGATIVE;
		announced = true;
	}

	@Override
	public int icon() {
		return BuffIndicator.DAZE;
	}

	@Override
	public void tintIcon(Image icon) {
		icon.hardlight(1f, 1f, 0.4f);
	}

	@Override
	public float iconFadePercent() {
		return Math.max(0, (DURATION - visualcooldown()) / DURATION);
	}
}
