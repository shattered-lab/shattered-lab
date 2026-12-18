/*
 * Shattered Lab, content pack "Experienced: arena".
 * ArenaOverload: from Experienced Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * The fork's Overload as the arena puts it on its monsters: the death of one brings two more.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.arena;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

public class ArenaOverload extends FlavourBuff {

	public static final float DURATION = 200f;

	{
		type = buffType.POSITIVE;
		announced = true;
	}

	@Override
	public int icon() {
		return BuffIndicator.BLESS;
	}

	@Override
	public float iconFadePercent() {
		return Math.max(0, (DURATION - visualcooldown()) / DURATION);
	}

	@Override
	public void tintIcon(Image icon) {
		icon.hardlight(1f, 1f, 0f);
	}

	@Override
	public String toString() {
		return Messages.get(this, "name");
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", dispTurns());
	}
}
