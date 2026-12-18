// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.AltBosses;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.shadow.ShadowZoneLevel;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class RegionRule extends ModRule {
	public static final String ID = "antiworld_regions";
	private static final String FROZEN = "aw_frozen_sewers_selected";
	private static final String SERVER = "aw_server_room_selected";
	private static final String DINO = "aw_dinosaur_caves_selected";
	private static final String GEHENNA = "aw_gehenna_selected";
	private static final String GEHENNA_QUEST = "aw_gehenna_quest_spawned";
	private static final String SHADOW = "aw_shadow_zone_selected";
	private static final String QUEST = "aw_frozen_sewers_quest_spawned";

	private static Boolean frozen, dinosaur, gehenna, shadow, server;
	public static boolean gehennaQuestSpawned;
	static boolean questSpawned;

	@Override public String id() { return ID; }
	@Override public String[] conflicts() { return new String[]{AltBosses.ID, BossRush.ID}; }

	public static boolean frozen() {
		if (!ModRules.on(ID)) return false;
		if (frozen == null) {
			Random.pushGenerator(Dungeon.seed ^ 0x1CE60E1L);
			try { frozen = Random.Int(2) == 0; }
			finally { Random.popGenerator(); }
		}
		return frozen;
	}

	public static boolean dinosaur() {
		if (!ModRules.on(ID)) return false;
		if (dinosaur == null) {
			Random.pushGenerator(Dungeon.seed ^ 0xD1105A0L);
			try { dinosaur = Random.Int(2) == 0; }
			finally { Random.popGenerator(); }
		}
		return dinosaur;
	}

	public static boolean gehenna() {
		if (!ModRules.on(ID)) return false;
		if (gehenna == null) {
			Random.pushGenerator(Dungeon.seed ^ 0x6E834A1L);
			try { gehenna = Random.Int(2) == 0; }
			finally { Random.popGenerator(); }
		}
		return gehenna;
	}

	public static boolean shadow() {
		if (!ModRules.on(ID)) return false;
		if (shadow == null) {
			Random.pushGenerator(Dungeon.seed ^ 0x5AD02E21L);
			try { shadow = Random.Int(2) == 0; }
			finally { Random.popGenerator(); }
		}
		return shadow;
	}

	public static boolean server() {
		if (!ModRules.on(ID)) return false;
		if (server == null) {
			Random.pushGenerator(Dungeon.seed ^ 0x5E4E2800L);
			try { server = Random.Int(2) == 0; }
			finally { Random.popGenerator(); }
		}
		return server;
	}

	public static Level pick(int depth, Level original) {
		if (Dungeon.branch != 0) return original;
		if (depth >= 1 && depth <= 5 && frozen()) return depth < 5 ? new FrozenSewerLevel() : new IceGolemLevel();
		if (depth >= 6 && depth <= 10 && gehenna()) return depth < 10
				? new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.gehenna.GehennaLevel()
				: new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.gehenna.GehennaBossLevel();
		if (depth >= 11 && depth <= 15 && dinosaur()) return depth < 15
				? new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.dinosaur.DinosaurCavesLevel()
				: new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.dinosaur.DinosaurBossLevel();
		if (depth >= 16 && depth <= 20 && server()) return depth < 20
				? new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.server.ServerRoomLevel()
				: new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.server.ServerBossLevel();
		if (depth >= 21 && depth <= 24 && shadow()) return new ShadowZoneLevel();
		return original;
	}

	@Override
	public void store(Bundle b) {
		b.put(FROZEN, frozen());
		b.put(DINO, dinosaur());
		b.put(GEHENNA, gehenna());
		b.put(GEHENNA_QUEST, gehennaQuestSpawned);
		b.put(SHADOW, shadow());
		b.put(SERVER, server());
		b.put(QUEST, questSpawned);
	}

	@Override
	public void restore(Bundle b) {
		frozen = b.contains(FROZEN) ? b.getBoolean(FROZEN) : null;
		questSpawned = b.getBoolean(QUEST);
		dinosaur = b.contains(DINO) ? b.getBoolean(DINO) : null;
		gehenna = b.contains(GEHENNA) ? b.getBoolean(GEHENNA) : null;
		gehennaQuestSpawned = b.getBoolean(GEHENNA_QUEST);
		shadow = b.contains(SHADOW) ? b.getBoolean(SHADOW) : null;
		server = b.contains(SERVER) ? b.getBoolean(SERVER) : null;
	}
}
