/*
 * Shattered Lab, content pack "Sprouted: loose items".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F actors/mobs/MrDestructo2dot0.java): Mr Destructo 2.0, the upgraded turret: HP 200, defense 35, armor 35,
 * accuracy 30 + depth, and a ray of depth + 20 to depth + 32. Otherwise as Mr Destructo.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;

public class MrDestructo2dot0 extends MrDestructo {

	{
		spriteClass = ItemSprites.MrDestructo2.class;

		HP = HT = 200;
		defenseSkill = 35;
	}

	@Override protected int drMax() { return 35; }
	@Override protected int accuracy() { return 30; }
	@Override protected int rayMin() { return Dungeon.depth + 20; }
	@Override protected int rayMax() { return Dungeon.depth + 32; }
	@Override protected Item inactive() { return new InactiveMrDestructo2(); }

	public static MrDestructo2dot0 spawnAt( int pos ) {
		return spawn( new MrDestructo2dot0(), pos );
	}
}
