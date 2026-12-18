/*
 * Shattered Lab
 * Mod rule from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), challenge "Many floors" (simplified). Adds three
 * floor feelings to the seven of the game; about one regular floor in seven (from depth 2) gets each of them
 * in place of "no feeling" (the chance of a feeling goes from 50% to about 71%):
 *   Trap floor (BIGTRAP):   3x the traps, plus one extra random item.
 *   Empty city (DIEDROOM):  half of the usual monsters, each kill has a 25% chance to drop one more random item.
 *   Sky city (SKYCITY):     a quarter of the usual monsters.
 * Not ported: the fork's large floors (the game's Bigger dungeon rule does that), the three wells, the blood
 * crystal room and the leader floors. All hooks do nothing, and draw no random numbers, while the rule is off.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

public class FloorFeelings extends ModRule {

	public static final String ID = "magicling_floor_feelings";

	public static final int TRAP_FACTOR = 3;
	public static final float DIEDROOM_MOBS = 0.5f, SKYCITY_MOBS = 0.25f, DIEDROOM_DROP = 0.25f;
	//of 7 floors without a feeling, this many get one of the new feelings (one each)
	public static final int ROLL = 7, NEW = 3;

	@Override
	public String id(){
		return ID;
	}

	//no conflicts: the fork's large floors, which would overlap Bigger dungeon, are not ported
	@Override
	public String[] conflicts(){
		return new String[0];
	}

	public static boolean isNew(Level.Feeling f){
		return f == Level.Feeling.BIGTRAP || f == Level.Feeling.DIEDROOM || f == Level.Feeling.SKYCITY;
	}

	//Level.create, after the vanilla roll: some floors without a feeling get a new one
	public static Level.Feeling roll(Level.Feeling vanilla){
		if (vanilla != Level.Feeling.NONE || !ModRules.on(ID)) return vanilla;
		int r = Random.Int(ROLL);
		switch (r){
			case 0: return Level.Feeling.BIGTRAP;
			case 1: return Level.Feeling.DIEDROOM;
			case 2: return Level.Feeling.SKYCITY;
			default: return vanilla;
		}
	}

	//Level.create: the trap floor adds an item
	public static boolean bonusItem(Level.Feeling f){
		return f == Level.Feeling.BIGTRAP;
	}

	//RegularPainter: number of traps
	public static int traps(Level.Feeling f, int vanilla){
		return f == Level.Feeling.BIGTRAP ? vanilla * TRAP_FACTOR : vanilla;
	}

	//RegularLevel.mobLimit
	public static int mobs(Level.Feeling f, int vanilla){
		if (f == Level.Feeling.DIEDROOM) return Math.max(1, Math.round(vanilla * DIEDROOM_MOBS));
		if (f == Level.Feeling.SKYCITY) return Math.max(1, Math.round(vanilla * SKYCITY_MOBS));
		return vanilla;
	}

	//Mob.rollToDropLoot
	public static void drop(Mob mob){
		if (Dungeon.level == null || Dungeon.level.feeling != Level.Feeling.DIEDROOM) return;
		if (Random.Float() < DIEDROOM_DROP){
			Dungeon.level.drop(Generator.random(), mob.pos).sprite.drop();
		}
	}

	//GameScene, entering a floor: say what the new feelings are
	public static void announce(Level.Feeling f){
		if (isNew(f)) GLog.w(f.desc());
	}
}
