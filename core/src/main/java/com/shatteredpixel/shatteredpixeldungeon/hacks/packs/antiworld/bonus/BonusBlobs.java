/*
 * Shattered Lab, content pack "Antiworld: bonus floors".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * BonusBlobs: the clouds, trails and clocks of the bonus floors.
 * - Slime: the slimy snail's trail, a few turns per cell; it covers the hero with caustic slime.
 * - SnailTrail: the snail's trail (the fork's SnailTrail), 3 turns per cell, 2 damage a turn to the hero on it.
 * - WhiteCloud: the leukocytes' cloud; it spreads like a gas and deals 3 damage a turn and marks whoever
 *   stands in it.
 * - SludgeClock: one invisible cell that checks every turn whether the hero wades in the sludge of the
 *   Settling Tanks.
 * - Pulse: one invisible cell, the heart of the Pulsating Place. Every 12 turns it either hits every
 *   creature on the floor for 3, or marks the cells within 2 of the hero and hits them for 18 a few turns
 *   later.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public final class BonusBlobs {

	private BonusBlobs(){}

	public static class Slime extends Blob {

		//a new trail on a cell starts its count over instead of adding to it
		@Override
		public void seed( Level l, int cell, int amount ){
			if (cur != null && cur[cell] > 0) clear( cell );
			super.seed( l, cell, amount );
		}

		@Override
		protected void evolve(){
			for (int p = 0; p < cur.length; p++){
				off[p] = Math.max( 0, cur[p] - 1 );
				volume += off[p];
				Hero h = cur[p] > 0 ? Party.heroAt( p ) : null;
				if (h != null && h.isAlive()) Buff.affect( h, BonusBuffs.CausticSlime.class ).refresh();
			}
		}

		@Override
		public void use( BlobEmitter emitter ){
			super.use( emitter );
			emitter.pour( Speck.factory( Speck.TOXIC ), .25f );
		}

		@Override
		public String tileDesc(){
			return Messages.get( this, "desc" );
		}
	}

	public static class SnailTrail extends Blob {

		@Override
		public void seed( Level l, int cell, int amount ){
			if (cur != null && cur[cell] > 0) clear( cell );
			super.seed( l, cell, amount );
		}

		@Override
		protected void evolve(){
			for (int p = 0; p < cur.length; p++){
				off[p] = Math.max( 0, cur[p] - 1 );
				volume += off[p];
				Hero h = cur[p] > 0 ? Party.heroAt( p ) : null;
				if (h != null && h.isAlive()){
					h.damage( BonusRules.TRAIL_DAMAGE, this );
					if (!h.isAlive()) Dungeon.fail( this );
				}
			}
		}

		@Override
		public void use( BlobEmitter emitter ){
			super.use( emitter );
			emitter.pour( Speck.factory( Speck.TOXIC ), .25f );
		}

		@Override
		public String tileDesc(){
			return Messages.get( this, "desc" );
		}
	}

	public static class WhiteCloud extends Blob implements Hero.Doom {

		@Override
		protected void evolve(){
			super.evolve();
			for (Char ch : Actor.chars()){
				if (ch.isAlive() && ch.pos >= 0 && ch.pos < cur.length && cur[ch.pos] > 0 && !ch.isImmune( getClass() )){
					ch.damage( 3, this );
					if (ch.isAlive()) Buff.affect( ch, BonusBuffs.Marked.class, 8f );
				}
			}
		}

		@Override
		public void use( BlobEmitter emitter ){
			super.use( emitter );
			emitter.pour( Speck.factory( Speck.STEAM ), .2f );
		}

		@Override
		public String tileDesc(){
			return Messages.get( this, "desc" );
		}

		@Override
		public void onDeath(){
			Dungeon.fail( this );
			GLog.n( Messages.get( this, "ondeath" ) );
		}
	}

	//keeps its one cell alive; the sludge itself is terrain with an overlay (SettlingSurface)
	public static class SludgeClock extends Blob {

		@Override
		protected void evolve(){
			System.arraycopy( cur, 0, off, 0, cur.length );
			for (int n : off) volume += n;
			for (Hero h : Party.heroes){
				if (h.isAlive() && !h.flying && Dungeon.level.map[h.pos] == Terrain.CUSTOM_DECO_EMPTY){
					Buff.affect( h, BonusBuffs.CausticSlime.class ).refresh();
				}
			}
		}
	}

	public static class Pulse extends Blob implements Hero.Doom {

		private int turn, center = -1, warningLeft;

		@Override
		protected void evolve(){
			//keeps one invisible clock cell alive; the warning is a separate effect
			System.arraycopy( cur, 0, off, 0, cur.length );
			for (int n : off) volume += n;
			Level l = Dungeon.level;
			if (center >= 0 && --warningLeft <= 0){
				for (Char ch : Actor.chars()){
					if (ch.isAlive() && l.distance( center, ch.pos ) <= BonusRules.LOCAL_RADIUS) ch.damage( BonusRules.LOCAL_DAMAGE, this );
				}
				center = -1;
			}
			Hero hero = Party.anyone();
			if (hero.isAlive() && ++turn % BonusRules.PULSE_INTERVAL == 0){
				if (Random.Int( 2 ) == 0){
					GLog.w( Messages.get( this, "global" ) );
					Game.runOnRenderThread( () -> PixelScene.shake( 2f, .3f ) );
					for (Char ch : Actor.chars()){
						if (ch.isAlive()) ch.damage( BonusRules.GLOBAL_DAMAGE, this );
					}
				} else if (center < 0){
					center = hero.pos;
					warningLeft = BonusRules.LOCAL_RADIUS + 2 + (int)Math.ceil( Math.max( 0, hero.cooldown() ) );
					hero.interrupt();
					GLog.w( Messages.get( this, "warning" ) );
					for (int p = 0; p < l.length(); p++){
						if (l.insideMap( p ) && l.passable[p] && l.distance( center, p ) <= BonusRules.LOCAL_RADIUS){
							GameScene.targetedCell( p, warningLeft );
						}
					}
				}
			}
		}

		//for the tests: the turn count and the cell a local contraction will hit (-1 for none)
		public int turn(){
			return turn;
		}

		public int center(){
			return center;
		}

		@Override
		public void onDeath(){
			Dungeon.fail( this );
			GLog.n( Messages.get( this, "ondeath" ) );
		}

		private static final String TURN = "turn", CENTER = "center", WARNING_LEFT = "warning_left";

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle( bundle );
			bundle.put( TURN, turn );
			bundle.put( CENTER, center );
			bundle.put( WARNING_LEFT, warningLeft );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle( bundle );
			turn = bundle.getInt( TURN );
			center = bundle.contains( CENTER ) ? bundle.getInt( CENTER ) : -1;
			warningLeft = bundle.contains( WARNING_LEFT ) ? bundle.getInt( WARNING_LEFT ) : 4;
		}
	}
}
