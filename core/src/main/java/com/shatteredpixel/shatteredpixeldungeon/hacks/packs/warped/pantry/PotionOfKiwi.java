/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * PotionOfKiwi: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Potion: bursts into a cloud of vigorous plant growth around you, or where it lands. A stand-alone potion: always known, fixed look.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Regrowth;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;

public class PotionOfKiwi extends PantryPotion {

	@Override
	protected int sprite() {
		return PantrySheet.POTION_KIWI;
	}

	@Override
	public void apply(Hero hero) {
		shatter(hero.pos);
	}

	@Override
	public void shatter(int cell) {
		splash(cell);
		if (Dungeon.level.heroFOV[cell]) {
			Sample.INSTANCE.play(Assets.Sounds.SHATTER);
		}
		for (int offset : PathFinder.NEIGHBOURS9) {
			if (!Dungeon.level.solid[cell + offset]) {
				GameScene.add(Blob.seed(cell + offset, 100, Regrowth.class));
			}
		}
	}

	@Override
	public int value() {
		return 30 * quantity;
	}

	@Override
	public int energyVal() {
		return 6 * quantity;
	}
}
