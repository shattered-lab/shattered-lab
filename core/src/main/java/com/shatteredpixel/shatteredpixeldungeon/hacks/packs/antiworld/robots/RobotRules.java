/*
 * Shattered Lab, content pack "Antiworld: robots".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The numbers of the robots and their parts.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.robots;

public final class RobotRules {

	private RobotRules(){}

	public static final int HP = 50, DR = 5, SENSOR_RANGE = 8;
	//what a program may do in one turn: steps of the language and looks around
	public static final int STEPS = 4000, QUERIES = 64;
	public static final int MAX_MODULES = 64, MAX_LOG = 6000;
	public static final float PART_DROP = .75f, MODULE_DROP = .50f, RECOVERY = .30f;

	//saved by name, never rename one
	public enum Part {
		BODY, WALK, JUMP, SWIM, FLY, BATTERY,
		MANIPULATOR(1, 5, 12, 1), ELECTRODE(6, 8, 16, 3), LASER(8, 10, 20, 4),
		MACHINEGUN(6, 3, 6, 3), FLAMETHROWER(3, 4, 8, 4), MORTAR(7, 12, 24, 6), FREEZER(5, 3, 7, 4),
		ARMOR, HULL, REPAIR(1, 0, 0, 6), RADAR, SHIELD(0, 0, 0, 8), ACCELERATOR;

		public final int range, min, max, cooldown;

		Part(){
			this(0, 0, 0, 0);
		}

		Part(int range, int min, int max, int cooldown){
			this.range = range;
			this.min = min;
			this.max = max;
			this.cooldown = cooldown;
		}

		public boolean walking(){
			return this == WALK || this == JUMP || this == SWIM || this == FLY;
		}

		public boolean module(){
			return ordinal() >= MANIPULATOR.ordinal();
		}

		public boolean weapon(){
			return min > 0;
		}
	}
}
