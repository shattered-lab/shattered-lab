/*
 * Shattered Lab, content pack "Summoning: items".
 * ScrollOfAffection: from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Scroll: charms every monster in sight for twice the usual time. A stand-alone scroll (the fork's was an exotic scroll): always known, fixed look.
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

public class ScrollOfAffection extends Scroll {

	{
		image = SummonSheet.SCROLL_AFFECTION;
		talentChance = 0;
	}

	//a fixed look and always known: this scroll is not part of the random scroll labels
	@Override
	public void reset() {
		super.reset();
		image = SummonSheet.SCROLL_AFFECTION;
	}

	@Override
	public boolean isKnown() {
		return true;
	}

	@Override
	public void doRead() {
		detach(curUser.belongings.backpack);
		curUser.sprite.centerEmitter().start(Speck.factory(Speck.HEART), 0.2f, 5);
		Sample.INSTANCE.play(Assets.Sounds.CHARMS);

		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (mob.alignment != Char.Alignment.ALLY && Dungeon.level.heroFOV[mob.pos]) {
				Buff.affect(mob, Charm.class, Charm.DURATION * 2f).object = curUser.id();
				mob.sprite.centerEmitter().start(Speck.factory(Speck.HEART), 0.2f, 5);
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
