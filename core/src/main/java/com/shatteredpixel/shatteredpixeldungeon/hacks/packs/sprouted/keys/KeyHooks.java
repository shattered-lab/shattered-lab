/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * what the pack adds to the game's own events, called from SproutedHooks while the pack is on.
 * - onEnemyDeath: the kill counters of the key levels (F Statistics.archersKilled, skeletonsKilled,
 *   albinoPiranhasKilled, goldThievesKilled, kept in SproutedState) with the fork's kill count message, and,
 *   with the rule "Key carriers", each key the first time its carrier dies outside the key levels
 *   (F Ghost.GnollArcher, MossySkeleton, Piranha and GoldThief .die()).
 * - postCreate: with the rule, the carriers the fork places on new main dungeon floors: a gnoll archer on
 *   floor 4 (F SewerLevel.spawnGnoll), a mossy skeleton on 9 (F PrisonLevel.spawnSkeleton) and a gold thief on
 *   19 (F CityLevel.spawnGoldThief), once per run each.
 * - onLevelSwitch: the rewards of the last key used are handed over once the hero is back.
 * Port note: the fork drops the cave key from any piranha once the deepest floor is past 10; Lab keeps that.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedState;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a.GnollArcher;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b.MossySkeleton;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class KeyHooks {

	private static final String SPROUTED = "com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.";

	//Resolve an item relative to hacks.packs.sprouted.
	//Return null if the pack is off or the item is unavailable.
	public static Item later( String path ) {
		//only while the item's own pack is on ("dew.X" needs sprouted_dew, "items.X" needs sprouted_items)
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack owner = com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs.byId( "sprouted_" + path.substring( 0, path.indexOf( '.' ) ) );
		if (owner == null || !com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs.enabled( owner )) return null;
		try {
			Object o = Class.forName( SPROUTED + path ).getDeclaredConstructor().newInstance();
			return o instanceof Item ? (Item) o : null;
		} catch (Throwable e) {
			return null;
		}
	}

	// ===== deaths =====

	//true when the kill dropped an ancient key (Dew Draw: the fork's piranha sheds dew only then)
	public static boolean onEnemyDeath( Mob mob, Object cause ) {
		//only the counted monsters and the key carriers: no state for a rat
		if (!(mob instanceof GnollArcher || mob instanceof MossySkeleton || mob instanceof AlbinoPiranha
				|| mob instanceof GoldThief || mob instanceof Piranha)) return false;
		SproutedState s = SproutedState.get();
		if (mob instanceof GnollArcher) {
			s.archers++;
			GLog.w( Messages.get( KeyHooks.class, "archers", s.archers ) );
		} else if (mob instanceof MossySkeleton) {
			s.skeletons++;
			GLog.w( Messages.get( KeyHooks.class, "skeletons", s.skeletons ) );
		} else if (mob instanceof AlbinoPiranha) {
			s.albinos++;
			GLog.w( Messages.get( KeyHooks.class, "albinos", s.albinos ) );
		} else if (mob instanceof GoldThief) {
			s.goldThieves++;
			GLog.w( Messages.get( KeyHooks.class, "gold_thieves", s.goldThieves ) );
		}

		if (!ModRules.on( KeyCarriers.ID ) || Dungeon.branch == SproutedBranch.ID) return false;
		Item key = null;
		if (mob instanceof GnollArcher && s.drop( SewersKey.DROP )) {
			key = new SewersKey();
		} else if (mob instanceof MossySkeleton && s.drop( PrisonKey.DROP )) {
			key = new PrisonKey();
		} else if (mob instanceof Piranha && Statistics.deepestFloor > 10 && s.drop( CavesKey.DROP )) {
			key = new CavesKey();
		} else if (mob instanceof GoldThief && s.drop( CityKey.DROP )) {
			key = new CityKey();
		}
		if (key != null) {
			Dungeon.level.drop( key, mob.pos ).sprite.drop();
		}
		return key != null;
	}

	// ===== new floors =====

	public static final String SPAWN_ARCHER = "spawn_archer", SPAWN_SKELETON = "spawn_skeleton", SPAWN_THIEF = "spawn_gold_thief";

	public static void postCreate( Level level ) {
		if (!ModRules.on( KeyCarriers.ID )) return;
		if (Dungeon.branch != 0 || level instanceof LibraryLevel || Dungeon.bossLevel() || BossRush.rushFloor()) return;
		if (Dungeon.hero() == null) return;
		Mob carrier;
		String flag;
		switch (Dungeon.depth) {
			case 4:  carrier = new GnollArcher();   flag = SPAWN_ARCHER;   break;
			case 9:  carrier = new MossySkeleton(); flag = SPAWN_SKELETON; break;
			case 19: carrier = new GoldThief();     flag = SPAWN_THIEF;    break;
			default: return;
		}
		SproutedState s = SproutedState.get();
		if (s.dropped.contains( flag )) return;
		int cell = carrierCell( level );
		if (cell == -1) return;
		s.drop( flag );
		carrier.pos = cell;
		level.mobs.add( carrier );
	}

	//F Level.randomRespawnCell for a new floor: a free floor cell, here also away from the entrance
	private static int carrierCell( Level level ) {
		int entrance = level.entrance();
		for (int tries = 0; tries < 200; tries++) {
			int cell = Random.Int( level.length() );
			if (!level.passable[cell] || level.solid[cell] || level.pit[cell] || level.avoid[cell]) continue;
			if (level.findMob( cell ) != null) continue;
			if (level.distance( cell, entrance ) < 8) continue;
			return cell;
		}
		return -1;
	}

	// ===== back from a key level =====

	public static void onLevelSwitch( Level level ) {
		SproutedState s = SproutedState.peek();
		if (s == null || s.keyRewards.isEmpty() || Dungeon.branch == SproutedBranch.ID) return;
		Actor.add( new Delivery() );
	}

	//hands the rewards over on the hero's first turn back, when the game log is there to tell
	public static class Delivery extends Actor {

		{
			actPriority = VFX_PRIO;
		}

		@Override
		protected boolean act() {
			Actor.remove( this );
			Hero hero = Dungeon.hero();
			SproutedState s = SproutedState.peek();
			if (hero == null || !hero.isAlive() || s == null || Dungeon.branch == SproutedBranch.ID) return true;
			ArrayList<Item> items = new ArrayList<>( s.keyRewards );
			s.keyRewards.clear();
			for (Item item : items) {
				if (item.collect()) {
					GLog.p( Messages.get( Hero.class, "you_now_have", item.name() ) );
				} else {
					Dungeon.level.drop( item, hero.pos ).sprite.drop();
				}
			}
			return true;
		}
	}
}
