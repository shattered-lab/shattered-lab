/*
 * Shattered Lab, content pack "Antiworld: Forge of Wishes".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * IndorAttacks: the warned attacks of the Smith of Indor and the machines (the fork's IndorAttacks and
 * IndorSafety). An attack marks its cells (a line from the attacker or an area round a cell) and strikes them some
 * turns later: fire sets on fire, frost chills for 5 turns, gas leaves a weak or a hot cloud, the hammer and the
 * rain of fire are heavy blows, the shock and the laser plain ones. canDodge() says whether the hero can still step
 * out of the marked cells in time (not through a pit, fire or another creature); an attack he could not escape is
 * not made. placeFire() puts one green fire 4 to 8 cells from the hero where it cuts no way to the stairs.
 * Changes from the fork: its alchemy trap gas, which held the hero to its cloud, is not in this game.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.forge;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.MagicalFireRoom;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public final class IndorAttacks {

	private IndorAttacks(){}

	public static final int FIRE = 0, SHOCK = 1, FROST = 2, HAMMER = 3, GAS = 4, RAIN = 5, LASER = 6;

	private static int[] array( ArrayList<Integer> a ){
		int[] out = new int[a.size()];
		for (int i = 0; i < out.length; i++) out[i] = a.get( i );
		return out;
	}

	//the cells of a line from the attacker up to the first wall, without the attacker's own cell
	public static int[] line( int from, int to ){
		Ballistica b = new Ballistica( from, to, Ballistica.STOP_SOLID );
		ArrayList<Integer> a = new ArrayList<>();
		for (int i = 1; i <= b.dist; i++){
			int p = b.path.get( i );
			if (Dungeon.level.insideMap( p ) && !Dungeon.level.solid[p]) a.add( p );
		}
		return array( a );
	}

	public static int[] area( int center, int radius ){
		Level l = Dungeon.level;
		ArrayList<Integer> a = new ArrayList<>();
		for (int p = 0; p < l.length(); p++){
			if (l.insideMap( p ) && !l.solid[p] && l.distance( p, center ) <= radius) a.add( p );
		}
		return array( a );
	}

	public static void warn( int[] cells, int delay ){
		for (int p : cells) GameScene.targetedCell( p, delay );
	}

	public static void strike( Char source, int[] cells, int type, int damage ){
		Level l = Dungeon.level;
		//one sound for a whole attack of the boss; the machines' lasers make none
		if (source instanceof IndorBoss && l.heroFOV != null){
			for (int p : cells){
				if (l.insideMap( p ) && l.heroFOV[p]){
					Forge.strike( type );
					break;
				}
			}
		}
		String asset = type == FROST ? "indor_frost_wave" : type == SHOCK || type == LASER ? "indor_shock_wave"
				: type == HAMMER ? "indor_boss_hammer" : type == RAIN ? "indor_fire_core" : "indor_fire_wave";
		for (int p : cells){
			if (!l.insideMap( p )) continue;
			if (l.heroFOV[p]) GameScene.effect( new Forge.Effect( asset, p, false ) );
			Char c = Actor.findChar( p );
			if (c != null && c != source && c.isAlive()){
				c.damage( damage, source );
				if (Party.isHero(c) && !c.isAlive()) Dungeon.fail( source );
				if (c.isAlive() && type == FIRE && !c.isImmune( Burning.class )) Buff.affect( c, Burning.class ).reignite( c );
				if (c.isAlive() && type == FROST) Buff.prolong( c, Chill.class, 5f );
			}
			if (type == GAS){
				if (Random.Int( 2 ) == 0) GameScene.add( Blob.seed( p, 2, IndorGas.class ) );
				else GameScene.add( Blob.seed( p, 2, IndorGas.Hot.class ) );
			} else if (type == HAMMER || type == RAIN){
				if (l.heroFOV[p]) GameScene.effect( new Forge.Effect( Random.Int( 2 ) == 0 ? "indor_shock_wave" : "indor_fire_wave", p, false ) );
			}
		}
	}

	// ===== the hero's way out (the fork's IndorSafety) =====

	private static boolean[] walkable(){
		Level l = Dungeon.level;
		boolean[] result = new boolean[l.length()];
		for (int p = 0; p < result.length; p++){
			Char c = Actor.findChar( p );
			result[p] = l.insideMap( p ) && l.passable[p] && !l.pit[p] && !l.solid[p] && (c == null || Party.isHero(c));
		}
		return result;
	}

	private static boolean[] hazards(){
		Level l = Dungeon.level;
		boolean[] result = new boolean[l.length()];
		for (int p = 0; p < result.length; p++){
			if (!l.insideMap( p )) continue;
			result[p] = Blob.volumeAt( p, Fire.class ) > 0 || Blob.volumeAt( p, Electricity.class ) > 0;
			for (int q : PathFinder.NEIGHBOURS9){
				int c = p + q;
				if (c >= 0 && c < result.length && Blob.volumeAt( c, MagicalFireRoom.EternalFire.class ) > 0){
					result[p] = true;
					break;
				}
			}
		}
		return result;
	}

	public static boolean canDodge( int[] cells, int delay ){
		for (Hero h : Party.standing()) if (!canDodge( h, cells, delay )) return false;
		return true;
	}

	public static boolean canDodge( Hero hero, int[] cells, int delay ){
		Level l = Dungeon.level;
		boolean[] strike = new boolean[l.length()];
		for (int p : cells) if (p >= 0 && p < strike.length) strike[p] = true;
		int steps = hero.rooted || hero.paralysed > 0 ? 0 : Math.max( 0, (int) Math.floor( delay * hero.speed() ) );
		return ForgeRules.escape( l.width(), l.height(), walkable(), hazards(), strike, hero.pos, steps );
	}

	//one green fire, 4 to 8 cells from the hero, that keeps his ways to both stairs and around him open
	public static boolean placeFire(){
		Level l = Dungeon.level;
		boolean[] walk = walkable();
		boolean[] risk = hazards();
		int hero = Dungeon.hero().pos;
		ArrayList<Integer> candidates = new ArrayList<>();
		for (int p = 0; p < l.length(); p++){
			if (walk[p] && l.distance( p, hero ) >= 4 && l.distance( p, hero ) <= 8 && l.getTransition( p ) == null && Actor.findChar( p ) == null
					&& (!(l instanceof ForgeBossLevel) || !((ForgeBossLevel) l).inFurnace( p ))) candidates.add( p );
		}
		Random.shuffle( candidates );
		for (int p : candidates){
			boolean[] available = walk.clone();
			for (int q = 0; q < available.length; q++) if (risk[q] || l.distance( p, q ) <= 1) available[q] = false;
			if (!ForgeRules.connected( l.width(), l.height(), available, hero, l.entrance() )
					|| !ForgeRules.connected( l.width(), l.height(), available, hero, l.exit() )) continue;
			int neighbours = 0;
			for (int q : PathFinder.NEIGHBOURS8) if (hero + q >= 0 && hero + q < available.length && available[hero + q]) neighbours++;
			if (neighbours < 2) continue;
			boolean ok = true;
			for (int q : PathFinder.NEIGHBOURS8){
				int n = p + q;
				if (n >= 0 && n < available.length && available[n] && !ForgeRules.connected( l.width(), l.height(), available, hero, n )){
					ok = false;
					break;
				}
			}
			if (!ok) continue;
			GameScene.add( Blob.seed( p, 1, MagicalFireRoom.EternalFire.class ) );
			return true;
		}
		return false;
	}
}
