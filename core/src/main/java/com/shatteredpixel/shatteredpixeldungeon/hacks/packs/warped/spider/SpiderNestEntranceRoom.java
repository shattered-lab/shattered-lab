// From Warped Pixel Dungeon by GabriWar (GPLv3), based on Remixed Dungeon by NYRDS.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.spider;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Point;

public class SpiderNestEntranceRoom extends StandardRoom {

	@Override
	public float[] sizeCatProbs() {
		return new float[]{0, 1, 0};
	}

	@Override
	public void paint(Level level) {
		Painter.fill(level, this, Terrain.WALL);
		Painter.fill(level, this, 1, Terrain.EMPTY);

		for (Room.Door door : connected.values()) {
			door.set(Room.Door.Type.REGULAR);
		}

		int entrance = level.pointToCell(random(2));

		level.transitions.add(new LevelTransition(level, entrance,
				LevelTransition.Type.BRANCH_EXIT,
				SpiderBranch.FIRST,
				SpiderBranch.ID,
				LevelTransition.Type.REGULAR_ENTRANCE));
		Painter.set(level, entrance, Terrain.EXIT);

		Mouth mouth = new Mouth();
		mouth.pos(entrance, level);
		level.customTiles.add(mouth);

		for (Point p : getPoints()) {
			int cell = level.pointToCell(p);
			if (level.map[cell] == Terrain.EMPTY && level.distance(cell, entrance) <= 2) {
				Painter.set(level, p, Terrain.GRASS);
			}
		}
	}

	@Override
	public int maxConnections(int direction) {
		if (direction == ALL) return 2;
		return super.maxConnections(direction);
	}

	//kept apart from the floor's exit, so the two ways down are not confused
	@Override
	public boolean canConnect(Room r) {
		if (r.isExit()) return false;
		return super.canConnect(r);
	}

	@Override
	public boolean canMerge(Level l, Room other, Point p, int mergeTerrain) {
		return false;
	}

	@Override
	public boolean canPlaceCharacter(Point p, Level l) {
		return false;
	}

	@Override
	public boolean canPlaceItem(Point p, Level l) {
		return false;
	}

	@Override
	public boolean canPlaceTrap(Point p) {
		return false;
	}

	@Override
	public boolean canPlaceWater(Point p) {
		return false;
	}

	@Override
	public boolean canPlaceGrass(Point p) {
		return false;
	}

	public static class Mouth extends CustomTilemap {

		{
			texture = WarpedSpider.DIR + "branch_stairs.png";
			tileW = tileH = 1;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map(new int[]{0}, 1);
			return v;
		}

		@Override
		public String name(int tileX, int tileY) {
			return Messages.get(SpiderNestEntranceRoom.class, "mouth_name");
		}

		@Override
		public String desc(int tileX, int tileY) {
			return Messages.get(SpiderNestEntranceRoom.class, "mouth_desc");
		}
	}
}
