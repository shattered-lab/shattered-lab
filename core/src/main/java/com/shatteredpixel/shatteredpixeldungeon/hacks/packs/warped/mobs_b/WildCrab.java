/*
 * Shattered Lab, content pack "Warped: monsters II".
 * WildCrab: ported from Warped Pixel Dungeon (GabriWar, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Crab;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//a crab of one of six colours
public class WildCrab extends Crab {

	{
		spriteClass = BSprites.WildCrab.class;
	}

	public int tint = Random.Int( 6 );

	@Override
	public CharSprite sprite() {
		return new BSprites.WildCrab( tint );
	}

	private static final String TINT = "tint";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( TINT, tint );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		tint = bundle.getInt( TINT );
	}
}
