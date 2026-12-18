// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.lab.arenas.BossArenas;
import com.shatteredpixel.shatteredpixeldungeon.levels.SewerBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;

public class IceGolemLevel extends SewerBossLevel {
	public static final int ROOM = 12;

	{
		color1 = 0x497d9a;
		color2 = 0x8ec9dd;
	}

	@Override
	protected boolean build() {
		if (!super.build()) return false;
		// 4.0.2 places Goo in each of four room painters, before the level's mobs hook.
		for (Mob old : mobs.toArray(new Mob[0])) {
			if (old.getClass() == Goo.class) {
				IceGolem boss = new IceGolem();
				boss.pos = old.pos;
				boss.state = boss.SLEEPING;
				mobs.remove(old);
				mobs.add(boss);
			}
		}
		ColdTerrain.generate(this, false);
		return true;
	}

	@Override public String tilesTex() { return ColdTerrain.TILES; }
	@Override public String waterTex() { return ColdTerrain.WATER; }
	@Override public String tileName(int tile) { return ColdTerrain.visual(tile) >= 0 ? ColdTerrain.name(tile) : super.tileName(tile); }
	@Override public String tileDesc(int tile) { return ColdTerrain.visual(tile) >= 0 ? ColdTerrain.desc(tile) : super.tileDesc(tile); }
	@Override public void playLevelMusic() { Music.INSTANCE.play(locked ? ColdTerrain.BOSS_MUSIC : ColdTerrain.MUSIC, true); }

	@Override
	public void seal() {
		if (locked) return;
		super.seal();
		if (Dungeon.branch != 0) Statistics.qualifiedForBossChallengeBadge = false;
		Game.runOnRenderThread(this::playLevelMusic);
	}

	@Override
	public void unseal() {
		if (!locked) return;
		super.unseal();
		Game.runOnRenderThread(this::playLevelMusic);
	}

	public static class Arena extends IceGolemLevel {
		@Override
		public boolean activateTransition(Hero h, LevelTransition t) {
			if (locked) return false;
			Branches.toLibrary(Branches.byId(BossArenas.ID));
			return true;
		}

		@Override protected void createItems() {}
	}
}
