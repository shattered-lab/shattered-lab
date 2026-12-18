/*
 * Shattered Lab, content pack "Re-ARranged: spellbooks & pills".
 * BookOfWarding: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * Calls mirror images of the hero around the reader.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.spellbooks;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.MirrorImage;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.BooksSheet;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class BookOfWarding extends SpellBook {

	{
		image = BooksSheet.BOOK_OF_WARDING;
	}

	private static final int MAX_IMAGES = 5;

	private int amount( Hero hero ){
		return 1 + hero.lvl / 10;
	}

	@Override
	protected void readEffect( Hero hero ){
		int images = 0;
		for (Char ch : Actor.chars()) {
			if (ch instanceof MirrorImage) images++;
		}
		if (images >= MAX_IMAGES) {
			GLog.w(Messages.get(this, "too_many_images"));
		} else if (spawnImages(hero, amount(hero), 3) > 0) {
			GLog.p(Messages.get(this, "appear"));
		}
	}

	private static int spawnImages( Hero hero, int amount, int distance ){
		ArrayList<Integer> points = new ArrayList<>();
		PathFinder.buildDistanceMap(hero.pos, BArray.or(Dungeon.level.passable, Dungeon.level.avoid, null), distance);
		for (int i = 0; i < PathFinder.distance.length; i++) {
			if (i != hero.pos
					&& PathFinder.distance[i] < Integer.MAX_VALUE
					&& Dungeon.level.map[i] != Terrain.CHASM
					&& Dungeon.level.map[i] != Terrain.TRAP
					&& Dungeon.level.map[i] != Terrain.SECRET_TRAP
					&& Actor.findChar(i) == null) {
				points.add(i);
			}
		}
		Random.shuffle(points);
		int spawned = 0;
		for (int pos : points) {
			if (spawned >= amount) break;
			MirrorImage mob = new MirrorImage();
			mob.duplicate(hero);
			GameScene.add(mob);
			mob.move(pos, false);
			if (mob.pos == pos) {
				mob.sprite.interruptMotion();
				mob.sprite.place(pos);
			}
			if (Dungeon.level.heroFOV[pos]) CellEmitter.get(pos).burst(Speck.factory(Speck.WOOL), 6);
			Sample.INSTANCE.play(Assets.Sounds.PUFF);
			spawned++;
		}
		return spawned;
	}

	@Override
	protected String effectInfo( Hero hero ){
		return Messages.get(this, "time", amount(hero));
	}
}
