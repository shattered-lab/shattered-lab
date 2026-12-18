// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// IN_YOUR_FACE, enemy step (tcpd/hooks/level/MobsMods.kt, applyInYourFace): 1 to 3 monsters (1 on floor 1) wait next
// to the entrance and wake on their first turn. Not on boss floors, floor 26 or branches.
// The monsters come from the level's own createMob(), so they can be champions or mutated (the fork's createMob
// rolled no champions).
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.level;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.DelayedBeckon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public final class InYourFace {

	private InYourFace(){}

	public static void apply(Level level){
		if (TooCruel.isSpecial()) return;
		LevelTransition t = level.getTransition(null);
		if (t == null) return;
		int entrance = t.cell();

		ArrayList<Integer> suitable = new ArrayList<>();
		for (int o : PathFinder.NEIGHBOURS8){
			int cell = entrance + o;
			if (cell < 0 || cell >= level.length()) continue;
			if (!level.solid[cell] && !level.pit[cell] && (level.passable[cell] || level.avoid[cell])
					&& level.insideMap(cell) && level.findMob(cell) == null){
				suitable.add(cell);
			}
		}
		Random.shuffle(suitable);

		int count = Random.NormalIntRange(1, 3);
		if (Dungeon.depth == 1) count = 1;
		while (count-- > 0 && !suitable.isEmpty()){
			int cell = suitable.remove(suitable.size() - 1);
			Mob mob = level.createMob();
			mob.pos = cell;
			mob.state = mob.PASSIVE;
			Buff.affect(mob, DelayedBeckon.class).start(0);
			level.mobs.add(mob);
		}
	}
}
