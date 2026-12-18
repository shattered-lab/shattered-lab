/*
 * Shattered Lab, content pack "Antiworld: heretic".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The shard of darkness (one of the fork's unlock items, here a library item): used, it upgrades a random
 * trinket the hero carries; with no trinket nothing happens and the shard stays. Like the fork's robot rewards
 * it is food that cannot be eaten, and the beggar still finds it.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.heretic;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class DarknessShard extends Food {

	public static final String AC_USE = "USE";

	{
		image = HereticSheet.DARKNESS_SHARD;
		energy = 0;
		defaultAction = AC_USE;
	}

	@Override
	public ArrayList<String> actions(Hero h){
		ArrayList<String> a = super.actions(h);
		a.remove(AC_EAT);
		a.add(AC_USE);
		return a;
	}

	@Override
	public void execute(Hero h, String action){
		if (AC_USE.equals(action)){
			if (h.ready && h.belongings.contains(this)) use(h);
		} else if (!AC_EAT.equals(action)){
			super.execute(h, action);
		}
	}

	public boolean use(Hero h){
		ArrayList<Trinket> list = new ArrayList<>();
		for (Item i : h.belongings) if (i instanceof Trinket) list.add((Trinket) i);
		if (list.isEmpty()) return false;
		Trinket t = Random.element(list);
		t.upgrade();
		detach(h.belongings.backpack);
		if (h.sprite != null) h.sprite.operate(h.pos);
		h.spendAndNext(1f);
		updateQuickslot();
		return true;
	}
}
