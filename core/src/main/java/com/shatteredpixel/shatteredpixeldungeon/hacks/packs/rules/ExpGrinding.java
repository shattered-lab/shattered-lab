/*
 * Shattered Lab
 * Mod rule from Experienced Pixel Dungeon Redone (TrashboxBobylev, GPLv3): "grinding" (the fork's Psyche
 * Chest, always on). Every point of experience the hero earns also fills a pool; each time the pool
 * holds 100 points (250 with the No scrolls challenge) it pays one scroll of upgrade. Every monster
 * killed also has a 33% chance to drop one more random item (two while blessed). The experience still
 * levels the hero as usual. State: the pool, saved in the run.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class ExpGrinding extends ModRule {

	public static final String ID = "exp_grinding";

	public static final int NEEDED = 100;
	public static final float DROP_CHANCE = 0.33f;

	private static final String KEY_POOL = "shd_grind_pool";

	//experience earned and not yet paid out
	public static int pool = 0;

	@Override
	public String id(){
		return ID;
	}

	@Override
	public String[] conflicts(){
		return new String[]{NoExperience.ID};
	}

	@Override
	public void store(Bundle bundle){
		bundle.put(KEY_POOL, pool);
	}

	@Override
	public void restore(Bundle bundle){
		pool = bundle.contains(KEY_POOL) ? bundle.getInt(KEY_POOL) : 0;
	}

	public static int needed(){
		return Dungeon.isChallenged(Challenges.NO_SCROLLS) ? Math.round(NEEDED * 2.5f) : NEEDED;
	}

	//the hero earned experience: add it to the pool, pay out the scrolls it is worth
	public static void earn(Hero hero, int exp, Class source){
		if (!ModRules.on(ID) || source == AscensionChallenge.class || exp <= 0) return;
		pool += exp;
		int need = needed();
		if (pool < need) return;
		int n = pool / need;
		pool %= need;
		ScrollOfUpgrade sou = new ScrollOfUpgrade();
		sou.quantity(n);
		if (!sou.collect()){
			Dungeon.level.drop(sou, hero.pos);
		} else {
			GLog.p(Messages.get(Hero.class, "you_now_have", sou.name()));
			if (hero.sprite != null) new Flare(6, 28).color(0x38FF48, true).show(hero.sprite, 3.67f);
		}
	}

	//a monster died and rolls its loot: maybe one more random item
	public static void drop(Mob mob){
		if (!ModRules.on(ID) || Random.Float() >= DROP_CHANCE) return;
		Dungeon.level.drop(Generator.random(), mob.pos).sprite.drop();
		if (Dungeon.hero() != null && Dungeon.hero().buff(Bless.class) != null){
			Dungeon.level.drop(Generator.random(), mob.pos).sprite.drop();
		}
	}
}
