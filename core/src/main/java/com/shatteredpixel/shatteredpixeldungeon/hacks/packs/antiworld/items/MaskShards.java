/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Mask shards: used, they give a third of the experience the hero needs for the next level.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;

import java.util.ArrayList;

public class MaskShards extends Item {

	public static final String AC_USE = "USE";

	{
		image = AntiSheet.MASK_SHARDS;
		stackable = true;
		defaultAction = AC_USE;
	}

	@Override
	public boolean isIdentified(){
		return true;
	}

	@Override
	public boolean isUpgradable(){
		return false;
	}

	@Override
	public ArrayList<String> actions( Hero h ){
		ArrayList<String> a = super.actions( h );
		a.add( AC_USE );
		return a;
	}

	@Override
	public void execute( Hero h, String action ){
		super.execute( h, action );
		if (AC_USE.equals( action ) && h.belongings.contains( this )){
			detach( h.belongings.backpack );
			h.earnExp( Math.max( 1, h.maxExp() / 3 ), MaskShards.class );
			h.sprite.operate( h.pos );
			h.spendAndNext( 1f );
		}
	}
}
