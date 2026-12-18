package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.temple;

import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.watabou.utils.Point;

public class TempleGateRoom extends StandardRoom {

	@Override
	public int minWidth() { return 8; }
	public int maxWidth() { return 12; }

	@Override
	public int minHeight() { return 8; }
	public int maxHeight() { return 12; }

	@Override
	public void paint(Level level) {
		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1 , Terrain.EMPTY );

		for (Door door : connected.values()) {
			door.set( Door.Type.REGULAR );
		}

		Point c = center();

		Painter.fill( level, c.x-1, c.y-1, 3, 2, Terrain.WALL );
		Painter.fill( level, c.x, c.y, 1, 1, Terrain.EMPTY );
		Painter.fill( level, c.x-1, c.y+1, 3, 1, Terrain.EMPTY_SP );

		int entranceCell = level.pointToCell(c);

		level.transitions.add(new LevelTransition(level,
				entranceCell,
				LevelTransition.Type.BRANCH_EXIT,
				Dungeon.depth,
				TempleBranch.ID,
				LevelTransition.Type.BRANCH_ENTRANCE));
		Painter.set(level, entranceCell, Terrain.UNLOCKED_EXIT);
	}
}
