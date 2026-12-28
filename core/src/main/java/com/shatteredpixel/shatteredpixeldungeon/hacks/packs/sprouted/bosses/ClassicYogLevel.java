/*
 * Based on Sprouted Pixel Dungeon's HallsBossLevel.java by dachhack, GPL-3.0-or-later.
 * The five old halls strips used bounds for a 24-cell map but a fork-wide height of 48.
 * Make those bounds consistent. The practice pedestal replaces the old key and main-path exit.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.lab.arenas.BossArenas;
import com.shatteredpixel.shatteredpixeldungeon.levels.HallsLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Patch;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class ClassicYogLevel extends Level {
	public static final int ROOM = 23;
	private static final int SIZE = 24;
	private static final int CENTER = 12;
	private static final int PEDESTAL = CENTER + CENTER * SIZE;

	private boolean entered;
	private boolean defeated;
	private int bossID = -1;

	{
		color1 = 0x801500;
		color2 = 0xa68521;
		viewDistance = Math.min(3, viewDistance);
	}

	@Override
	protected boolean build() {
		setSize(SIZE, SIZE);
		for (int i = 0; i < 5; i++) {
			int top = Random.IntRange(2, CENTER - 2);
			int bottom = Random.IntRange(CENTER + 2, SIZE - 2);
			Painter.fill(this, 2 + i * 4, top, 4, bottom - top + 1, Terrain.EMPTY);
		}
		Painter.fill(this, CENTER - 2, CENTER - 2, 5, 5, Terrain.WALL);
		Painter.fill(this, CENTER - 1, CENTER - 1, 3, 3, Terrain.EMPTY);
		map[PEDESTAL] = Terrain.PEDESTAL;
		transitions.add(new LevelTransition(this, PEDESTAL, LevelTransition.Type.REGULAR_ENTRANCE));
		boolean[] water = Patch.generate(width(), height(), 0.45f, 6, false);
		for (int c = 0; c < length(); c++) {
			if (map[c] != Terrain.EMPTY) continue;
			if (water[c]) map[c] = Terrain.WATER;
			else if (Random.Int(10) == 0) map[c] = Terrain.EMPTY_DECO;
		}
		return true;
	}

	@Override
	public String tilesTex() { return Assets.Environment.TILES_HALLS; }
	@Override
	public String waterTex() { return Assets.Environment.WATER_HALLS; }
	@Override
	protected void createMobs() {}
	@Override
	protected void createItems() {}
	@Override
	public Actor addRespawner() { return null; }

	@Override
	public void playLevelMusic() {
		if (locked) Music.INSTANCE.play(Assets.Music.HALLS_BOSS, true);
		else Music.INSTANCE.playTracks(HallsLevel.HALLS_TRACK_LIST, HallsLevel.HALLS_TRACK_CHANCES, false);
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		HallsLevel.addHallsVisuals(this, visuals);
		return visuals;
	}

	@Override
	public String tileName(int tile) {
		return tile == Terrain.WATER ? Messages.get(this, "water_name") : super.tileName(tile);
	}

	@Override
	public String tileDesc(int tile) {
		return tile == Terrain.WATER ? Messages.get(this, "water_desc") : super.tileDesc(tile);
	}

	@Override
	public void occupyCell(Char ch) {
		super.occupyCell(ch);
		if (entered || !Party.isHero(ch) || ch.pos == PEDESTAL) return;
		entered = true;
		seal();
		for (int y = CENTER - 2; y <= CENTER + 2; y++) {
			for (int x = CENTER - 2; x <= CENTER + 2; x++) {
				if (Math.abs(x - CENTER) != 2 && Math.abs(y - CENTER) != 2) continue;
				dispel(x + y * SIZE);
			}
		}
		dispel(PEDESTAL);
		GameScene.updateMap();
		Dungeon.observe();
		ClassicYog yog = new ClassicYog();
		yog.pos = ClassicYog.freeCell(this);
		if (yog.pos != -1) {
			bossID = yog.id();
			GameScene.add(yog);
			yog.spawnFists();
		} else {
			// A fully occupied practice room must not trap the player.
			finish();
		}
		Game.runOnRenderThread(this::playLevelMusic);
	}

	private void dispel(int cell) {
		Level.set(cell, Terrain.EMPTY_SP);
		CellEmitter.get(cell).start(FlameParticle.FACTORY, 0.1f, 3);
	}

	boolean owns(ClassicYog boss) { return entered && !defeated && bossID == boss.id(); }

	void bossSlain(ClassicYog boss) {
		if (owns(boss)) {
			GameScene.bossSlain();
			finish();
			Game.runOnRenderThread(this::playLevelMusic);
		}
	}

	private void finish() {
		defeated = true;
		unseal();
		Level.set(PEDESTAL, Terrain.PEDESTAL);
		GameScene.updateMap(PEDESTAL);
	}

	@Override
	public boolean activateTransition(Hero h, LevelTransition t) {
		if (locked || t.type != LevelTransition.Type.REGULAR_ENTRANCE) return false;
		Branches.toLibrary(Branches.byId(BossArenas.ID));
		return true;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("entered", entered);
		bundle.put("defeated", defeated);
		bundle.put("boss_id", bossID);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		entered = bundle.getBoolean("entered");
		defeated = bundle.getBoolean("defeated");
		bossID = bundle.getInt("boss_id");
	}
}
