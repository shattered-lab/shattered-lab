/*
 * Shattered Lab, content pack "Summoning: items".
 * ScrollOfPetrification: from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Scroll: every enemy in sight is frozen with terror. A stand-alone scroll: always known, fixed look.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.watabou.noosa.audio.Sample;

public class ScrollOfPetrification extends Scroll {

	{
		image = SummonSheet.SCROLL_PETRIFICATION;
		talentChance = 0;
	}

	//a fixed look and always known: this scroll is not part of the random scroll labels
	@Override
	public void reset() {
		super.reset();
		image = SummonSheet.SCROLL_PETRIFICATION;
	}

	@Override
	public boolean isKnown() {
		return true;
	}

	@Override
	public void doRead() {
		detach(curUser.belongings.backpack);
		new Flare(5, 32).color(0xFF0000, true).show(curUser.sprite, 2f);
		Sample.INSTANCE.play(Assets.Sounds.READ);

		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (mob.alignment != Char.Alignment.ALLY && Dungeon.level.heroFOV[mob.pos]) {
				Buff.affect(mob, Paralysis.class, Paralysis.DURATION);
			}
		}

		identify();
		readAnimation();
	}

	@Override
	public int value() {
		return 50 * quantity;
	}

	@Override
	public int energyVal() {
		return 8 * quantity;
	}
}
