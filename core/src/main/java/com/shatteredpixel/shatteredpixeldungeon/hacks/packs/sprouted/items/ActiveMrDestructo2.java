/*
 * Shattered Lab, content pack "Sprouted: loose items".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F items/ActiveMrDestructo2.java): "It reads, MR DESTRUCTO 2.0." As Mr Destructo, for the stronger turret.
 * The well of transmutation turns an active Mr Destructo into this one.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items;

public class ActiveMrDestructo2 extends ActiveMrDestructo {

	{
		image = ItemSheet.ACTIVE_MR_DESTRUCTO2;
	}

	@Override
	protected void spawn( int cell ) {
		MrDestructo2dot0.spawnAt( cell );
	}
}
