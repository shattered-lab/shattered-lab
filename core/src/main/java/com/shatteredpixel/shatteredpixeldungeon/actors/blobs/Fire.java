/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.blobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;

public class Fire extends Blob {

	@Override
	protected void evolve() {

		boolean[] flamable = Dungeon.level.flamable;
		int cell;
		int fire;
		
		Freezing freeze = (Freezing)Dungeon.level.blobs.get( Freezing.class );

		boolean observe = false;

		for (int i = area.left-1; i <= area.right; i++) {
			for (int j = area.top-1; j <= area.bottom; j++) {
				cell = i + j*Dungeon.level.width();
				if (cur[cell] > 0) {
					
					if (freeze != null && freeze.volume > 0 && freeze.cur[cell] > 0){
						freeze.clear(cell);
						off[cell] = cur[cell] = 0;
						continue;
					}

					burn( cell );

					fire = com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.ColdTerrain.fireNext(cur[cell]); //SHD
					if (fire <= 0 && flamable[cell]) {

						Dungeon.level.destroy( cell );

						observe = true;
						GameScene.updateMap( cell );

					}

				} else if ((freeze == null || freeze.volume <= 0 || freeze.cur[cell] <= 0) && !com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel.eternalFlames()) { //SHD

					if (flamable[cell]
							&& (cur[cell-1] > 0
							|| cur[cell+1] > 0
							|| cur[cell-Dungeon.level.width()] > 0
							|| cur[cell+Dungeon.level.width()] > 0)) {
						if (!com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.ColdTerrain.spreadFire(cell)) { off[cell] = 0; continue; } //SHD
						fire = 4;
						burn( cell );
						area.union(i, j);
					} else {
						fire = 0;
					}

				} else {
					fire = 0;
				}

				if (cur[cell] > 0 && com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel.eternalFlames()) fire = 4; //SHD
				volume += (off[cell] = fire);
			}
		}

		if (observe) {
			Dungeon.observe();
		}
	}
	
	@Override public void seed(com.shatteredpixel.shatteredpixeldungeon.levels.Level level,int cell,int amount) { //SHD: Gehenna's fire lasts twice as long.
		super.seed(level,cell,(level instanceof com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.gehenna.GehennaLevel || level instanceof com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.gehenna.GehennaBossLevel) ? amount*2 : amount); //SHD
	} //SHD

	public static void burn( int pos ) {
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.dinosaur.DinosaurTerrain.melt(Dungeon.level,pos,true); //SHD: melt amber and fossils
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.ColdTerrain.melt(pos); //SHD
		Char ch = Actor.findChar( pos );
		if (ch != null && !ch.isImmune(Fire.class)) {
			Buff.affect( ch, Burning.class ).reignite( ch );
		}
		
		Heap heap = Dungeon.level.heaps.get( pos );
		if (heap != null) {
			heap.burn();
		}

		Plant plant = Dungeon.level.plants.get( pos );
		if (plant != null){
			plant.wither();
		}
	}
	
	@Override
	public void use( BlobEmitter emitter ) {
		super.use( emitter );
		emitter.pour( FlameParticle.FACTORY, 0.03f );
	}
	
	@Override
	public String tileDesc() {
		return Messages.get(this, "desc");
	}
}
