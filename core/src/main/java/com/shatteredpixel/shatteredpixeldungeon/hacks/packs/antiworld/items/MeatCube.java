/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Meat cube: while carried, 5/15/30/50/75% of the random items a new floor places become food
 * (hook in RegularLevel.createItems).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Random;

public class MeatCube extends AntiTrinket {

	private static final int[] CHANCES = {5, 15, 30, 50, 75};

	{
		image = AntiSheet.MEAT_CUBE;
	}

	public static int chance( int level ){
		return level < 0 ? 0 : CHANCES[Math.min( level, 4 )];
	}

	@Override
	public String statsDesc(){
		return Messages.get( this, "stats_desc", chance( buffedLvl() ) );
	}

	public static Item replace( Item i ){
		if (i == null || i.unique || i instanceof Food || i instanceof Key) return i;
		int level = carried( MeatCube.class );
		if (level < 0) return i;
		return Random.Int( 100 ) < chance( level ) ? Generator.random( Generator.Category.FOOD ) : i;
	}
}
