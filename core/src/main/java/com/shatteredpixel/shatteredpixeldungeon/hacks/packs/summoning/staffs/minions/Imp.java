/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (actors/mobs/minions/Imp.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;

//an imp an imp queen made out of an enemy: costs no attunement, stays with its queen when it has nothing to
//fight (with the hero when there is no queen), and falls with her
public class Imp extends Minion {

	{
		spriteClass = MinionSprites.ImpMinionSprite.class;
		stats.attunement = 0;

		properties.add(Property.DEMONIC);

		WANDERING = new ImpWandering();
		state = WANDERING;
	}

	//where it goes when idle: its queen, or the hero
	private int leaderPos(){
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m instanceof ImpQueen && m.isAlive()) return m.pos;
		}
		return Dungeon.hero.pos;
	}

	//the game's ally wandering (DirectableAlly) with the queen in place of the hero
	private class ImpWandering extends Mob.Wandering {

		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted){
			if (enemyInFOV && attacksAutomatically && !movingToDefendPos
					&& (defendingPos == -1 || !Dungeon.level.heroFOV[defendingPos] || canAttack(enemy))){
				enemySeen = true;
				notice();
				alerted = true;
				state = HUNTING;
				target = enemy.pos;
			} else {
				enemySeen = false;
				int oldPos = pos;
				target = defendingPos != -1 ? defendingPos : leaderPos();
				if (getCloser(target)){
					spend(1 / speed());
					if (pos == defendingPos) movingToDefendPos = false;
					return moveSprite(oldPos, pos);
				} else {
					if (movingToDefendPos){
						defendingPos = pos;
						movingToDefendPos = false;
					}
					spend(TICK);
				}
			}
			return true;
		}
	}
}
