/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (actors/mobs/minions/Slime.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.watabou.utils.Random;

//tier 2 support minion: its hits paralyse, and it waits while its target can't move
public class Slime extends Minion {

	{
		spriteClass = MinionSprites.SlimeSprite.class;
		stats.baseDefense = 3;
	}

	//per rank: chance to paralyse in percent, and for how long
	public static final int[] CHANCE   = {100, 55, 40};
	public static final int[] DURATION = {1, 3, 5};

	@Override
	protected boolean canAttack(Char enemy){
		return Dungeon.level.adjacent(pos, enemy.pos) && enemy.buff(Paralysis.class) == null;
	}

	@Override
	public int attackProc(Char enemy, int damage){
		damage = super.attackProc(enemy, damage);
		int r = Math.max(0, Math.min(2, lvl()));
		if (enemy.isAlive() && (CHANCE[r] >= 100 || Random.Int(100) < CHANCE[r])){
			Buff.affect(enemy, Paralysis.class, DURATION[r]);
		}
		return damage;
	}
}
