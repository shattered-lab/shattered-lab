/*
 * Shattered Lab, content pack "Re-ARranged: trinkets, spells & katanas".
 * CrystalBall: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * Trinket: on arriving at a new floor it sometimes shows where the items are, or the whole map with its secrets.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.trinkets;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Awareness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.ExtrasSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.text.DecimalFormat;

public class CrystalBall extends Trinket {

	{
		image = ExtrasSheet.CRYSTAL_BALL;
	}

	//floors where the ball has already had its chance, so reloading doesn't reroll it
	private boolean[] visited = new boolean[64];

	@Override
	protected int upgradeEnergyCost() {
		return 8+3*level();
	}

	@Override
	public String statsDesc() {
		if (isIdentified()){
			return Messages.get(this, "stats_desc", new DecimalFormat("#.##").format(100*itemVisionChance(buffedLvl())), new DecimalFormat("#.##").format(100*mappingChance(buffedLvl())));
		} else {
			return Messages.get(this, "typical_stats_desc", new DecimalFormat("#.##").format(100*itemVisionChance(buffedLvl())), new DecimalFormat("#.##").format(100*mappingChance(buffedLvl())));
		}
	}

	public static float itemVisionChance( int level ){
		return level == -1 ? 0f : 0.125f + 0.125f*level;
	}

	public static float mappingChance( int level ){
		return level == -1 ? 0f : 0.02f + 0.02f*level;
	}

	private static final String VISITED = "visited";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(VISITED, visited);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(VISITED)) visited = bundle.getBooleanArray(VISITED);
		if (visited.length < 64) visited = new boolean[64];
	}

	//called when the hero arrives on a floor (hook through ExtrasHooks)
	public static void onSwitchLevel() {
		if (Dungeon.hero() == null || Dungeon.hero().belongings == null) return;
		CrystalBall ball = Dungeon.hero().belongings.getItem(CrystalBall.class);
		if (ball == null || Dungeon.branch != 0 || Dungeon.depth < 0 || Dungeon.depth >= ball.visited.length) return;
		if (ball.visited[Dungeon.depth]) return;
		ball.visited[Dungeon.depth] = true;

		if (Random.Float() < itemVisionChance(ball.buffedLvl())) {
			Buff.affect(Dungeon.hero(), Awareness.class, Awareness.DURATION);
		}
		if (Random.Float() < mappingChance(ball.buffedLvl())) {
			int length = Dungeon.level.length();
			int[] map = Dungeon.level.map;
			boolean[] mapped = Dungeon.level.mapped;
			boolean[] discoverable = Dungeon.level.discoverable;

			boolean noticed = false;
			for (int i = 0; i < length; i++) {
				int terr = map[i];
				if (discoverable[i]) {
					mapped[i] = true;
					if ((Terrain.flags[terr] & Terrain.SECRET) != 0) {
						Dungeon.level.discover( i );
						if (Dungeon.level.heroFOV[i]) {
							GameScene.discoverTile( i, terr );
							ScrollOfMagicMapping.discover( i );
							noticed = true;
						}
					}
				}
			}
			GameScene.updateFog();
			if (noticed) {
				Sample.INSTANCE.play( Assets.Sounds.SECRET );
			}
			SpellSprite.show( Dungeon.hero(), SpellSprite.MAP );
		}
	}
}
