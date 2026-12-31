/*
 * Shattered Lab
 * Optional post effects for the game scene, each with its own switch and all off by default:
 * dynamic light (off, partial, full), glow, water reflections, screen effects and colour saturation.
 *
 * Based on the lighting and post processing in Forged Pixel Dungeon (formerly Reforged Pixel Dungeon)
 * by DenySilver (GPLv3, https://github.com/DenySilver/forged-pixel-dungeon), reworked so that only
 * what is switched on is created, and any GL error turns the effects off instead of crashing the game.
 */

package com.watabou.noosa;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.GLVersion;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.watabou.glscripts.Script;
import com.watabou.glwrap.Blending;
import com.watabou.glwrap.Quad;

public class PostFx {

	//the switches, set from the settings at boot and when changed (configure)
	//lighting: 0 off, 1 partial (the hero, torches, candles), 2 full (also monsters, fire, magic)
	public static volatile int lighting = 0;
	public static volatile boolean glow = false;
	public static volatile boolean reflections = false;
	public static volatile boolean screenFx = false;
	//the player's colour saturation, 1 = as the game draws it
	public static volatile float colour = 1f;

	//set after an error: the effects stay off until a switch is changed again
	private static boolean failed = false;
	//frames in a row which failed. The first frames of a scene or after the background fail now and then on some
	//phones and the next ones are fine, so the effects only go off for good after a few
	private static int failures;
	private static final int MAX_FAILURES = 5;

	//frames drawn with the effects (the test stand checks it)
	public static int frames = 0;

	public static synchronized void configure( int lighting, boolean glow, boolean reflections, boolean screenFx, float colour ){
		PostFx.lighting = Math.max( 0, Math.min( 2, lighting ) );
		PostFx.glow = glow;
		PostFx.reflections = reflections;
		PostFx.screenFx = screenFx;
		PostFx.colour = colour;
		failed = false;
		failures = 0;
		if (!wanted()) release();
	}

	//the game scene has a light of its own (hacks/light), with its own glow and reflections:
	//light, glow and reflections of this class wait as long as that one works
	private static boolean ownLight = false;

	public static synchronized void ownLight( boolean value ){
		if (ownLight == value) return;
		ownLight = value;
		if (value && !wanted()) release();
	}

	private static boolean lights(){
		return lighting > 0 && !ownLight;
	}

	public static boolean glows(){
		return glow && !ownLight;
	}

	private static boolean reflects(){
		return reflections && !ownLight;
	}

	private static boolean wanted(){
		return lights() || glows() || reflects() || screenFx || Math.abs( colour - 1f ) > 0.001f;
	}

	//the last screen pass (glow, screen effects, saturation) is needed
	private static boolean finalPass(){
		return glows() || screenFx || Math.abs( colour - 1f ) > 0.001f;
	}

	public static boolean active(){
		return wanted() && !failed;
	}

	//water reflections are on and ready to draw (the water asks this every frame)
	public static boolean reflectionsReady(){
		return reflects() && !failed && reflection != null;
	}

	//screen effects, set by the game scene every frame while they are on
	public static float saturation = 1f;
	public static float tintR = 1f, tintG = 1f, tintB = 1f, tintAmount = 0f;
	public static float noise = 0f;
	public static float vignette = 0f, vignetteR = 0f;
	public static float chromatic = 0f;
	public static float distortion = 0f;
	public static float fisheye = 0f;
	public static float bloom = 1.5f;

	//short flashes, they fade out by themselves
	public static float starvingFlash = 0f;
	public static float teleportFlash = 0f;

	public static void triggerStarvingFlash(){
		starvingFlash = 0.85f;
	}

	public static void triggerTeleport(){
		teleportFlash = 0.16f;
	}

	public static void updateFlashes( float delta ){
		if (starvingFlash > 0f) starvingFlash = Math.max( 0f, starvingFlash - delta * 2f );
		if (teleportFlash > 0f) teleportFlash = Math.max( 0f, teleportFlash - delta * 0.18f );
	}

	// ------------------------------------------------------------------ GL objects

	private static final class RenderFailure extends IllegalStateException {
		final int code;
		RenderFailure(int code){
			super("Post-processing GL error " + code);
			this.code = code;
		}
	}

	private static FrameBuffer world, base, lightMap, reflection, bloomMask, ping, pong;
	private static ShaderProgram lightmapShader, thresholdShader, blurShader, finalShader;
	private static SpriteBatch batch;
	private static int builtW = -1, builtH = -1;
	private static String builtFor = "";
	//the GL context the framebuffers were made in: Android may take it away in the background
	private static GLVersion context;

	//the reflection texture for the water shader, null while reflections are off
	public static Texture reflectionTexture(){
		return reflectionsReady() ? reflection.getColorBufferTexture() : null;
	}

	//drops every GL object: on a resize, when both switches go off, and after an error
	public static synchronized void release(){
		boolean had = batch != null || world != null || lightmapShader != null;
		FrameBuffer[] all = { world, base, lightMap, reflection, bloomMask, ping, pong };
		//in another context their numbers belong to pictures of the game by now, deleting them would delete those
		boolean lost = context != Gdx.graphics.getGLVersion();
		//a new context is a new chance
		if (lost) {
			failed = false;
			failures = 0;
		}
		for (FrameBuffer f : all) {
			if (f != null && !lost) try { f.dispose(); } catch (Exception ignored) {}
		}
		world = base = lightMap = reflection = bloomMask = ping = pong = null;
		ShaderProgram[] progs = { lightmapShader, thresholdShader, blurShader, finalShader };
		for (ShaderProgram p : progs) {
			if (p != null) try { p.dispose(); } catch (Exception ignored) {}
		}
		lightmapShader = thresholdShader = blurShader = finalShader = null;
		if (batch != null) try { batch.dispose(); } catch (Exception ignored) {}
		batch = null;
		builtW = builtH = -1;
		builtFor = "";
		//disposing unbinds libGDX's buffers and program, and with them noosa's quad indices:
		//without these, the next normal frame draws from no index buffer and the GPU driver crashes
		if (had) {
			try { restoreNoosa(); } catch (Throwable ignored) {}
		}
	}

	private static FrameBuffer fbo( int w, int h ){
		FrameBuffer f = new FrameBuffer( Pixmap.Format.RGBA8888, Math.max( 1, w ), Math.max( 1, h ), false );
		//libGDX would make them again in a new context, but keeps the old texture numbers as well (1.14)
		FrameBuffer.clearAllFrameBuffers( Gdx.app );
		f.getColorBufferTexture().setFilter( Texture.TextureFilter.Linear, Texture.TextureFilter.Linear );
		f.getColorBufferTexture().setWrap( Texture.TextureWrap.ClampToEdge, Texture.TextureWrap.ClampToEdge );
		return f;
	}

	private static ShaderProgram shader( String frag ){
		ShaderProgram p = new ShaderProgram( Gdx.files.internal( "shaders/post.vert" ), Gdx.files.internal( "shaders/" + frag ) );
		if (!p.isCompiled()) {
			String log = p.getLog();
			p.dispose();
			throw new RuntimeException( "post effect shader " + frag + " failed: " + log );
		}
		return p;
	}

	//creates only what the switches need
	private static void build( int w, int h ){
		boolean lit = lights(), glow = glows(), reflections = reflects(), fin = finalPass();
		String want = (lit ? "L" : "") + (glow ? "G" : "") + (reflections ? "R" : "") + (fin ? "F" : "");
		if (w != builtW || h != builtH || !want.equals( builtFor )) {
			release();
			context = Gdx.graphics.getGLVersion();
			ShaderProgram.pedantic = false;
			batch = new SpriteBatch( 4 );
			batch.disableBlending();
			batch.getProjectionMatrix().setToOrtho2D( 0, 0, w, h );
			world = fbo( w, h );
			if (lit) {
				lightmapShader = shader( "lightmap.frag" );
				lightMap = fbo( w / 2, h / 2 );
				if (fin) base = fbo( w, h );
			}
			if (reflections) reflection = fbo( w / 2, h / 2 );
			if (glow) {
				thresholdShader = shader( "threshold.frag" );
				blurShader = shader( "blur.frag" );
				bloomMask = fbo( w / 2, h / 2 );
				ping = fbo( w / 2, h / 2 );
				pong = fbo( w / 2, h / 2 );
			}
			if (fin) finalShader = shader( "final.frag" );
			builtW = w;
			builtH = h;
			builtFor = want;
			//creating framebuffers binds their textures and buffers behind noosa's back
			restoreNoosa();
		}
	}

	// ------------------------------------------------------------------ drawing

	//noosa caches its program, camera and texture: forget them after libGDX drew something
	private static void restoreNoosa(){
		if (Gdx.gl30 != null) Gdx.gl30.glBindVertexArray( 0 );
		Gdx.gl.glBindBuffer( GL20.GL_ARRAY_BUFFER, 0 );
		Quad.bindIndices();
		Gdx.gl.glActiveTexture( GL20.GL_TEXTURE0 );
		com.watabou.glwrap.Texture.clear();
		Script.unuse();
		Blending.useDefault();
		resetCameras();
	}

	private static void resetCameras(){
		NoosaScript.get().resetCamera();
		NoosaScriptNoLighting.get().resetCamera();
		if (WaterScript.instance != null) WaterScript.instance.resetCamera();
		Script.unuse();
		Gdx.gl.glDisable( GL20.GL_SCISSOR_TEST );
	}

	private static void begin( FrameBuffer f, float r, float g, float b, float a ){
		f.begin();
		if (Gdx.gl.glCheckFramebufferStatus(GL20.GL_FRAMEBUFFER) != GL20.GL_FRAMEBUFFER_COMPLETE)
			throw new RenderFailure(GL20.GL_INVALID_FRAMEBUFFER_OPERATION);
		resetCameras();
		Gdx.gl.glClearColor( r, g, b, a );
		Gdx.gl.glClear( GL20.GL_COLOR_BUFFER_BIT );
	}

	private static void end( FrameBuffer f ){
		f.end();
		Gdx.gl.glClearColor( 0, 0, 0, 1 );
	}

	//draws a texture over the whole target through a shader (null: plain copy)
	private static void blit( Texture tex, ShaderProgram p, int w, int h ){
		batch.setShader( p );
		batch.begin();
		batch.draw( tex, 0, 0, w, h, 0, 0, 1, 1 );
		batch.end();
	}

	private static void blurUniforms( boolean horizontal, int w, int h ){
		float[] weights = { 0.05f, 0.09f, 0.12f, 0.15f, 0.18f, 0.15f, 0.12f, 0.09f, 0.05f };
		float[] offsets = new float[18];
		float texel = 2.5f / (horizontal ? w : h);
		for (int i = 0; i < 9; i++) {
			offsets[i*2]   = horizontal ? (i - 4) * texel : 0;
			offsets[i*2+1] = horizontal ? 0 : (i - 4) * texel;
		}
		blurShader.setUniform1fv( "u_weights", weights, 0, 9 );
		blurShader.setUniform2fv( "u_offsets", offsets, 0, 18 );
	}

	/**
	 * Draws the scene with the effects. Returns false (having drawn nothing) when the effects
	 * cannot run, so the caller draws the scene as usual.
	 */
	public static synchronized boolean render( Scene scene ){
		if (!active()) return false;
		int w = Gdx.graphics.getWidth(), h = Gdx.graphics.getHeight();
		if (w <= 0 || h <= 0) return false;

		try {
			scene.prepareWorld();
			//the light of the scene may have just started or ended
			if (!wanted()) return false;
			for (int i = 0; i < 8; i++) {
				int pending = Gdx.gl.glGetError();
				if (pending == GL20.GL_NO_ERROR) break;
				Gdx.app.error("PostFx", "GL error before post-processing: " + pending);
			}
			Gdx.gl.glActiveTexture(GL20.GL_TEXTURE0);
			build( w, h );

			boolean lit = lights(), glow = glows(), reflections = reflects(), fin = finalPass();

			//reflections first: the water in the world pass samples them
			if (reflections) {
				begin( reflection, 0, 0, 0, 0 );
				scene.drawReflections();
				end( reflection );
			}

			//the world, as the game draws it
			begin( world, 0, 0, 0, 1 );
			scene.drawWorld();
			end( world );

			if (lit) {
				begin( lightMap, 0.05f, 0.07f, 0.12f, 1f );
				Gdx.gl.glEnable( GL20.GL_BLEND );
				Gdx.gl.glBlendFunc( GL20.GL_ONE, GL20.GL_ONE );
				scene.drawLightSources();
				Blending.useDefault();
				end( lightMap );
			}

			if (glow) {
				begin( bloomMask, 0, 0, 0, 1 );
				scene.drawBloomObjects();
				end( bloomMask );
			}

			restoreNoosa();

			FrameBuffer src = world;
			if (lit) {
				//world times light, straight to the screen or into the base for the screen pass
				if (fin) begin( base, 0, 0, 0, 1 );
				else {
					Gdx.gl.glClearColor( 0, 0, 0, 1 );
					Gdx.gl.glClear( GL20.GL_COLOR_BUFFER_BIT );
				}
				lightMap.getColorBufferTexture().bind( 1 );
				Gdx.gl.glActiveTexture( GL20.GL_TEXTURE0 );
				batch.setShader( lightmapShader );
				batch.begin();
				lightmapShader.setUniformi( "u_lightmap", 1 );
				batch.draw( world.getColorBufferTexture(), 0, 0, w, h, 0, 0, 1, 1 );
				batch.end();
				if (fin) {
					end( base );
					src = base;
				}
			}

			if (glow) {
				//glow: the bright parts of glowing objects, blurred
				ping.begin();
				blit( bloomMask.getColorBufferTexture(), thresholdShader, w, h );
				ping.end();

				pong.begin();
				batch.setShader( blurShader );
				batch.begin();
				blurUniforms( true, w, h );
				batch.draw( ping.getColorBufferTexture(), 0, 0, w, h, 0, 0, 1, 1 );
				batch.end();
				pong.end();

				ping.begin();
				batch.setShader( blurShader );
				batch.begin();
				blurUniforms( false, w, h );
				batch.draw( pong.getColorBufferTexture(), 0, 0, w, h, 0, 0, 1, 1 );
				batch.end();
				ping.end();
			}

			if (fin) {
				//the screen pass: world (lit), glow, screen effects and saturation
				boolean fx = screenFx;
				Gdx.gl.glClearColor( 0, 0, 0, 1 );
				Gdx.gl.glClear( GL20.GL_COLOR_BUFFER_BIT );
				(glow ? ping : src).getColorBufferTexture().bind( 1 );
				Gdx.gl.glActiveTexture( GL20.GL_TEXTURE0 );
				batch.setShader( finalShader );
				batch.begin();
				finalShader.setUniformi( "u_bloom", 1 );
				finalShader.setUniformf( "u_bloomIntensity", glow ? bloom : 0f );
				finalShader.setUniformf( "u_fisheye", fx ? fisheye : 0f );
				finalShader.setUniformf( "u_distortion", fx ? distortion : 0f );
				//wrapped at a whole number of the waves' periods, so they never jump
				finalShader.setUniformf( "u_time", Game.timeTotal % 62.831853f );
				finalShader.setUniformf( "u_chromatic", fx ? chromatic + teleportFlash : 0f );
				finalShader.setUniformf( "u_saturation", colour * (fx ? saturation : 1f) );
				finalShader.setUniformf( "u_tint", tintR, tintG, tintB );
				finalShader.setUniformf( "u_tintAmount", fx ? tintAmount : 0f );
				finalShader.setUniformf( "u_noise", fx ? noise : 0f );
				finalShader.setUniformf( "u_seed", (float)(Math.random() * 100.0) );
				finalShader.setUniformf( "u_vignette", fx ? Math.max( vignette, starvingFlash ) : 0f );
				finalShader.setUniformf( "u_vignetteColor", vignette > 0f ? vignetteR : 0f, 0f, 0f );
				batch.draw( src.getColorBufferTexture(), 0, 0, w, h, 0, 0, 1, 1 );
				batch.end();
			} else if (!lit) {
				//only water reflections: the world as it is
				Gdx.gl.glClearColor( 0, 0, 0, 1 );
				Gdx.gl.glClear( GL20.GL_COLOR_BUFFER_BIT );
				blit( world.getColorBufferTexture(), null, w, h );
			}

			int error = Gdx.gl.glGetError();
			if (error != GL20.GL_NO_ERROR) throw new RenderFailure(error);
			failures = 0;
			restoreNoosa();
			scene.drawUI();
			Gdx.gl.glDisable( GL20.GL_SCISSOR_TEST );
			frames++;
			return true;

		} catch (Throwable t) {
			//never crash for an optional effect: turn the effects off and draw as usual
			int code = t instanceof RenderFailure ? ((RenderFailure)t).code : 0;
			boolean retry = ++failures < MAX_FAILURES && (code == GL20.GL_INVALID_OPERATION || code == GL20.GL_INVALID_VALUE
					|| code == GL20.GL_INVALID_FRAMEBUFFER_OPERATION);
			failed = true;
			try { FrameBuffer.unbind(); } catch (Throwable ignored) {}
			try { Gdx.gl.glViewport( 0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight() ); } catch (Throwable ignored) {}
			try { restoreNoosa(); } catch (Throwable ignored) {}
			release();
			if (retry) Gdx.app.error("PostFx", "Rebuilding post effects next frame", t);
			else Game.reportException( new RuntimeException( "post effects turned off after an error", t ) );
			Gdx.gl.glDisable(GL20.GL_SCISSOR_TEST);
			Gdx.gl.glColorMask(true, true, true, true);
			Gdx.gl.glDepthMask(true);
			Gdx.gl.glClearColor( 0, 0, 0, 1 );
			Gdx.gl.glClear( GL20.GL_COLOR_BUFFER_BIT );
			scene.draw();
			if (retry) {
				failed = false;
			}
			return true;
		}
	}
}
