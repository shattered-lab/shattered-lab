/*
 * Shattered Lab, content pack "Summoning: Abyss".
 * WraithTrap: ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3),
 * based on Shattered Pixel Dungeon by Evan Debenham (levels/traps/WraithTrap.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.abyss;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Wraith;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;

public class WraithTrap extends Trap {

	{
		color = VIOLET;
		shape = DIAMOND;
	}

	@Override
	public void activate() {
		for (int i : PathFinder.NEIGHBOURS9) {
			int cell = pos + i;
			if (Dungeon.level.insideMap(cell) && Dungeon.level.passable[cell] && Actor.findChar(cell) == null) {
				Wraith.spawnAt(cell);
			}
		}
		Sample.INSTANCE.play(Assets.Sounds.CURSED);
	}
}
