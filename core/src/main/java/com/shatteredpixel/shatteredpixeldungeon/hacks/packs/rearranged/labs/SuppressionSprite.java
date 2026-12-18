// From Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged and Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.labs;

import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

public class SuppressionSprite extends MobSprite {

	public SuppressionSprite() {
		super();

		texture( RearrangedLabs.DIR + "suppression.png");

		TextureFilm frames = new TextureFilm( texture, 12, 15 );

		idle = new Animation( 1, true );
		idle.frames( frames, 0, 0, 0, 1, 0, 0, 1, 1 );

		run = new Animation( 20, true );
		run.frames( frames, 2, 3, 4, 5, 6, 7 );

		attack = new Animation( 15, false );
		attack.frames( frames, 8, 9, 10, 0 );

		zap = attack.clone();

		die = new Animation( 20, false );
		die.frames( frames, 11, 12, 13, 14, 15, 14);

		play( idle );
	}
}
