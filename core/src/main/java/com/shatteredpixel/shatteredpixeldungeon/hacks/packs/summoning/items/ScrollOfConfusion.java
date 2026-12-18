/*
 * Shattered Lab, content pack "Summoning: items".
 * ScrollOfConfusion: from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Scroll: every enemy in sight is dizzy and blind for a while. A stand-alone scroll: always known, fixed look.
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

public class ScrollOfConfusion extends Scroll {

	{
		image = SummonSheet.SCROLL_CONFUSION;
		talentChance = 0;
	}

	//a fixed look and always known: this scroll is not part of the random scroll labels
	@Override
	public void reset() {
		super.reset();
		image = SummonSheet.SCROLL_CONFUSION;
	}

	@Override
	public boolean isKnown() {
		return true;
	}

	@Override
	public void doRead() {
		detach(curUser.belongings.backpack);
		curUser.sprite.centerEmitter().start(Speck.factory(Speck.SCREAM), 0.3f, 3);
		Sample.INSTANCE.play(Assets.Sounds.READ);

		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (mob.alignment != Char.Alignment.ALLY && Dungeon.level.heroFOV[mob.pos]) {
				Buff.prolong(mob, Vertigo.class, Vertigo.DURATION);
				Buff.prolong(mob, Blindness.class, Blindness.DURATION);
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
