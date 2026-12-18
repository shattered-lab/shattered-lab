/*
 * Shattered Lab, content pack "Warped: Frozen Caves".
 * FrozenEntranceRoom: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon by Evan
 * Debenham). The Halls-side mouth of the Frozen Caves on Halls floor 22: a room with a rimed opening going
 * down into the ice, shown with the ice tiles' stairs so it isn't taken for the floor's own way down. The
 * game builds it into floor 22 only while the pack is on (FrozenBranch.mainRoom, Branches.mainRooms).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.frozen;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Point;

public class FrozenEntranceRoom extends StandardRoom {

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

		//arriving by the first floor's stairs up: REGULAR_ENTRANCE marks the way in as the Halls
		level.transitions.add(new LevelTransition(level, entrance,
				LevelTransition.Type.BRANCH_EXIT,
				FrozenBranch.FIRST,
				FrozenBranch.ID,
				LevelTransition.Type.REGULAR_ENTRANCE));
		Painter.set(level, entrance, Terrain.EXIT);

		Mouth mouth = new Mouth();
		mouth.pos(entrance, level);
		level.customTiles.add(mouth);

		//a little frost creeps out around the opening
		for (Point p : getPoints()) {
			int cell = level.pointToCell(p);
			if (level.map[cell] == Terrain.EMPTY && level.distance(cell, entrance) <= 2) {
				Painter.set(level, p, Terrain.EMPTY_DECO);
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

	//the opening: the stairs of the ice tiles over the Halls' own
	public static class Mouth extends CustomTilemap {

		{
			texture = FrozenSprites.DIR + "tiles_frozen.png";
			tileW = tileH = 1;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map(new int[]{DungeonTileSheet.EXIT}, 1);
			return v;
		}

		@Override
		public String name(int tileX, int tileY) {
			return Messages.get(FrozenEntranceRoom.class, "mouth_name");
		}

		@Override
		public String desc(int tileX, int tileY) {
			return Messages.get(FrozenEntranceRoom.class, "mouth_desc");
		}
	}
}
