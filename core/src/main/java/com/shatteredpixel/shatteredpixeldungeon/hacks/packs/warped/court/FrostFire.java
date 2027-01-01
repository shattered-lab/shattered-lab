/*
 * Shattered Lab, content pack "Warped: the Rat King's court".
 * FrostFire: a cold fire that spreads over what burns, from Warped Pixel Dungeon (GabriWar, GPLv3), which took it from Rat King Adventure (Trashbox Bobylev, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.court;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;

public class FrostFire extends Blob {

	@Override
	protected void evolve() {
		boolean[] flamable = Dungeon.level.flamable;
		int w = Dungeon.level.width();
		//fire and cold fire put each other out
		Fire warm = (Fire) Dungeon.level.blobs.get( Fire.class );
		boolean observe = false;

		for (int i = area.left-1; i <= area.right; i++) {
			for (int j = area.top-1; j <= area.bottom; j++) {
				int cell = i + j*w;
				if (!Dungeon.level.insideMap( cell )) continue;
				int fire = 0;
				boolean noWarm = warm == null || warm.volume <= 0 || warm.cur[cell] <= 0;
				if (cur[cell] > 0) {
					if (!noWarm) {
						warm.clear( cell );
						off[cell] = cur[cell] = 0;
						continue;
					}
					burn( cell );
					fire = cur[cell] - 1;
					if (fire <= 0 && flamable[cell]) {
						Dungeon.level.destroy( cell );
						observe = true;
						GameScene.updateMap( cell );
					}
				} else if (noWarm && flamable[cell]
						&& (cur[cell-1] > 0 || cur[cell+1] > 0 || cur[cell-w] > 0 || cur[cell+w] > 0)) {
					fire = 4;
					burn( cell );
					area.union( i, j );
				}
				volume += (off[cell] = fire);
			}
		}

		if (observe) Dungeon.observe();
	}

	public static void burn( int pos ) {
		Char ch = Actor.findChar( pos );
		if (ch != null && !ch.isImmune( FrostFire.class )) {
			Buff.affect( ch, FrostBurn.class ).reignite( ch );
		}
		Heap heap = Dungeon.level.heaps.get( pos );
		if (heap != null) heap.burn();
		Plant plant = Dungeon.level.plants.get( pos );
		if (plant != null) plant.wither();
	}

	@Override
	public void use( BlobEmitter emitter ) {
		super.use( emitter );
		emitter.pour( ColdFlame.FACTORY, 0.03f );
	}

	@Override
	public String tileDesc() {
		return Messages.get( this, "desc" );
	}
}
