/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F items/FishingBomb): the Fishing level's bait, 99 of them in its chest. Agitated and thrown, it bursts two
 * turns later in a puff of smoke: every albino piranha within 2 tiles lands on a random dry floor cell, where it
 * dies, and dumpling bombs lying in that area go off too. It hurts nothing. Leaving the Fishing level with the
 * ancient caves key takes all fishing bombs back, as in the fork.
 * Port notes: a 4.0.2 bomb that does not explode destructively (fuse and throw as the game's bombs); the fork
 * calls it "dumpling bomb", a slip: it is the fishing bomb here.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.arcana.DumplingBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

public class FishingBomb extends Bomb {

	{
		image = KeySheet.FISHING_BOMB;
	}

	@Override
	public boolean explodesDestructively() {
		return false;
	}

	@Override
	protected int explosionRange() {
		return 2;
	}

	@Override
	public void explode( int cell ) {
		if (fuse != null) {
			fuse.snuff();
			this.fuse = null;
		}

		SpatialSound.play( Assets.Sounds.BLAST, cell );

		//the fork's NEIGHBOURS9DIST2: the 5x5 square around the cell
		int w = Dungeon.level.width();
		int cx = cell % w, cy = cell / w;
		for (int dy = -2; dy <= 2; dy++) for (int dx = -2; dx <= 2; dx++) {
			if (cx + dx < 0 || cx + dx >= w || cy + dy < 0 || cy + dy >= Dungeon.level.height()) continue;
			int c = cell + dx + dy * w;

			if (Dungeon.level.heroFOV[c]) {
				CellEmitter.get( c ).burst( SmokeParticle.FACTORY, 4 );
			}

			Heap heap = Dungeon.level.heaps.get( c );
			if (heap != null) dumplings( heap );

			Char ch = Actor.findChar( c );
			if (ch instanceof AlbinoPiranha) {
				int pos = dryCell();
				if (pos == -1) {
					GLog.w( Messages.get( FishingBomb.class, "no_teleport" ) );
				} else {
					ch.pos = pos;
					if (ch.sprite != null) {
						ch.sprite.place( pos );
						ch.sprite.visible = Dungeon.level.heroFOV[pos];
					}
					GLog.i( Messages.get( FishingBomb.class, "teleported", ch.name() ) );
				}
			}
		}
	}

	//F Heap.dumpexplode: the first dumpling bomb of a plain heap goes off
	private static void dumplings( Heap heap ) {
		if (heap.type != Heap.Type.HEAP) return;
		for (Item item : heap.items.toArray( new Item[0] )) {
			if (item instanceof DumplingBomb) {
				heap.items.remove( item );
				if (heap.isEmpty()) {
					heap.destroy();
				} else if (heap.sprite != null) {
					heap.sprite.view( heap ).place( heap.pos );
				}
				((DumplingBomb) item).explode( heap.pos );
				return;
			}
		}
	}

	//F Level.randomRespawnCellFish: a random empty floor cell with nobody on it. The fork draws until it
	//finds one (its 20-try counter never ends that loop); here the draws are bounded and a scan of the map
	//follows, so a level with no such cell gives "you missed" instead of hanging
	private static int dryCell() {
		for (int i = 0; i < 1000; i++) {
			int cell = Random.Int( Dungeon.level.length() );
			if (dry( cell )) return cell;
		}
		for (int cell = 0; cell < Dungeon.level.length(); cell++) {
			if (dry( cell )) return cell;
		}
		return -1;
	}

	private static boolean dry( int cell ) {
		return Dungeon.level.passable[cell] && Actor.findChar( cell ) == null && Dungeon.level.map[cell] == Terrain.EMPTY;
	}

	@Override
	public String desc() {
		if (fuse == null) {
			return Messages.get( FishingBomb.class, "desc" ) + "\n\n" + Messages.get( FishingBomb.class, "desc_fuse" );
		} else {
			return Messages.get( FishingBomb.class, "desc" ) + "\n\n" + Messages.get( FishingBomb.class, "desc_burning" );
		}
	}

	@Override
	public int value() {
		return 20 * quantity;
	}
}
