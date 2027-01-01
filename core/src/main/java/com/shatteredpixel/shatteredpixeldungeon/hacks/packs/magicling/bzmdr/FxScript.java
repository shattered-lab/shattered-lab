/*
 * Shattered Lab, content pack "Magic Ling: BZMDR".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * FxScript: the small programs for the graphics chip that draw the effects of this fight (assets/shaders/bzmdr).
 * Changes from the fork: it had one program of a thousand lines with a switch over 25 effects, too long for the chips
 * of simple phones to run at a good speed. Each effect is a program of its own here, in plain GLES 2.0, and made only
 * when it is first needed. If a phone refuses one, the effect is shown with ordinary particles instead (BzmdrFx).
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bzmdr;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Files;
import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.Game;
import com.watabou.noosa.NoosaScript;

import java.util.HashSet;

public abstract class FxScript extends NoosaScript {

	private final Uniform uTime = uniform( "uTime" ), uProgress = uniform( "uProgress" ), uSize = uniform( "uSize" ),
			uCell = uniform( "uCell" ), uParams = uniform( "uParams" ), uAim = uniform( "uAim" ),
			uColors = uniform( "uColors" ), uColors2 = uniform( "uColors2" ),
			uRays = uniform( "uRays" ), uRayLens = uniform( "uRayLens" );

	//programs that this device can't make
	private static final HashSet<Class<?>> refused = new HashSet<>();

	/** The program, ready to draw with, or null if this device can't make it. */
	public static FxScript ready( Class<? extends FxScript> type ){
		if (refused.contains( type )) return null;
		try {
			FxScript s = Script.use( type );
			if (s == null) throw new Exception( "no program " + type.getSimpleName() );
			s.resetCamera();
			return s;
		} catch (Throwable t) { //a program that doesn't compile is an Error
			refused.add( type );
			Script.unuse();
			Game.reportException( t );
			return null;
		}
	}

	protected abstract String file();

	protected String dir(){ return "shaders/bzmdr/"; }

	@Override
	protected String shader(){
		return
			"uniform mat4 uCamera;\n" +
			"uniform mat4 uModel;\n" +
			"attribute vec4 aXYZW;\n" +
			"attribute vec2 aUV;\n" +
			"varying vec2 vUV;\n" +
			"varying vec2 vXY;\n" +
			"void main() {\n" +
			"  gl_Position = uCamera * uModel * aXYZW;\n" +
			"  vUV = aUV;\n" +
			"  vXY = aXYZW.xy;\n" +
			"}\n" +
			"//\n" +
			"#ifdef GL_ES\n" +
			"  #ifdef GL_FRAGMENT_PRECISION_HIGH\n" +
			"    precision highp float;\n" +
			"  #else\n" +
			"    precision mediump float;\n" +
			"  #endif\n" +
			"#endif\n" +
			"varying vec2 vUV;\n" +
			"varying vec2 vXY;\n" +
			"uniform sampler2D uTex;\n" +
			"uniform vec4 uColorM;\n" +
			"uniform vec4 uColorA;\n" +
			Gdx.files.getFileHandle( dir() + file() + ".frag", Files.FileType.Internal ).readString( "UTF-8" ).replace( "\r", "" ) +
			"\nvoid main() {\n" +
			"  gl_FragColor = effect( vUV, vXY ) * uColorM + uColorA;\n" +
			"}\n";
	}

	public void set( float time, float progress, float w, float h, float cell, float[] p, float aim, float[] rays, float[] lens ){
		uTime.value1f( time );
		uProgress.value1f( progress );
		uSize.value2f( w, h );
		uCell.value1f( cell );
		uParams.value4f( p[0], p[1], p[2], p[3] );
		uAim.value1f( aim );
		uColors.value4f( 0x9B / 255f, 0x6B / 255f, 1f, 1f );
		uColors2.value4f( 0xD9 / 255f, 0xC2 / 255f, 1f, 1f );
		uRays.value4f( at( rays, 0 ), at( rays, 1 ), at( rays, 2 ), at( rays, 3 ) );
		uRayLens.value4f( at( lens, 0 ), at( lens, 1 ), at( lens, 2 ), at( lens, 3 ) );
	}

	private static float at( float[] a, int i ){
		return a != null && i < a.length ? a[i] : 0f;
	}

	public static class Ring extends FxScript { protected String file(){ return "ring"; } }
	public static class SwordQi extends FxScript { protected String file(){ return "sword_qi"; } }
	public static class SlashImpact extends FxScript { protected String file(){ return "slash_impact"; } }
	public static class RiftCross extends FxScript { protected String file(){ return "rift_cross"; } }
	public static class IntroSlam extends FxScript { protected String file(){ return "intro_slam"; } }
	public static class Patrol extends FxScript { protected String file(){ return "patrol"; } }
	public static class QiBurst extends FxScript { protected String file(){ return "qi_burst"; } }
	public static class MeteorFall extends FxScript { protected String file(){ return "meteor_fall"; } }
	public static class MeteorImpact extends FxScript { protected String file(){ return "meteor_impact"; } }
	public static class StarVolley extends FxScript { protected String file(){ return "star_volley"; } }
	public static class Aftershock extends FxScript { protected String file(){ return "aftershock"; } }
	public static class FinalJudgment extends FxScript { protected String file(){ return "final_judgment"; } }
	public static class FinalStrike extends FxScript { protected String file(){ return "final_strike"; } }
	public static class Doomsday extends FxScript { protected String file(){ return "doomsday"; } }
	public static class DoomsdayCharge extends FxScript { protected String file(){ return "doomsday_charge"; } }
	public static class GiftBlast extends FxScript { protected String file(){ return "gift_blast"; } }
	public static class Clock extends FxScript { protected String file(){ return "clock"; } }
	public static class Huangquan extends FxScript { protected String file(){ return "huangquan"; } }
	public static class Glitch extends FxScript { protected String file(){ return "glitch"; } }
	public static class Intro extends FxScript { protected String file(){ return "intro"; } }
	public static class Transition extends FxScript { protected String file(){ return "transition"; } }
}
