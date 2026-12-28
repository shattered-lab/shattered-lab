/*
 * Shattered Lab. Adapted from Sprouted Pixel Dungeon by dachhack, GPL-3.0-or-later.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedPortal;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.HallsLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.SummoningTrap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class ZotBossLevel extends Level {
	public static final int ROOM = 22;
	private static final int SIZE = 48;
	private static final int LOW = SIZE / 2 - 2;
	private static final int HIGH = SIZE / 2 + 2;
	private int arenaDoor = -1;
	private int bossId = -1;
	private boolean defeated;

	{
		color1 = 0x534f3e;
		color2 = 0xb9d661;
		viewDistance = Math.min(6, viewDistance);
	}

	@Override
	protected boolean build() {
		setSize(SIZE, SIZE);
		int topMost = SIZE, exit = -1;
		for (int i = 0; i < 8; i++) {
			int left, right, top, bottom;
			if (Random.Int(2) == 0) {
				left = Random.IntRange(1, LOW - 3);
				right = HIGH + 3;
			} else {
				left = LOW - 3;
				right = Random.IntRange(HIGH + 3, SIZE - 2);
			}
			if (Random.Int(2) == 0) {
				top = Random.IntRange(2, LOW - 3);
				bottom = HIGH + 3;
			} else {
				top = LOW - 3;
				bottom = Random.IntRange(LOW + 3, SIZE - 2);
			}
			Painter.fill(this, left, top, right - left + 1, bottom - top + 1, Terrain.EMPTY);
			if (top < topMost) {
				topMost = top;
				exit = Random.IntRange(left, right) + (top - 1) * SIZE;
			}
		}
		if (exit >= 0) map[exit] = Terrain.WALL;
		Painter.fill(this, LOW - 1, LOW - 1, HIGH - LOW + 3, HIGH - LOW + 3, Terrain.WALL);
		Painter.fill(this, LOW, LOW + 1, HIGH - LOW + 1, HIGH - LOW, Terrain.EMPTY);
		for (int x = LOW; x <= HIGH; x++) {
			int c = x + LOW * SIZE;
			setTrap(new SummoningTrap().reveal(), c);
			map[c] = Terrain.TRAP;
		}
		arenaDoor = Random.IntRange(LOW, HIGH) + (HIGH + 1) * SIZE;
		map[arenaDoor] = Terrain.DOOR;
		int entrance = Random.IntRange(LOW + 1, HIGH - 1) + Random.IntRange(LOW + 1, HIGH - 1) * SIZE;
		for (int i = SIZE + 1; i < length() - SIZE; i++) {
			if (map[i] != Terrain.EMPTY) continue;
			int n = 0;
			if (map[i + 1] == Terrain.WALL) n++;
			if (map[i - 1] == Terrain.WALL) n++;
			if (map[i + SIZE] == Terrain.WALL) n++;
			if (map[i - SIZE] == Terrain.WALL) n++;
			if (Random.Int(8) <= n) map[i] = Terrain.EMPTY_DECO;
		}
		map[entrance] = Terrain.PEDESTAL;
		transitions.add(new LevelTransition(this, entrance, LevelTransition.Type.REGULAR_ENTRANCE));
		return true;
	}

	@Override protected void createMobs() {}
	@Override protected void createItems() {}
	@Override public int mobLimit() { return 0; }
	@Override public Actor addRespawner() { return null; }

	public static boolean outsideEntranceRoom(int cell) {
		int x = cell % SIZE, y = cell / SIZE;
		return x < LOW - 1 || x > HIGH + 1 || y < LOW - 1 || y > HIGH + 1;
	}

	@Override
	public void occupyCell(Char ch) {
		super.occupyCell(ch);
		if (!Party.isHero(ch) || bossId != -1 || defeated || !Party.allStanding(h -> outsideEntranceRoom(h.pos))) return;
		ArrayList<Integer> available = new ArrayList<>(), hidden = new ArrayList<>();
		for (int cell = 0; cell < length(); cell++) {
			if (!insideMap(cell) || !passable[cell] || pit[cell] || !outsideEntranceRoom(cell)
					|| Actor.findChar(cell) != null) continue;
			available.add(cell);
			if (!heroFOV[cell]) hidden.add(cell);
		}
		if (available.isEmpty()) return;
		Zot boss = new Zot();
		boss.state = boss.HUNTING;
		boss.pos = Random.element(hidden.isEmpty() ? available : hidden);
		bossId = boss.id();
		GameScene.add(boss);
		seal();
		GLog.n(Messages.get(Zot.class, "notice"));
		if (arenaDoor >= 0) {
			GameScene.updateMap(arenaDoor);
			CellEmitter.get(arenaDoor).start(Speck.factory(Speck.ROCK), .07f, 10);
		}
		Dungeon.observe();
		PixelScene.shake(3, .7f);
		Sample.INSTANCE.play(Assets.Sounds.ROCKS);
		Game.runOnRenderThread(this::playLevelMusic);
	}

	void zotSlain(Zot zot) {
		if (zot.id() != bossId || defeated) return;
		defeated = true;
		unseal();
		GameScene.bossSlain();
		Game.runOnRenderThread(this::playLevelMusic);
	}

	@Override
	public boolean activateTransition(Hero hero, LevelTransition transition) {
		if (transition.type == LevelTransition.Type.REGULAR_ENTRANCE) return leave(hero);
		return super.activateTransition(hero, transition);
	}

	public boolean leave(Hero hero) {
		if (!defeated && (bossId != -1 || SproutedPortal.away(hero))) {
			GLog.w(Messages.get(this, "preventing"));
			return false;
		}
		hero.busy();
		SproutedPortal.back(hero);
		return true;
	}

	@Override public String tilesTex() { return Assets.Environment.TILES_HALLS; }
	@Override public String waterTex() { return Assets.Environment.WATER_HALLS; }

	@Override
	public Group addVisuals() {
		super.addVisuals();
		CavesLevel.addCavesVisuals(this, visuals);
		return visuals;
	}

	@Override
	public void playLevelMusic() {
		if (bossId != -1 && !defeated) Music.INSTANCE.play(Assets.Music.HALLS_BOSS, true);
		else Music.INSTANCE.playTracks(HallsLevel.HALLS_TRACK_LIST, HallsLevel.HALLS_TRACK_CHANCES, false);
	}

	@Override
	public void storeInBundle(Bundle b) {
		super.storeInBundle(b);
		b.put("zot_door", arenaDoor);
		b.put("zot_boss", bossId);
		b.put("zot_defeated", defeated);
	}

	@Override
	public void restoreFromBundle(Bundle b) {
		super.restoreFromBundle(b);
		arenaDoor = b.contains("zot_door") ? b.getInt("zot_door") : -1;
		bossId = b.contains("zot_boss") ? b.getInt("zot_boss") : -1;
		defeated = b.getBoolean("zot_defeated");
	}
}
