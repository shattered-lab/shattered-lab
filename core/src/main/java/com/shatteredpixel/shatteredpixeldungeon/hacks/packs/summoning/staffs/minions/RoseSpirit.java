/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (Wraith.summonAt and Wraith.adjustStatsWhenSummoned).
 *
 * A wraith a rose wraith calls up: the game's wraith, corrupted to the hero's side (and slowly fading, as
 * corrupted creatures do), with the damage and accuracy of the rose that called it.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Wraith;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class RoseSpirit extends Wraith {

	public int minDamage = 1;
	public int maxDamage = 2;
	public int accuracy = 10;

	public void setStats(int min, int max, int acc){
		minDamage = min;
		maxDamage = max;
		accuracy = acc;
		level = Dungeon.depth;
		defenseSkill = accuracy * 5;
		enemySeen = true;
	}

	@Override
	public int damageRoll(){
		return Random.NormalIntRange(minDamage, maxDamage);
	}

	@Override
	public int attackSkill(Char target){
		return accuracy;
	}

	private static final String MIN = "rose_min";
	private static final String MAX = "rose_max";
	private static final String ACC = "rose_acc";

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(MIN, minDamage);
		bundle.put(MAX, maxDamage);
		bundle.put(ACC, accuracy);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		minDamage = bundle.getInt(MIN);
		maxDamage = bundle.getInt(MAX);
		accuracy = bundle.getInt(ACC);
		defenseSkill = accuracy * 5;
	}
}
