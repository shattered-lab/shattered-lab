/*
 * Shattered Lab, content pack "Antiworld: robots".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * RobotAssembly: a body, a walker and a battery in one pile on the floor become a robot, the modules with them go
 * into it. Only common piles count, never chests or other loot. A pile under a robot is built into it.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.robots;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

public final class RobotAssembly {

	private RobotAssembly(){}

	private static RobotPart find(Heap heap, RobotRules.Part kind){
		for (Item i : heap.items) if (i instanceof RobotPart && ((RobotPart) i).kind() == kind) return (RobotPart) i;
		return null;
	}

	private static void take(Heap heap, RobotPart part, int amount){
		if (part.quantity() > amount) part.quantity(part.quantity() - amount);
		else heap.remove(part);
	}

	private static Heap pile(int cell){
		Heap heap = Dungeon.level.heaps.get(cell);
		return heap != null && heap.type == Heap.Type.HEAP ? heap : null;
	}

	//parts landed on a cell
	public static void check(int cell){
		if (Dungeon.level == null || !Dungeon.level.insideMap(cell)) return;
		Heap heap = pile(cell);
		if (heap == null) return;
		Char ch = Actor.findChar(cell);
		if (ch instanceof RobotMob){
			installPile((RobotMob) ch, cell);
			return;
		}
		if (ch != null && !Party.isHero(ch)) return;
		RobotPart body = find(heap, RobotRules.Part.BODY), battery = find(heap, RobotRules.Part.BATTERY), legs = null;
		for (RobotRules.Part k : RobotRules.Part.values()) if (k.walking() && (legs = find(heap, k)) != null) break;
		if (body == null || battery == null || legs == null) return;

		//parts dropped at the feet of a hero: the robot stands up beside them
		int spawn = ch == null && free(cell) ? cell : -1;
		for (int i = 0; i < PathFinder.NEIGHBOURS8.length && spawn == -1; i++) if (free(cell + PathFinder.NEIGHBOURS8[i])) spawn = cell + PathFinder.NEIGHBOURS8[i];
		if (spawn == -1) return;

		RobotMob robot = new RobotMob();
		robot.pos = spawn;
		robot.walk = legs.kind();
		robot.refreshParts();
		take(heap, body, 1);
		take(heap, battery, 1);
		take(heap, legs, 1);
		installModules(robot, heap);
		GameScene.add(robot);
		GLog.p(Messages.get(RobotPart.class, "assembled"));
	}

	private static boolean free(int cell){
		return Dungeon.level.insideMap(cell) && Dungeon.level.passable[cell] && !Dungeon.level.pit[cell] && !Dungeon.level.avoid[cell]
				&& Actor.findChar(cell) == null;
	}

	private static void installModules(RobotMob robot, Heap heap){
		for (Item i : new ArrayList<>(heap.items)){
			if (!(i instanceof RobotPart) || !((RobotPart) i).kind().module()) continue;
			RobotPart part = (RobotPart) i;
			int amount = Math.min(part.quantity(), RobotRules.MAX_MODULES - robot.modules.size());
			for (int n = 0; n < amount; n++) robot.install(part.kind());
			if (amount > 0) take(heap, part, amount);
		}
		robot.refreshParts();
	}

	//all modules of a pile, and another walker in exchange for the old one
	public static void installPile(RobotMob robot, int cell){
		Heap heap = pile(cell);
		if (heap == null) return;
		installModules(robot, heap);
		for (RobotRules.Part k : RobotRules.Part.values()){
			if (!k.walking() || k == robot.walk || Dungeon.level.pit[robot.pos] && k != RobotRules.Part.FLY) continue;
			RobotPart part = find(heap, k);
			if (part == null) continue;
			take(heap, part, 1);
			RobotRules.Part old = robot.walk;
			robot.walk = k;
			robot.refreshParts();
			Dungeon.level.drop(new RobotPart(old), cell);
			break;
		}
	}
}
