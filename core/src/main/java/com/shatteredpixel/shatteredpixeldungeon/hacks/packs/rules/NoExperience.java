/*
 * Shattered Lab
 * Mod rule from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3), game mode "No experience": monsters give
 * no experience, so the hero levels up only by defeating bosses (each boss gives one full level), and a
 * potion of experience blesses the hero instead of giving a level.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;

public class NoExperience extends ModRule {

	public static final String ID = "summoning_no_exp";

	@Override
	public String id(){
		return ID;
	}

	//experience a hero gets for a killed (or corrupted) monster; vanilla when the rule is off
	public static int mobExp(Mob mob, Hero hero, int vanilla){
		if (!ModRules.on(ID)) return vanilla;
		if (mob.properties().contains(Char.Property.BOSS)) return hero.maxExp();
		return 0;
	}

	private static Hero hero(){
		return com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero();
	}

	//potion of experience: true if the rule took over (the potion blessed instead of levelling)
	public static boolean potion(Hero hero){
		if (!ModRules.on(ID)) return false;
		Buff.prolong(hero, Bless.class, Bless.DURATION * 4f);
		return true;
	}
}
