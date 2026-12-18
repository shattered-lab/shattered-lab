// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.gehenna;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Tengu;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.lab.arenas.BossArenas;
import com.shatteredpixel.shatteredpixeldungeon.levels.PrisonBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.watabou.noosa.audio.Music;

public class GehennaBossLevel extends PrisonBossLevel {
	public static final int ROOM = 31;
	public static final String BOSS_MUSIC="music/packs/antiworld_regions/apd_harikoto.ogg";
	@Override public String tilesTex() { return GehennaLevel.TILES; }
	@Override public String waterTex() { return GehennaLevel.WATER; }
	@Override protected Tengu createArenaBoss() { return new Harikoto(); }
	@Override protected Trap createArenaTrap() { return new HarikotoFireTrap(); }
	@Override protected void prepareArenaPause(Tengu boss) { if(boss instanceof Harikoto)((Harikoto)boss).clearDash(); }
	@Override protected void arenaFightMusic() { Music.INSTANCE.play(BOSS_MUSIC,true); }
	@Override public void playLevelMusic() {
		if(state()==State.FIGHT_START || state()==State.FIGHT_ARENA) arenaFightMusic();
		else Music.INSTANCE.play(GehennaLevel.MUSIC,true);
	}

	public static class Arena extends GehennaBossLevel {
		@Override public boolean activateTransition(Hero h, LevelTransition t) {
			if(locked || (state()!=State.START && state()!=State.WON)) return false;
			Branches.toLibrary(Branches.byId(BossArenas.ID));
			return true;
		}
		@Override protected void createItems() {}
	}
}
