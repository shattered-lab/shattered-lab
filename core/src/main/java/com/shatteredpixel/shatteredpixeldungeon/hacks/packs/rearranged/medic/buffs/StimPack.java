/*
 * Shattered Lab, content pack "Re-ARranged: Medic".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * Stimpack: +60% accuracy and +30% damage for the one who has it (Char.attack). The fork's syringe icon is
 * replaced by the game's upgrade icon tinted the fork's blue.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

public class StimPack extends FlavourBuff {

	{
		type = buffType.POSITIVE;
		announced = true;
	}

	@Override
	public int icon() {
		return BuffIndicator.UPGRADE;
	}

	@Override
	public void tintIcon( Image icon ) {
		icon.hardlight(0x35A8E9);
	}

	@Override
	public float iconFadePercent() {
		return Math.max(0, (5 - visualcooldown()) / 5);
	}
}
