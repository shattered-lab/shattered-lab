/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (actors/mobs/minions/Sheep.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions;

//tier 2 defense minion: a woolly tank that draws the enemies' attacks; one tank at a time
public class Sheep extends Minion {

	{
		spriteClass = MinionSprites.SheepSprite.class;
		isTanky = true;
	}
}
