/*
 * Shattered Lab, content pack "Antiworld: arms".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * What the vampire's weapons share (the fork's VampireGearAPI): cells and targets for their abilities and
 * the dead hands they summon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.arms;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class VampireGear {

	public static final int HAND_LIMIT = 3;
	public static final float HAND_CHANCE = .15f;

	public static boolean visibleCell( int p ){
		Level l = Dungeon.level;
		return l != null && p >= 0 && p < l.length() && l.heroFOV[p];
	}

	public static boolean freeCell( int p ){
		Level l = Dungeon.level;
		return visibleCell( p ) && l.passable[p] && !l.solid[p] && !l.pit[p] && Actor.findChar( p ) == null;
	}

	public static Char enemy( Hero h, Integer p ){
		Char c = p != null && visibleCell( p ) ? Actor.findChar( p ) : null;
		return c != null && c != h && c.isAlive() && c.invisible == 0 && c.alignment == Char.Alignment.ENEMY && !h.isCharmedBy( c ) ? c : null;
	}

	public static int hands(){
		int count = 0;
		for (Mob m : Dungeon.level.mobs){
			if (m instanceof DeadHand && m.isAlive() && m.alignment == Char.Alignment.ALLY) count++;
		}
		return count;
	}

	public static boolean summon( int p ){
		if (!freeCell( p ) || hands() >= HAND_LIMIT) return false;
		DeadHand m = new DeadHand();
		m.pos = p;
		GameScene.add( m );
		Dungeon.level.occupyCell( m );
		return true;
	}

	public static int adjacentFree( int center ){
		Level l = Dungeon.level;
		for (int dy = -1; dy <= 1; dy++){
			for (int dx = -1; dx <= 1; dx++){
				int x = center % l.width() + dx, y = center / l.width() + dy;
				if ((dx == 0 && dy == 0) || x < 0 || y < 0 || x >= l.width() || y >= l.height()) continue;
				int p = x + y * l.width();
				if (freeCell( p )) return p;
			}
		}
		return -1;
	}

	//where the hero lands to strike the target: its own cell when it can reach, else the nearest free cell
	//next to the target in a straight line of flight
	public static int landing( Hero h, Char target ){
		if (Dungeon.level.adjacent( h.pos, target.pos )) return h.pos;
		Level l = Dungeon.level;
		int best = -1, dist = Integer.MAX_VALUE;
		for (int dy = -1; dy <= 1; dy++){
			for (int dx = -1; dx <= 1; dx++){
				int x = target.pos % l.width() + dx, y = target.pos / l.width() + dy;
				if ((dx == 0 && dy == 0) || x < 0 || y < 0 || x >= l.width() || y >= l.height()) continue;
				int p = x + y * l.width();
				if (freeCell( p )
						&& new Ballistica( h.pos, p, Ballistica.STOP_SOLID | Ballistica.STOP_TARGET ).collisionPos == p
						&& l.distance( h.pos, p ) < dist){
					best = p;
					dist = l.distance( h.pos, p );
				}
			}
		}
		return best;
	}

	//the donkey jaw's chain: visible enemies of the target's room, nearest first, the target last
	public static List<Char> roomTargets( Hero h, Char last ){
		final Level l = Dungeon.level;
		Room room = l instanceof RegularLevel ? ((RegularLevel) l).room( last.pos ) : null;
		ArrayList<Char> result = new ArrayList<>();
		for (Char c : Actor.chars()){
			if (c != last && c != h && c.alignment == Char.Alignment.ENEMY && c.isAlive() && c.invisible == 0 && !h.isCharmedBy( c )
					&& visibleCell( c.pos ) && (room == null || room.inside( l.cellToPoint( c.pos ) ))){
				result.add( c );
			}
		}
		final int from = h.pos;
		Collections.sort( result, new Comparator<Char>(){
			@Override
			public int compare( Char a, Char b ){
				return Integer.compare( l.distance( from, a.pos ), l.distance( from, b.pos ) );
			}
		} );
		result.add( last );
		return result;
	}
}
