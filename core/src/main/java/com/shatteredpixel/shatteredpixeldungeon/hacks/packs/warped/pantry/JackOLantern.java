/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * JackOLantern: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Food: a mushroom that sets enemies ablaze.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class JackOLantern extends Mushroom {

	{
		image = PantrySheet.JACK_O_LANTERN;
		energy = (Hunger.STARVING - Hunger.HUNGRY) / 10f;
	}

	@Override
	protected void satisfy(Hero hero) {
		super.satisfy(hero);
		GLog.w(Messages.get(this, "effect"));
		boolean lucky = Random.Int(10) == 1;
		for (Mob mob : Pantry.hostiles()) {
			if (lucky || Random.Int(2) == 0) {
				GameScene.add(Blob.seed(mob.pos, 3, Fire.class));
			}
		}
		if (!lucky && Random.Int(5) == 0) {
			GameScene.add(Blob.seed(hero.pos, 2, Fire.class));
		}
	}
}
