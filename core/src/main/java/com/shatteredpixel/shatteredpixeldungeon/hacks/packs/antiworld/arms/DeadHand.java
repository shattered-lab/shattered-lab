/*
 * Shattered Lab, content pack "Antiworld: arms".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The dead hand: an ally summoned by the dead hands weapon (15 HP, 2-5 damage), up to three on a floor.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.arms;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Random;

public class DeadHand extends Mob {

	{
		HP = HT = 15;
		alignment = Alignment.ALLY;
		state = WANDERING;
		intelligentAlly = true;
		EXP = 0;
		lootChance = 0;
		defenseSkill = 8;
		spriteClass = Sprite.class;
	}

	@Override
	public int damageRoll(){
		return Random.NormalIntRange( 2, 5 );
	}

	@Override
	public int drRoll(){
		return super.drRoll() + Random.NormalIntRange( 0, 2 );
	}

	@Override
	public int attackSkill( Char target ){
		return 14;
	}

	@Override
	public boolean reset(){
		return true;
	}

	public static class Sprite extends MobSprite {

		public Sprite(){
			super();
			texture( "sprites/packs/antiworld_arms/dead_hand.png" );
			TextureFilm frames = new TextureFilm( texture, 16, 16 );
			idle = new Animation( 3, true );
			idle.frames( frames, 0, 1 );
			run = new Animation( 10, true );
			run.frames( frames, 0, 1, 2, 1 );
			attack = new Animation( 12, false );
			attack.frames( frames, 0, 3, 0 );
			die = new Animation( 8, false );
			die.frames( frames, 0, 4, 5 );
			play( idle );
		}
	}
}
