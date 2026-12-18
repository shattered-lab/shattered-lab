// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.food.FrozenCarpaccio;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;

public final class ColdTerrain {
	public static final int ICE = 40, ICE_BLOCK = 41, FREEZER = 42;
	public static final String TILES = "environment/packs/antiworld_regions/tiles_frozen_sewers.png";
	public static final String WATER = "environment/packs/antiworld_regions/water_frozen_sewers.png";
	public static final String MUSIC = "music/packs/antiworld_regions/apd_frozen_sewers.ogg";
	public static final String BOSS_MUSIC = "music/packs/antiworld_regions/apd_ice_golem.ogg";

	private ColdTerrain() {}

	public static boolean on(Level l) { return l instanceof FrozenSewerLevel || l instanceof IceGolemLevel; }

	public static int visual(int tile) {
		return tile >= ICE && tile <= FREEZER ? 256 + tile - ICE : -1;
	}

	public static String name(int tile) {
		return Messages.get(ColdTerrain.class, "tile" + tile + "_name");
	}

	public static String desc(int tile) {
		return Messages.get(ColdTerrain.class, "tile" + tile + "_desc");
	}

	public static float speed(Char who) {
		Level l = Dungeon.level;
		return on(l) && !who.flying && l.insideMap(who.pos) && l.map[who.pos] == ICE ? 1.5f : 1f;
	}

	public static void generate(Level l, boolean spread) {
		for (int i = 0; i < l.length(); i++) switch (l.map[i]) {
			case Terrain.WATER:
				l.map[i] = ICE;
				break;
			case Terrain.EMPTY:
				if (spread && Random.Int(5) == 0) l.map[i] = ICE;
				break;
			case Terrain.STATUE:
			case Terrain.STATUE_SP:
				l.map[i] = FREEZER;
				break;
		}
	}

	public static int fireNext(int volume) { return on(Dungeon.level) ? Math.max(0, volume - 2) : volume - 1; }

	public static boolean iceBlock(int p) { return on(Dungeon.level) && Dungeon.level.insideMap(p) && Dungeon.level.map[p] == ICE_BLOCK; }

	public static boolean spreadFire(int p) { return !on(Dungeon.level) || iceBlock(p) || Random.Int(2) == 1; }

	public static void freeze(int pos) {
		Level l = Dungeon.level;
		if (on(l) && l.insideMap(pos) && l.map[pos] == Terrain.WATER) change(l, pos, ICE);
	}

	public static void melt(int pos) {
		Level l = Dungeon.level;
		if (!on(l) || !l.insideMap(pos)) return;
		if (l.map[pos] == ICE) change(l, pos, Terrain.WATER);
		else if (l.map[pos] == ICE_BLOCK) change(l, pos, Terrain.EMPTY_SP);
	}

	public static boolean freezer(int pos) {
		return on(Dungeon.level) && Dungeon.level.insideMap(pos) && Dungeon.level.map[pos] == FREEZER;
	}

	public static void breakFreezer(int pos) {
		if (!freezer(pos)) return;
		change(Dungeon.level, pos, Terrain.EMPTY);
		if (Random.Int(100) < 15) Dungeon.level.drop(new FrozenCarpaccio(), pos).sprite.drop();
	}

	private static void change(Level l, int pos, int tile) {
		Level.set(pos, tile, l);
		GameScene.updateMap(pos);
		Dungeon.observe();
	}
}
