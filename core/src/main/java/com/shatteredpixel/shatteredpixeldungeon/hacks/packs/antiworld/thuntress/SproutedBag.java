/* Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.thuntress;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.RemainsItem;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;

public class SproutedBag extends RemainsItem {
	{ image = HuntressSheet.SPROUTED_BAG; }

	@Override protected void doEffect(Hero hero) {
		if (Colony.huntress(hero)) {
			Colony.spawnNear(hero.pos, 0, null);
		} else if (Colony.room(Dungeon.level)) {
			for (int cell = 0; cell < Dungeon.level.length(); cell++) {
				if (Dungeon.level.distance(hero.pos, cell) != 1 || !Colony.growthCell(Dungeon.level, cell)
						|| Actor.findChar(cell) != null || Dungeon.level.findMob(cell) != null) continue;
				Fungus fungus = new Fungus();
				fungus.pos = cell;
				GameScene.add(fungus);
				break;
			}
		}
	}
}
