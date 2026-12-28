/*
 * Shattered Lab, shared code of the Sprouted packs.
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c.
 *
 * Game events the Sprouted packs listen to:
 *   onEnemyDeath(mob, cause) - from Branches.onEnemyDeath (Mob.die, enemies only): the fork's extra drops
 *                              (the eggs, the ancient keys, the lair trophies)
 *   onLevelSwitch(level)     - from HackCheats.onLevelSwitch (Dungeon.switchLevel)
 *   postCreate(level)        - called by Level.create, after the level is built: what the fork
 *                              places on new floors (the key carriers; the dew vial, the toadstool and the
 *                              tinkerer of Dew Draw)
 *   onHeroAct(hero)          - from PackClasses.act (Hero.act): the moves Dew Draw counts
 * Each returns at once, drawing no random numbers, while every Sprouted pack is off.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Tengu;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.PackLoot;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.LairHooks;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.SproutedBosses;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew.DewDraw;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew.SproutedDew;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys.KeyHooks;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys.SproutedKeys;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets.Egg;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets.EggWarmth;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets.SproutedPets;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.watabou.utils.Random;

public class SproutedHooks {

	private static final String PACKAGE = "com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.";

	//whether the pack with this id is registered and on
	public static boolean on(String id){
		ContentPack p = Packs.byId(id);
		return p != null && Packs.enabled(p);
	}

	//whether any Sprouted pack is on
	public static boolean anyOn(){
		for (ContentPack p : Packs.all()){
			if (p.getClass().getName().startsWith(PACKAGE) && Packs.enabled(p)) return true;
		}
		return false;
	}

	public static void onEnemyDeath(Mob mob, Object cause){
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.SproutedGooLevel.onGooDeath(mob);
		if (!anyOn()) return;
		if (on(SproutedPets.ID)) petDrops(mob);
		boolean key = false;
		if (on(SproutedKeys.ID)) key = KeyHooks.onEnemyDeath(mob, cause);
		if (on(SproutedBosses.ID)) LairHooks.onEnemyDeath(mob);
		if (on(SproutedDew.ID)) DewDraw.onEnemyDeath(mob, key);
		if (on(com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items.SproutedItems.ID)) com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items.ItemHooks.onEnemyDeath(mob);
	}

	public static void onLevelSwitch(Level level){
		if (!anyOn()) return;
		if (on(SproutedPets.ID)) EggWarmth.watch();
		if (on(SproutedKeys.ID)) KeyHooks.onLevelSwitch(level);
		if (on(SproutedDew.ID)) DewDraw.onLevelSwitch(level);
	}

	public static void postCreate(Level level){
		if (!anyOn()) return;
		//the dew first: it records the floor's own monsters before the key carriers join them
		if (on(SproutedDew.ID)) DewDraw.postCreate(level);
		if (on(SproutedKeys.ID)) KeyHooks.postCreate(level);
	}

	//every act of the hero; the rule is looked up first, as this runs on each move
	public static void onHeroAct(Hero hero){
		if (!ModRules.on(DewDraw.ID) || !on(SproutedDew.ID)) return;
		DewDraw.onHeroAct(hero);
	}

	//eggs from bosses, with the "pack loot" rule (fork: Goo.lootOther/lootThird, Tengu.die)
	private static void petDrops(Mob mob){
		if (!ModRules.on(PackLoot.ID)) return;
		boolean egg = false;
		if (mob instanceof Goo){
			//in October the fork's Goo drops an egg where it would drop the Chainsaw: half of its kills, the
			//other half dropping the Mr Destructo turret (sprouted_items)
			egg = SproutedClock.month() == SproutedClock.OCTOBER && Random.Int(2) == 0;
		} else if (mob instanceof Tengu){
			//the fork's Tengu drops an egg instead of the Tome of Mastery once its mastery badge is unlocked
			egg = masteryUnlocked();
		}
		if (egg){
			Dungeon.level.drop(new Egg(), mob.pos).sprite.drop();
			EggWarmth.watch();
		}
	}

	private static boolean masteryUnlocked(){
		if (Dungeon.hero() == null) return false;
		switch (Dungeon.hero().heroClass){
			case WARRIOR: return Badges.isUnlocked(Badges.Badge.MASTERY_WARRIOR);
			case MAGE: return Badges.isUnlocked(Badges.Badge.MASTERY_MAGE);
			case ROGUE: return Badges.isUnlocked(Badges.Badge.MASTERY_ROGUE);
			case HUNTRESS: return Badges.isUnlocked(Badges.Badge.MASTERY_HUNTRESS);
			case DUELIST: return Badges.isUnlocked(Badges.Badge.MASTERY_DUELIST);
			case CLERIC: return Badges.isUnlocked(Badges.Badge.MASTERY_CLERIC);
			default: return false;
		}
	}
}
