/*
 * Shattered Lab, content pack "Summoning: Abyss".
 * TimedShrink: ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3),
 * based on Shattered Pixel Dungeon by Evan Debenham (actors/buffs/TimedShrink.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.abyss;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

public class TimedShrink extends FlavourBuff {

	public static final float DURATION = 20f;

	{
		type = buffType.POSITIVE;
		announced = true;
	}

	@Override
	public int icon() {
		return BuffIndicator.MOMENTUM;
	}

	@Override
	public void tintIcon(Image icon) {
		icon.tint(0.5f, 0, 1, 0.75f);
	}

	@Override
	public float iconFadePercent() {
		return Math.max(0, (DURATION - visualcooldown()) / DURATION);
	}

	//the fork's SHRUNK sprite state (scale 0.75, back to 1); kept relative here so the small dragon's 0.5 scale survives
	private float baseScale = -1;

	@Override
	public void fx(boolean on) {
		if (target == null || target.sprite == null) return;
		if (on) {
			if (baseScale < 0) baseScale = target.sprite.scale.x;
			target.sprite.scale.set(baseScale * 0.75f);
		} else {
			target.sprite.scale.set(baseScale < 0 ? 1f : baseScale);
			baseScale = -1;
		}
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", dispTurns());
	}
}
