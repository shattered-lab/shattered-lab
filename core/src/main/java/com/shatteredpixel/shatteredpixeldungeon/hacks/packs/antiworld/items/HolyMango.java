/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Holy mango: a full meal that blesses one unblessed ankh in the backpack.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class HolyMango extends Food {

	{
		image = AntiSheet.HOLY_MANGO;
		energy = Hunger.STARVING;
	}

	@Override
	protected void satisfy( Hero hero ){
		super.satisfy( hero );
		for (Ankh ankh : hero.belongings.getAllItems( Ankh.class )){
			if (!ankh.isBlessed()){
				ankh.bless();
				GLog.p( Messages.get( this, "blessed" ) );
				updateQuickslot();
				break;
			}
		}
	}
}
