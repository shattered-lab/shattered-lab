/*
 * Shattered Lab, content pack "Antiworld: robots".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * MachineDiagnostics: with the rule "Robot parts" the machines of the dungeon mutter and leave parts.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.robots;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM200;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM201;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM300;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.quest.vault.VaultDM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.quest.vault.VaultDM200;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.gehenna.DM50;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.server.ServerMobs;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

public final class MachineDiagnostics {

	private MachineDiagnostics(){}

	public static final String RULE = "antiworld_robot_parts";

	public static class Parts extends ModRule {
		@Override
		public String id(){
			return RULE;
		}
	}

	//0 is no machine, 2 the newer make
	public static int generation(Char c){
		if (c instanceof DM201 || c instanceof VaultDM100 || c instanceof VaultDM200 || c instanceof ServerMobs.Robot) return 2;
		if (c instanceof DM50 || c instanceof DM100 || c instanceof DM200 || c instanceof DM300) return 1;
		return 0;
	}

	private static final String[] OLD = {"[J+-] register status: OK", "[J+-] warn: voltage unstable",
			"[J+-] executing combat instruction", "[J+-] sensor bus timeout"};
	private static final String[] NEW = {"[J$] runtime: combat protocol active", "[J$] warn: target reference lost",
			"[J$] sensor.read!: retry", "[J$] runtime: actuator online"};

	//Mob.act
	public static void tick(Mob mob){
		if (!ModRules.on(RULE)) return;
		int g = generation(mob);
		if (g == 0 || !Dungeon.level.heroFOV[mob.pos] || Random.Int(70) != 0) return;
		GLog.i("%s: %s", mob.name(), Random.element(g == 1 ? OLD : NEW));
	}

	private static final RobotRules.Part[] BASIC = {RobotRules.Part.BODY, RobotRules.Part.BATTERY, RobotRules.Part.WALK,
			RobotRules.Part.JUMP, RobotRules.Part.SWIM, RobotRules.Part.FLY};

	//Branches.onEnemyDeath (Mob.die, enemies only)
	public static void dropFor(Mob mob){
		if (!ModRules.on(RULE) || Dungeon.level == null || mob.pos < 0 || mob.pos >= Dungeon.level.length()) return;
		int g = generation(mob);
		if (g == 0) return;
		if (Dungeon.level.heroFOV[mob.pos] && Random.Int(2) == 0) GLog.n("%s: %s", mob.name(), g == 1 ? "[J+-] fault 4004: execution halted" : "runtime error: 4004 i die(");
		if (Random.Float() < RobotRules.PART_DROP) drop(mob, BASIC[Random.Int(9) % BASIC.length]);
		if (Random.Float() < RobotRules.MODULE_DROP){
			RobotRules.Part[] all = RobotRules.Part.values();
			drop(mob, all[Random.IntRange(RobotRules.Part.MANIPULATOR.ordinal(), all.length - 1)]);
		}
	}

	private static void drop(Mob mob, RobotRules.Part kind){
		Heap heap = Dungeon.level.drop(new RobotPart(kind), mob.pos);
		if (heap.sprite != null) heap.sprite.drop();
	}
}
