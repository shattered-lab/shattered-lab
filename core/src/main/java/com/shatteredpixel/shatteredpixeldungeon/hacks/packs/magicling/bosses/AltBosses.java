// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.SproutedTenguLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedHooks;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.SproutedBosses;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.SproutedGooLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.SproutedDM300Level;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class AltBosses extends ModRule {
	public static final String ID = "alt_bosses";
	public static final int SPROUTED_DM = 2;
	private static final String FIVE = "alt_boss_5";
	private static int five, ten, fifteen;

	public String id() { return ID; }

	@Override
	public String[] conflicts() {
		return new String[]{BossRush.ID};
	}

	public static void startRun() {
		com.watabou.utils.Random.pushGenerator(com.shatteredpixel.shatteredpixeldungeon.Dungeon.seed + 7409L);
		five = 1 + com.watabou.utils.Random.Int(3);
		if (five == 3) five = 4;
		ten = 1;
		fifteen = com.watabou.utils.Random.Int(5) < 2 ? 1 : 0;
		if (SproutedHooks.on(SproutedBosses.ID) && com.watabou.utils.Random.Int(5) == 0) five = 5;
		com.watabou.utils.Random.popGenerator();
		// Choose independently of the established depth 5 and 15 rolls.
		if (Packs.enabled(Packs.byId(SproutedBosses.ID))) {
			Random.pushGenerator(Dungeon.seed + 7410L);
			try { ten = 1 + Random.Int(2); } finally { Random.popGenerator(); }
		}
		//A separate draw keeps other floors and the original two floor-15 choices unchanged when off.
		if (ModRules.on(ID) && SproutedHooks.on(SproutedBosses.ID)) {
			com.watabou.utils.Random.pushGenerator(com.shatteredpixel.shatteredpixeldungeon.Dungeon.seed + 7415L);
			try {
				if (com.watabou.utils.Random.Int(5) == 0) fifteen = SPROUTED_DM;
			} finally {
				com.watabou.utils.Random.popGenerator();
			}
		}
	}

	public void restore(Bundle b) {
		five = b.contains(FIVE) ? b.getInt(FIVE) : 1;
		if (five == 3) five = 4;
		ten = b.getInt("alt_boss_10");
		fifteen = b.getInt("alt_boss_15");
	}

	public void store(Bundle b) {
		b.put(FIVE, five);
		b.put("alt_boss_10", ten);
		b.put("alt_boss_15", fifteen);
	}

	public static Level pick(int depth, Level vanilla) {
		if (ModRules.on(BossRush.ID))
			return BossRush.pick(depth, vanilla);
		if (!ModRules.on(ID))
			return com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.RegionRule.pick(depth, vanilla); //SHD
		if (depth == 5)
			switch (five) {
				case 1:
					return new ForestPoisonBossLevel();
				case 2:
					return new ForestHardBossLevel();
				case 4:
					return new SkyGooBossLevel();
				case 5:
					return new SproutedGooLevel();
			}
		if (depth == 10 && ten == 1)
			return new ColdChestBossLevel();
		if (depth == 10 && ten == 2)
			return new SproutedTenguLevel();
		if (depth == 15) {
			if (fifteen == 1) return new CaveTwoBossLevel();
			if (fifteen == SPROUTED_DM) return new SproutedDM300Level();
		}
		return vanilla;
	}
}
