package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.temple;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;

import java.util.ArrayList;

public class MimicInTheGrassChamber extends Chamber {

	{
		isBuildWithStructure = false;
	}

	@Override
	public void build() {
		super.build();

		Painter.fill(level, innerRoom, Terrain.FURROWED_GRASS);
		Painter.set(level, center, Terrain.PEDESTAL);

		ArrayList<Integer> randomPos = randomRoomPos(32);
		for (int pos : randomPos) {
			TempleEbonyMimic mimic = new TempleEbonyMimic();
			mimic.items = new ArrayList<>();
			mimic.setLevel(Dungeon.scalingDepth());
			mimic.pos = pos;
			level.mobs.add(mimic);
		}
	}
}
