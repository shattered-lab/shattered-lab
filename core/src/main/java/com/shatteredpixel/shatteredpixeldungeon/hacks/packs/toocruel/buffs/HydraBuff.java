// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's Hydra buffs (tcpd/actors/buffs/HydraBuff.kt): every enemy is marked, and when a marked one dies, two
// monsters are raised elsewhere on the floor (away from the hero, out of sight), at once or, if there is no room yet,
// as soon as there is.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;
import com.watabou.utils.Bundle;

public class HydraBuff extends Buff {

	public static final int SPAWNS = 2;

	private static final String WANT_SPAWN = "want_spawn";

	{
		revivePersists = true;
	}

	private int wantSpawn = 0;

	public int pending(){
		return wantSpawn;
	}

	@Override
	public boolean act(){
		doSpawns();
		if (wantSpawn == 0){
			diactivate();
		} else {
			spend(TICK);
		}
		return true;
	}

	public void addSpawns(int count){
		wantSpawn += count;
		doSpawns();
		if (wantSpawn > 0) timeToNow();
	}

	//the Library is left alone: the heads wait for the next floor (the fork has no Library)
	private void doSpawns(){
		if (TooCruel.paused() || Dungeon.level == null) return;
		while (wantSpawn > 0 && Dungeon.level.spawnMob(6)) wantSpawn--;
	}

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(WANT_SPAWN, wantSpawn);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		wantSpawn = bundle.getInt(WANT_SPAWN);
	}

	//the mark on an enemy; an ally's death (a helper summoned by the hero, a monster turned to the hero's side) raises
	//nothing
	public static class EnemyTracker extends Buff implements TcBuffs.OnDeathEffect {

		@Override
		public void onDeathProc(){
			if (Party.of(this) == null || !Party.of(this).isAlive()) return;
			if (target.alignment == Char.Alignment.ALLY) return;
			Buff.affect(Party.of(this), HydraBuff.class).addSpawns(SPAWNS);
		}
	}
}
