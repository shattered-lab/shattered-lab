/*
 * Shattered Lab, content pack "Antiworld: tainted warrior".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 *
 * One of the fork's unlock items of the Tainted Warrior (here a library item): weak corrosive gas all around.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.twarrior;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.PathFinder;

public class SpoiledAle extends Food {

	{
		image = TWSheet.SPOILED_ALE;
		energy = 0;
	}

	@Override
	protected void satisfy(Hero hero){
		for (int p : PathFinder.NEIGHBOURS8){
			int cell = hero.pos + p;
			if (Dungeon.level.insideMap(cell) && !Dungeon.level.solid[cell]){
				GameScene.add(((CorrosiveGas) Blob.seed(cell, 12, CorrosiveGas.class)).setStrength(1));
			}
		}
	}
}
