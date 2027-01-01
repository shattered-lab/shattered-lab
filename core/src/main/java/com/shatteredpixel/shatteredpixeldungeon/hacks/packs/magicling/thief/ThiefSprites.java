/*
 * Shattered Lab, content pack "Magic Ling: the nimble thief".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * ThiefSprites: the thief on the road and behind his counter.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.thief;

import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

public class ThiefSprites {

	private static final Integer[] IDLE = { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 2, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 4 };

	public static class Robber extends MobSprite {

		private final Animation surrender;

		public Robber(){
			texture( MagicLingThief.DIR + "nimble_thief.png" );
			TextureFilm film = new TextureFilm( texture, 18, 16 );
			idle = new Animation( 10, true );
			idle.frames( film, (Object[]) IDLE );
			run = new Animation( 24, true );
			run.frames( film, 5, 6, 7, 8, 9, 10, 11, 12, 13 );
			attack = new Animation( 20, false );
			attack.frames( film, 14, 15, 16, 17, 18 );
			die = new Animation( 10, false );
			die.frames( film, 19, 20 );
			surrender = new Animation( 10, true );
			surrender.frames( film, 19, 19, 19, 19, 19, 19, 19, 19, 19, 19, 20, 19, 19, 19, 19, 19, 19, 19, 19, 19, 19, 20, 19, 20 );
			play( idle );
		}

		public void surrender(){
			if (curAnim != surrender) play( surrender );
		}

		//once he has given up he stays on his knees
		@Override
		public void idle(){
			if (ch instanceof NimbleThief && ((NimbleThief) ch).surrendered()) surrender();
			else super.idle();
		}
	}

	public static class Keeper extends MobSprite {
		public Keeper(){
			texture( MagicLingThief.DIR + "nimble_thief_npc.png" );
			TextureFilm film = new TextureFilm( texture, 14, 16 );
			idle = new Animation( 10, true );
			idle.frames( film, (Object[]) IDLE );
			run = idle.clone();
			attack = new Animation( 10, false );
			attack.frames( film, 0 );
			die = attack.clone();
			play( idle );
		}
	}
}
