/*
 * Shattered Lab. Prison boss level from Sprouted Pixel Dungeon (dachhack, GPL-3.0-or-later).
 * Its old graph generator is replaced by a connected, seeded entrance/antechamber/arena layout.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Bones;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.lab.arenas.BossArenas;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedState;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets.Egg;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.TengusMask;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.WornKey;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.PrisonLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.PoisonDartTrap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class SproutedTenguLevel extends Level {

	public static final int ROOM = 26;
	private static final int WIDTH = 22, HEIGHT = 24;
	private static final int DOOR_Y = 11;
	private int door, keyCell;
	private boolean arena, defeated, escaped;
	private int firstId = -1, escapeId = -1;

	{
		color1 = 0x6a723d;
		color2 = 0x88924c;
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_PRISON;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_PRISON;
	}

	@Override
	public void playLevelMusic() {
		if (locked) Music.INSTANCE.play(Assets.Music.PRISON_BOSS, true);
		else Music.INSTANCE.playTracks(PrisonLevel.PRISON_TRACK_LIST, PrisonLevel.PRISON_TRACK_CHANCES, false);
	}

	private int cell(int x, int y) {
		return y * WIDTH + x;
	}

	@Override
	protected boolean build() {
		setSize(WIDTH, HEIGHT);
		arena = Dungeon.branch == BossArenas.ID;
		int route = Random.IntRange(8, 13);
		int half = Random.IntRange(4, 6);
		int hallLeft = route - half;
		Painter.fill(this, hallLeft, 2, 2 * half + 1, 9, Terrain.EMPTY);
		Painter.fill(this, hallLeft + 1, 3, 2 * half - 1, 6, Terrain.INACTIVE_TRAP);

		int anteroom = route + Random.IntRange(-2, 2);
		int arrival = anteroom + Random.IntRange(-2, 2);
		Painter.fill(this, anteroom - 3, 12, 7, 4, Terrain.EMPTY);
		Painter.fill(this, anteroom, 16, 1, 2, Terrain.EMPTY);
		Painter.fill(this, Math.min(anteroom, arrival), 17, Math.abs(anteroom - arrival) + 1, 1, Terrain.EMPTY);
		Painter.fill(this, arrival, 18, 1, 1, Terrain.EMPTY);
		Painter.fill(this, arrival - 3, 19, 7, 4, Terrain.EMPTY);

		for (int y = 2; y <= 22; y++) {
			for (int x = 1; x < WIDTH - 1; x++) {
				int c = cell(x, y);
				if (map[c] == Terrain.EMPTY && x != route) {
					float decoration = Random.Float();
					if (decoration < 0.08f) map[c] = Terrain.WATER;
					else if (decoration < 0.12f) map[c] = Terrain.GRASS;
					else if (decoration < 0.23f) map[c] = Terrain.EMPTY_DECO;
				}
			}
		}

		door = cell(route, DOOR_Y);
		keyCell = cell(anteroom + (Random.Int(2) == 0 ? -2 : 2), 14);
		map[door] = Terrain.LOCKED_DOOR;
		map[keyCell] = Terrain.EMPTY;
		int entrance = cell(arrival, 21);
		map[entrance] = arena ? Terrain.PEDESTAL : Terrain.ENTRANCE;
		transitions.add(new LevelTransition(this, entrance, LevelTransition.Type.REGULAR_ENTRANCE));
		if (!arena) {
			int exit = cell(route, 2);
			map[exit] = Terrain.LOCKED_EXIT;
			transitions.add(new LevelTransition(this, exit, LevelTransition.Type.REGULAR_EXIT));
		}
		return true;
	}

	@Override
	protected void createMobs() {
	}

	@Override
	protected void createItems() {
		drop(new IronKey(Dungeon.depth), keyCell).type = Heap.Type.CHEST;
		// The old floor scattered poison traps on natural empty tiles, separately from the arena plates.
		int trials = Random.IntRange(1, 3 + 10);
		for (int i = 0; i < trials; i++) {
			int spot = Random.Int(length());
			if (map[spot] == Terrain.EMPTY && spot != keyCell && spot / WIDTH != 16
					&& spot / WIDTH != 17 && spot / WIDTH != 18) {
				setTrap(new PoisonDartTrap().reveal(), spot);
				Level.set(spot, Terrain.TRAP, this);
			}
		}

		if (!arena) {
			ArrayList<Item> remains = Bones.get();
			int spot = entrance() + 1;
			if (remains != null) {
				for (Item item : remains) drop(item, spot).setHauntedIfCursed().type = Heap.Type.REMAINS;
			}
		}
	}

	@Override
	public String tileName(int tile) {
		return tile == Terrain.WATER ? Messages.get(this, "water") : super.tileName(tile);
	}

	@Override
	public String tileDesc(int tile) {
		return tile == Terrain.EMPTY_DECO ? Messages.get(this, "stains") : super.tileDesc(tile);
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

	@Override
	public int randomRespawnCell(Char ch) {
		return -1;
	}

	public int arenaDoor() {
		return door;
	}

	private boolean inHall(int c) {
		return c / WIDTH < DOOR_Y;
	}

	boolean jumpCell(SproutedTengu who, int c) {
		return who instanceof TenguEscape || !isFirstPhase(who) || inHall(c);
	}

	boolean isFirstPhase(SproutedTengu who) {
		return !defeated && firstId >= 0 && who.id() == firstId;
	}

	boolean isEscapePhase(TenguEscape who) {
		return defeated && !escaped && escapeId >= 0 && who.id() == escapeId;
	}

	@Override
	public void occupyCell(Char ch) {
		super.occupyCell(ch);
		if (!Party.isHero(ch) || firstId >= 0 || defeated || !Party.allStanding(h -> inHall(h.pos))) return;
		int spawn = freeCell(-1, ch.pos, true);
		if (spawn < 0) return;
		SproutedTengu boss = new SproutedTengu();
		boss.pos = spawn;
		boss.state = boss.HUNTING;
		firstId = boss.id();
		seal();
		Level.set(door, Terrain.LOCKED_DOOR);
		GameScene.updateMap(door);
		GameScene.add(boss);
		boss.notice();
		playLevelMusic();
		Dungeon.observe();
	}

	private int freeCell(int preferred, int exclude, boolean hallOnly) {
		if (preferred >= 0 && preferred != exclude && passable[preferred] && Actor.findChar(preferred) == null) return preferred;
		ArrayList<Integer> possible = new ArrayList<>();
		for (int c = 0; c < length(); c++) {
			if (c != exclude && (!hallOnly || inHall(c)) && passable[c] && Actor.findChar(c) == null) possible.add(c);
		}
		return possible.isEmpty() ? -1 : Random.element(possible);
	}

	void armTraps(SproutedTengu boss) {
		if (!isFirstPhase(boss)) return;
		ArrayList<Integer> cells = new ArrayList<>();
		for (int c = 0; c < DOOR_Y * WIDTH; c++) {
			if (passable[c] && Actor.findChar(c) == null
					&& (boss.fieldOfView == null || boss.fieldOfView[c])) cells.add(c);
		}
		for (int trial = 0; trial < 4 && !cells.isEmpty(); trial++) {
			int c = Random.element(cells);
			if (map[c] != Terrain.INACTIVE_TRAP) continue;
			setTrap(new PoisonDartTrap().reveal(), c);
			Level.set(c, Terrain.TRAP);
			GameScene.updateMap(c);
		}
	}

	void firstPhaseDefeated(SproutedTengu boss, int cell) {
		if (!isFirstPhase(boss)) return;
		defeated = true;
		GameScene.bossSlain();
		unseal();
		Level.set(door, Terrain.DOOR);
		GameScene.updateMap(door);
		Dungeon.observe();
		playLevelMusic();

		if (!arena) {
			drop(new WornKey(Dungeon.depth), cell).sprite.drop();
			if (Party.anyHero(h -> h.subClass == HeroSubClass.NONE)) {
				for (int i = Party.copies(h -> h.subClass == HeroSubClass.NONE); i > 0; i--) drop(new TengusMask(), cell).sprite.drop();
			} else if (Packs.enabled(Packs.byId("sprouted_pets"))) {
				drop(new Egg(), cell).sprite.drop();
			}
			Badges.validateBossSlain();
			Statistics.bossScores[1] += 2000;
		}

		int spawn = freeCell(cell, Dungeon.hero().pos, false);
		if (spawn >= 0) {
			TenguEscape escaping = new TenguEscape();
			escaping.pos = spawn;
			escaping.state = escaping.HUNTING;
			escapeId = escaping.id();
			GameScene.add(escaping, TenguEscape.SPAWN_DELAY);
			escaping.notice();
		} else {
			escaped = true;
		}
	}

	void escapeFinished(TenguEscape escaping, boolean caught) {
		if (!isEscapePhase(escaping)) return;
		escaped = true;
		TenguKey key = new TenguKey();
		if (caught && SproutedState.get().dropped.add(key.dropName())) drop(key, escaping.pos).sprite.drop();
	}

	@Override
	public boolean activateTransition(Hero hero, LevelTransition transition) {
		if (arena) {
			if (locked) return false;
			Branches.toLibrary(Branches.byId(BossArenas.ID));
			return true;
		}
		if (transition.type == LevelTransition.Type.REGULAR_EXIT
				&& (!defeated || map[transition.cell()] == Terrain.LOCKED_EXIT)) return false;
		return super.activateTransition(hero, transition);
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("door", door);
		bundle.put("key_cell", keyCell);
		bundle.put("arena", arena);
		bundle.put("defeated", defeated);
		bundle.put("escaped", escaped);
		bundle.put("first_id", firstId);
		bundle.put("escape_id", escapeId);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		door = bundle.getInt("door");
		keyCell = bundle.getInt("key_cell");
		arena = bundle.getBoolean("arena");
		defeated = bundle.getBoolean("defeated");
		escaped = bundle.getBoolean("escaped");
		firstId = bundle.getInt("first_id");
		escapeId = bundle.getInt("escape_id");
	}
}
