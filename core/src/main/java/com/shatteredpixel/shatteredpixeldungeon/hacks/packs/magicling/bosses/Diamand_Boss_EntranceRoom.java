// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.entrance.EntranceRoom;
import com.watabou.utils.Point;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.EMPTY_DECO;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.WATER;
import static com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter.fill;

public class Diamand_Boss_EntranceRoom extends EntranceRoom {
	@Override
	public int minWidth() {
		return 9;
	}

	@Override
	public int minHeight() {
		return 9;
	}

	@Override
	public int maxWidth() {
		return 9;
	}

	@Override
	public int maxHeight() {
		return 9;
	}

	@Override
	public void paint(Level level) {
		fill(level, this, Terrain.WALL);
		fill(level, this, 1, EMPTY_DECO);

		//            //level.BottleWraith(door, level, left, right, top, bottom);

		Point center = new Point((left + right) / 2, (top + bottom) / 2);
		int centerX = left + width() / 2;
		int centerY = top + height() / 2;

		Painter.fill(level, centerX - 2, centerY - 2, 5, 5, WATER);
		Painter.fill(level, centerX - 1, centerY - 1, 3, 3, EMPTY_DECO);
		Painter.set(level, centerX, centerY, Terrain.PEDESTAL);
		int topPos = (top + 4) * level.width() + left + 4;

		level.transitions.add(new LevelTransition(level, topPos, LevelTransition.Type.REGULAR_ENTRANCE));
	}
}