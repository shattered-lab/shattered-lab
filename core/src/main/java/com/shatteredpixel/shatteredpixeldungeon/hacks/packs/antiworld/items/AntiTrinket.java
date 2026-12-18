/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Base of the pack's trinkets: upgrades cost 6 + 2 x level energy, as the game's own, and level() reads the
 * level of a carried trinket (Trinket.trinketLevel is protected).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;

public abstract class AntiTrinket extends Trinket {

	@Override
	protected int upgradeEnergyCost(){
		return 6 + 2 * level();
	}

	//-1 when the hero carries none
	public static int carried( Class<? extends Trinket> type ){
		return trinketLevel( type );
	}
}
