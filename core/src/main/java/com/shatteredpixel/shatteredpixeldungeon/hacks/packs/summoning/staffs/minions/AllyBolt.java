/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Line of fire for allied shooters. The fork added Ballistica.FRIENDLY_MAGIC and FRIENDLY_PROJECTILE, bolts
 * that fly through the hero and the hero's allies; this does the same from the pack, with no change in
 * Ballistica: the path ignores characters, then only a character of another side on it blocks the shot.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;

public class AllyBolt {

	//a bolt from the shooter that stops at walls (MAGIC_BOLT) and at the first character not on its side.
	//Returns the cell where it stops.
	public static int collision(Char shooter, int target){
		Ballistica path = new Ballistica(shooter.pos, target, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID);
		for (int c : path.subPath(1, path.dist)){
			Char ch = Actor.findChar(c);
			if (ch != null && ch.alignment != shooter.alignment) return c;
		}
		return path.collisionPos;
	}

	//whether a bolt from the shooter reaches this character, flying past the shooter's friends
	public static boolean clearShot(Char shooter, Char target){
		return target != null && collision(shooter, target.pos) == target.pos;
	}
}
