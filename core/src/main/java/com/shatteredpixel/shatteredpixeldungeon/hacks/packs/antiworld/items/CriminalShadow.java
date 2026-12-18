/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The criminal's shadow: an immortal hazard of the trinket of the same name. No experience, no loot.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Random;

public class CriminalShadow extends Mob {

	{
		spriteClass = Sprite.class;
		HP = HT = 1;
		EXP = 0;
		maxLvl = 0;
		baseSpeed = .5f;
		alignment = Alignment.ENEMY;
		flying = true;
		state = WANDERING;
	}

	//the nearest visible creature, the hero or not; ties go to the oldest
	@Override
	protected Char chooseEnemy(){
		Char best = null;
		int distance = Integer.MAX_VALUE;
		if (fieldOfView == null) return null;
		for (Char ch : Actor.chars()){
			if (ch == this || !ch.isAlive() || ch.alignment == Alignment.NEUTRAL || ch.invisible > 0
					|| ch.pos < 0 || ch.pos >= fieldOfView.length || !fieldOfView[ch.pos]) continue;
			int d = Dungeon.level.distance( pos, ch.pos );
			if (d < distance || (d == distance && (best == null || ch.id() < best.id()))){
				best = ch;
				distance = d;
			}
		}
		return best;
	}

	@Override
	public int attackSkill( Char target ){
		return 12;
	}

	@Override
	public int defenseSkill( Char enemy ){
		return 0;
	}

	@Override
	public int damageRoll(){
		int n = CriminalShadowTrinket.minDamage( CriminalShadowTrinket.carriedLevel() );
		return Random.NormalIntRange( n, n * 2 );
	}

	@Override
	public boolean heroShouldInteract(){
		return false;
	}

	@Override
	public boolean isInvulnerable( Class effect ){
		return true;
	}

	@Override
	public boolean isImmune( Class effect ){
		return true;
	}

	//immortal by design
	@Override
	public void damage( int damage, Object source ){
	}

	@Override
	public void die( Object cause ){
	}

	public static class Sprite extends MobSprite {

		public Sprite(){
			super();
			texture( "sprites/packs/antiworld_items/criminal_shadow.png" );
			TextureFilm frames = new TextureFilm( texture, 16, 16 );
			idle = new Animation( 2, true );
			idle.frames( frames, 0 );
			run = new Animation( 6, true );
			run.frames( frames, 0, 1, 0, 2 );
			attack = new Animation( 12, false );
			attack.frames( frames, 0, 3, 0 );
			die = new Animation( 8, false );
			die.frames( frames, 0 );
			play( idle );
		}
	}
}
