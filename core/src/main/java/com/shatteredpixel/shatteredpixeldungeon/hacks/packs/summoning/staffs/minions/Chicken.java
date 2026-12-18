/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (actors/mobs/minions/Chicken.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;

//tier 3 support minion: a fast, fragile, hard to hit flyer. Rank II cripples, rank III scares
public class Chicken extends Minion {

	{
		spriteClass = MinionSprites.ChickenSprite.class;
		baseSpeed = 2f;
		flying = true;
	}

	@Override
	public float attackDelay(){
		return super.attackDelay() * 0.5f;
	}

	@Override
	public int attackProc(Char enemy, int damage){
		if (enemy.isAlive()){
			if (lvl() == 1) Buff.affect(enemy, Cripple.class, 2f);
			if (lvl() >= 2 && Dungeon.hero != null){
				Terror terror = Buff.affect(enemy, Terror.class, 2f);
				terror.object = Dungeon.hero.id();
				terror.ignoreNextHit = true;
			}
		}
		return super.attackProc(enemy, damage);
	}

	@Override
	public int defenseSkill(Char enemy){
		return super.defenseSkill(enemy) * 3;
	}
}
