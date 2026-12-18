// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// EXTERMINATION and POSTPAID_LOOT, enemy step (tcpd/hooks/level/MobsMods.kt, applyExtermination): every monster that
// can be reached from the entrance gets Extermination's mark (mimics and statues only with Fake Dungeon). With
// Postpaid Loot the floor's items, mimics and statues are locked away first. Not on boss floors, floor 26 or branches.
// NPCs are never marked: the game's refuse buffs anyway, another mod's might take the mark and keep the floor sealed.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.level;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.Tc;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.blobs.ExterminationItemLock;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.Exterminating;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.util.TcLevels;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;

public final class Extermination {

	private Extermination(){}

	public static void apply(Level level){
		if (TooCruel.isSpecial()) return;
		LevelTransition entrance = level.getTransition(null);
		if (entrance == null) return;

		boolean holders = TooCruel.on(Tc.MIMICS);
		int[] dist = TcLevels.distances(level, entrance.cell(), TcLevels.passableOrAvoidNotPit(level));

		if (TooCruel.on(Tc.POSTPAID_LOOT)){
			ExterminationItemLock lock = new ExterminationItemLock();
			level.blobs.put(ExterminationItemLock.class, lock);
			for (Heap h : level.heaps.valueList()) lock.lockItem(level, h);
			for (Mob mob : Mimics.byCell(level)){
				if (mob instanceof Mimic) lock.lockMimic(level, (Mimic) mob);
				if (mob instanceof Statue) lock.lockStatue(level, (Statue) mob);
			}
		}

		boolean marked = false;
		for (Mob mob : Mimics.byCell(level)){
			if (mob instanceof NPC) continue;
			if (!holders && (mob instanceof Mimic || mob instanceof Statue)) continue;
			if (mob.pos < 0 || mob.pos >= dist.length || dist[mob.pos] == Integer.MAX_VALUE) continue;
			Buff.affect(mob, Exterminating.class);
			marked = true;
		}

		//nobody to kill: nothing stays locked
		if (!marked){
			ExterminationItemLock lock = (ExterminationItemLock) level.blobs.get(ExterminationItemLock.class);
			if (lock != null) lock.unlockAll(level);
		}
	}
}
