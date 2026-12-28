/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * PotionOfHypno: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Potion: corrupts every enemy in sight, bosses excepted, turning them into allies. A stand-alone potion: always known, fixed look.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.noosa.audio.Sample;

public class PotionOfHypno extends PantryPotion {

	@Override
	protected int sprite() {
		return PantrySheet.POTION_HYPNO;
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
		for (Mob mob : Pantry.visibleHostiles()) {
			if (!Pantry.boss(mob) && !mob.isImmune(Corruption.class)
					&& mob.fieldOfView != null && mob.fieldOfView[cell]) {
				Corruption.corruptionHeal(mob);
				AllyBuff.affectAndLoot(mob, Dungeon.hero(), Corruption.class);
			}
		}
	}

	@Override
	public int value() {
		return 60 * quantity;
	}

	@Override
	public int energyVal() {
		return 12 * quantity;
	}
}
