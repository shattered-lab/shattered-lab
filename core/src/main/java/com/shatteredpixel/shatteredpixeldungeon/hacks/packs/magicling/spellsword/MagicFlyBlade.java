/*
 * Shattered Lab, content pack "Magic Ling: the spell swordswoman".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * MagicFlyBlade: her throwing blade, which flies back for 1 mana.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.spellsword;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.watabou.noosa.Game;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;
import java.util.ArrayList;

public class MagicFlyBlade extends MissileWeapon {

	{
		tier = 1;
		image = SpellSheet.FLY_BLADE;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1.2f;
		unique = true;
		bones = false;
		sticky = false;
	}

	//the flight back takes no time to end
	transient boolean returning;
	//hits before this one of the same throw, only the self-flying blade has those
	transient int bounces;

	@Override
	public int defaultQuantity(){ return 1; }

	@Override
	public boolean isUpgradable(){ return false; }

	@Override
	public int STRReq( int lvl ){ return 9; }

	@Override
	public int min( int lvl ){ return 1 + lvl; }

	@Override
	public int max( int lvl ){ return 5 + lvl; }

	/** It gets better every 4 levels of hers. */
	@Override
	public int level(){
		Hero hero = Party.inRun() ? holder() : null;
		return super.level() + (hero == null ? 0 : hero.lvl / 4);
	}

	@Override
	public int buffedLvl(){ return level(); }

	@Override
	public float durabilityPerUse( int level ){ return 0; }

	@Override
	protected void decrementDurability(){
		parent = null;
		durability = MAX_DURABILITY;
	}

	@Override
	protected float adjacentAccFactor( Char owner, Char target ){
		return Dungeon.level.adjacent( owner.pos, target.pos ) ? 1f : 1.5f;
	}

	//10% more accurate for every cell of the way
	@Override
	public float accuracyFactor( Char owner, Char target ){
		return super.accuracyFactor( owner, target ) * (1f + 0.1f * Math.max( 0, Dungeon.level.distance( owner.pos, target.pos ) - 1 ));
	}

	@Override
	public float pickupDelay(){ return returning ? 0 : super.pickupDelay(); }

	static boolean throughWalls( Hero user ){
		return user != null && OverlimitForm.points( user, Talent.SPIRIT_TOUCH ) >= 3;
	}

	@Override
	public int throwPos( Hero user, int dst ){
		if (throughWalls( user )) return new Ballistica( user.pos, dst, Ballistica.STOP_CHARS | Ballistica.STOP_TARGET ).collisionPos;
		return super.throwPos( user, dst );
	}

	protected int color(){ return 0x99FFFF; }

	@Override
	protected void onThrow( int cell ){
		MagicPower magic = MagicPower.of( curUser );
		if (magic == null || magic.magic() < 1 || spawnedForEffect){
			super.onThrow( cell );
			return;
		}
		Hero user = curUser;
		bounces = 0;
		parent = null;
		Char enemy = Actor.findChar( cell );
		int hit = -1;
		if (enemy != null && enemy != user && user.shoot( enemy, this )) hit = enemy.id();
		else Splash.at( cell, color(), 1 );
		Buff.append( user, Return.class ).setup( this, cell, user.pos, hit );
		magic.spendMagic( 1 );
	}

	/** Where it flies after hitting, null to go back. */
	protected Char next( Hero user, int from, ArrayList<Integer> been ){ return null; }

	@Override
	public String desc(){ return super.desc() + "\n\n" + Messages.get( MagicFlyBlade.class, "returns" ); }

	@Override
	public int value(){ return 0; }

	/** A blade on its way back: right after the throw, before anyone else acts. */
	public static class Return extends Buff {

		{
			revivePersists = true;
			actPriority = VFX_PRIO + 1;
		}

		private MagicFlyBlade blade;
		private int from, to, depth, branch, last = -1;
		private final ArrayList<Integer> been = new ArrayList<>();

		void setup( MagicFlyBlade blade, int from, int to, int hit ){
			this.blade = blade;
			this.from = from;
			this.to = to;
			depth = Dungeon.depth;
			branch = Dungeon.branch;
			hit( hit );
		}

		private void hit( int id ){
			last = id;
			if (id != -1) been.add( id );
		}

		public MagicFlyBlade blade(){ return blade; }

		@Override
		public boolean act(){
			final Hero hero = (Hero) target;
			if (depth != Dungeon.depth || branch != Dungeon.branch || Game.switchingScene()
					|| hero.sprite == null || hero.sprite.parent == null){
				spend( TICK );
				return true;
			}
			final Char next = last == -1 ? null : blade.next( hero, from, been );
			if (next != null){
				blade.bounces++;
				fly( from, next.pos, () -> {
					from = next.pos;
					hit( next.isAlive() && hero.shoot( next, blade ) ? next.id() : -1 );
					next();
				} );
				return false;
			}
			blade.bounces = 0;
			int barb = hero.pointsInTalent( Talent.BONELESS_BARB );
			Actor stuck = barb == 0 || been.isEmpty() ? null : Actor.findById( been.get( been.size() - 1 ) );
			if (stuck instanceof Char && ((Char) stuck).isAlive() && ((Char) stuck).alignment == Char.Alignment.ENEMY){
				((Char) stuck).damage( 2 + 2 * barb, hero );
			}
			fly( from, to, () -> {
				detach();
				Char there = Actor.findChar( to );
				blade.returning = true;
				if (there == hero){
					if (!blade.doPickUp( hero )) Dungeon.level.drop( blade, to ).sprite.drop();
				} else {
					if (there != null && there.alignment == Char.Alignment.ENEMY) hero.shoot( there, blade );
					Dungeon.level.drop( blade, to ).sprite.drop();
				}
				blade.returning = false;
				Return.this.next();
			} );
			return false;
		}

		private void fly( int a, int b, Callback then ){
			((MissileSprite) target.sprite.parent.recycle( MissileSprite.class )).reset( a, b, blade, then );
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle( bundle );
			bundle.put( "blade", blade );
			bundle.put( "way", new int[]{ from, to, depth, branch, last } );
			int[] ids = new int[been.size()];
			for (int i = 0; i < ids.length; i++) ids[i] = been.get( i );
			bundle.put( "been", ids );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle( bundle );
			blade = (MagicFlyBlade) bundle.get( "blade" );
			int[] way = bundle.getIntArray( "way" );
			from = way[0];
			to = way[1];
			depth = way[2];
			branch = way[3];
			last = way[4];
			for (int id : bundle.getIntArray( "been" )) been.add( id );
		}
	}

	protected static Emitter trail( final int light, final int middle, final int dark ){
		Emitter e = new Emitter();
		e.pos( 5.5f, 5.5f );
		e.fillTarget = false;
		e.pour( new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ){
				int r = Random.Int( 6 );
				((Spark) emitter.recycle( Spark.class )).reset( x, y, r == 0 ? light : r <= 2 ? middle : dark );
			}

			@Override
			public boolean lightMode(){ return true; }
		}, 0.02f );
		return e;
	}

	public static class Spark extends PixelParticle {
		private float start;

		void reset( float x, float y, int color ){
			revive();
			this.x = x;
			this.y = y;
			color( color );
			start = Random.Float( 1.5f, 2.8f );
			left = lifespan = Random.Float( 0.18f, 0.32f );
			speed.set( Random.Float( -12f, 12f ), Random.Float( -8f, 16f ) );
		}

		@Override
		public void update(){
			super.update();
			float p = Math.max( 0f, left / lifespan );
			size( start * p );
			am = 0.9f * p;
		}
	}
}
