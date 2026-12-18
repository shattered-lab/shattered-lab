/*
 * Shattered Lab, content pack "Antiworld: monsters".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * FlamingAssassin (HardMobs.FlamingAssassin): shoots from up to 7 cells away; every hit sets fire to the
 * 3x3 square around the target.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.PathFinder;

public class FlamingAssassin extends HardMob {

	public static final int RANGE = 7;

	{
		spriteClass = AntiMobSprites.FlamingAssassin.class;
		stats( 66, 11, 20, 28, 20, 5, 10, 24 );
	}

	@Override
	protected boolean canAttack( Char enemy ){
		return super.canAttack( enemy ) || ray( enemy, RANGE );
	}

	@Override
	public int attackProc( Char enemy, int damage ){
		Level l = Dungeon.level;
		for (int o : PathFinder.NEIGHBOURS9){
			int p = enemy.pos + o;
			if (l.insideMap( p ) && !l.solid[p]) GameScene.add( Blob.seed( p, 3, Fire.class ) );
		}
		return super.attackProc( enemy, damage );
	}
}
