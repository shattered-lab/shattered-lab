/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The six Indor shards: one use each (the fork's recipe that turns all six into the Amulet is left out).
 * Freedom: berserk for 60 turns. Power: random enchantments for 60 turns. Mirror: ten mirror and two
 * prismatic images. Earth: a full stomach and high grass with plants around. Weapons: double damage for
 * 6 turns. Sky: the Holy Tome's buffs for 40 turns.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ArtifactRecharge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Berserk;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.PrismaticGuard;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Recharging;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.AuraOfProtection;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.DivineSense;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.HolyWard;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.HolyWeapon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.Smite;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.MirrorImage;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.PrismaticImage;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public abstract class IndorShard extends Item {

	public static final String AC_USE = "USE";

	{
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
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> a = super.actions( hero );
		a.add( AC_USE );
		return a;
	}

	@Override
	public void execute( Hero hero, String action ){
		super.execute( hero, action );
		if (AC_USE.equals( action ) && hero.belongings.contains( this )){
			detach( hero.belongings.backpack );
			apply( hero );
			hero.sprite.operate( hero.pos );
			hero.spendAndNext( 1f );
		}
	}

	protected abstract void apply( Hero hero );

	public static class Freedom extends IndorShard {

		public static final int TURNS = 60;

		{
			image = AntiSheet.SHARD_FREEDOM;
		}

		//the fork adds Berserk.forceShardRage: full rage, berserking at once, and no decay for 60 turns.
		//Here the same through the buff's own private parts: its power, its start, and its next turn put
		//60 turns ahead (Bundlable classes keep their member names in release builds).
		@Override
		protected void apply( Hero h ){
			Berserk b = Buff.affect( h, Berserk.class );
			try {
				Field power = Berserk.class.getDeclaredField( "power" );
				power.setAccessible( true );
				power.setFloat( b, 1f );
				Method start = Berserk.class.getDeclaredMethod( "startBerserking" );
				start.setAccessible( true );
				start.invoke( b );
				Method spend = Actor.class.getDeclaredMethod( "spend", float.class );
				spend.setAccessible( true );
				spend.invoke( b, (float) TURNS );
			} catch (Exception e){
				throw new RuntimeException( e );
			}
		}
	}

	public static class Power extends IndorShard {
		{
			image = AntiSheet.SHARD_POWER;
		}

		@Override
		protected void apply( Hero h ){
			Buff.prolong( h, AntiBuffs.Power.class, 60 );
		}
	}

	public static class WeaponShard extends IndorShard {
		{
			image = AntiSheet.SHARD_WEAPON;
		}

		@Override
		protected void apply( Hero h ){
			Buff.prolong( h, AntiBuffs.DoubleDamage.class, 6 );
		}
	}

	public static class Mirror extends IndorShard {
		{
			image = AntiSheet.SHARD_MIRROR;
		}

		//the nearest free visible cells, past the eight next to the hero if needed
		@Override
		protected void apply( final Hero h ){
			final Level l = Dungeon.level;
			ArrayList<Integer> cells = new ArrayList<>();
			for (int p = 0; p < l.length(); p++){
				if (l.insideMap( p ) && l.passable[p] && !l.pit[p] && Actor.findChar( p ) == null && l.heroFOV[p]) cells.add( p );
			}
			Collections.sort( cells, new Comparator<Integer>(){
				@Override
				public int compare( Integer a, Integer b ){
					return Integer.compare( l.distance( h.pos, a ), l.distance( h.pos, b ) );
				}
			} );
			for (int i = 0; i < Math.min( 12, cells.size() ); i++){
				int p = cells.get( i );
				if (i < 2){
					PrismaticImage m = new PrismaticImage();
					m.duplicate( h, PrismaticGuard.maxHP( h ) );
					m.pos = p;
					GameScene.add( m );
					ScrollOfTeleportation.appear( m, p );
				} else {
					MirrorImage m = new MirrorImage();
					m.duplicate( h );
					m.pos = p;
					GameScene.add( m );
					ScrollOfTeleportation.appear( m, p );
				}
			}
		}
	}

	public static class Earth extends IndorShard {
		{
			image = AntiSheet.SHARD_EARTH;
		}

		@Override
		protected void apply( Hero h ){
			Buff.affect( h, Hunger.class ).satisfy( Hunger.STARVING * 2 );
			Level l = Dungeon.level;
			for (int p = 0; p < l.length(); p++){
				if (l.distance( h.pos, p ) <= 2 && (l.map[p] == Terrain.EMPTY || l.map[p] == Terrain.GRASS
						|| l.map[p] == Terrain.EMPTY_DECO || l.map[p] == Terrain.HIGH_GRASS)){
					Level.set( p, Terrain.HIGH_GRASS );
					GameScene.updateMap( p );
					if (p != h.pos && Actor.findChar( p ) == null && Random.Int( 3 ) == 0){
						l.plant( (Plant.Seed) Generator.random( Generator.Category.SEED ), p );
					}
				}
			}
			Dungeon.observe();
		}
	}

	public static class Sky extends IndorShard {
		{
			image = AntiSheet.SHARD_SKY;
		}

		@Override
		protected void apply( Hero h ){
			Buff.prolong( h, Bless.class, 40 );
			Buff.prolong( h, Light.class, 40 );
			Buff.prolong( h, HolyWeapon.HolyWepBuff.class, 40 );
			Buff.prolong( h, HolyWard.HolyArmBuff.class, 40 );
			Buff.prolong( h, DivineSense.DivineSenseTracker.class, 40 );
			Buff.prolong( h, AuraOfProtection.AuraBuff.class, 40 );
			Buff.affect( h, Barrier.class ).setShield( 15 );
			Buff.prolong( h, Smite.SmiteTracker.class, 40 );
			Buff.affect( h, ArtifactRecharge.class ).set( 40 );
			Buff.prolong( h, Recharging.class, 40 );
		}
	}
}
