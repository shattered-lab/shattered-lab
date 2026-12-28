/*
 * Shattered Lab, content pack "Antiworld: bonus floors".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * BonusMobs: the monsters of the two bonus floors, on the shared base of the fork's "hard" monsters
 * (HardMob, from the Antiworld monsters pack).
 * Settling Tanks: the drowned rat (leaves stench), the snail (neutral, a harmful trail; in the fork's hard
 * difficulty the slimy snail with a caustic trail), the gnoll skeleton (corrosive gas every 4 turns) and
 * the sewage slime (emotional damage).
 * Pulsating Place: the leukocyte (white clouds that hurt and mark), the phagocyte (neutral until the hero
 * is marked), the red blood cell (slow), the ATP molecule (weakness, vulnerability or a mark on each hit)
 * and the virus (poisons everyone next to it and attacks anyone).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.StenchGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mobs.HardMob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public final class BonusMobs {

	private BonusMobs(){}

	//HardMobs.Neutral: wanders, never fights back, ignores alarms
	public abstract static class Neutral extends HardMob {

		{
			alignment = Alignment.NEUTRAL;
			state = PASSIVE;
		}

		@Override
		protected boolean act(){
			return wander();
		}

		@Override
		public void damage( int dmg, Object src ){
			super.damage( dmg, src );
			if (isAlive()){
				alignment = Alignment.NEUTRAL;
				state = PASSIVE;
			}
		}

		@Override
		public void aggro( Char ch ){
		}

		@Override
		public void beckon( int cell ){
		}

		@Override
		public int damageRoll(){
			return 0;
		}
	}

	public static class DrownedRat extends HardMob {

		{
			spriteClass = BonusMobSprite.DrownedRat.class;
			stats( 22, 3, 7, 13, 6, 2, 4, 10 );
		}

		@Override
		public void move( int step, boolean travelling ){
			int old = pos;
			super.move( step, travelling );
			if (travelling && old != pos && Random.Int( 4 ) == 0) GameScene.add( Blob.seed( old, 8, StenchGas.class ) );
		}
	}

	//HardMobs.Snail, with the bonus floor's own sprite
	public static class Snail extends Neutral {

		{
			spriteClass = BonusMobSprite.Snail.class;
			stats( 14, 0, 0, 0, 2, 1, 0, 5 );
			baseSpeed = .5f;
		}

		@Override
		public void move( int step, boolean travelling ){
			int from = pos;
			super.move( step, travelling );
			if (pos != from && travelling) GameScene.add( Blob.seed( from, BonusRules.TRAIL_TURNS, BonusBlobs.SnailTrail.class ) );
		}
	}

	public static class SlimySnail extends Neutral {

		{
			spriteClass = BonusMobSprite.SlimySnail.class;
			stats( 24, 0, 0, 0, 3, 2, 0, 10 );
			baseSpeed = .5f;
		}

		@Override
		public void move( int step, boolean travelling ){
			int old = pos;
			super.move( step, travelling );
			if (travelling && pos != old) GameScene.add( Blob.seed( old, 3, BonusBlobs.Slime.class ) );
		}
	}

	public static class GnollSkeleton extends HardMob {

		{
			spriteClass = BonusMobSprite.GnollSkeleton.class;
			stats( 28, 4, 8, 14, 7, 3, 5, 10 );
			properties.add( Property.UNDEAD );
		}

		//every 4th turn a puff of corrosive gas on the neighbouring cell farthest from the hero
		@Override
		protected boolean act(){
			if (paralysed == 0 && ++turns % 4 == 0){
				int best = -1, d = -1;
				Level l = Dungeon.level;
				for (int off : PathFinder.NEIGHBOURS8){
					int c = pos + off;
					if (l.insideMap( c ) && l.passable[c] && l.distance( c, Dungeon.hero().pos ) > d){
						d = l.distance( c, Dungeon.hero().pos );
						best = c;
					}
				}
				if (best >= 0) GameScene.add( Blob.seed( best, 8, CorrosiveGas.class ).setStrength( 2 ) );
			}
			return super.act();
		}
	}

	public static class SewageSlime extends HardMob {

		{
			spriteClass = BonusMobSprite.SewageSlime.class;
			stats( 24, 3, 7, 12, 5, 2, 4, 10 );
		}

		@Override
		public int attackProc( Char ch, int damage ){
			if (Party.isHero(ch) && Random.Int( BonusRules.MORAL_HIT_DENOMINATOR ) == 0){
				Buff.affect( ch, BonusBuffs.EmotionalDamage.class ).addStack();
			}
			return super.attackProc( ch, damage );
		}
	}

	public static class Leukocyte extends HardMob {

		{
			spriteClass = BonusMobSprite.Leukocyte.class;
			stats( 76, 10, 19, 27, 18, 5, 12, 28 );
		}

		//every 4th turn, if it sees the hero, a white cloud on the hero
		@Override
		protected boolean act(){
			if (paralysed == 0 && ++turns % 4 == 0 && seesHero()){
				GameScene.add( Blob.seed( Dungeon.hero().pos, 20, BonusBlobs.WhiteCloud.class ) );
			}
			return super.act();
		}
	}

	public static class Phagocyte extends HardMob {

		{
			spriteClass = BonusMobSprite.Phagocyte.class;
			stats( 95, 17, 28, 30, 18, 8, 14, 28 );
			alignment = Alignment.NEUTRAL;
			state = PASSIVE;
		}

		private static boolean marked(){
			return Dungeon.hero() != null && Dungeon.hero().buff( BonusBuffs.Marked.class ) != null;
		}

		@Override
		protected boolean act(){
			if (!marked()){
				alignment = Alignment.NEUTRAL;
				state = PASSIVE;
				return wander();
			}
			alignment = Alignment.ENEMY;
			state = HUNTING;
			recentlyAttackedBy.clear();
			return super.act();
		}

		@Override
		protected Char chooseEnemy(){
			return marked() ? Dungeon.hero() : null;
		}

		@Override
		public void aggro( Char ch ){
			if (marked()) super.aggro( ch );
		}

		@Override
		public void beckon( int cell ){
			if (marked()) super.beckon( cell );
		}
	}

	public static class RedCell extends HardMob {

		{
			spriteClass = BonusMobSprite.RedCell.class;
			stats( 85, 13, 24, 27, 17, 6, 11, 28 );
			baseSpeed = .65f;
		}

		//a sealed bubble in one of four kills in the Pulsating Place
		@Override
		public void rollToDropLoot(){
			super.rollToDropLoot();
			if (Dungeon.level instanceof PulsatingPlaceLevel && Random.Int( 4 ) == 0) drop( new SealedBubble() );
		}
	}

	public static class ATP extends HardMob {

		{
			spriteClass = BonusMobSprite.ATP.class;
			stats( 32, 4, 9, 27, 18, 2, 8, 28 );
		}

		@Override
		public int attackProc( Char c, int damage ){
			switch (Random.Int( 5 )){
				case 0:
					Buff.affect( c, Weakness.class, 5f );
					break;
				case 1:
					Buff.affect( c, Vulnerable.class, 5f );
					break;
				default:
					Buff.affect( c, BonusBuffs.Marked.class, 8f );
			}
			return super.attackProc( c, damage );
		}
	}

	public static class Virus extends HardMob {

		{
			spriteClass = BonusMobSprite.Virus.class;
			stats( 65, 12, 23, 29, 21, 4, 12, 28 );
			state = WANDERING;
		}

		//poisons everyone next to it, every turn
		@Override
		protected boolean act(){
			if (paralysed == 0){
				for (Char c : Actor.chars()){
					if (c != this && c.isAlive() && Dungeon.level.distance( pos, c.pos ) <= 1) Buff.affect( c, Poison.class ).set( 3f );
				}
			}
			return super.act();
		}

		//the nearest creature it can see, of any side
		@Override
		protected Char chooseEnemy(){
			Char best = null;
			int dist = Integer.MAX_VALUE;
			for (Char c : Actor.chars()){
				if (c != this && c.isAlive() && c.invisible <= 0 && fieldOfView[c.pos]){
					int d = Dungeon.level.distance( pos, c.pos );
					if (d < dist){
						dist = d;
						best = c;
					}
				}
			}
			return best;
		}
	}
}
