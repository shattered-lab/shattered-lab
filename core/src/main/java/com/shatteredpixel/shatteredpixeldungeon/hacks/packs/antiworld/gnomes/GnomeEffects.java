/*
 * Shattered Lab, content pack "Antiworld: Gnome Mines".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * GnomeEffects: the beam of light or disintegration, one straight piece of a traced beam that fades in 0.65 s
 * (the fork's GnomeRay), and the keykeeper's exploding rock flying in an arc to its target in 0.35 s (the fork's
 * RockerRock). Both only show; the damage is done by the actors.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.gnomes;

import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;

public final class GnomeEffects {

	private GnomeEffects(){}

	public static final class Ray extends Image {

		private static final float TIME = .65f;
		private float remaining = TIME;

		public Ray( PointF s, PointF e, boolean dis ){
			super( GnomeSprites.DIR + (dis ? "disintegration_ray.png" : "light_ray.png") );
			origin.set( 0, height / 2 );
			x = s.x;
			y = s.y - origin.y;
			float dx = e.x - s.x, dy = e.y - s.y;
			angle = (float) Math.toDegrees( Math.atan2( dy, dx ) );
			scale.x = (float) Math.hypot( dx, dy ) / width;
		}

		@Override
		public void update(){
			super.update();
			remaining -= Game.elapsed;
			if (remaining <= 0) killAndErase();
			else alpha( remaining / TIME );
		}
	}

	public static final class Rock extends Image {

		private final PointF start, end;
		private float time;

		public Rock( int from, int to ){
			super( GnomeSprites.DIR + "exploding_rock.png" );
			start = DungeonTilemap.tileCenterToWorld( from );
			end = DungeonTilemap.tileCenterToWorld( to );
			originToCenter();
			x = start.x - width / 2;
			y = start.y - height / 2;
		}

		@Override
		public void update(){
			super.update();
			time += Game.elapsed;
			float p = Math.min( 1, time / .35f );
			x = start.x + (end.x - start.x) * p - width / 2;
			y = start.y + (end.y - start.y) * p - height / 2 - 12f * 4 * p * (1 - p);
			angle = 360 * p;
			if (p >= 1) killAndErase();
		}
	}
}
