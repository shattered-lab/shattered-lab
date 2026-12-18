/*
 * Shattered Lab, content pack "Antiworld: monsters".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * OrdinaryDemon (HardMobs.OrdinaryDemon): just a demon of the halls.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mobs;

public class OrdinaryDemon extends HardMob {

	{
		spriteClass = AntiMobSprites.OrdinaryDemon.class;
		stats( 90, 15, 25, 32, 22, 7, 12, 30 );
		properties.add( Property.DEMONIC );
	}
}
