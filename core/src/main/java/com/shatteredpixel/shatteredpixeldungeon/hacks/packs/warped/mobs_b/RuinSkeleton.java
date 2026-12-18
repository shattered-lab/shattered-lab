/*
 * Shattered Lab, content pack "Warped: monsters II".
 * RuinSkeleton: ported from Warped Pixel Dungeon (GabriWar, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Skeleton;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//a skeleton of the ruins: one of six colours
public class RuinSkeleton extends Skeleton {

	{
		spriteClass = BSprites.RuinSkeleton.class;
	}

	public int tint = Random.Int( 6 );

	@Override
	public CharSprite sprite() {
		return new BSprites.RuinSkeleton( tint );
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
