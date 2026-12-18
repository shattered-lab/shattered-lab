/*
 * Shattered Lab, content pack "Summoning: Abyss".
 * BarricadeRoom: ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3),
 * based on Shattered Pixel Dungeon by Evan Debenham (levels/rooms/standard/BarricadeRoom.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.abyss;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.PatchRoom;

public class BarricadeRoom extends PatchRoom {

	@Override
	public int minWidth() {
		return Math.max(5, super.minWidth());
	}

	@Override
	public int minHeight() {
		return Math.max(5, super.minHeight());
	}

	@Override
	public float[] sizeCatProbs() {
		return new float[]{8, 4, 1};
	}

	@Override
	protected float fill() {
		float fill = 0.65f + (width() * height()) / 400f;
		while (fill > 0.9f) fill /= 1.5f;
		return fill;
	}

	@Override
	protected int clustering() {
		return 3;
	}

	@Override
	protected boolean ensurePath() {
		return true;
	}

	@Override
	protected boolean cleanEdges() {
		return true;
	}

	@Override
	public void paint(Level level) {
		Painter.fill(level, this, Terrain.WALL);
		Painter.fill(level, this, 1, Terrain.EMPTY);
		for (Door door : connected.values()) {
			door.set(Door.Type.EMPTY);
		}

		setupPatch(level);
		fillPatch(level, Terrain.BARRICADE);
	}
}
