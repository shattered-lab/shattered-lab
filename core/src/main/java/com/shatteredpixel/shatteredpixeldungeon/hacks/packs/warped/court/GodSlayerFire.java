/*
 * Shattered Lab, content pack "Warped: the Rat King's court".
 * GodSlayerFire: red fire, from Warped Pixel Dungeon (GabriWar, GPLv3), which took it from Rat King Adventure (Trashbox Bobylev, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.court;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;

public class GodSlayerFire extends Fire {

	//the fork runs the fire's step three times over the same cells, which comes to one step
	@Override
	protected void evolve() {
		boolean[] flamable = Dungeon.level.flamable;
		int w = Dungeon.level.width();
		Freezing freeze = (Freezing) Dungeon.level.blobs.get( Freezing.class );
		boolean observe = false;

		for (int i = area.left-1; i <= area.right; i++) {
			for (int j = area.top-1; j <= area.bottom; j++) {
				int cell = i + j*w;
				if (!Dungeon.level.insideMap( cell )) continue;
				int fire = 0;
				boolean thawed = freeze == null || freeze.volume <= 0 || freeze.cur[cell] <= 0;
				if (cur[cell] > 0) {
					if (!thawed) {
						freeze.clear( cell );
						off[cell] = cur[cell] = 0;
						continue;
					}
					scorch( cell );
					fire = cur[cell] - 1;
					if (fire <= 0 && flamable[cell]) {
						Dungeon.level.destroy( cell );
						observe = true;
						GameScene.updateMap( cell );
					}
				} else if (thawed && flamable[cell]
						&& (cur[cell-1] > 0 || cur[cell+1] > 0 || cur[cell-w] > 0 || cur[cell+w] > 0)) {
					fire = 4;
					scorch( cell );
					area.union( i, j );
				}
				volume += (off[cell] = fire);
			}
		}

		if (observe) Dungeon.observe();
	}

	public static void scorch( int pos ) {
		Char ch = Actor.findChar( pos );
		if (ch != null && !ch.isImmune( Fire.class ) && !ch.isImmune( GodSlayerFire.class )
				&& !ch.isImmune( GodSlayerBurning.class )) {
			Buff.affect( ch, GodSlayerBurning.class ).reignite( ch );
		}
		Heap heap = Dungeon.level.heaps.get( pos );
		if (heap != null) heap.burn();
		Plant plant = Dungeon.level.plants.get( pos );
		if (plant != null) plant.wither();
	}

	@Override
	public void use( BlobEmitter emitter ) {
		super.use( emitter );
		emitter.pour( FlameParticle.FACTORY, 0.01f );
	}

	@Override
	public String tileDesc() {
		return Messages.get( this, "desc" );
	}
}
