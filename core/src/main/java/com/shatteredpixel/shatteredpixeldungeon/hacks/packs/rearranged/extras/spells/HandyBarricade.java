/*
 * Shattered Lab, content pack "Re-ARranged: trinkets, spells & katanas".
 * HandyBarricade: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * Spell: raises barricades on the free tiles around the target, which burn away.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.spells;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.ExtrasSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.TargetedSpell;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.PathFinder;

public class HandyBarricade extends TargetedSpell {

	{
		image = ExtrasSheet.HANDY_BARRICADE;
	}

	@Override
	protected void affectTarget(Ballistica bolt, Hero hero) {
		int cell = bolt.collisionPos;

		Splash.at(cell, 0x998F5C, 10);

		for (int i : PathFinder.NEIGHBOURS9){
			int c = cell + i;
			if (!Dungeon.level.insideMap(c)) continue;
			Char ch = Actor.findChar(c);
			int terrain = Dungeon.level.map[c];
			if ((terrain == Terrain.EMPTY
					|| terrain == Terrain.WATER
					|| terrain == Terrain.GRASS
					|| terrain == Terrain.HIGH_GRASS
					|| terrain == Terrain.EMBERS) && ch == null) {
				Level.set(c, Terrain.BARRICADE);
				GameScene.updateMap(c);
			}
		}
		Dungeon.observe();
		onSpellused();
	}

	@Override
	public int value() {
		return Math.round(quantity * 8);
	}

	@Override
	public int energyVal() {
		return quantity;
	}
}
