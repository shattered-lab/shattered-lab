/* Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.thuntress;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.crown.CrownAbility;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.PathFinder;

import java.util.ArrayDeque;
import java.util.Arrays;

public abstract class HuntressCrown extends CrownAbility {
	protected HuntressCrown(int cost, int icon) { super(cost, 11000 + icon, true); }

	private static void fx(int from, int to, String asset, int frames) {
		GameScene.effect(new Crown32Visual(from, to, HuntressSheet.DIR + asset, frames));
	}

	public static class MushroomPoison extends HuntressCrown {
		public MushroomPoison() { super(35, 0); }

		@Override protected void activate(ClassArmor armor, Hero hero, Integer cell) {
			if (cell == null || !Colony.huntress(hero)) return;
			Char ch = Actor.findChar(cell);
			if (!visible(hero, cell) || !(ch instanceof Fungus) || !ch.isAlive()
					|| (((Fungus) ch).kind() != 0 && ((Fungus) ch).kind() != 3) || ((Fungus) ch).thorns) {
				invalid();
				return;
			}
			if (!pay(armor, hero)) return;
			((Fungus) ch).thorns = true;
			fx(cell, cell, "apd32_spiked_mushroom.png", 3);
			finish(hero);
		}
	}

	public static class ColossumDerum extends HuntressCrown {
		public ColossumDerum() { super(81, 1); }

		@Override protected void activate(ClassArmor armor, Hero hero, Integer cell) {
			if (cell == null || !Colony.huntress(hero)) return;
			if (!visible(hero, cell) || !Colony.growthCell(Dungeon.level, cell) || Actor.findChar(cell) != null
					|| Blob.volumeAt(cell, FungalBomb.class) > 0) {
				invalid();
				return;
			}
			if (!pay(armor, hero)) return;
			GameScene.add(Blob.seed(cell, 10, FungalBomb.class));
			fx(cell, cell, "apd32_fungal_bomb.png", 1);
			finish(hero);
		}
	}

	public static class FungalBomb extends Blob {
		@Override protected void evolve() {
			Arrays.fill(off, 0);
			for (int cell = 0; cell < cur.length; cell++) if (cur[cell] > 0) {
				off[cell] = cur[cell] - 1;
				volume += off[cell];
				if (off[cell] == 0 && Party.anyHero(Colony::huntress)) fill(cell);
			}
		}

		@Override public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(Speck.factory(Speck.BLUE_LIGHT), .2f);
		}

		private void fill(int cell) {
			fx(cell, cell, "apd32_spore_trail.png", 3);
			Level level = Dungeon.level;
			ArrayDeque<Integer> queue = new ArrayDeque<>();
			boolean[] visited = new boolean[level.length()];
			queue.add(cell);
			visited[cell] = true;
			while (!queue.isEmpty()) {
				int p = queue.removeFirst();
				if (!level.insideMap(p) || level.pit[p] || level.solid[p] || !level.passable[p]) continue;
				Colony.spawn(p, 0, true);
				for (int offset : PathFinder.NEIGHBOURS4) {
					int next = p + offset;
					if (next >= 0 && next < visited.length && !visited[next]) {
						visited[next] = true;
						queue.add(next);
					}
				}
			}
		}
	}

	public static class ZergRush extends HuntressCrown {
		public ZergRush() { super(48, 2); }

		@Override protected void activate(ClassArmor armor, Hero hero, Integer cell) {
			if (cell == null || !Colony.huntress(hero)) return;
			Level level = Dungeon.level;
			if (!level.insideMap(cell) || cell == hero.pos || (!level.visited[cell] && !visible(hero, cell))
					|| !level.passable[cell] || level.pit[cell] || level.solid[cell]
					|| Actor.findChar(cell) != null || hero.rooted) {
				invalid();
				return;
			}
			if (!pay(armor, hero)) return;
			int x = hero.pos % level.width(), y = hero.pos / level.width();
			int tx = cell % level.width(), ty = cell / level.width();
			int dx = Math.abs(tx - x), sx = x < tx ? 1 : -1;
			int dy = -Math.abs(ty - y), sy = y < ty ? 1 : -1;
			int err = dx + dy;
			while (true) {
				int p = x + y * level.width();
				if (!level.solid[p] && !level.pit[p]) {
					GameScene.add(Blob.seed(p, 3, SporeCloud.class));
					Colony.infect(Actor.findChar(p));
					if (visible(hero, p)) fx(p, p, "apd32_spore_trail.png", 3);
				}
				if (x == tx && y == ty) break;
				int e2 = 2 * err;
				if (e2 >= dy) { err += dy; x += sx; }
				if (e2 <= dx) { err += dx; y += sy; }
			}
			fx(hero.pos, cell, "apd32_zerg_dash.png", 3);
			ScrollOfTeleportation.appear(hero, cell);
			Dungeon.observe();
			GameScene.updateFog();
			if (hero.isAlive()) finish(hero);
		}
	}
}
