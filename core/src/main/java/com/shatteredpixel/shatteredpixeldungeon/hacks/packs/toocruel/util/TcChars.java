// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's Char extension functions (tcpd/ext/CharExt.kt) and its Whiplash throw (tcpd/hooks/CharHooks.kt,
// doWhiplash) as static helpers.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.util;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.Random;

import java.util.ArrayList;

public final class TcChars {

	private TcChars(){}

	//the char's field of view array, made if it has none (or one of another level's size)
	public static boolean[] fov(Char ch, Level level){
		if (ch.fieldOfView == null || ch.fieldOfView.length != level.length()){
			ch.fieldOfView = new boolean[level.length()];
		}
		return ch.fieldOfView;
	}

	//the char's field of view on the current level, computed now
	public static boolean[] updateFov(Char ch){
		Level level = Dungeon.level;
		boolean[] fov = fov(ch, level);
		level.updateFieldOfView(ch, fov);
		return fov;
	}

	//Whiplash: the damaged char flies towards a random char it can see that is not next to it, else towards a wall
	//it can see that is not next to it (a blast wave throw that goes as far as it can)
	public static void whiplash(Char ch, Object src){
		Level level = Dungeon.level;
		boolean[] fov = updateFov(ch);

		ArrayList<Integer> charPositions = new ArrayList<>();
		for (Char c : Actor.chars()){
			if (fov[c.pos] && c != ch && level.distance(ch.pos, c.pos) > 1){
				charPositions.add(c.pos);
			}
		}

		Integer targetCell;
		if (!charPositions.isEmpty()){
			targetCell = Random.element(charPositions);
		} else {
			ArrayList<Integer> validCells = new ArrayList<>();
			for (int i = 0; i < level.length(); i++){
				if (fov[i] && level.solid[i] && level.distance(ch.pos, i) > 1){
					validCells.add(i);
				}
			}
			targetCell = Random.element(validCells);
		}

		if (targetCell != null){
			Ballistica trajectory = new Ballistica(ch.pos, targetCell, Ballistica.MAGIC_BOLT);
			WandOfBlastWave.throwChar(ch, trajectory, 999, true, false, src);
		}
	}
}
