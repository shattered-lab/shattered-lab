/*
 * Shattered Lab, content pack "Sprouted: loose items".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F items/SeekingClusterBombItem.java): the seeking cluster bomb. As the seeking bomb, but the bomb it
 * releases (SeekingClusterBombNPC) bursts into blasts around it. In the fork the rogue crafts it past level 29.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items;

public class SeekingClusterBombItem extends SeekingBombItem {

	{
		image = ItemSheet.SEEKING_CLUSTER_BOMB;
	}

	@Override
	protected void release( int cell ) {
		SeekingClusterBombNPC.spawnAt( cell );
	}
}
