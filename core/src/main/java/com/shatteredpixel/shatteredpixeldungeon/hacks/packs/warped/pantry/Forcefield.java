/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * Forcefield: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Spell: wraps you in a barrier.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.watabou.noosa.audio.Sample;

public class Forcefield extends PantrySpell {

	{
		image = PantrySheet.FORCEFIELD;
	}

	@Override
	protected void onCast(Hero hero) {
		Buff.affect(hero, Barrier.class).incShield(15);
		Sample.INSTANCE.play(Assets.Sounds.READ);
		used();
	}

	@Override
	public int value() {
		return 30 * quantity;
	}
}
