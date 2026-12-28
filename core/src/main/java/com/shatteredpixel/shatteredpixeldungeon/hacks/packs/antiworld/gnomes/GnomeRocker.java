/*
 * Shattered Lab, content pack "Antiworld: Gnome Mines".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * GnomeRocker: the quest of floor 13. The gnome rocker's guitar was stolen; when the hero first talks to him a
 * keykeeper turns up somewhere 5 or more cells away. The keykeeper (64 HP, 8-15) throws an exploding rock at
 * the hero's cell whenever he sees him from afar (it lands two turns later, 12-20 to everyone next to it; three
 * turns between throws) and drops the red key. The key opens the red door of the guitar room; the guitar
 * brought back to the rocker pays 800 gold.
 * Changes from the fork: there the rocker gave one of the fork's music records (a profile-wide collection, not
 * ported) and 800 gold only once all records were collected; here the reward is always the 800 gold. The
 * fork's other answer, to its tainted huntress (not ported), is cut.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.gnomes;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayDeque;
import java.util.ArrayList;

public class GnomeRocker extends NPC {

	public static final int REWARD = 800;

	private boolean accepted, completed;

	{
		spriteClass = GnomeSprites.Rocker.class;
		properties.add( Property.IMMOVABLE );
	}

	public boolean accepted(){
		return accepted;
	}

	public boolean completed(){
		return completed;
	}

	@Override
	public boolean reset(){
		return true;
	}

	@Override
	public boolean isInvulnerable( Class effect ){
		return true;
	}

	@Override
	public void damage( int amount, Object src ){
	}

	@Override
	public boolean interact( Char c ){
		if (!Party.isHero(c)) return false;
		Hero h = Dungeon.hero();
		if (completed){
			dialog( "done" );
			return true;
		}
		RockerGuitar guitar = h.belongings.getItem( RockerGuitar.class );
		if (accepted && guitar != null){
			guitar.detachAll( h.belongings.backpack );
			completed = true;
			Dungeon.level.drop( new Gold( REWARD ), h.pos ).sprite.drop();
			dialog( "reward" );
			return true;
		}
		if (!accepted){
			Level l = Dungeon.level;
			boolean[] reachable = reachable( l, h.pos );
			ArrayList<Integer> cells = new ArrayList<>();
			for (int p = 0; p < l.length(); p++){
				if (reachable[p] && l.insideMap( p ) && l.passable[p] && !l.pit[p]
						&& (!(l instanceof GnomeRegularLevel) || !(((GnomeRegularLevel) l).room( p ) instanceof GnomeRooms.GuitarRoom))
						&& l.distance( p, h.pos ) >= 5 && !GnomeOptics.transitionAt( l, p ) && Actor.findChar( p ) == null && l.heaps.get( p ) == null) cells.add( p );
			}
			if (!cells.isEmpty()){
				Keykeeper k = new Keykeeper();
				k.pos = Random.element( cells );
				GameScene.add( k );
				accepted = true;
			}
			dialog( "quest" );
		} else {
			dialog( "waiting" );
		}
		return true;
	}

	private static boolean[] reachable( Level l, int start ){
		boolean[] seen = new boolean[l.length()];
		ArrayDeque<Integer> q = new ArrayDeque<>();
		q.add( start );
		seen[start] = true;
		while (!q.isEmpty()){
			int p = q.remove();
			for (int off : PathFinder.NEIGHBOURS8){
				int n = p + off;
				if (l.insideMap( n ) && !seen[n] && l.passable[n] && !l.pit[n]){
					seen[n] = true;
					q.add( n );
				}
			}
		}
		return seen;
	}

	private void dialog( String key ){
		final String text = Messages.get( this, key );
		Game.runOnRenderThread( () -> GameScene.show( new WndQuest( this, text ) ) );
	}

	@Override
	public void storeInBundle( Bundle b ){
		super.storeInBundle( b );
		b.put( "accepted", accepted );
		b.put( "completed", completed );
	}

	@Override
	public void restoreFromBundle( Bundle b ){
		super.restoreFromBundle( b );
		accepted = b.getBoolean( "accepted" );
		completed = b.getBoolean( "completed" );
	}

	public static class Keykeeper extends GnomeMobs.Gnome {

		public static final int THROW_DELAY = 2, COOLDOWN = 3;

		private boolean noticed;
		private int targetCell = -1, delay, cooldown;

		{
			spriteClass = GnomeSprites.Keykeeper.class;
			HP = HT = 64;
			low = 8;
			high = 15;
			EXP = 10;
			maxLvl = 30;
		}

		public int targetCell(){
			return targetCell;
		}

		@Override
		public void notice(){
			super.notice();
			if (!noticed){
				noticed = true;
				yell( Messages.get( this, "notice" ) );
			}
		}

		@Override
		protected boolean act(){
			if (paralysed > 0) return super.act();
			if (targetCell >= 0){
				if (--delay <= 0){
					int p = targetCell;
					targetCell = -1;
					for (Char c : new ArrayList<>( Actor.chars() )){
						if (c != this && Dungeon.level.distance( c.pos, p ) <= 1){
							c.damage( Random.NormalIntRange( 12, 20 ), this );
							if (Party.isHero(c) && !c.isAlive()) Dungeon.fail( this );
						}
					}
					Sample.INSTANCE.play( Assets.Sounds.BLAST );
					CellEmitter.get( p ).burst( Speck.factory( Speck.ROCK ), 8 );
					cooldown = COOLDOWN;
				} else {
					warnRock( 1f );
				}
				spend( TICK );
				return true;
			}
			if (cooldown > 0) cooldown--;
			if (seesHero()){
				if (!noticed) notice();
				if (cooldown == 0 && Dungeon.level.distance( pos, Dungeon.hero().pos ) > 1){
					targetCell = Dungeon.hero().pos;
					delay = THROW_DELAY;
					warnRock( 2f );
					GameScene.effect( new GnomeEffects.Rock( pos, targetCell ) );
					spend( TICK );
					return true;
				}
			}
			return super.act();
		}

		private void warnRock( float duration ){
			for (int p = 0; p < Dungeon.level.length(); p++){
				if (Dungeon.level.insideMap( p ) && Dungeon.level.distance( p, targetCell ) <= 1) GameScene.targetedCell( p, duration );
			}
		}

		@Override
		public void updateSpriteState(){
			super.updateSpriteState();
			if (targetCell >= 0) warnRock( Math.max( 1, delay ) );
		}

		@Override
		public void die( Object cause ){
			int p = pos;
			super.die( cause );
			Dungeon.level.drop( new RedKey(), p ).sprite.drop();
		}

		@Override
		public void storeInBundle( Bundle b ){
			super.storeInBundle( b );
			b.put( "noticed", noticed );
			b.put( "target", targetCell );
			b.put( "delay", delay );
			b.put( "cooldown", cooldown );
		}

		@Override
		public void restoreFromBundle( Bundle b ){
			super.restoreFromBundle( b );
			noticed = b.getBoolean( "noticed" );
			targetCell = b.contains( "target" ) ? b.getInt( "target" ) : -1;
			delay = b.getInt( "delay" );
			cooldown = b.getInt( "cooldown" );
		}
	}
}
