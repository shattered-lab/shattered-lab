/*
 * Shattered Lab, content pack "Re-ARranged: Medic".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The 50 turns after the talent first aid treat healed the Medic (the fork's Talent.FirstAidTreatCooldown).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

public class FirstAidTreatCooldown extends FlavourBuff {

	public static final float DURATION = 50f;

	@Override
	public int icon() {
		return BuffIndicator.TIME;
	}

	@Override
	public void tintIcon( Image icon ) {
		icon.hardlight(0.2f, 1f, 0.2f);
	}

	@Override
	public float iconFadePercent() {
		return Math.max(0, visualcooldown() / DURATION);
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", dispTurns(visualcooldown()));
	}
}
