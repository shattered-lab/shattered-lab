/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * PotionOfLantern: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Potion: lights the area around you for a long time. A stand-alone potion: always known, fixed look.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;

public class PotionOfLantern extends PantryPotion {

	@Override
	protected int sprite() {
		return PantrySheet.POTION_LANTERN;
	}

	@Override
	public void apply(Hero hero) {
		Buff.affect(hero, Light.class, Light.DURATION);
		hero.sprite.centerEmitter().start(FlameParticle.FACTORY, 0.2f, 3);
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
