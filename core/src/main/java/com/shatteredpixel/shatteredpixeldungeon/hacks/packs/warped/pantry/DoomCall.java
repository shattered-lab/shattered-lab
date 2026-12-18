/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * DoomCall: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Spell: crushes one random enemy on the level, bosses excepted.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class DoomCall extends PantrySpell {

	{
		image = PantrySheet.DOOM_CALL;
	}

	@Override
	protected void onCast(Hero hero) {
		ArrayList<Mob> mobs = new ArrayList<>();
		for (Mob mob : Pantry.hostiles()) {
			if (!Pantry.boss(mob)) mobs.add(mob);
		}
		if (!mobs.isEmpty()) {
			Mob mob = Random.element(mobs);
			String name = mob.name();
			boolean seen = Dungeon.level.heroFOV[mob.pos];
			if (seen) {
				Sample.INSTANCE.play(Assets.Sounds.HIT);
				mob.sprite.emitter().burst(ShadowParticle.CURSE, 6);
			}
			mob.die(hero);
			GLog.p(Messages.get(this, "crushed", name));
		} else {
			GLog.i(Messages.get(this, "nothing"));
		}
		used();
	}

	@Override
	public int value() {
		return 10 * quantity;
	}
}
