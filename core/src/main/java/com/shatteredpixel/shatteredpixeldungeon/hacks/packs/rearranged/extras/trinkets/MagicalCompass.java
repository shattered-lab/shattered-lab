/*
 * Shattered Lab, content pack "Re-ARranged: trinkets, spells & katanas".
 * MagicalCompass: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * Trinket: on arriving at a new floor it sometimes shows the way to the exit.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.trinkets;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.ExtrasSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class MagicalCompass extends Trinket {

	{
		image = ExtrasSheet.COMPASS;
	}

	//floors where the compass has already had its chance, so reloading doesn't reroll it
	private boolean[] compassed = new boolean[64];

	@Override
	protected int upgradeEnergyCost() {
		return 2 + Math.round(level()*1.33f);
	}

	@Override
	public String statsDesc() {
		if (isIdentified()){
			return Messages.get(this, "stats_desc", (int)(100*compassChance(buffedLvl())));
		} else {
			return Messages.get(this, "typical_stats_desc", (int)(100*compassChance(buffedLvl())));
		}
	}

	public static float compassChance( int level ){
		if (level == -1){
			return 0f;
		} else {
			return 0.2f + 0.2f*level;
		}
	}

	private static final String COMPASSED = "compassed";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(COMPASSED, compassed);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(COMPASSED)) compassed = bundle.getBooleanArray(COMPASSED);
		if (compassed.length < 64) compassed = new boolean[64];
	}

	//called when the hero arrives on a floor (hook through ExtrasHooks)
	public static void onSwitchLevel() {
		if (Dungeon.hero() == null || Dungeon.hero().belongings == null) return;
		MagicalCompass compass = Dungeon.hero().belongings.getItem(MagicalCompass.class);
		if (compass == null || Dungeon.branch != 0 || Dungeon.depth < 0 || Dungeon.depth >= compass.compassed.length) return;
		if (compass.compassed[Dungeon.depth]) return;
		compass.compassed[Dungeon.depth] = true;

		if (Random.Float() >= compassChance(compass.buffedLvl())) return;

		int len = Dungeon.level.length();
		boolean[] p = Dungeon.level.passable;
		boolean[] s = Dungeon.level.secret;
		boolean[] a = Dungeon.level.avoid;
		boolean[] passable = new boolean[len];
		for (int i = 0; i < len; i++) {
			passable[i] = (p[i] || s[i]) && !a[i];
		}

		PathFinder.Path path = Dungeon.findPath(Dungeon.hero(), Dungeon.level.exit(), passable, passable, false);
		if (path == null || PathFinder.distance[Dungeon.level.exit()] == Integer.MAX_VALUE){
			GLog.w(Messages.get(MagicalCompass.class, "cant_find"));
			return;
		}

		int[] map = Dungeon.level.map;
		boolean[] mapped = Dungeon.level.mapped;
		boolean[] discoverable = Dungeon.level.discoverable;
		for (int i : path) {
			if (discoverable[i]) {
				int terr = map[i];
				mapped[i] = true;
				if ((Terrain.flags[terr] & Terrain.SECRET) != 0) {
					Dungeon.level.discover( i );
					if (Dungeon.level.heroFOV[i]) {
						GameScene.discoverTile( i, terr );
						ScrollOfMagicMapping.discover( i );
					}
				}
			}
		}
		GameScene.updateFog();
	}
}
