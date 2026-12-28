/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Five trinkets of the Great Autominer (MinerTrinkets; Syrniki, which turns on challenges, is left out):
 * - VLCFA builds up in the body: more damage, and at 100% it hurts and blinds the hero and resets. A potion
 *   of healing clears it.
 * - The advertising poster copies itself around the floor and can be eaten.
 * - The instant noodle packet, added to an alchemy recipe, gives one or two packets back or four outputs.
 * - Category Y meat: meat is less filling and stewing takes more pieces, but meat drops more often.
 * - Fibrodysplasia ossificans progressiva: more HP and armor, less speed; from +3 a skeleton, immune to
 *   poison and bleeding.
 * The time-based parts run in AntiworldItems.heroSpent (a hook in Hero.spend).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.items.food.ChargrilledMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.food.FrozenCarpaccio;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.food.StewedMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;

public final class MinerTrinkets {

	private MinerTrinkets(){}

	public static abstract class Reward extends AntiTrinket {

		protected Reward( int image ){
			this.image = image;
		}

		@Override
		public String statsDesc(){
			return Messages.get( this, "stats_desc", Math.max( 0, buffedLvl() ) );
		}
	}

	public static class VLCFA extends Reward {
		public VLCFA(){
			super( AntiSheet.VLCFA );
		}
	}

	public static class AdvertisingPoster extends Reward {

		public static final String AC_EAT = "EAT";

		public AdvertisingPoster(){
			super( AntiSheet.ADVERTISING_POSTER );
			stackable = true;
			defaultAction = AC_EAT;
		}

		@Override
		public boolean isSimilar( Item i ){
			return super.isSimilar( i ) && level() == i.level();
		}

		@Override
		public ArrayList<String> actions( Hero h ){
			ArrayList<String> a = super.actions( h );
			a.add( AC_EAT );
			return a;
		}

		@Override
		public void execute( Hero h, String a ){
			super.execute( h, a );
			if (AC_EAT.equals( a ) && h.belongings.contains( this )){
				detach( h.belongings.backpack );
				Buff.affect( h, Hunger.class ).satisfy( 5 );
				h.spendAndNext( 1f );
			}
		}
	}

	public static class BichPacket extends Reward {
		public BichPacket(){
			super( AntiSheet.BICH_PACKET );
			stackable = true;
		}

		@Override
		public boolean isSimilar( Item i ){
			return super.isSimilar( i ) && level() == i.level();
		}
	}

	public static class CategoryYMeat extends Reward {
		public CategoryYMeat(){
			super( AntiSheet.CATEGORY_Y_MEAT );
		}
	}

	public static class Ossification extends Reward {
		public Ossification(){
			super( AntiSheet.OSSIFICATION );
		}
	}

	//the hero's running state of these trinkets
	public static class State extends Buff {

		{
			revivePersists = true;
		}

		public float concentration, posterTime;
		public int ossification = -1;

		@Override
		public boolean act(){
			spend( TICK );
			return true;
		}

		@Override
		public int icon(){
			return concentration > 0 ? BuffIndicator.FURY : BuffIndicator.NONE;
		}

		@Override
		public String iconTextDisplay(){
			return Math.round( concentration ) + "%";
		}

		@Override
		public String desc(){
			return Messages.get( this, "desc", Math.round( concentration ) );
		}

		//the skeleton form
		@Override
		public HashSet<Class> immunities(){
			HashSet<Class> out = super.immunities();
			if (ossification >= 3 && rank( Ossification.class ) >= 3){
				out.add( Bleeding.class );
				out.add( Poison.class );
			}
			return out;
		}

		@Override
		public void storeInBundle( Bundle b ){
			super.storeInBundle( b );
			b.put( "concentration", concentration );
			b.put( "poster_time", posterTime );
			b.put( "ossification", ossification );
		}

		@Override
		public void restoreFromBundle( Bundle b ){
			super.restoreFromBundle( b );
			concentration = b.getFloat( "concentration" );
			posterTime = b.getFloat( "poster_time" );
			ossification = b.getInt( "ossification" );
		}
	}

	public static int rank( Class<? extends Trinket> c ){
		return AntiTrinket.carried( c );
	}

	//MinerRewardRules
	public static int meatCostAt( int level ){
		return 1 + Math.max( 0, level );
	}

	public static float meatNutrition( int level ){
		return Math.max( .1f, 1 - .1f * Math.max( 0, level ) );
	}

	public static float meatDropAt( int level ){
		return level < 1 ? 1f : 1.15f + .12f * (level - 1);
	}

	public static int posterInterval( int level ){
		return Math.max( 5, 100 - 25 * Math.max( 0, level ) );
	}

	public static int packetChance( int level ){
		return Math.min( 100, 10 + 10 * Math.max( 0, level ) );
	}

	//4 for four outputs, otherwise the number of packets given back
	public static int packetOutcome( int level, int roll ){
		int chance = packetChance( level );
		return roll < chance ? 4 : roll < Math.min( 100, chance + 30 ) ? 2 : 1;
	}

	public static float ossificationSpeed( int level ){
		return level < 0 ? 1f : level < 3 ? 1f - .05f * (level + 1) : Math.max( .15f, .75f - .04f * (level - 3) );
	}

	public static float damage( Hero h ){
		State s = h.buff( State.class );
		int l = rank( VLCFA.class );
		return s == null || l < 0 ? 1f : 1f + (s.concentration / 100f) * (.2f + .2f * l);
	}

	public static void cleanse( Hero h ){
		State s = h.buff( State.class );
		if (s != null) s.concentration = 0;
	}

	public static int health( int value ){
		int l = rank( Ossification.class );
		if (l < 0) return value;
		return (int) Math.max( 1, Math.min( Hero.HT_CAP, Math.round( value * (double) (1f + (l >= 3 ? .5f + .1f * (l - 3) : .1f + .1f * l)) ) ) );
	}

	public static int defense( int value ){
		int l = rank( Ossification.class );
		return l < 0 ? value : Math.round( Math.max( 1, value ) * (1f + (l >= 3 ? .6f + .15f * (l - 3) : .1f + .15f * l)) );
	}

	public static float speed(){
		return ossificationSpeed( rank( Ossification.class ) );
	}

	public static boolean meat( Item i ){
		return i instanceof MysteryMeat || i instanceof ChargrilledMeat || i instanceof FrozenCarpaccio || i instanceof StewedMeat;
	}

	public static float foodFactor( Item i ){
		return meat( i ) ? meatNutrition( rank( CategoryYMeat.class ) ) : 1f;
	}

	public static float meatDrop(){
		return meatDropAt( rank( CategoryYMeat.class ) );
	}

	public static int meatCost(){
		return meatCostAt( rank( CategoryYMeat.class ) );
	}

	public static void turn( Hero h, float time ){
		if (!Party.isHero(h) || Dungeon.level == null || !h.isAlive() || h.belongings == null) return;
		int l = rank( VLCFA.class ), p = rank( AdvertisingPoster.class ), o = rank( Ossification.class );
		State s = h.buff( State.class );
		if (s == null && l < 0 && p < 0 && o < 0) return;
		if (s == null) s = Buff.affect( h, State.class );
		if (l >= 0){
			s.concentration += time;
			if (s.concentration >= 100){
				s.concentration = 0;
				h.damage( Math.max( 1, Math.round( h.HT * Math.min( 1f, .1f + .05f * l ) ) ), s );
				if (h.isAlive()) Buff.prolong( h, Blindness.class, 5f );
			}
		}
		//the fork leaves a hero killed by it without a death record
		if (!h.isAlive()){
			Dungeon.fail( VLCFA.class );
			GLog.n( Messages.get( VLCFA.class, "ondeath" ) );
			return;
		}
		if (p >= 0){
			s.posterTime += time;
			if (s.posterTime >= posterInterval( p )){
				s.posterTime = 0;
				ArrayList<Integer> cells = freeCells( h.pos, Math.max( Dungeon.level.width(), Dungeon.level.height() ) );
				if (!cells.isEmpty()){
					AdvertisingPoster copy = new AdvertisingPoster();
					copy.level( p );
					Dungeon.level.drop( copy, Random.element( cells ) ).sprite.drop();
				}
			}
		}
		if (o != s.ossification){
			s.ossification = o;
			h.updateHT( o >= 0 );
			if (o >= 3){
				Buff.detach( h, Bleeding.class );
				Buff.detach( h, Poison.class );
			}
		}
	}

	//DifficultyAPI.freeCells
	static ArrayList<Integer> freeCells( int center, int radius ){
		ArrayList<Integer> cells = new ArrayList<>();
		Level l = Dungeon.level;
		for (int c = 0; c < l.length(); c++){
			if (l.insideMap( c ) && l.passable[c] && !l.pit[c] && !l.solid[c] && l.traps.get( c ) == null
					&& Actor.findChar( c ) == null && l.getTransition( c ) == null && l.distance( center, c ) <= radius){
				cells.add( c );
			}
		}
		return cells;
	}

	//stewed meat out of meatCost() pieces of raw meat, when category Y meat raises the cost
	public static class MeatRecipe extends Recipe {

		@Override
		public boolean testIngredients( ArrayList<Item> items ){
			if (items.isEmpty()) return false;
			long amount = 0;
			for (Item i : items){
				if (!(i instanceof MysteryMeat)) return false;
				amount += i.quantity();
			}
			return amount >= meatCost();
		}

		@Override
		public int cost( ArrayList<Item> items ){
			return 1;
		}

		@Override
		public Item brew( ArrayList<Item> items ){
			if (!testIngredients( items )) return null;
			int needed = meatCost();
			for (Item i : items){
				int n = Math.min( needed, i.quantity() );
				i.quantity( i.quantity() - n );
				needed -= n;
			}
			return new StewedMeat();
		}

		@Override
		public Item sampleOutput( ArrayList<Item> items ){
			return new StewedMeat();
		}
	}

	//a recipe of the other ingredients, with a packet as a catalyst. No random roll in the preview.
	public static class PacketRecipe extends Recipe {

		private final Recipe recipe;

		public PacketRecipe( Recipe recipe ){
			this.recipe = recipe;
		}

		public static ArrayList<Item> base( ArrayList<Item> all ){
			ArrayList<Item> result = new ArrayList<>();
			for (Item i : all) if (!(i instanceof BichPacket)) result.add( i );
			return result;
		}

		private BichPacket packet( ArrayList<Item> items ){
			for (Item i : items) if (i instanceof BichPacket && i.quantity() > 0) return (BichPacket) i;
			return null;
		}

		@Override
		public boolean testIngredients( ArrayList<Item> items ){
			return packet( items ) != null && recipe.testIngredients( base( items ) );
		}

		@Override
		public int cost( ArrayList<Item> items ){
			return recipe.cost( base( items ) );
		}

		@Override
		public Item sampleOutput( ArrayList<Item> items ){
			return recipe.sampleOutput( base( items ) );
		}

		@Override
		public Item brew( ArrayList<Item> items ){
			BichPacket p = packet( items );
			if (p == null || !testIngredients( items )) return null;
			Item output = recipe.brew( base( items ) );
			if (output == null) return null;
			p.quantity( p.quantity() - 1 );
			int outcome = packetOutcome( p.level(), Random.Int( 100 ) );
			if (outcome == 4){
				if (output.stackable){
					output.quantity( (int) Math.min( Integer.MAX_VALUE, 4L * output.quantity() ) );
				} else if (Dungeon.hero() != null){
					for (int i = 0; i < 3; i++){
						Item copy = output.duplicate();
						if (copy != null && !copy.collect()) Dungeon.level.drop( copy, Dungeon.hero().pos );
					}
				}
				return output;
			}
			//otherwise the output is traded for one or two packets, as the fork's text says
			BichPacket back = new BichPacket();
			back.level( p.level() );
			back.quantity( outcome );
			return back;
		}
	}
}
