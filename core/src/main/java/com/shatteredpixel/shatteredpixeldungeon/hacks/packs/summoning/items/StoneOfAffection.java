/*
 * Shattered Lab, content pack "Summoning: items".
 * StoneOfAffection: from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Runestone: enemies on and around the cell are charmed.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.Runestone;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;

public class StoneOfAffection extends Runestone {

	{
		image = SummonSheet.STONE_AFFECTION;
	}

	@Override
	protected void activate(int cell) {
		for (int i : PathFinder.NEIGHBOURS9) {
			int c = cell + i;
			if (c < 0 || c >= com.shatteredpixel.shatteredpixeldungeon.Dungeon.level.length()) continue;
			CellEmitter.center(c).start(Speck.factory(Speck.HEART), 0.2f, 5);

			Char ch = Actor.findChar(c);
			if (ch != null && ch.alignment == Char.Alignment.ENEMY) {
				Buff.prolong(ch, Charm.class, Charm.DURATION).object = curUser.id();
			}
		}
		Sample.INSTANCE.play(Assets.Sounds.CHARMS);
	}
}
