/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Superfrost: a brew to throw. Creatures within 3 cells (in line of sight of the impact) take 25-35
 * damage, a blizzard holds there for 10 turns, and 1 time in 4 one or two friendly frost elementals appear.
 * Brewed from ice shards and an exotic potion (6 energy).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blizzard;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Inferno;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.Brew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.SummonElemental;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Iterator;

public class Superfrost extends Brew {

	public static final int RADIUS = 3, TURNS = 10, MIN_DAMAGE = 25, MAX_DAMAGE = 35, COST = 6;

	{
		image = AntiSheet.SUPERFROST;
	}

	@Override
	public void reset(){
		super.reset();
		image = AntiSheet.SUPERFROST;
	}

	@Override
	public void shatter( int cell ){
		splash( cell );
		ArrayList<Integer> area = new ArrayList<>();
		for (int p = 0; p < Dungeon.level.length(); p++){
			if (Dungeon.level.insideMap( p ) && !Dungeon.level.solid[p] && Dungeon.level.distance( cell, p ) <= RADIUS
					&& (p == cell || new Ballistica( cell, p, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID ).collisionPos == p)){
				area.add( p );
			}
		}
		//every creature there is hit once, before the elementals come
		for (int p : area){
			GameScene.add( Blob.seed( p, TURNS, SuperfrostBlizzard.class ) );
			Char ch = Actor.findChar( p );
			if (ch != null){
				ch.damage( Random.NormalIntRange( MIN_DAMAGE, MAX_DAMAGE ), this );
				if (Party.isHero(ch) && !ch.isAlive()) Dungeon.fail( this );
			}
		}
		if (!Dungeon.hero().isAlive() || Random.Int( 4 ) != 0) return;
		for (Iterator<Integer> i = area.iterator(); i.hasNext(); ){
			int p = i.next();
			if (!Dungeon.level.passable[p] || Dungeon.level.pit[p] || Actor.findChar( p ) != null || Dungeon.level.getTransition( p ) != null) i.remove();
		}
		Integer[] cells = area.toArray( new Integer[0] );
		Random.shuffle( cells );
		int count = Math.min( cells.length, Random.IntRange( 1, 2 ) );
		for (int i = 0; i < count; i++){
			Elemental.FrostElemental m = new Elemental.FrostElemental();
			m.pos = cells[i];
			Buff.affect( m, SummonElemental.InvisAlly.class );
			m.setSummonedALly();
			m.HP = m.HT;
			m.state = m.HUNTING;
			GameScene.add( m );
		}
	}

	//SuperfrostBlizzard: a blizzard that stays on its cells for its own time, freezing them twice a turn
	public static class SuperfrostBlizzard extends Blizzard {
		@Override
		protected void evolve(){
			Fire fire = (Fire) Dungeon.level.blobs.get( Fire.class );
			Freezing freeze = (Freezing) Dungeon.level.blobs.get( Freezing.class );
			Inferno inferno = (Inferno) Dungeon.level.blobs.get( Inferno.class );
			for (int p = 0; p < cur.length; p++){
				off[p] = 0;
				if (cur[p] <= 0 || Dungeon.level.solid[p]) continue;
				if (fire != null) fire.clear( p );
				if (freeze != null) freeze.clear( p );
				if (inferno != null && inferno.volume > 0 && inferno.cur[p] > 0){
					inferno.clear( p );
					continue;
				}
				Freezing.freeze( p );
				Freezing.freeze( p );
				off[p] = cur[p] - 1;
				volume += off[p];
			}
		}
	}

	//ice shards and an identified exotic potion
	public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe {

		@Override
		public boolean testIngredients( ArrayList<Item> items ){
			if (items.size() != 2) return false;
			int shard = 0, potion = 0;
			for (Item item : items){
				if (item.quantity() < 1 || !item.isIdentified()) return false;
				if (item instanceof IceShards) shard++;
				else if (item instanceof ExoticPotion) potion++;
				else return false;
			}
			return shard == 1 && potion == 1;
		}

		@Override
		public int cost( ArrayList<Item> items ){
			return COST;
		}

		@Override
		public Item brew( ArrayList<Item> items ){
			if (!testIngredients( items )) return null;
			for (Item item : items) item.quantity( item.quantity() - 1 );
			return new Superfrost();
		}

		@Override
		public Item sampleOutput( ArrayList<Item> items ){
			return new Superfrost();
		}
	}
}
