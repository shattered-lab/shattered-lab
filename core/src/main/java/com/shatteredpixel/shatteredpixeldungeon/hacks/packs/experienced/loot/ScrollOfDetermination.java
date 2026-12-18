/*
 * Shattered Lab, content pack "Experienced: treasure & curiosities".
 * ScrollOfDetermination: from Experienced Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Scroll: a shield that drains the life of enemies in sight to heal the reader. Always known, a stand-alone scroll.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.watabou.noosa.audio.Sample;

public class ScrollOfDetermination extends Scroll {

	{
		image = LootSheet.DETERMINATION;
		talentChance = 0;
	}

	@Override
	public void reset() {
		super.reset();
		image = LootSheet.DETERMINATION;
	}

	@Override
	public boolean isKnown() {
		return true;
	}

	@Override
	public void doRead() {
		detach(curUser.belongings.backpack);
		curUser.sprite.centerEmitter().start(Speck.factory(Speck.SCREAM), 0.3f, 3);
		Sample.INSTANCE.play(Assets.Sounds.READ, 2f);
		Invisibility.dispel();
		identify();
		readAnimation();
		Buff.affect(curUser, DeterminationShield.class).set(curUser.HT * 3);
	}

	@Override
	public int value() {
		return 100 * quantity;
	}
}
