/*
 * Shattered Lab, content pack "Summoning: Abyss".
 * CircleRoom: ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3),
 * based on Shattered Pixel Dungeon by Evan Debenham (levels/rooms/standard/CircleRoom.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.abyss;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;

public class CircleRoom extends StandardRoom {

	@Override
	public int minWidth() {
		return Math.max(4, super.minWidth());
	}

	@Override
	public int minHeight() {
		return Math.max(4, super.minHeight());
	}

	@Override
	public float[] sizeCatProbs() {
		return new float[]{8, 4, 2};
	}

	@Override
	public void paint(Level level) {
		Painter.fill(level, this, Terrain.WALL);
		Painter.fillEllipse(level, this, 1, Terrain.EMPTY);

		for (Door door : connected.values()) {
			door.set(Door.Type.REGULAR);
			if (door.x == left || door.x == right) {
				Painter.drawInside(level, this, door, width() / 2, Terrain.EMPTY);
			} else {
				Painter.drawInside(level, this, door, height() / 2, Terrain.EMPTY);
			}
		}
	}
}
