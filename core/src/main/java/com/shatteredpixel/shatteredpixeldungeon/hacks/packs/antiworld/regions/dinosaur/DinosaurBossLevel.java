// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.dinosaur;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.lab.arenas.BossArenas;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.watabou.noosa.audio.Music;

public class DinosaurBossLevel extends CavesBossLevel {
	public static final int ROOM = 30;
	public static final String ARENA = "environment/packs/antiworld_regions/dinosaur/breeding_arena_base.png";
	public static final String BOSS_MUSIC = Assets.Music.CAVES_BOSS;

	@Override public String tilesTex() { return DinosaurCavesLevel.TILES; }
	@Override protected void playArenaMusic() { Music.INSTANCE.play(BOSS_MUSIC, true); }

	@Override public void playLevelMusic() {
		if (locked) playArenaMusic();
		else if (map[14+13*width()] == Terrain.CUSTOM_DECO) Music.INSTANCE.end();
		else Music.INSTANCE.playTracks(com.shatteredpixel.shatteredpixeldungeon.levels.CavesLevel.CAVES_TRACK_LIST,
				com.shatteredpixel.shatteredpixeldungeon.levels.CavesLevel.CAVES_TRACK_CHANCES,false);
	}

	@Override protected void createMobs() {
		if (map[gate.top*width()+gate.left] != Terrain.CUSTOM_DECO) return;
		for (Mob m : mobs) if (m instanceof BreedingMachine) return;
		BreedingMachine boss = new BreedingMachine();
		boss.pos = 16 + 25*width();
		mobs.add(boss);
	}

	@Override protected void spawnArenaBoss() {
		for (Mob m : mobs) if (m instanceof BreedingMachine) { ((BreedingMachine)m).awaken(); return; }
	}

	@Override public void occupyCell(Char ch) {
		super.occupyCell(ch);
		if (!Party.isHero(ch) || Party.anyDowned() || locked || map[gate.top*width()+gate.left] != Terrain.CUSTOM_DECO) return;
		for (Mob m : mobs) if (m instanceof BreedingMachine && distance(m.pos,ch.pos) <= 7) { seal(); return; }
	}

	@Override public void seal() {
		if (locked) return;
		super.seal();
		if (Dungeon.branch != 0) Statistics.qualifiedForBossChallengeBadge = false;
	}

	public int openClutch(int stage) {
		int total = 0;
		int center = pylonPositions[stage == 1 ? 0 : 3];
		for (int n = 0; n < 4; n++) {
			DinosaurMob.FreshEgg egg = new DinosaurMob.FreshEgg();
			egg.clutch = stage;
			if (DinosaurMob.spawnNear(this,center,egg,true) >= 0) total++;
		}
		return total;
	}

	public static class Arena extends DinosaurBossLevel {
		@Override public boolean activateTransition(Hero h, LevelTransition t) {
			if (locked) return false;
			Branches.toLibrary(Branches.byId(BossArenas.ID));
			return true;
		}
		@Override protected void createItems() {}
	}
}
