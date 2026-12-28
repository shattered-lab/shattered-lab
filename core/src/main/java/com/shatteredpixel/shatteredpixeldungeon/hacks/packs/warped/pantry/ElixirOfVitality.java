/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * ElixirOfVitality: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Potion: heals half of max health over a short time, cures common ailments and adds a barrier; thrown, it shields you and allies around the impact. A stand-alone potion: always known, fixed look.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Healing;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;

public class ElixirOfVitality extends PantryPotion {

	@Override
	protected int sprite() {
		return PantrySheet.ELIXIR_VITALITY;
	}

	@Override
	public void apply(Hero hero) {
		if (Dungeon.isChallenged(Challenges.NO_HEALING)) {
			PotionOfHealing.pharmacophobiaProc(hero);
		} else {
			Buff.affect(hero, Healing.class).setHeal((int) (0.5f * hero.HT + 10), 0.25f, 0);
		}
		PotionOfHealing.cure(hero);
		int shield = (int) (0.35f * hero.HT + 6);
		Buff.affect(hero, Barrier.class).setShield(shield);
		hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(shield), FloatingText.SHIELDING);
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
			int shield = Math.round(0.25f * ch.HT);
			Buff.affect(ch, Barrier.class).setShield(shield);
			if (ch.sprite != null) {
				ch.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(shield), FloatingText.SHIELDING);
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
