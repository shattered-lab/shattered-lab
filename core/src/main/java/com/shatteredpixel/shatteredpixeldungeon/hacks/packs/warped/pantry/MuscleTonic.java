/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * MuscleTonic: from Warped Pixel Dungeon (GabriWar, GPLv3). A point of strength for three of its days.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

//the strength is added in Hero.STR (WarpedHooks.strength)
public class MuscleTonic extends FlavourBuff {

	public static final float DURATION = 3 * 2500;

	{
		type = buffType.POSITIVE;
	}

	@Override
	public int icon() {
		return BuffIndicator.UPGRADE;
	}

	@Override
	public void tintIcon(Image icon) {
		icon.hardlight(0.4f, 1f, 0.4f);
	}

	@Override
	public float iconFadePercent() {
		return Math.max(0, (DURATION - visualcooldown()) / DURATION);
	}
}
