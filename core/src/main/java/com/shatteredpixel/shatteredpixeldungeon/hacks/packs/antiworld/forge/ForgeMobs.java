/*
 * Shattered Lab, content pack "Antiworld: Forge of Wishes".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * ForgeMobs: the monsters of the Forge (the fork's ForgeMobs, on the parts of its DinosaurMob they use).
 * Smith of Indor: 130 HP, 18-28, accuracy 28, evasion 18; one attack in four he spends growing stronger instead
 * (+4 damage, for good). Machine of Indor: 150 HP, 10-16; every third turn it sees the hero it marks a line to him
 * and fires a laser along it two turns later (45 damage to everything on it). Elemental of Indor: the game's chaos
 * elemental with 42 HP. Melting elemental: 55 HP, flies, never attacks; it drifts about and sets everything next
 * to it on fire. Core of Indor: what is left in the furnace once the Smith is beaten, which nothing can harm.
 * Fork bug fixed: the melting elemental acts on its own and never let the game's monster logic run, so it never
 * noted whether it saw the hero and every hit on it was a surprise attack; now it notes it as every monster does.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.forge;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public final class ForgeMobs {

	private ForgeMobs(){}

	//the parts of the fork's DinosaurMob the forge's monsters use
	public static abstract class Forged extends Mob {

		protected int low = 3, high = 7, accuracy = 18, turns;
		//the cells of a coming attack, struck when its delay runs out
		protected int[] warning = new int[0];

		{
			HP = HT = 40;
			EXP = 8;
			maxLvl = 18;
			defenseSkill = 15;
		}

		@Override
		public int damageRoll(){
			return Random.NormalIntRange( low, high );
		}

		@Override
		public int attackSkill( Char target ){
			return accuracy;
		}

		@Override
		public boolean reset(){
			return true;
		}

		protected boolean seesHero(){
			return Dungeon.hero() != null && Dungeon.hero().isAlive() && inRange( Dungeon.hero().pos, 8 );
		}

		protected boolean inRange( int p, int d ){
			return Dungeon.level.distance( pos, p ) <= d && new Ballistica( pos, p, Ballistica.PROJECTILE ).collisionPos == p;
		}

		protected boolean stepToward( int p ){
			int old = pos;
			if (getCloser( p )){
				spend( 1f / speed() );
				return moveSprite( old, pos );
			}
			spend( TICK );
			return true;
		}

		//a monster that acts on its own notes whether it sees the hero, as the game's monster logic does
		protected void lookForHero(){
			if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()) fieldOfView = new boolean[Dungeon.level.length()];
			Dungeon.level.updateFieldOfView( this, fieldOfView );
			enemySeen = Dungeon.hero() != null && Dungeon.hero().isAlive() && Dungeon.hero().invisible <= 0 && fieldOfView[Dungeon.hero().pos];
		}

		public int[] warning(){
			return warning;
		}

		private static final String TURNS = "dino_turns", WARNING = "dino_warning";

		@Override
		public void storeInBundle( Bundle b ){
			super.storeInBundle( b );
			b.put( TURNS, turns );
			b.put( WARNING, warning );
		}

		@Override
		public void restoreFromBundle( Bundle b ){
			super.restoreFromBundle( b );
			turns = b.getInt( TURNS );
			warning = b.contains( WARNING ) ? b.getIntArray( WARNING ) : new int[0];
		}
	}

	public static class Smith extends Forged {

		private int power;

		{
			spriteClass = ForgeSprites.Smith.class;
			HP = HT = 130;
			low = 18;
			high = 28;
			accuracy = 28;
			defenseSkill = 18;
			EXP = 12;
			maxLvl = 25;
			properties.add( Property.INORGANIC );
		}

		public int power(){
			return power;
		}

		@Override
		public int damageRoll(){
			return super.damageRoll() + power;
		}

		//one attack in four he grows stronger instead
		@Override
		protected boolean doAttack( Char enemy ){
			if (Random.Int( 4 ) == 0){
				power += 4;
				spend( TICK );
				return true;
			}
			return super.doAttack( enemy );
		}

		@Override
		public void storeInBundle( Bundle b ){
			super.storeInBundle( b );
			b.put( "power", power );
		}

		@Override
		public void restoreFromBundle( Bundle b ){
			super.restoreFromBundle( b );
			power = b.getInt( "power" );
		}
	}

	public static class Machine extends Forged {

		public static final int LASER = 45;

		private int delay;

		{
			spriteClass = ForgeSprites.Machine.class;
			HP = HT = 150;
			low = 10;
			high = 16;
			accuracy = 25;
			EXP = 13;
			maxLvl = 25;
			properties.add( Property.INORGANIC );
		}

		@Override
		protected boolean act(){
			if (paralysed > 0) return super.act();
			if (warning.length > 0){
				if (--delay <= 0){
					IndorAttacks.strike( this, warning, IndorAttacks.LASER, LASER );
					warning = new int[0];
				} else {
					IndorAttacks.warn( warning, 1 );
				}
				spend( TICK );
				return true;
			}
			if (seesHero() && ++turns % 3 == 0){
				warning = IndorAttacks.line( pos, Dungeon.hero().pos );
				delay = 2;
				IndorAttacks.warn( warning, 2 );
				spend( TICK );
				return true;
			}
			return super.act();
		}

		@Override
		public void updateSpriteState(){
			super.updateSpriteState();
			if (warning.length > 0) IndorAttacks.warn( warning, Math.max( 1, delay ) );
		}

		@Override
		public void storeInBundle( Bundle b ){
			super.storeInBundle( b );
			b.put( "delay", delay );
		}

		@Override
		public void restoreFromBundle( Bundle b ){
			super.restoreFromBundle( b );
			delay = b.getInt( "delay" );
		}
	}

	public static class IndorElemental extends Elemental.ChaosElemental {
		{
			spriteClass = ForgeSprites.Elemental.class;
			HP = HT = 42;
		}
	}

	public static class Melting extends Forged {

		{
			spriteClass = ForgeSprites.Melting.class;
			HP = HT = 55;
			EXP = 8;
			maxLvl = 25;
			flying = true;
			state = WANDERING;
			immunities.add( Burning.class );
			immunities.add( Fire.class );
		}

		@Override
		protected boolean canAttack( Char c ){
			return false;
		}

		@Override
		protected boolean act(){
			lookForHero();
			if (paralysed > 0){
				spend( TICK );
				return true;
			}
			Level l = Dungeon.level;
			for (Char c : new ArrayList<>( Actor.chars() )){
				if (c != this && c.isAlive() && l.distance( pos, c.pos ) <= 1 && !c.isImmune( Burning.class )) Buff.affect( c, Burning.class ).reignite( c );
			}
			ArrayList<Integer> cells = new ArrayList<>();
			for (int off : PathFinder.NEIGHBOURS8){
				int p = pos + off;
				if (l.insideMap( p ) && !l.solid[p] && (l.passable[p] || l.pit[p]) && Actor.findChar( p ) == null) cells.add( p );
			}
			if (!rooted && !cells.isEmpty()){
				int old = pos;
				move( Random.element( cells ) );
				spend( TICK );
				return moveSprite( old, pos );
			}
			spend( TICK );
			return true;
		}
	}

	public static class Core extends Mob {

		{
			spriteClass = ForgeSprites.Core.class;
			HP = HT = 1;
			EXP = 0;
			alignment = Alignment.NEUTRAL;
			state = PASSIVE;
			flying = true;
			properties.add( Property.IMMOVABLE );
			properties.add( Property.INORGANIC );
		}

		@Override
		protected boolean act(){
			spend( TICK );
			return true;
		}

		@Override
		public boolean isInvulnerable( Class effect ){
			return true;
		}

		@Override
		public void damage( int n, Object source ){
		}

		@Override
		public boolean reset(){
			return true;
		}
	}
}
