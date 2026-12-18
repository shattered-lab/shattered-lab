/*
 * Shattered Lab, content pack "Antiworld: Rat City".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * RatCityPainter: rooms are never merged and doors are never hidden (only the secret houses hide theirs);
 * the floors of houses and bridges are wooden, except one house in six that keeps its stone floor. No water,
 * grass or traps are painted (the trap room has its own).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.RegularPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.connection.ConnectionRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class RatCityPainter extends RegularPainter {

	@Override
	protected boolean mergeRooms( Level l, Room r, Room n, Point start, int mergeTerrain ){
		return false;
	}

	@Override
	public float hiddenDoorChance( Level l ){
		return 0;
	}

	@Override
	protected void decorate( Level level, ArrayList<Room> rooms ){
		for (Room room : rooms){
			if (!(room instanceof StandardRoom) && !(room instanceof ConnectionRoom)) continue;
			boolean stone = room instanceof StandardRoom && Random.Int( 6 ) == 0;
			if (stone) continue;
			for (Point p : room.getPoints()){
				int c = level.pointToCell( p );
				if (level.map[c] == Terrain.EMPTY) level.map[c] = Terrain.EMPTY_SP;
			}
		}
	}
}
