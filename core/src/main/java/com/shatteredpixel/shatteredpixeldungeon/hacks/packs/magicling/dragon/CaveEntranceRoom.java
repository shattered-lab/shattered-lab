/* Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.entrance.EntranceRoom;

public class CaveEntranceRoom extends EntranceRoom {

	@Override
	public int minWidth() {
		return 7;
	}

	@Override
	public int minHeight() {
		return 7;
	}

	@Override
	public int maxWidth() {
		return 7;
	}

	@Override
	public int maxHeight() {
		return 7;
	}

	@Override
	public void paint(Level level) {
		Painter.fill( level, this, Terrain.WALL_DECO );
		Painter.fill( level, this, 1, Terrain.WATER );

		int topPos = (top + 5) * level.width() + left + 4;
		Painter.set( level, topPos, Terrain.ENTRANCE );

		level.transitions.add(Dungeon.depth == DragonBranch.FIRST ? DragonBranch.wayOut(level,topPos)
				: new LevelTransition(level,topPos,LevelTransition.Type.REGULAR_ENTRANCE));
	}
}
