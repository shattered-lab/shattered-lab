/*
 * Shattered Lab, content pack "Re-ARranged: spellbooks & pills".
 * BookOfRegrowth: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * Grows tall grass and random plants on the floor around the reader.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.spellbooks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.LeafParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.BooksSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.text.DecimalFormat;
import java.util.ArrayList;

public class BookOfRegrowth extends SpellBook {

	{
		image = BooksSheet.BOOK_OF_REGROWTH;
	}

	private static final int RADIUS = 5;

	private float rate( Hero hero ){
		return Math.min(1f, 0.1f + 0.01f * hero.lvl);
	}

	@Override
	protected void readEffect( Hero hero ){
		if (spawnPlants(hero.pos, rate(hero), RADIUS)) {
			GLog.p(Messages.get(this, "plant"));
			Dungeon.observe();
		}
	}

	private static boolean spawnPlants( int center, float rate, int distance ){
		ArrayList<Integer> points = new ArrayList<>();
		PathFinder.buildDistanceMap(center, BArray.or(Dungeon.level.passable, Dungeon.level.avoid, null), distance);
		for (int i = 0; i < PathFinder.distance.length; i++) {
			int terr = Dungeon.level.map[i];
			if (PathFinder.distance[i] < Integer.MAX_VALUE
					&& (terr == Terrain.EMPTY || terr == Terrain.EMBERS || terr == Terrain.EMPTY_DECO
					|| terr == Terrain.GRASS || terr == Terrain.HIGH_GRASS || terr == Terrain.FURROWED_GRASS)) {
				points.add(i);
			}
		}
		Random.shuffle(points);
		int amount = Math.round(points.size() * rate);
		int spawned = 0;
		for (int pos : points) {
			if (amount <= 0) break;
			if (Random.Float() < 0.25f) {
				Dungeon.level.plant((Plant.Seed)Generator.randomUsingDefaults(Generator.Category.SEED), pos);
			} else {
				Level.set(pos, Terrain.HIGH_GRASS);
				GameScene.updateMap(pos);
			}
			CellEmitter.get(pos).burst(LeafParticle.GENERAL, 6);
			amount--;
			spawned++;
		}
		return spawned > 0;
	}

	@Override
	protected String effectInfo( Hero hero ){
		return Messages.get(this, "time", RADIUS, new DecimalFormat("#.##").format(100 * rate(hero)));
	}
}
