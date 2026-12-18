// From Warped Pixel Dungeon by GabriWar (GPLv3), based on Remixed Dungeon by NYRDS.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.spider;

import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

//frames taken from Remixed PD's spritesDesc/SpiderQueen.json
public class SpiderQueenSprite extends MobSprite {

	public SpiderQueenSprite() {
		super();

		texture( WarpedSpider.DIR + "rm_spider_queen.png" );
		TextureFilm frames = new TextureFilm( texture, 16, 16 );

		idle = new Animation( 2, true );
		idle.frames( frames, 0, 1, 2 );
		run = new Animation( 12, true );
		run.frames( frames, 3, 4, 5, 6 );
		attack = new Animation( 10, false );
		attack.frames( frames, 0, 7, 8, 9 );
		die = new Animation( 10, false );
		die.frames( frames, 0, 10, 11, 12, 13 );

		play( idle );
	}
}
