/*
 * Shattered Lab, content pack "Experienced: treasure & curiosities".
 * ScrollOfMidas: from Experienced Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Scroll: turns every non-boss enemy in sight into gold. Always known, a stand-alone scroll.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.ui.TargetHealthIndicator;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

public class ScrollOfMidas extends Scroll {

	{
		image = LootSheet.MIDAS;
		talentChance = 0;
	}

	//a fixed look and always known: this scroll is not part of the random scroll labels
	@Override
	public void reset() {
		super.reset();
		image = LootSheet.MIDAS;
	}

	@Override
	public boolean isKnown() {
		return true;
	}

	@Override
	public void doRead() {
		detach(curUser.belongings.backpack);
		new Flare(5, 32).color(0xFFFFFF, true).show(curUser.sprite, 2f);
		Sample.INSTANCE.play(Assets.Sounds.READ);

		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (mob.alignment != Char.Alignment.ALLY && Dungeon.level.heroFOV[mob.pos]
					&& !mob.properties().contains(Char.Property.BOSS)
					&& !mob.properties().contains(Char.Property.MINIBOSS)
					&& !mob.properties().contains(Char.Property.IMMOVABLE)) {
				mob.EXP = 0;
				Gold gold = (Gold) new Gold().random();
				gold.quantity(gold.quantity() * Random.Int(7, 20));
				Dungeon.level.drop(gold, mob.pos).sprite.drop();
				mob.destroy();
				mob.sprite.killAndErase();
				Dungeon.level.mobs.remove(mob);
				TargetHealthIndicator.instance.target(null);
			}
		}

		identify();
		readAnimation();
	}

	@Override
	public int value() {
		return 100 * quantity;
	}
}
