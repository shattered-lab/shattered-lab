/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Fused vessel: while carried, the chance that a drop becomes a pack item (the "pack loot" rule) is raised
 * by 10% at +0, 20% at +1, 30% at +2 and 40% at +3 (the fork: the chance of its own new items).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class FusedVessel extends AntiTrinket {

	{
		image = AntiSheet.FUSED_VESSEL;
	}

	public static int bonusAt( int level ){
		return 10 * (1 + Math.min( level, 3 ));
	}

	//in percent, 0 when not carried
	public static int bonusPercent(){
		int level = carried( FusedVessel.class );
		return level < 0 ? 0 : bonusAt( level );
	}

	@Override
	public String statsDesc(){
		return Messages.get( this, "stats_desc", bonusAt( Math.max( 0, buffedLvl() ) ) );
	}
}
