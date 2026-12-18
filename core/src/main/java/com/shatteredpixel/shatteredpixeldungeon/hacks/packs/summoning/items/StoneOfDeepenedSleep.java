/*
 * Shattered Lab, content pack "Summoning: items".
 * StoneOfDeepenedSleep: from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Runestone: sleeping enemies on and around the cell fall into a magical sleep (the game's own stone of deep sleep hits one cell).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.Runestone;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;

public class StoneOfDeepenedSleep extends Runestone {

	{
		image = SummonSheet.STONE_DEEPENED_SLEEP;
	}

	@Override
	protected void activate(int cell) {
		for (int i : PathFinder.NEIGHBOURS9) {
			int c = cell + i;
			if (c < 0 || c >= Dungeon.level.length()) continue;
			CellEmitter.get(c).start(Speck.factory(Speck.NOTE), 0.1f, 2);

			Char ch = Actor.findChar(c);
			if (ch instanceof Mob && ((Mob) ch).state == ((Mob) ch).SLEEPING) {
				Buff.affect(ch, MagicalSleep.class);
			}
		}
		Sample.INSTANCE.play(Assets.Sounds.LULLABY);
	}
}
