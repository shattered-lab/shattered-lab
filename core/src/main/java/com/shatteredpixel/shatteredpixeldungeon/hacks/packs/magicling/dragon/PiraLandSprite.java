/* Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon;

import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

public class PiraLandSprite extends MobSprite {
	public PiraLandSprite() {
		super();

		texture( MagicLingDragon.DIR+"piranha_land.png" );

		TextureFilm frames = new TextureFilm( texture, 16, 16 );

		idle = new Animation( 3, true );
		idle.frames( frames, 0, 1, 2, 3 );

		run = new Animation( 9, true );
		run.frames( frames, 4, 5, 6 );

		attack = new Animation( 12, false );
		attack.frames( frames, 7, 8, 0 );

		die = new Animation( 12, false );
		die.frames( frames, 9, 10, 11 );

		play( idle );
	}
}
