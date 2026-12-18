/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * ForcePush: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Spell: blasts every visible enemy away from the caster. The fork threw them in random directions, here they fly away from you.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.noosa.audio.Sample;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;

public class ForcePush extends PantrySpell {

	{
		image = PantrySheet.FORCE_PUSH;
	}

	@Override
	protected void onCast(Hero hero) {
		for (Mob mob : Pantry.visibleHostiles()) {
			Ballistica trajectory = new Ballistica(hero.pos, mob.pos, Ballistica.WONT_STOP);
			WandOfBlastWave.throwChar(mob, trajectory, 6, false, true, this);
		}
		Sample.INSTANCE.play(Assets.Sounds.ZAP);
		used();
	}

	@Override
	public int value() {
		return 4 * quantity;
	}
}
