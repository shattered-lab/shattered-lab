/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * SeasonChange: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Spell: every plant in view withers away and leaves its seed. The fork's seasons are not ported, so only the seeds remain of this spell.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Reflection;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.LeafParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.plants.Rotberry;

public class SeasonChange extends PantrySpell {

	{
		image = PantrySheet.SEASON_CHANGE;
	}

	@Override
	protected void onCast(Hero hero) {
		ArrayList<Plant> plants = new ArrayList<>();
		for (Plant plant : Dungeon.level.plants.values()) {
			if (Dungeon.level.heroFOV[plant.pos]) plants.add(plant);
		}
		for (Plant plant : plants) {
			Dungeon.level.uproot(plant.pos);
			CellEmitter.get(plant.pos).burst(LeafParticle.GENERAL, 6);
			//every plant has its seed as a nested class named Seed
			Class<?> seed = Reflection.forName(plant.getClass().getName() + "$Seed");
			if (seed != null && seed != Rotberry.Seed.class) {
				Dungeon.level.drop((Item) Reflection.newInstance(seed), plant.pos).sprite.drop();
			}
		}
		Sample.INSTANCE.play(Assets.Sounds.READ);
		used();
	}

	@Override
	public int value() {
		return 20 * quantity;
	}
}
