/*
 * Shattered Lab, content pack "Magic Ling: Christmas".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * ChrisGift: a present on the run. It only flees, and fast. A hero's blows and arrows take 1 health, once a turn, and
 * every second one sends it to another place of the floor.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.christmas;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Bundle;

public class ChrisGift extends Mob {

	{
		spriteClass = Look.class;

		HP = HT = 5;
		defenseSkill = 0;
		baseSpeed = 3.5f;
		flying = true;

		EXP = 0;
		maxLvl = 4;

		FLEEING = new Running();
		HUNTING = FLEEING;
		state = FLEEING;
	}

	private int hits;
	private int lastTurn = -1;

	@Override
	protected boolean canAttack( Char enemy ){ return false; }

	@Override
	public void damage( int dmg, Object src ){
		if (!(src instanceof Hero)){
			immune();
			return;
		}
		hits++;
		int turn = (int) Math.floor( Actor.now() );
		if (turn == lastTurn) immune();
		else {
			lastTurn = turn;
			super.damage( Math.min( dmg, 1 ), src );
		}
		if (isAlive() && hits % 2 == 0){
			int cell = Dungeon.level.randomRespawnCell( this );
			if (cell != -1){
				ScrollOfTeleportation.appear( this, cell );
				target = -1;
				enemySeen = false;
				state = FLEEING;
			}
		}
	}

	private void immune(){
		if (sprite != null) sprite.showStatus( CharSprite.NEUTRAL, Messages.get( Char.class, "invulnerable" ) );
	}

	@Override
	public void die( Object cause ){
		super.die( cause );
		Dungeon.level.drop( new ChrisGiftItem(), pos ).sprite.drop();
	}

	private class Running extends Mob.Fleeing {
		//in a corner it looks for another way instead of turning against the hero
		@Override
		protected void nowhereToRun(){
			target = Dungeon.level.randomDestination( ChrisGift.this );
		}
	}

	private static final String HITS = "hits", LAST = "last_turn";

	@Override
	public void storeInBundle( Bundle b ){
		super.storeInBundle( b );
		b.put( HITS, hits );
		b.put( LAST, lastTurn );
	}

	@Override
	public void restoreFromBundle( Bundle b ){
		super.restoreFromBundle( b );
		hits = b.getInt( HITS );
		lastTurn = b.getInt( LAST );
	}

	public static class Look extends MobSprite {
		public Look(){
			texture( MagicLingChristmas.DIR + "chris_gift.png" );
			TextureFilm film = new TextureFilm( texture, 16, 16 );
			idle = new Animation( 6, true );
			idle.frames( film, 0, 1, 2, 3 );
			run = new Animation( 12, true );
			run.frames( film, 0, 1, 2, 3 );
			attack = new Animation( 8, false );
			attack.frames( film, 0, 1, 2, 3 );
			die = attack.clone();
			play( idle );
		}
	}
}
