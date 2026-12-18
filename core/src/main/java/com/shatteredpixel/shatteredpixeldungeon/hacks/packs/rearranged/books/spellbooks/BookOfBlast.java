/*
 * Shattered Lab, content pack "Re-ARranged: spellbooks & pills".
 * BookOfBlast: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * Knocks all adjacent enemies back and opens adjacent doors.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.spellbooks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.BooksSheet;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;

public class BookOfBlast extends SpellBook {

	{
		image = BooksSheet.BOOK_OF_BLAST;
	}

	private int power( Hero hero ){
		return Math.round(2 + hero.lvl / 5f);
	}

	@Override
	protected void readEffect( Hero hero ){
		for (int i : PathFinder.NEIGHBOURS8) {
			int cell = hero.pos + i;
			Char ch = Actor.findChar(cell);
			if (ch != null && ch.alignment == Char.Alignment.ENEMY) {
				//a ballistica to the target, trimmed to the part that goes past it
				Ballistica trajectory = new Ballistica(hero.pos, ch.pos, Ballistica.STOP_TARGET);
				trajectory = new Ballistica(trajectory.collisionPos, trajectory.path.get(trajectory.path.size() - 1), Ballistica.PROJECTILE);
				WandOfBlastWave.throwChar(ch, trajectory, power(hero), false, true, hero);
			}
			if (Dungeon.level.map[cell] == Terrain.DOOR) {
				Level.set(cell, Terrain.OPEN_DOOR);
				Dungeon.observe();
			}
		}
		Sample.INSTANCE.play(Assets.Sounds.BLAST);
		WandOfBlastWave.BlastWave.blast(hero.pos);
	}

	@Override
	protected String effectInfo( Hero hero ){
		return Messages.get(this, "time", power(hero));
	}
}
