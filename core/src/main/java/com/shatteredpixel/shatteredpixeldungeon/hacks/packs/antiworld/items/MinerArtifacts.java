/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The six artifacts of the Great Autominer (MinerArtifacts): hand cannon, Stalngorn sling, charming
 * rattle, pedometer, seed launcher and wedding dove. They level through use, up to +10. Hooks: the
 * pedometer counts steps (Hero.move) and floors, the sling levels when thrown weapons break
 * (MissileWeapon), the wedding blessing raises damage and accuracy (Hero.attackProc, Hero.attackSkill).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEnergy;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;

public final class MinerArtifacts {

	private MinerArtifacts(){}

	interface CellAction {
		void on( int cell );
	}

	public static abstract class Charged extends Artifact {

		protected Charged( int image, String action ){
			this.image = image;
			unique = true;
			levelCap = 10;
			chargeCap = 3;
			charge = 3;
			defaultAction = action;
		}

		protected int rank(){
			return Math.max( 0, level() );
		}

		protected boolean ready( Hero h, int cost ){
			return h != null && h.isAlive() && isEquipped( h ) && !cursed && charge >= cost;
		}

		//experience: a level every 8 + 2 x level points
		protected void progress( int amount ){
			if (level() < levelCap){
				exp = (int) Math.min( Integer.MAX_VALUE, (long) exp + amount );
				if (exp >= 8 + 2 * rank()){
					exp = 0;
					upgrade();
				}
			}
		}

		//the charge cap grows with the level
		protected void refresh(){
			chargeCap = 3 + rank() / 2;
		}

		@Override
		public Item upgrade(){
			if (level() < levelCap){
				super.upgrade();
				refresh();
			}
			return this;
		}

		@Override
		public Item level( int value ){
			super.level( value );
			refresh();
			return this;
		}

		@Override
		public ArrayList<String> actions( Hero h ){
			ArrayList<String> a = super.actions( h );
			if (isEquipped( h ) && defaultAction != null) a.add( defaultAction );
			return a;
		}

		protected void finish( Hero h, int cost ){
			charge -= cost;
			updateQuickslot();
			if (h.isAlive()) h.spendAndNext( 1f );
		}

		protected void select( final Hero h, final CellAction action ){
			GameScene.selectCell( new CellSelector.Listener(){
				@Override
				public String prompt(){
					return Messages.get( Charged.class, "prompt" );
				}

				@Override
				public void onSelect( Integer cell ){
					if (cell != null && Dungeon.level.insideMap( cell ) && Dungeon.level.heroFOV[cell] && cell != h.pos){
						action.on( cell );
					}
				}
			} );
		}

		@Override
		public void charge( Hero target, float amount ){
			if (chargeCap > 0 && !cursed && charge < chargeCap){
				partialCharge += Math.max( 0, amount );
				int add = (int) Math.min( chargeCap - (long) charge, (long) Math.floor( partialCharge ) );
				charge += add;
				partialCharge -= add;
				updateQuickslot();
			}
		}

		@Override
		protected ArtifactBuff passiveBuff(){
			return new Recharge();
		}

		//a charge every 15 turns
		public class Recharge extends ArtifactBuff {
			@Override
			public boolean act(){
				if (!isCursed() && charge < chargeCap){
					partialCharge += RingOfEnergy.artifactChargeMultiplier( target ) / 15f;
					if (partialCharge >= 1){
						partialCharge -= 1;
						charge++;
						updateQuickslot();
					}
				}
				spend( TICK );
				return true;
			}
		}
	}

	//fires a bullet that ricochets off walls and stops at the first creature it meets; sometimes it
	//explodes around the wielder instead. Ricochets give experience.
	public static class HandCannon extends Charged {

		public static final String AC_FIRE = "FIRE";

		public HandCannon(){
			super( AntiSheet.HAND_CANNON, AC_FIRE );
		}

		@Override
		public void execute( final Hero h, String action ){
			super.execute( h, action );
			if (!AC_FIRE.equals( action ) || !ready( h, 1 )) return;
			select( h, new CellAction(){
				@Override
				public void on( int c ){
					if (ready( h, 1 )) fire( h, c );
				}
			} );
		}

		void fire( Hero h, int c ){
			int w = Dungeon.level.width(), origin = h.pos;
			int dx = c % w - origin % w, dy = c / w - origin / w;
			double length = Math.hypot( dx, dy ), vx = dx / length, vy = dy / length, x = origin % w + .5, y = origin / w + .5;
			int last = origin, bounces = 0;
			if (Random.Float() < Math.max( .05f, .15f - .01f * rank() )){
				for (Char ch : new ArrayList<>( Actor.chars() )){
					if (Dungeon.level.distance( origin, ch.pos ) <= 2) ch.damage( 8 + rank(), this );
				}
			} else {
				for (int i = 0; i < Math.min( 250, 30 + 5 * rank() ); i++){
					double nx = x + vx * .5, ny = y + vy * .5;
					int ix = (int) Math.floor( nx ), iy = (int) Math.floor( ny );
					int pos = ix + iy * w;
					if (ix < 0 || ix >= w || iy < 0 || iy >= Dungeon.level.height() || Dungeon.level.solid[pos]){
						boolean flipX = ix < 0 || ix >= w || Dungeon.level.solid[ix + (int) y * w];
						boolean flipY = iy < 0 || iy >= Dungeon.level.height() || Dungeon.level.solid[(int) x + iy * w];
						if (!flipX && !flipY){
							flipX = true;
							flipY = true;
						}
						if (flipX) vx = -vx;
						if (flipY) vy = -vy;
						progress( 1 );
						if (++bounces > 3 + rank() / 2) break;
						continue;
					}
					x = nx;
					y = ny;
					if (pos == last) continue;
					last = pos;
					Char hit = Actor.findChar( pos );
					if (hit != null){
						hit.damage( Random.NormalIntRange( 8 + 2 * rank(), 20 + 4 * rank() ), this );
						break;
					}
				}
			}
			//the fork leaves a hero killed by his own cannon without a death record
			if (!h.isAlive()){
				Dungeon.fail( this );
				GLog.n( Messages.get( this, "ondeath" ) );
				return;
			}
			finish( h, 1 );
		}
	}

	//one charge repairs every thrown weapon, two make a new one; levels when thrown weapons break
	public static class StalngornSling extends Charged {

		public static final String AC_REPAIR = "REPAIR";
		public static final String AC_CREATE = "CREATE";

		public StalngornSling(){
			super( AntiSheet.STALNGORN_SLING, AC_REPAIR );
		}

		@Override
		public ArrayList<String> actions( Hero h ){
			ArrayList<String> a = super.actions( h );
			if (isEquipped( h )) a.add( AC_CREATE );
			return a;
		}

		@Override
		public void execute( Hero h, String a ){
			super.execute( h, a );
			if (AC_REPAIR.equals( a ) && ready( h, 1 )){
				for (Item i : h.belongings){
					if (i instanceof MissileWeapon) ((MissileWeapon) i).repair( MissileWeapon.MAX_DURABILITY );
				}
				updateQuickslot();
				finish( h, 1 );
			} else if (AC_CREATE.equals( a ) && ready( h, 2 )){
				Item i = Generator.random( Generator.Category.MISSILE );
				if (i != null){
					i.level( rank() / 4 );
					give( h, i );
					finish( h, 2 );
				}
			}
		}
	}

	//charms a random enemy nearby and hurts it
	public static class CharmingRattle extends Charged {

		public static final String AC_RATTLE = "RATTLE";

		public CharmingRattle(){
			super( AntiSheet.CHARMING_RATTLE, AC_RATTLE );
		}

		@Override
		public void execute( Hero h, String a ){
			super.execute( h, a );
			if (!AC_RATTLE.equals( a ) || !ready( h, 1 )) return;
			ArrayList<Char> targets = new ArrayList<>();
			for (Char ch : Actor.chars()){
				if (ch.alignment == Char.Alignment.ENEMY && Dungeon.level.distance( h.pos, ch.pos ) <= 2 + rank() / 5) targets.add( ch );
			}
			if (targets.isEmpty()) return;
			Char ch = Random.element( targets );
			ch.damage( Random.NormalIntRange( 2 + rank(), 4 + 2 * rank() ), this );
			if (ch.isAlive()) Buff.prolong( ch, Charm.class, 5f + rank() ).object = h.id();
			progress( 1 );
			finish( h, 1 );
		}
	}

	//charges while walking, spends charge to heal while standing still; levels on new floors
	public static class Pedometer extends Charged {

		private boolean moved;
		private final HashSet<String> visited = new HashSet<>();

		public Pedometer(){
			super( AntiSheet.PEDOMETER, null );
			chargeCap = 10;
			charge = 0;
		}

		@Override
		public void charge( Hero h, float amount ){
		}

		@Override
		protected void refresh(){
			chargeCap = 10 + 2 * rank();
		}

		@Override
		protected ArtifactBuff passiveBuff(){
			return new Walking();
		}

		public class Walking extends ArtifactBuff {
			@Override
			public boolean act(){
				if (!isCursed()){
					if (!moved && charge > 0){
						charge--;
						target.HP = (int) Math.min( target.HT, (long) target.HP + 1 + rank() / 5 );
					}
					updateQuickslot();
				}
				moved = false;
				spend( TICK );
				return true;
			}
		}

		public void step(){
			moved = true;
			if (charge < chargeCap){
				partialCharge += 1f / Math.max( 1, 5 - rank() / 5 );
				if (partialCharge >= 1){
					partialCharge -= 1;
					charge++;
				}
			} else {
				partialCharge = 0;
			}
			updateQuickslot();
		}

		public void floor(){
			if (visited.add( Dungeon.depth + ":" + Dungeon.branch )) progress( 2 );
		}

		@Override
		public void storeInBundle( Bundle b ){
			super.storeInBundle( b );
			b.put( "moved", moved );
			b.put( "visited", visited.toArray( new String[0] ) );
		}

		@Override
		public void restoreFromBundle( Bundle b ){
			super.restoreFromBundle( b );
			moved = b.getBoolean( "moved" );
			if (b.contains( "visited" )) Collections.addAll( visited, b.getStringArray( "visited" ) );
		}
	}

	//loaded with a seed, plants it ten times wherever the hero points; new kinds of seed give experience
	public static class SeedLauncher extends Charged {

		public static final String AC_SHOOT = "SHOOT";
		public static final String AC_LOAD = "LOAD";
		public static final int SHOTS = 10;

		private Class<? extends Plant.Seed> seed;
		private int shots;
		private final HashSet<String> types = new HashSet<>();

		public SeedLauncher(){
			super( AntiSheet.SEED_LAUNCHER, AC_SHOOT );
		}

		@Override
		public ArrayList<String> actions( Hero h ){
			ArrayList<String> a = super.actions( h );
			if (isEquipped( h )) a.add( AC_LOAD );
			return a;
		}

		@Override
		public String status(){
			return shots + "/" + SHOTS;
		}

		public int shots(){
			return shots;
		}

		@Override
		public void execute( final Hero h, String a ){
			super.execute( h, a );
			if (!ready( h, 0 )) return;
			if (AC_LOAD.equals( a ) || (AC_SHOOT.equals( a ) && shots <= 0)){
				GameScene.selectItem( new WndBag.ItemSelector(){
					@Override
					public String textPrompt(){
						return Messages.get( SeedLauncher.class, "seed" );
					}

					@Override
					public Class<? extends Bag> preferredBag(){
						return VelvetPouch.class;
					}

					@Override
					public boolean itemSelectable( Item i ){
						return i instanceof Plant.Seed;
					}

					@Override
					public void onSelect( Item i ){
						if (!(i instanceof Plant.Seed) || !ready( h, 0 )) return;
						load( h, (Plant.Seed) i );
					}
				} );
			} else if (AC_SHOOT.equals( a ) && shots > 0 && seed != null){
				select( h, new CellAction(){
					@Override
					public void on( int c ){
						shoot( h, c );
					}
				} );
			}
		}

		void load( Hero h, Plant.Seed i ){
			seed = i.getClass();
			i.detach( h.belongings.backpack );
			shots = SHOTS;
			updateQuickslot();
			h.spendAndNext( 1f );
		}

		boolean shoot( Hero h, int c ){
			if (!ready( h, 0 ) || shots <= 0 || seed == null || Dungeon.level.solid[c] || Dungeon.level.pit[c]) return false;
			Plant.Seed s = Reflection.newInstance( seed );
			if (s != null && Dungeon.level.plant( s, c ) != null){
				shots--;
				if (types.add( seed.getName() )){
					progress( 4 );
					if (types.size() >= 8) types.clear();
				}
				finish( h, 0 );
				return true;
			}
			return false;
		}

		@Override
		public void storeInBundle( Bundle b ){
			super.storeInBundle( b );
			if (seed != null) b.put( "seed", seed );
			b.put( "shots", shots );
			b.put( "types", types.toArray( new String[0] ) );
		}

		@Override
		public void restoreFromBundle( Bundle b ){
			super.restoreFromBundle( b );
			if (b.contains( "seed" )){
				Class<?> c = b.getClass( "seed" );
				if (c != null && Plant.Seed.class.isAssignableFrom( c )) seed = c.asSubclass( Plant.Seed.class );
			}
			shots = b.getInt( "shots" );
			if (b.contains( "types" )) Collections.addAll( types, b.getStringArray( "types" ) );
		}
	}

	//teleports the hero and blesses him with more damage and accuracy; from +7 the hero picks the cell
	public static class WeddingDove extends Charged {

		public static final String AC_FLY = "FLY";

		public WeddingDove(){
			super( AntiSheet.WEDDING_DOVE, AC_FLY );
			chargeCap = 2;
			charge = 2;
		}

		@Override
		protected void refresh(){
			chargeCap = 2 + rank() / 3;
		}

		void bless( Hero h ){
			WeddingBlessing b = Buff.prolong( h, WeddingBlessing.class, 10 + 2f * rank() );
			b.bonus = .1f + .02f * rank();
			finish( h, 1 );
		}

		@Override
		public void execute( final Hero h, String a ){
			super.execute( h, a );
			if (!AC_FLY.equals( a ) || !ready( h, 1 )) return;
			if (rank() >= 7){
				select( h, new CellAction(){
					@Override
					public void on( int c ){
						if (ready( h, 1 ) && ScrollOfTeleportation.teleportToLocation( h, c )) bless( h );
					}
				} );
			} else if (ScrollOfTeleportation.teleportChar( h )){
				bless( h );
			}
		}

		@Override
		protected ArtifactBuff passiveBuff(){
			return new DoveRecharge();
		}

		//also a level point now and then, at random
		public class DoveRecharge extends Recharge {
			@Override
			public boolean act(){
				if (!isCursed() && level() < levelCap && Random.Int( 25 ) == 0) progress( 1 );
				return super.act();
			}
		}
	}

	public static class WeddingBlessing extends FlavourBuff {

		public float bonus;

		{
			type = buffType.POSITIVE;
		}

		@Override
		public void storeInBundle( Bundle b ){
			super.storeInBundle( b );
			b.put( "bonus", bonus );
		}

		@Override
		public void restoreFromBundle( Bundle b ){
			super.restoreFromBundle( b );
			bonus = b.getFloat( "bonus" );
		}
	}

	public static float blessing( Hero h ){
		WeddingBlessing b = h.buff( WeddingBlessing.class );
		return b == null ? 1f : 1 + b.bonus;
	}

	private static void give( Hero h, Item i ){
		if (!i.collect()) Dungeon.level.drop( i, h.pos ).sprite.drop();
	}

	public static void broken( Hero h ){
		if (h == null) return;
		StalngornSling a = h.belongings.getItem( StalngornSling.class );
		if (a != null && a.ready( h, 0 )) a.progress( 3 );
	}

	public static void moved( Hero h ){
		Pedometer a = h.belongings.getItem( Pedometer.class );
		if (a != null && a.ready( h, 0 )) a.step();
	}

	public static void floor( Hero h ){
		Pedometer a = h.belongings.getItem( Pedometer.class );
		if (a != null && a.ready( h, 0 )) a.floor();
	}
}
