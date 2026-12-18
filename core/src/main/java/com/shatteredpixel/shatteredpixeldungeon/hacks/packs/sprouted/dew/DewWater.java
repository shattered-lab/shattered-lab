/*
 * Shattered Lab, content pack "Sprouted: dew".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the dew water of the vial's WATER action (F actors/blobs/Water). It spreads like a gas and grows grass on
 * bare floor, and high grass where it is deep. Unlike the game's Regrowth it roots nobody.
 * Port note: as 4.0.2's Regrowth, it grows no high grass under a creature or over a plant.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.LeafParticle;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;

public class DewWater extends Blob {

	@Override
	protected void evolve() {
		super.evolve();

		if (volume > 0) {
			int cell;
			for (int i = area.left; i < area.right; i++) {
				for (int j = area.top; j < area.bottom; j++) {
					cell = i + j * Dungeon.level.width();
					if (off[cell] > 0) {
						int c = Dungeon.level.map[cell];
						int c1 = c;
						boolean free = Actor.findChar( cell ) == null && Dungeon.level.plants.get( cell ) == null;
						if (c == Terrain.EMPTY || c == Terrain.EMBERS || c == Terrain.EMPTY_DECO) {
							c1 = cur[cell] > 9 && free ? Terrain.HIGH_GRASS : Terrain.GRASS;
						} else if (c == Terrain.GRASS && cur[cell] > 9 && free) {
							c1 = Terrain.HIGH_GRASS;
						}
						if (c1 != c) {
							Level.set( cell, c1 );
							GameScene.updateMap( cell );
						}
					}
				}
			}
			Dungeon.observe();
		}
	}

	@Override
	public void use( BlobEmitter emitter ) {
		super.use( emitter );
		emitter.start( LeafParticle.LEVEL_SPECIFIC, 0.2f, 0 );
	}
}
