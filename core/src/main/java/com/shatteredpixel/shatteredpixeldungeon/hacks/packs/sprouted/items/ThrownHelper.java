/*
 * Shattered Lab, content pack "Sprouted: loose items".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the landing rule shared by the fork's thrown helpers (Mr Destructo and the seeking bombs, their onThrow):
 * a throw at a creature lands on a random free cell next to it.
 * Port note: the fork took any passable neighbour, even one with a creature on it, and stayed on the
 * creature's own cell when there was none; here the cell must be free, and with no free neighbour the item
 * just drops by the creature.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class ThrownHelper {

	//where the thrown helper lands: the cell itself when no creature is on it, else a free neighbour, or -1
	public static int landing( int cell ) {
		if (Actor.findChar( cell ) == null) return cell;
		ArrayList<Integer> candidates = new ArrayList<>();
		for (int n : PathFinder.NEIGHBOURS8) {
			int c = cell + n;
			if (c >= 0 && c < Dungeon.level.length() && Dungeon.level.passable[c] && Actor.findChar( c ) == null) {
				candidates.add( c );
			}
		}
		return candidates.isEmpty() ? -1 : Random.element( candidates );
	}
}
