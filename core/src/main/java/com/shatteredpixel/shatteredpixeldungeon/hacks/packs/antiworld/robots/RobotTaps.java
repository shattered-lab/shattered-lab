/*
 * Shattered Lab, content pack "Antiworld: robots".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * RobotTaps: the menu of a robot by a right click (computer) or two quick taps (phone), from //SHD lines in GameScene and
 * CellSelector. The first tap on a robot waits for a second one before it trades places. Away from the robot the hero
 * walks up to it first. Only for a game with one player; with partners the robot asks when it is touched.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.robots;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.coop.CoopInput;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.input.PointerEvent;
import com.watabou.utils.DeviceCompat;

public final class RobotTaps {

	private RobotTaps(){}

	static final long WINDOW = 350;

	//the first tap: on which robot, where, and when
	private static int held = -1, heldCell;
	private static long heldAt;
	private static boolean passing;
	//the robot the hero walks to for its menu
	private static int walkingTo = -1;

	private static RobotMob at(int cell){
		if (Dungeon.level == null || cell < 0 || cell >= Dungeon.level.length() || Party.isCoop() || !Dungeon.level.heroFOV[cell]) return null;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) if (m.pos == cell && m instanceof RobotMob && m.isAlive()) return (RobotMob) m;
		return null;
	}

	private static boolean canTap(CellSelector selector){
		return selector.enabled && GameScene.isDefaultListener(selector.listener) && !GameScene.interfaceBlockingHero()
				&& Party.local() != null && Party.local().ready;
	}

	//GameScene's right click. True: it was a robot, its menu opens
	public static boolean rightClick(int cell){
		RobotMob robot = at(cell);
		if (robot == null) return false;
		menu(robot);
		return true;
	}

	//CellSelector.select. True: the tap is kept, the game doesn't get it now
	public static boolean tap(CellSelector selector, int cell, int button){
		if (passing) return false;
		walkingTo = -1;
		if (button == PointerEvent.RIGHT || DeviceCompat.isDesktop() || !canTap(selector)){
			held = -1;
			return false;
		}
		return tap(at(cell), cell, System.currentTimeMillis());
	}

	static boolean tap(RobotMob robot, int cell, long now){
		boolean second = robot != null && robot.id() == held && cell == heldCell && now - heldAt <= WINDOW;
		held = -1;
		if (robot == null) return false;
		if (second) menu(robot);
		else {
			held = robot.id();
			heldCell = cell;
			heldAt = now;
		}
		return true;
	}

	//CellSelector.update: no second tap came, so it was a common one
	public static void poll(CellSelector selector){
		if (held == -1) return;
		if (!canTap(selector)) held = -1;
		else if (due(System.currentTimeMillis())) pass(selector);
	}

	static boolean due(long now){
		return held != -1 && now - heldAt > WINDOW;
	}

	private static void pass(CellSelector selector){
		RobotMob robot = at(heldCell);
		boolean same = robot != null && robot.id() == held;
		held = -1;
		if (!same) return;
		passing = true;
		try {
			selector.select(heldCell, PointerEvent.LEFT);
		} finally {
			passing = false;
		}
	}

	private static void menu(RobotMob robot){
		if (WndRobotTerminal.valid(robot, Party.local())){
			WndRobotTerminal.open(robot, Party.local());
		} else if (Party.local().ready){
			walkingTo = robot.id();
			CoopInput.cell(robot.pos);
		}
	}

	//RobotMob.interact: the hero came for the menu
	static boolean wantsMenu(RobotMob robot){
		if (walkingTo != robot.id()) return false;
		walkingTo = -1;
		return true;
	}
}
