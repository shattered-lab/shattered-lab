// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// APPROACHING_INFINITY, enemy step (tcpd/hooks/level/MobsMods.kt, applyApproachingInfinity): a sleeping monster on
// every free cell of the level, but not in the entrance room, special rooms or on the stairs. Not on boss floors,
// floor 26 or branches. A fall lands on a free cell (tcpd/hooks/LevelHooks.kt, fallCellHook): the game's own search
// for a cell without a monster would never end.
// The monsters come from the level's own createMob(), so they can be champions or mutated (the fork's createMob
// rolled no champions).
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.level;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;

public final class ApproachingInfinity {

	private ApproachingInfinity(){}

	public static void apply(Level level){
		if (TooCruel.isSpecial()) return;
		boolean[] blocked = new boolean[level.length()];
		for (Mob mob : level.mobs) blocked[mob.pos] = true;
		for (LevelTransition t : level.transitions){
			blocked[t.cell()] = true;
			for (Point p : t.getPoints()) blocked[level.pointToCell(p)] = true;
		}
		if (level instanceof RegularLevel){
			RegularLevel rl = (RegularLevel) level;
			LevelTransition e = level.getTransition(null);
			if (e != null){
				Room room = rl.room(e.cell());
				if (room != null){
					for (Point p : room.getPoints()) blocked[level.pointToCell(p)] = true;
				}
			}
			for (Room room : rl.rooms()){
				if (room instanceof SpecialRoom){
					for (Point p : room.getPoints()) blocked[level.pointToCell(p)] = true;
				}
			}
		}
		for (int pos = 0; pos < level.length(); pos++){
			if (level.solid[pos] || blocked[pos] || level.pit[pos] || !level.insideMap(pos)) continue;
			Mob mob = level.createMob();
			mob.pos = pos;
			mob.state = mob.SLEEPING;
			level.mobs.add(mob);
		}
	}

	//Level.fallCell: a random passable cell without a monster or a trap, outside the special rooms
	public static int fallCell(Level level){
		boolean[] blocked = new boolean[level.length()];
		for (Mob mob : level.mobs) blocked[mob.pos] = true;
		for (int k : level.traps.keyArray()) blocked[k] = true;
		if (level instanceof RegularLevel){
			for (Room room : ((RegularLevel) level).rooms()){
				if (room instanceof SpecialRoom){
					for (Point p : room.getPoints()) blocked[level.pointToCell(p)] = true;
				}
			}
		}
		ArrayList<Integer> good = new ArrayList<>();
		for (int pos = 0; pos < level.length(); pos++){
			if (level.passable[pos] && !blocked[pos]) good.add(pos);
		}
		if (good.isEmpty()) return level.randomRespawnCell(null);
		return Random.element(good);
	}
}
