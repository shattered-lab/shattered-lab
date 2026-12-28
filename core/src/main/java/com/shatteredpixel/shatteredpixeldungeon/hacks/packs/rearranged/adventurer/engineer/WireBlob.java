/*
 * Shattered Lab, content pack "Re-ARranged: Adventurer".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The Engineer's wire trap. In the fork it is a terrain of its own (Terrain.WIRE) that a character
 * stepping on it triggers. Here it lies over the floor as a blob that never spreads: once a turn every
 * wire with a walking character on it cripples it (5 turns) and makes it bleed (2 + depth/3, 3 more with
 * the talent at +2), then breaks. A character that is on the wire when its turn ends is caught, so the
 * wire acts at most one turn later than the fork's. WireTiles draws it.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.engineer;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;

import java.util.ArrayList;

public class WireBlob extends Blob {

	private final ArrayList<Integer> changed = new ArrayList<>();

	//is there a wire on this cell?
	public static boolean at(int cell){
		if (Dungeon.level == null) return false;
		Blob b = Dungeon.level.blobs.get(WireBlob.class);
		return b != null && b.volume > 0 && b.cur != null && b.cur[cell] > 0;
	}

	//lays a wire on cell. Grass, embers, decorated floor and water under it become plain floor, as the
	//fork's wire terrain replaced them.
	public static void place(int cell){
		int t = Dungeon.level.map[cell];
		if (t == Terrain.GRASS || t == Terrain.HIGH_GRASS || t == Terrain.FURROWED_GRASS
				|| t == Terrain.EMBERS || t == Terrain.EMPTY_DECO || t == Terrain.WATER){
			Level.set(cell, Terrain.EMPTY);
		}
		if (!at(cell)) {
			GameScene.add(Blob.seed(cell, 1, WireBlob.class));
		}
		WireTiles.ensure(Dungeon.level);
		GameScene.updateMap(cell);
	}

	//takes the wire off cell
	public static void remove(int cell){
		Blob b = Dungeon.level.blobs.get(WireBlob.class);
		if (b != null && b.cur != null && b.cur[cell] > 0){
			b.clear(cell);
			GameScene.updateMap(cell);
		}
	}

	@Override
	protected void evolve() {
		int w = Dungeon.level.width();
		for (int y = area.top; y < area.bottom; y++) {
			for (int x = area.left; x < area.right; x++) {
				int cell = x + y*w;
				off[cell] = cur[cell];
				if (off[cell] <= 0) continue;

				Char ch = Actor.findChar(cell);
				if (ch != null && !ch.flying && ch.isAlive()) {
					trigger(ch);
					off[cell] = 0;
					changed.add(cell);
				} else if (Dungeon.level.solid[cell] || Dungeon.level.pit[cell]) {
					//a wall or a chasm took the floor away
					off[cell] = 0;
					changed.add(cell);
				}
				volume += off[cell];
			}
		}
	}

	@Override
	public boolean act() {
		boolean result = super.act();
		for (int cell : changed) {
			GameScene.updateMap(cell);
		}
		changed.clear();
		return result;
	}

	private static void trigger(Char ch){
		Buff.affect(ch, Cripple.class, Cripple.DURATION/2f);
		int bleed = Math.round(2+Dungeon.depth/3f);
		if (Party.talent(Talent.WIRE) > 1) {
			bleed += 3;
		}
		Buff.affect(ch, Bleeding.class).set(bleed);
	}
}
