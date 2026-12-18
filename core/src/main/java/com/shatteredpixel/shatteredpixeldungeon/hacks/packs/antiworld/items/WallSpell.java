/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * "#", the wall spell (a NetHack nod): turns a chosen cell into a wall. Made from ice shards and a metal
 * shard (4 energy).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.MetalShard;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Spell;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;

import java.util.ArrayList;

public class WallSpell extends Spell {

	public static final int COST = 4;

	{
		image = AntiSheet.WALL_SPELL;
	}

	@Override
	protected void onCast( final Hero h ){
		GameScene.selectCell( new CellSelector.Listener(){
			@Override
			public String prompt(){
				return Messages.get( WallSpell.class, "prompt" );
			}

			@Override
			public void onSelect( Integer c ){
				if (c == null) return;
				build( h, c );
			}
		} );
	}

	//the fork checks creatures and stairs only on its own Walking Castle floor: a wall on a creature or on
	//the stairs can trap the hero, so they are refused everywhere here
	public boolean build( Hero h, int c ){
		if (!Dungeon.level.insideMap( c ) || !h.belongings.contains( this )) return false;
		if (Dungeon.level.getTransition( c ) != null || Actor.findChar( c ) != null) return false;
		detach( h.belongings.backpack );
		Level.set( c, Terrain.WALL );
		GameScene.updateMap( c );
		Dungeon.observe();
		h.spendAndNext( 1 );
		return true;
	}

	//ice shards and a metal shard
	public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe {

		@Override
		public boolean testIngredients( ArrayList<Item> a ){
			if (a.size() != 2) return false;
			boolean ice = false, metal = false;
			for (Item i : a){
				if (i.cursed || !i.isIdentified() || i.quantity() < 1) return false;
				if (i instanceof IceShards) ice = true;
				else if (i instanceof MetalShard) metal = true;
				else return false;
			}
			return ice && metal;
		}

		@Override
		public int cost( ArrayList<Item> a ){
			return COST;
		}

		@Override
		public Item sampleOutput( ArrayList<Item> a ){
			return new WallSpell();
		}

		@Override
		public Item brew( ArrayList<Item> a ){
			if (!testIngredients( a )) return null;
			for (Item i : a) i.quantity( i.quantity() - 1 );
			return sampleOutput( a );
		}
	}
}
