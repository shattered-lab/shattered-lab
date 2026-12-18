/*
 * Shattered Lab, content pack "Antiworld: monsters".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * JackInTheBox (HardMobs.JackInTheBox): a small demon of the halls.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mobs;

public class JackInTheBox extends HardMob {

	{
		spriteClass = AntiMobSprites.JackInTheBox.class;
		stats( 30, 4, 8, 22, 10, 1, 3, 30 );
		properties.add( Property.DEMONIC );
	}
}
