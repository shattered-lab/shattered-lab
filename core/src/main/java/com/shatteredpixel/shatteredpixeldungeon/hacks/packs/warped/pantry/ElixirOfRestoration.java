/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * ElixirOfRestoration: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Potion: heals half of max health over a short time and cleanses every harmful effect; thrown, it heals you and allies around the impact. A stand-alone potion: always known, fixed look.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Healing;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing;

public class ElixirOfRestoration extends PantryPotion {

	@Override
	protected int sprite() {
		return PantrySheet.ELIXIR_RESTORATION;
	}

	@Override
	public void apply(Hero hero) {
		if (Dungeon.isChallenged(Challenges.NO_HEALING)) {
			PotionOfHealing.pharmacophobiaProc(hero);
		} else {
			Buff.affect(hero, Healing.class).setHeal((int) (0.5f * hero.HT + 10), 0.25f, 0);
		}
		PotionOfCleansing.cleanse(hero);
	}

	@Override
	public void shatter(int cell) {
		splash(cell);
		if (Dungeon.level.heroFOV[cell]) {
			Sample.INSTANCE.play(Assets.Sounds.SHATTER);
		}
		for (int offset : PathFinder.NEIGHBOURS9) {
			Char ch = Actor.findChar(cell + offset);
			if (ch == null || (!Party.isHero(ch) && ch.alignment != Char.Alignment.ALLY)) continue;
			if (Party.isHero(ch) && Dungeon.isChallenged(Challenges.NO_HEALING)) {
				PotionOfHealing.pharmacophobiaProc(Dungeon.hero());
			} else {
				Buff.affect(ch, Healing.class).setHeal(Math.round(0.25f * ch.HT), 0.25f, 0);
			}
			PotionOfCleansing.cleanse(ch);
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
