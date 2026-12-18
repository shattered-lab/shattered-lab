/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Chili pepper: a berry that burns for 10 damage and gives four firebloom seeds.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Berry;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Firebloom;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class Chili extends Berry {

	{
		image = AntiSheet.CHILI;
		energy = 100;
	}

	@Override
	protected void satisfy( Hero hero ){
		super.satisfy( hero );
		hero.damage( 10, this );
		//the fork leaves a hero killed by the pepper without a death record
		if (!hero.isAlive()){
			Dungeon.fail( this );
			GLog.n( Messages.get( this, "ondeath" ) );
			return;
		}
		Item seeds = new Firebloom.Seed().quantity( 4 );
		if (!seeds.collect()) Dungeon.level.drop( seeds, hero.pos ).sprite.drop();
	}
}
