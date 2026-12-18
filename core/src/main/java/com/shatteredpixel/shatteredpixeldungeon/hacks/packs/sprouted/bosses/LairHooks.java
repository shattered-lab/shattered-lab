/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * what the pack adds to the game's own events, called from SproutedHooks while the pack is on.
 * - onEnemyDeath: with the rule "pack loot", the kings' trophies, each once per run (F MossySkeleton.die,
 *   AlbinoPiranha.die and GoldThief.die): past 50 kills of its monster a kill drops the trophy one time in
 *   ten, past 100 kills always. The inscribed bone counts mossy skeletons, the conch shell albino piranhas and
 *   the ancient coin gold thieves. The kill counters are the key levels' (sprouted_keys, KeyHooks), which
 *   count before this runs.
 *   The hideout key uses the gnoll archer count after the kill. It only drops once the deepest
 *   floor is past 10 (the fork's "Tengu is dead").
 * Port note: the fork compared the piranha and gold thief counts before counting the kill, the skeleton
 * count after: kept, so the coin and the shell need one kill more than the bone.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.PackLoot;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedState;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a.GnollArcher;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys.AlbinoPiranha;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys.GoldThief;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b.MossySkeleton;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.utils.Random;

public class LairHooks {

	public static void onEnemyDeath( Mob mob ) {
		if (!(mob instanceof MossySkeleton || mob instanceof AlbinoPiranha || mob instanceof GoldThief
				|| mob instanceof GnollArcher)) return;
		if (!ModRules.on( PackLoot.ID )) return;
		SproutedState s = SproutedState.peek();
		if (s == null) return;

		int kills;
		LairTrophy trophy;
		if (mob instanceof MossySkeleton) {
			kills = s.skeletons;
			trophy = new Bone();
		} else if (mob instanceof AlbinoPiranha) {
			kills = s.albinos - 1;
			trophy = new ConchShell();
		} else if (mob instanceof GnollArcher) {
			//the fork's "Tengu is dead" is checked first, before any Random
			if (Statistics.deepestFloor <= 10) return;
			kills = s.archers;
			trophy = new TenguKey();
		} else {
			kills = s.goldThieves - 1;
			trophy = new AncientCoin();
		}

		if (drops( s, trophy, kills )) {
			s.drop( trophy.dropName() );
			Dungeon.level.drop( trophy, mob.pos ).sprite.drop();
		}
	}

	//the fork's two checks in turn: one in ten past 50 kills, then always past 100
	private static boolean drops( SproutedState s, Item trophy, int kills ) {
		String name = ((LairTrophy) trophy).dropName();
		if (!s.dropped.contains( name ) && kills > 50 && Random.Int( 10 ) == 0) return true;
		return !s.dropped.contains( name ) && kills > 100;
	}
}
