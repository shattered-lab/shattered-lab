/*
 * Shattered Lab
 * Mod rule inspired by the cycles of Experienced Pixel Dungeon Redone (TrashboxBobylev, GPLv3), simplified:
 * the fork rebuilt the whole game for 64-bit numbers and per-monster tables; here a cycle is a generic multiplier.
 * With the Amulet in the pack the hero can start the next cycle: back to depth 1, with the level, talents,
 * items and upgrades kept, a new dungeon (other layouts and loot) and much stronger monsters. Up to 4 more
 * cycles, so that health stays a whole number that fits an int. State: the cycle, saved in the run.
 *
 * Per cycle (1, 2, 3, 4): monster health, damage, accuracy, defense and armor x2, x3.5, x6, x10 (the same
 * factors the ascension curse uses, see AscensionChallenge.statModifier); weapons and armor found as loot
 * start with +3, +6, +9, +12 levels; traps, bombs and other depth-based damage as if 6 floors deeper per cycle.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Ghost;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Imp;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Wandmaker;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.mimic.ExperiencedBlackMimic;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.mimic.MimicBranch;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.SparseArray;

import java.util.ArrayList;

public class EndlessCycles extends ModRule {

	public static final String ID = "exp_endless_cycles";

	public static final String ACTION = "CYCLE";
	public static final String BLACK_ACTION = "BLACK";

	public static final int MAX_CYCLE = 4;
	//monster stats, by cycle
	public static final float[] MULT = {1f, 2f, 3.5f, 6f, 10f};
	public static final int ITEM_LEVELS = 3;
	public static final int DEPTH_STEP = 6;
	public static final int SEED_STEP = 100;

	private static final String KEY = "shd_cycle";

	//the cycle of this run, 0 is the first time through the dungeon
	public static int cycle = 0;

	@Override
	public String id(){
		return ID;
	}

	@Override
	public String[] conflicts(){
		return new String[]{NoExperience.ID, com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush.ID,
				"toocruel_boss_rush", "toocruel_crumbled_stairs"};
	}

	@Override
	public void store(Bundle bundle){
		bundle.put(KEY, cycle);
	}

	@Override
	public void restore(Bundle bundle){
		cycle = bundle.contains(KEY) ? Math.max(0, Math.min(MAX_CYCLE, bundle.getInt(KEY))) : 0;
	}

	private static boolean active(){
		return cycle > 0 && ModRules.on(ID);
	}

	public static int cycleNow(){
		return active() ? cycle : 0;
	}

	private static boolean blackPackOn(){
		ContentPack p = Packs.byId(ExperiencedBlackMimic.ID);
		return p != null && Packs.enabled(p);
	}

	//AscensionChallenge.statModifier: hostile monsters are stronger in later cycles
	public static float statMod(Char ch){
		if (!active() || !(ch instanceof Mob) || ch instanceof NPC || ch.alignment != Char.Alignment.ENEMY) return 1f;
		return MULT[cycle];
	}

	//Weapon, MissileWeapon and Armor .random(): levels of new loot
	public static int itemLevels(){
		return active() ? ITEM_LEVELS * cycle : 0;
	}

	//Dungeon.scalingDepth: depth-based damage and effects
	public static int depthBonus(){
		return active() ? DEPTH_STEP * cycle : 0;
	}

	//Dungeon.seedForDepth: other layouts and loot in every cycle
	public static int seedShift(){
		return active() ? SEED_STEP * cycle : 0;
	}

	// ---------------------------------------------------------- the Amulet

	public static boolean canStart(Hero hero){
		return ModRules.on(ID) && cycle < MAX_CYCLE && hero.buff(AscensionChallenge.class) == null;
	}

	public static boolean canFightBlack(Hero hero){
		return ModRules.on(ID) && blackPackOn()
				&& (hero == null || hero.buff(AscensionChallenge.class) == null)
				&& Dungeon.branch == 0 && (Dungeon.level == null || !Dungeon.level.locked);
	}

	//Amulet.actions
	public static void addAction(Hero hero, ArrayList<String> actions){
		if (canStart(hero)) actions.add(ACTION);
		if (canFightBlack(hero)) actions.add(BLACK_ACTION);
	}

	//Amulet.execute: true if the action was ours
	public static boolean execute(Hero hero, String action){
		if (BLACK_ACTION.equals(action)){
			if (!ModRules.on(ID) || !blackPackOn()) return false;
			if (Dungeon.level.locked || Dungeon.branch != 0){
				GLog.w(Messages.get(EndlessCycles.class, "preventing"));
				return true;
			}
			GLog.w(Messages.get(EndlessCycles.class, "black_cycle" + Math.min(cycleNow(), 3)));
			MimicBranch.start();
			return true;
		}
		if (!ACTION.equals(action) || !canStart(hero)) return false;
		//the usual teleport check refuses a hero that holds the Amulet, so it is not used
		if (Dungeon.level.locked || Dungeon.branch != 0){
			GLog.w(Messages.get(EndlessCycles.class, "preventing"));
			return true;
		}
		start();
		return true;
	}

	//the next cycle: the dungeon is made anew, the hero goes back to the first floor
	public static void start(){
		cycle++;
		Statistics.deepestFloor = 0;
		Dungeon.generatedLevels.clear();
		Dungeon.droppedItems = new SparseArray<>();
		Dungeon.LimitedDrops.reset();
		Ghost.Quest.reset();
		Wandmaker.Quest.reset();
		Blacksmith.Quest.reset();
		Imp.Quest.reset();
		Random.pushGenerator(Dungeon.seed + 1 + 7919L * cycle);
		try {
			SpecialRoom.initForRun();
			SecretRoom.initForRun();
			Generator.fullReset();
		} finally {
			Random.popGenerator();
		}
		GLog.w(Messages.get(EndlessCycles.class, "started", cycle, MAX_CYCLE));

		Level.beforeTransition();
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnDepth = 1;
		InterlevelScene.returnBranch = 0;
		InterlevelScene.returnPos = -1;
		Game.switchScene(InterlevelScene.class);
	}
}
