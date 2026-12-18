/*
 * Shattered Lab
 * Mod rule from Experienced Pixel Dungeon (TrashboxBobylev, GPLv3): no level cap. The hero keeps
 * levelling past 30; each level still needs 5 more experience than the last. Monsters keep giving
 * experience however strong the hero gets (normally they stop once the hero outgrows them).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;

public class NoLevelCap extends ModRule {

	public static final String ID = "exp_no_level_cap";

	//high enough to never be reached, low enough that 5 + lvl * 5 experience fits an int
	public static final int CAP = 1_000_000;

	@Override
	public String id(){
		return ID;
	}

	//the hero's level cap in this run
	public static int maxLevel(){
		return ModRules.on(ID) ? CAP : Hero.MAX_LEVEL;
	}

	//monsters that normally give experience keep giving it to an outgrown hero
	public static boolean alwaysExp(Mob mob){
		return mob.maxLvl > 0 && ModRules.on(ID);
	}
}
