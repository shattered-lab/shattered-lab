/*
 * Shattered Lab, content pack "Antiworld: tainted warrior".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 *
 * One of the fork's unlock items of the Tainted Warrior (here a library item): a random ring, and up to four
 * of the floor's monsters appear within 5 cells, hunting.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.twarrior;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class CursedFreedomShard extends Food {

	{
		image = TWSheet.CURSED_FREEDOM_SHARD;
		energy = 0;
	}

	@Override
	protected void satisfy(Hero hero){
		Item ring = Generator.random(Generator.Category.RING);
		if (!ring.collect()) Dungeon.level.drop(ring, hero.pos);
		ArrayList<Integer> cells = freeCells(hero.pos, 5);
		for (int j = 0; j < Math.min(4, cells.size()); j++){
			Mob m = Dungeon.level.createMob();
			if (m == null) continue;
			m.pos = cells.get(j);
			m.state = m.HUNTING;
			GameScene.add(m);
			Dungeon.level.occupyCell(m);
		}
	}

	//the fork's DifficultyAPI.freeCells: empty walkable cells within radius, no traps or exits, shuffled
	static ArrayList<Integer> freeCells(int center, int radius){
		ArrayList<Integer> cells = new ArrayList<>();
		Level l = Dungeon.level;
		for (int p = 0; p < l.length(); p++){
			if (l.insideMap(p) && l.passable[p] && !l.pit[p] && !l.solid[p] && l.traps.get(p) == null
					&& Actor.findChar(p) == null && l.getTransition(p) == null && l.distance(center, p) <= radius){
				cells.add(p);
			}
		}
		Random.shuffle(cells);
		return cells;
	}
}
