// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's HolderStatue (tcpd/actors/mobs/HolderMimic.kt): a squishy living statue holding a weapon of the level
// (Fort Knox), with less health than the game's statues.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.sprites.StatueSprite;

public class HolderStatue extends Statue {

	{
		spriteClass = StatueSprite.class;

		HT = 10 + Dungeon.depth * 3;
		HP = HT;
	}
}
