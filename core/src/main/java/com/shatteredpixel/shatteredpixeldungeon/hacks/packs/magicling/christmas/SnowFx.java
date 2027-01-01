/*
 * Shattered Lab, content pack "Magic Ling: Christmas".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * SnowFx: flakes, lights and ribbons around a beaten enemy (the fork's ChristmasBurst), the trail of an arrow
 * (SnowArrowTrail) and the snow under a floating hero (SnowStormTrail). Each bit is a square drawn by a small program;
 * a device that can't make the program shows small colored squares instead.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.christmas;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bzmdr.FxScript;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

public class SnowFx extends Image {

	public static final int FLASH = 0, FLAKE = 1, BELL = 2, RIBBON = 3, TRAIL = 4, STORM = 5;

	@SuppressWarnings("unchecked")
	private static final Class<? extends FxScript>[] SCRIPTS = new Class[]{
			SnowScript.Flash.class, SnowScript.Flake.class, SnowScript.Bell.class, SnowScript.Ribbon.class,
			SnowScript.TrailBit.class, SnowScript.Storm.class
	};
	//the squares shown without a program
	private static final int[] COLORS = { 0xFFF0C0, 0xF0F8FF, 0xFFE08A, 0xCC2030, 0xF0F8FF, 0xD8ECFF };
	private static final int PER_KIND = 12;

	private final int kind;
	private final float seed = Random.Float( 100f ), life;
	private final float[] params = new float[4];
	private final PointF way = new PointF();
	private float age, time, spin, fall, opaque = 1f;
	private boolean checked, plain;

	private SnowFx( int kind, float cx, float cy, float w, float h, float life ){
		super( TextureCache.createSolid( 0xFFFFFFFF ) );
		this.kind = kind;
		this.life = life;
		size( w, h );
		x = cx - w / 2f;
		y = cy - h / 2f;
	}

	private void size( float w, float h ){
		width = w;
		height = h;
		updateVertices();
		originToCenter();
	}

	/** PackFx: the middle of the beaten enemy. */
	public static void burst( float[] d ){
		if (d.length < 2) return;
		GameScene.effect( new SnowFx( FLASH, d[0], d[1], 40, 40, .3f ) );
		for (int i = 0; i < PER_KIND; i++){
			SnowFx flake = bit( FLAKE, d, Random.Float( 10, 14 ), 0, 1f, 1.4f, 40, 140, 2, 60 );
			SnowFx bell = bit( BELL, d, Random.Float( 8, 12 ), 0, .9f, 1.3f, 80, 220, 3, -15 );
			SnowFx ribbon = bit( RIBBON, d, Random.Float( 13, 18 ), Random.Float( 6, 9 ), 1f, 1.4f, 120, 300, 8, 260 );
			GameScene.effect( flake );
			GameScene.effect( bell );
			GameScene.effect( ribbon );
		}
	}

	private static SnowFx bit( int kind, float[] at, float w, float h, float lifeMin, float lifeMax, float slow, float fast, float spin, float fall ){
		SnowFx f = new SnowFx( kind, at[0], at[1], w, h == 0 ? w : h, Random.Float( lifeMin, lifeMax ) );
		float a = Random.Float( PointF.PI2 ), v = Random.Float( slow, fast );
		f.way.set( (float) Math.cos( a ) * v, (float) Math.sin( a ) * v - Random.Float( 20, 60 ) );
		f.spin = Random.Float( -spin, spin );
		f.fall = fall;
		f.angle = Random.Float( 360f );
		return f;
	}

	/** One bit of the snow under a floating hero; x, y: the middle of the feet. */
	static SnowFx storm( float x, float y ){
		return new SnowFx( STORM, x + Random.Float( -4, 4 ), y, 18, 8, Random.Float( .55f, .8f ) );
	}

	@Override
	public void update(){
		super.update();
		if (!checked){
			checked = true;
			plain = FxScript.ready( SCRIPTS[kind] ) == null;
			if (plain){
				float cx = x + width / 2f, cy = y + height / 2f;
				if (kind == RIBBON) size( 3, 1 );
				else size( 1.5f, 1.5f );
				x = cx - width / 2f;
				y = cy - height / 2f;
				hardlight( COLORS[kind] );
			}
		}
		float dt = Math.min( Game.elapsed, 0.1f );
		age += dt;
		time += dt;
		if (age >= life){
			killAndErase();
			return;
		}
		float t = age / life;
		switch (kind){
			case FLASH: scale.set( .6f + 1.3f * t ); break;
			case TRAIL:
				y += dt * 2.5f;
				scale.set( 1f - .35f * t );
				break;
			case STORM: break;
			default:
				way.x *= .99f;
				way.y += fall * dt;
				x += way.x * dt;
				y += way.y * dt;
				angle += spin * dt;
		}
		//the snow fades by its program alone
		alpha( kind == STORM && !plain ? 1f : opaque * (1f - t) );
	}

	@Override
	public void draw(){
		if (!checked || plain && kind == FLASH) return;
		if (kind == FLASH) Blending.setLightMode();
		super.draw();
		if (kind == FLASH) Blending.setNormalMode();
	}

	@Override
	protected NoosaScript script(){
		FxScript s = plain ? null : FxScript.ready( SCRIPTS[kind] );
		if (s == null) return super.script();
		params[0] = seed;
		params[1] = (float) Math.toRadians( angle );
		params[2] = Math.max( 0f, 1f - age / life );
		s.set( time, age / life, width, height, 16, params, 0, null, null );
		return s;
	}

	/** SpiritBow.SpiritArrow.emitter */
	public static class Trail extends Emitter {

		public Trail(){
			pos( 5, 5 );
			fillTarget = false;
			pour( BITS, .032f );
		}

		private static final Factory BITS = new Factory() {
			@Override
			public void emit( Emitter e, int index, float x, float y ){
				SnowFx f = new SnowFx( TRAIL, x, y, 14, 14, .32f );
				PointF v = e.target() == null ? new PointF() : e.target().speed;
				f.angle = (float) Math.toDegrees( Math.atan2( v.y, v.x ) ) + Random.Float( -5, 5 );
				f.time = Random.Float( 10f );
				f.opaque = .65f;
				e.add( f );
			}
			@Override
			public boolean lightMode(){ return true; }
		};
	}

	static void under( Group parent, float x, float y ){
		parent.add( storm( x, y ) );
	}
}
