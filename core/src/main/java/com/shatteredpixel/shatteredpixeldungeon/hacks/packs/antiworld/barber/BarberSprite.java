/*
 * Shattered Lab, content pack "Antiworld: Barber Catacombs".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * BarberSprite: the Barber (the fork's BarberSprite, 18 frames of 20x20): chained 0-1 while he waits, his chains
 * breaking 2, free 3-4, running 5-10, striking 11-13, throwing 14-15, hurt 16, dead 17. While invisible he is not
 * seen at all. BarberSprite.Knife: the thrown knife (the fork's BarberKnifeEffect), only a picture: it spins once
 * as it flies to the end of its line in 0.3 seconds.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.barber;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.PointF;

public class BarberSprite extends MobSprite {

	private final Animation chained, free, broken, throwing, hurt;

	public BarberSprite(){
		super();
		texture( Catacombs.SPRITES + "barber.png" );
		TextureFilm f = new TextureFilm( texture, 20, 20 );
		chained = new Animation( 2, true );
		chained.frames( f, 0, 1 );
		broken = new Animation( 8, false );
		broken.frames( f, 2 );
		free = new Animation( 3, true );
		free.frames( f, 3, 4 );
		idle = chained;
		run = new Animation( 10, true );
		run.frames( f, 5, 6, 7, 8, 9, 10 );
		attack = new Animation( 10, false );
		attack.frames( f, 11, 12, 13 );
		throwing = new Animation( 8, false );
		throwing.frames( f, 14, 15 );
		hurt = new Animation( 8, false );
		hurt.frames( f, 16 );
		die = new Animation( 8, false );
		die.frames( f, 17 );
		play( idle );
	}

	@Override
	public void link( Char ch ){
		super.link( ch );
		idle = ch instanceof BarberBoss && ((BarberBoss) ch).started() ? free : chained;
		play( idle );
	}

	//BarberBoss.start: the chains break
	public void release(){
		idle = free;
		play( broken );
	}

	@Override
	public void flash(){
		super.flash();
		if (ch instanceof BarberBoss && ((BarberBoss) ch).started() && curAnim == idle) play( hurt );
	}

	public void throwKnife( int target ){
		turnTo( ch.pos, target );
		play( throwing );
	}

	@Override
	public void update(){
		super.update();
		if (ch instanceof BarberBoss && ch.isAlive()) alpha( ch.invisible > 0 ? 0f : 1f );
	}

	@Override
	public void onComplete( Animation a ){
		super.onComplete( a );
		if (a == broken || a == throwing || a == hurt) idle();
	}

	//the knife's flight, where the hero can see either end of it
	public static void knife( int from, int to ){
		if (Dungeon.level != null && (Dungeon.level.heroFOV[from] || Dungeon.level.heroFOV[to])) GameScene.effect( new Knife( from, to ) );
	}

	public static class Knife extends Image {

		private final PointF from, to;
		private float elapsed;

		public Knife( int start, int end ){
			super( Catacombs.SPRITES + "barber_knife.png" );
			from = DungeonTilemap.tileCenterToWorld( start );
			to = DungeonTilemap.tileCenterToWorld( end );
			origin.set( 8, 8 );
			x = from.x - 8;
			y = from.y - 8;
		}

		@Override
		public void update(){
			super.update();
			elapsed += Game.elapsed;
			float t = Math.min( 1, elapsed / .30f );
			x = from.x + (to.x - from.x) * t - 8;
			y = from.y + (to.y - from.y) * t - 8;
			angle = t * 360;
			if (t >= 1) killAndErase();
		}
	}
}
