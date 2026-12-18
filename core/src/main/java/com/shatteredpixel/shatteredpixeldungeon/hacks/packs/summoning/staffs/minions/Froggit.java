/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (actors/mobs/minions/Froggit.java). The name and look are Undertale's Froggit.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;

//tier 1 melee minion: blocks a flat 2 damage of every hit (4 at rank III)
public class Froggit extends Minion {

	{
		spriteClass = MinionSprites.FroggitSprite.class;
		stats.baseDefense = 1;
	}

	public int flatBlock(){
		return lvl() >= 2 ? 4 : 2;
	}

	@Override
	public int defenseProc(Char enemy, int damage){
		return super.defenseProc(enemy, Math.max(0, damage - flatBlock()));
	}
}
