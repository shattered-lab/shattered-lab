/*
 * Shattered Lab, content pack "Magic Ling: tomb monsters".
 * Summoning: for the necro acolyte and the high necromancer of Magic Ling Pixel Dungeon (LingASDJ, GPLv3),
 * the summoning step they share, after the game's necromancer (4.0.2): choose a cell next to the enemy,
 * channel a turn, then push a blocker aside and put the minion there.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_tomb;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;

public class Summoning {

	//the free cell next to the enemy that is closest to the summoner and in its sight, or -1
	public static int pickCell( TombMob summoner, Char enemy ){
		PathFinder.buildDistanceMap( summoner.pos, BArray.not( Dungeon.level.solid, null ), Dungeon.level.distance( summoner.pos, enemy.pos ) + 3 );

		int best = -1;
		for (int c : PathFinder.NEIGHBOURS8){
			int cell = enemy.pos + c;
			if (Actor.findChar( cell ) == null
					&& PathFinder.distance[cell] != Integer.MAX_VALUE
					&& Dungeon.level.passable[cell]
					&& summoner.fieldOfView != null && summoner.fieldOfView[cell]
					&& (best == -1 || Dungeon.level.trueDistance( summoner.pos, cell ) < Dungeon.level.trueDistance( summoner.pos, best ))){
				best = cell;
			}
		}
		return best;
	}

	public static final int WAIT = -1;
	public static final int CANCEL = -2;

	//frees the summoning cell, as the fork does: a blocker is pushed away from the summoner. Returns the cell,
	//WAIT (nowhere to push it: try again next turn) or CANCEL (the blocker can't be moved)
	public static int clear( TombMob summoner, int cell ){
		Char blocker = Actor.findChar( cell );
		if (blocker == null) return cell;
		if (Char.hasProp( blocker, Char.Property.IMMOVABLE )) return CANCEL;

		int pushPos = summoner.pos;
		for (int c : PathFinder.NEIGHBOURS8){
			int to = cell + c;
			if (Actor.findChar( to ) == null
					&& Dungeon.level.passable[to]
					&& (Dungeon.level.openSpace[to] || !Char.hasProp( blocker, Char.Property.LARGE ))
					&& Dungeon.level.trueDistance( summoner.pos, to ) > Dungeon.level.trueDistance( summoner.pos, pushPos )){
				pushPos = to;
			}
		}
		if (pushPos == summoner.pos) return WAIT;

		Actor.add( new Pushing( blocker, blocker.pos, pushPos ) );
		blocker.pos = pushPos;
		Dungeon.level.occupyCell( blocker );
		return cell;
	}
}
