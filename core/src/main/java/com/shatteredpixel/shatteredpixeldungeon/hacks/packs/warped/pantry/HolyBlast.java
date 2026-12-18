/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * HolyBlast: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Spell: lifts every curse from your items and ends weakness.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import java.util.ArrayList;

public class HolyBlast extends PantrySpell {

	{
		image = PantrySheet.HOLY_BLAST;
	}

	@Override
	protected void onCast(Hero hero) {
		new Flare(12, 32).show(curUser.sprite, 2f);
		Buff.detach(hero, Weakness.class);
		ArrayList<Item> cursed = new ArrayList<>();
		for (Item item : hero.belongings) {
			if (ScrollOfRemoveCurse.uncursable(item)) cursed.add(item);
		}
		if (!cursed.isEmpty()) ScrollOfRemoveCurse.uncurse(hero, cursed.toArray(new Item[0]));
		used();
	}

	@Override
	public int value() {
		return 10 * quantity;
	}
}
