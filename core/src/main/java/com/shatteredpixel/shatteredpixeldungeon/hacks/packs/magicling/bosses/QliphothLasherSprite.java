// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.watabou.noosa.TextureFilm;

public class QliphothLasherSprite extends MobSprite {

	public QliphothLasherSprite() {
		super();

		texture( "sprites/packs/magicling_bosses/crivus2lasher.png" );

		TextureFilm frames = new TextureFilm( texture, 24, 24 );

		idle = new Animation( 4, true );
		idle.frames( frames, 0);

		run = new Animation( 0, true );
		run.frames( frames, 0);

		attack = new Animation( 24, false );
		attack.frames( frames, 1, 2 );

		die = new Animation( 12, false );
		die.frames( frames, 3, 4, 5, 6 );

		zap = attack.clone();

		play( idle );
	}

	@Override
	public int blood() {
		return 0xFF88CC44;
	}

}
