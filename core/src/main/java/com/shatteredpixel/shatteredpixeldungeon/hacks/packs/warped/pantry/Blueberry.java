/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * Blueberry: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Food: a berry that maps the floor and reveals secrets, and sometimes regenerates health.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Awareness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee_b.BerryRegeneration;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class Blueberry extends Food {

	{
		image = PantrySheet.BLUEBERRY;
		energy = (Hunger.STARVING - Hunger.HUNGRY) / 10f;
		bones = false;
	}

	@Override
	protected void satisfy(Hero hero) {
		super.satisfy(hero);
		GLog.p(Messages.get(this, "knowledge"));
		Buff.affect(hero, Awareness.class, 10f);
		if (revealMap()) {
			Sample.INSTANCE.play(Assets.Sounds.SECRET);
		}
		if (Random.Float() >= 0.75f) {
			GLog.p(Messages.get(this, "energy"));
			Buff.affect(hero, BerryRegeneration.class).set(hero.HT * 2);
		}
	}

	private boolean revealMap() {
		int length = Dungeon.level.length();
		int[] map = Dungeon.level.map;
		boolean[] mapped = Dungeon.level.mapped;
		boolean[] discoverable = Dungeon.level.discoverable;

		boolean noticed = false;
		for (int i = 0; i < length; i++) {
			int terr = map[i];
			if (discoverable[i]) {
				mapped[i] = true;
				if ((Terrain.flags[terr] & Terrain.SECRET) != 0) {
					Dungeon.level.discover(i);
					if (Dungeon.level.heroFOV[i]) {
						GameScene.discoverTile(i, terr);
						CellEmitter.get(i).start(Speck.factory(Speck.DISCOVER), 0.1f, 4);
						noticed = true;
					}
				}
			}
		}
		Dungeon.observe();
		return noticed;
	}

	@Override
	public int value() {
		return 20 * quantity;
	}
}
