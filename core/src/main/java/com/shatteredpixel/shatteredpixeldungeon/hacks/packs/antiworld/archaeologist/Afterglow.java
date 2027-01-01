/*
 * Shattered Lab, content pack "Antiworld: archaeologist".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Infernal sleep: after a burst the petrified archaeologist hits harder for a while.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.archaeologist;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.OwnBuffIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

public class Afterglow extends FlavourBuff implements OwnBuffIcon {

	{
		type = buffType.POSITIVE;
	}

	@Override
	public int icon(){
		return BuffIndicator.BLESS;
	}

	@Override
	public String buffIcon(boolean large){
		return large ? ArchaeologistSheet.AFTERGLOW_LARGE : ArchaeologistSheet.AFTERGLOW;
	}

	@Override
	public float iconFadePercent(){
		return 0;
	}
}
