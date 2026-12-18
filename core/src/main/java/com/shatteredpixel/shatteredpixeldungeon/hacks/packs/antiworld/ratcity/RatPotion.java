/*
 * Shattered Lab, content pack "Antiworld: Rat City".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Rat potion: a brew the rat merchant stocks one time in five, for 600 gold. Thrown, it fills every open cell
 * within 2 of the splash that the splash can see with rat gas for 15 turns: enemies in it turn into rats.
 * The fork fixes its shop price at 600; the game's own price on depth 6, the only floor with a rat shop, is
 * 60 x 5 x 2 = 600 too, so no price hook is needed.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.Brew;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;

public class RatPotion extends Brew {

	public static final int RADIUS = 2, TURNS = 15, PRICE = 600;

	{
		image = RatCitySheet.RAT_POTION;
	}

	@Override
	public void reset(){
		super.reset();
		image = RatCitySheet.RAT_POTION;
	}

	@Override
	public void shatter( int cell ){
		splash( cell );
		for (int p = 0; p < Dungeon.level.length(); p++){
			if (Dungeon.level.insideMap( p ) && !Dungeon.level.solid[p] && Dungeon.level.distance( cell, p ) <= RADIUS
					&& (p == cell || new Ballistica( cell, p, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID ).collisionPos == p)){
				GameScene.add( Blob.seed( p, TURNS, RatGas.class ) );
			}
		}
	}

	@Override
	public int value(){
		return 60 * quantity;
	}
}
