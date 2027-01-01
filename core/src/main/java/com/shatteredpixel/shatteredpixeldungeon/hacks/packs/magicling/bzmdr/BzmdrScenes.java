/*
 * Shattered Lab, content pack "Magic Ling: BZMDR".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * BzmdrScenes: how BZMDR appears (the fork's BzmdrIntroFx, BzmdrSpaceSlashFx) and how he takes his second form
 * (BzmdrPhaseTwoFx). The boss starts a scene in his own turn and the turn ends with the scene, so nobody acts
 * meanwhile, alone or in a shared game; the other devices of a shared game show the same scene.
 * Changes from the fork: the fork locked the hero with a flag of its own; the cuts through space are turned pictures
 * instead of a program over the whole screen with 14 rounds for each pixel; the screen shakes where the fork
 * wobbled the zoom of the camera; without its programs a scene keeps its dark veil, name and figures.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bzmdr;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackFx;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;

public final class BzmdrScenes {

	private BzmdrScenes(){}

	static final String TITLE = "sprites/packs/magicling_bzmdr/title.png";
	static final String BAR = "sprites/packs/magicling_bzmdr/bar.png";

	/** Shows a scene; done is called once, whatever happens to the scene. */
	static void play( BZMDR boss, boolean second, Runnable done ){
		PackFx.send( PackFx.BZMDR_SCENE, boss.id(), second ? 1 : 0 );
		Game.runOnRenderThread( () -> start( boss.sprite, second, done ) );
	}

	public static void remote( float[] data ){
		if (data.length < 2) return;
		Actor a = Actor.findById( (int) data[0] );
		if (a instanceof BZMDR) start( ((BZMDR) a).sprite, data[1] > 0, null );
	}

	private static Show running;

	/** How far the scene on the screen is, in seconds; 0 without one. */
	public static float time(){
		return running == null || running.finished ? 0 : running.time;
	}

	private static void start( CharSprite sprite, boolean second, Runnable done ){
		Show show = null;
		try {
			if (Game.scene() instanceof GameScene && sprite != null && sprite.parent != null && PixelScene.uiCamera != null){
				show = second ? new Second( sprite, done ) : new First( sprite, done );
				Game.scene().add( show );
				Game.scene().bringToFront( show );
				running = show;
				return;
			}
		} catch (Exception e) {
			Game.reportException( e );
		}
		if (show != null) show.finish();
		else if (done != null) done.run();
	}

	static float smooth( float from, float to, float x ){
		float t = Math.max( 0, Math.min( 1, (x - from) / (to - from) ) );
		return t * t * (3 - 2 * t);
	}

	private static abstract class Show extends Group {

		final CharSprite boss;
		final PointF focus;
		final float baseY, w, h;
		private final float length;
		private final Runnable done;
		private boolean finished;
		float time;

		Show( CharSprite boss, float length, Runnable done ){
			this.boss = boss;
			this.length = length;
			this.done = done;
			focus = boss.center();
			baseY = boss.y;
			camera = PixelScene.uiCamera;
			w = camera.width;
			h = camera.height;
		}

		@Override
		public void update(){
			super.update();
			time += Math.min( Game.elapsed, 0.1f );
			if (time >= length){
				finish();
				killAndErase();
				return;
			}
			step( time );
			if (Camera.main != null) Camera.main.panTo( focus, 2.4f );
		}

		abstract void step( float t );

		//also when the scene is left or closed in the middle
		void finish(){
			if (finished) return;
			finished = true;
			boss.y = baseY;
			boss.visible = true;
			if (Camera.main != null && Party.viewer() != null && Party.viewer().sprite != null) Camera.main.panFollow( Party.viewer().sprite, 5f );
			if (done != null) done.run();
		}

		@Override
		public void kill(){
			finish();
			super.kill();
		}

		@Override
		public void destroy(){
			finish();
			super.destroy();
		}
	}

	/** He cuts his own name apart, lands and draws his sword: 5.7 seconds. */
	private static class First extends Show {

		private static final float LENGTH = 5.7f;
		private static final float CUT = .34f * LENGTH, CUT_END = .46f * LENGTH, LAND = .474f * LENGTH, SLASH = LAND + 1.1f, END = SLASH + 1.5f;

		private final Veil veil;
		private final Title title;
		private final RenderedTextBlock sub;
		private final Image frame, fill;
		private final float barY;
		private final ArrayList<Cut> cuts = new ArrayList<>();
		private boolean shown, landed, slashed, ended;

		First( CharSprite boss, Runnable done ){
			super( boss, LENGTH, done );
			add( veil = new Veil( w, h, FxScript.Intro.class ) );
			boolean portrait = w < h;
			title = new Title( w * .42f, h * .35f );
			title.place( (w - title.width) / 2f, h * (portrait ? .42f : .16f) );
			add( title );
			barY = Math.round( Math.max( h * (portrait ? .62f : .40f), title.y + title.height + h * .09f ) );
			frame = new Image( BAR, 0, 0, 128, 15 );
			frame.x = Math.round( (w - frame.width) / 2f );
			add( frame );
			fill = new Image( BAR, 0, 16, 116, 4 );
			fill.y = barY + 3;
			add( fill );
			sub = PixelScene.renderTextBlock( Messages.get( BZMDR.class, "intro_subtitle" ), 9 );
			sub.hardlight( 0xD8B4C8 );
			sub.setPos( Math.round( (w - sub.width()) / 2f ), Math.round( Math.min( h * (portrait ? .86f : .90f), barY + 18 ) ) );
			add( sub );
			for (int i = 0; i < 14; i++) cuts.add( new Cut( i ) );
			for (Cut c : cuts){ add( c.glow ); add( c.core ); }
			step( 0 );
			Sample.INSTANCE.play( Assets.Sounds.CHARGEUP, .8f );
		}

		@Override
		void step( float t ){
			float part = t / LENGTH;
			veil.set( t, part );
			float glitch = t < CUT ? .35f + .35f * (.5f + .5f * (float) Math.sin( t * 17f )) * (.5f + .5f * (float) Math.sin( t * 7.3f )) : 1f;
			title.set( t, glitch, smooth( CUT, CUT_END, t ), smooth( .06f, .14f, part ) );
			sub.alpha( smooth( .10f, .22f, part ) * (1 - smooth( .28f, .36f, part )) );

			//the bar fills from the middle, then goes up to where the bar of bosses is
			float a = smooth( .04f, .20f, part ) * (1 - smooth( .46f, .50f, part )), full = smooth( .08f, .34f, part );
			frame.alpha( a );
			fill.alpha( a );
			frame.y = Math.round( barY + (28 - barY) * smooth( .36f, .47f, part ) );
			fill.scale.x = Math.max( .001f, full );
			fill.x = frame.x + 6 + 116 * (1 - full) / 2f;
			fill.y = frame.y + 3;

			if (!shown && t >= CUT){
				shown = true;
				PixelScene.shakeLocal( .5f, .35f );
			}
			boss.visible = shown;
			if (!landed) boss.y = baseY - 84 * (1 - smooth( CUT, LAND, t ));
			if (!landed && t >= LAND){
				landed = true;
				if (boss instanceof BzmdrSprite) ((BzmdrSprite) boss).playSkill( BzmdrSprite.UNSHEATHE );
				PixelScene.shakeLocal( .5f, .4f );
			}
			if (!slashed && t >= SLASH){
				slashed = true;
				PixelScene.shakeLocal( .7f, .35f );
			}
			if (slashed) for (Cut c : cuts) c.step( (t - SLASH) / 1.5f );
			if (!ended && t >= END){
				ended = true;
				PixelScene.shakeLocal( 1.2f, .8f );
				Sample.INSTANCE.play( Assets.Sounds.RAY, .9f );
			}
		}

		//one cut through space: a thin bright line in a violet glow, opening to a dark gap
		private class Cut {
			final Image glow = solid( 0xFF7A38F2 ), core = solid( 0xFFBDE0FF );
			final float start = .035f + .022f * index(), turn = -77 + Random.Float( 154 ), length, off;
			private int n;

			Cut( int n ){
				this.n = n;
				float min = Math.min( w, h );
				length = min * (.76f + .84f * Random.Float());
				off = (Random.Float() - .5f) * .62f * min;
				step( 0 );
			}

			private int index(){ return cuts.size(); }

			void step( float t ){
				float a = smooth( start, start + .05f, t ) * smooth( 0, .04f, t ) * (1 - smooth( .84f, 1f, t ));
				float open = smooth( .30f, .72f, t ) * (1 - smooth( .84f, 1f, t ));
				lay( glow, 3f + 2.5f * open, a * .45f );
				lay( core, .7f + .8f * open * (n % 3), a );
			}

			private void lay( Image i, float thick, float alpha ){
				i.scale.set( length, thick );
				i.origin.set( .5f, .5f );
				i.angle = turn;
				double r = Math.toRadians( turn + 90 );
				i.x = w / 2f + (float) Math.cos( r ) * off - .5f;
				i.y = h / 2f + (float) Math.sin( r ) * off - .5f;
				i.alpha( alpha );
			}
		}
	}

	/** He rises, falls in his second form, and a giant image of him breaks his name: 8.2 seconds. */
	private static class Second extends Show {

		private static final float SHAPE = 2.25f, LAND = 3.45f, TITLE_IN = 3.85f, FLY = 4.1f, FLY_END = 5f, TEXT = 5f, SLASH = 6.95f, BREAK = 7.1f, LEAVE = 7.2f, GONE = 7.7f;
		private static final int COLS = 10, ROWS = 5;

		private final Image dark;
		private final Veil veil;
		private final Title title;
		private final RenderedTextBlock words;
		private final String text;
		private final MovieClip giant;
		private final MovieClip.Animation strike;
		private final float scale, toX, toY;
		private final ArrayList<Shard> shards = new ArrayList<>();
		private int typed;
		private boolean shaped, wobbled, landed, struck, broken;

		Second( CharSprite boss, Runnable done ){
			super( boss, 8.2f, done );
			dark = solid( 0xFF08040F );
			dark.scale.set( w, h );
			dark.alpha( 0 );
			add( dark );
			add( veil = new Veil( w, h, FxScript.Transition.class ) );
			title = new Title( w * .42f, h * .24f );
			title.place( (w - title.width) / 2f, h * .14f );
			title.set( 0, 0, 0, 0 );
			add( title );
			text = Messages.get( BZMDR.class, "phase_two_intro" );
			words = PixelScene.renderTextBlock( text, 9 );
			words.hardlight( 0xE8D8FF );
			words.setPos( Math.round( (w - words.width()) / 2f ), Math.round( Math.min( h - 20, title.y + title.height + 90 ) ) );
			words.visible = false;
			add( words );

			giant = new MovieClip( BzmdrSprite.TEXTURE );
			TextureFilm film = new TextureFilm( giant.texture, BzmdrSprite.W, BzmdrSprite.H );
			strike = BzmdrSprite.anim( film, 14, false, 83, 88 );
			giant.flipHorizontal = true;
			giant.play( BzmdrSprite.anim( film, 10, true, 62, 69 ) );
			scale = 2.4f * Camera.main.zoom / Math.max( .1f, PixelScene.uiCamera.zoom );
			giant.scale.set( scale );
			giant.visible = false;
			add( giant );
			toX = Math.min( w - giant.width() / 2f - 4, title.x + title.width + giant.width() * .3f );
			toY = title.y + title.height * .82f;
			for (int i = 0; i < ROWS * COLS; i++) shards.add( new Shard( i % COLS, i / COLS ) );
		}

		@Override
		void step( float t ){
			//he hovers, then falls hard
			float off = 0;
			if (t >= 2 && t < 3.15f) off = -46 * smooth( 2, 3.15f, t );
			else if (t >= 3.15f && t < LAND){
				float p = (t - 3.15f) / (LAND - 3.15f);
				off = -46 * (1 - p * p);
			}
			boss.y = baseY + off;
			//the giant image is there in his place, never both
			boss.visible = t < FLY || t >= LEAVE;

			if (!wobbled && t >= 1.6f){
				wobbled = true;
				PixelScene.shakeLocal( .8f, 1.6f );
			}
			if (!shaped && t >= SHAPE){
				shaped = true;
				if (boss instanceof BzmdrSprite) ((BzmdrSprite) boss).playSkill( BzmdrSprite.TRANSITION );
			}
			if (!landed && t >= LAND){
				landed = true;
				PixelScene.shakeLocal( 2.4f, .55f );
			}
			if (!struck && t >= SLASH){
				struck = true;
				giant.play( strike );
			}
			if (!broken && t >= BREAK){
				broken = true;
				for (Shard s : shards) s.fly();
			}

			giant.visible = t >= FLY && t < GONE;
			float p = smooth( FLY, FLY_END, t );
			float cx = w / 2f + (toX - w / 2f) * p, cy = h / 2f + (toY - h / 2f) * p;
			if (t >= FLY_END && t < SLASH) cy += (float) Math.sin( (t - FLY_END) * 3 ) * 2;
			giant.x = cx - giant.width() / 2f;
			giant.y = cy - giant.height() / 2f;
			giant.alpha( 1 - smooth( LEAVE, GONE, t ) );

			dark.alpha( .6f * smooth( 0, .8f, t ) * (1 - smooth( 7.35f, 8.05f, t )) );
			float energy = smooth( 0, 1.2f, t ) * (1 - .55f * smooth( 3.1f, 3.8f, t )) * (1 - smooth( 7.35f, 8.05f, t ));
			float distort = smooth( 1.6f, 2.1f, t ) * (1 - smooth( 3.15f, 3.45f, t ));
			veil.set( t, 1f, energy, distort, Math.max( 0, Math.min( 1, (t - LAND) / .6f ) ) );

			float glitch = t >= SLASH ? 1f : .35f + .35f * (.5f + .5f * (float) Math.sin( t * 17f )) * (.5f + .5f * (float) Math.sin( t * 7.3f ));
			title.set( t, glitch, smooth( SLASH, BREAK, t ), smooth( TITLE_IN, TITLE_IN + .15f, t ) * (1 - smooth( BREAK, BREAK + .05f, t )) );

			//the words appear letter by letter
			if (t >= TEXT){
				float x = words.left(), y = words.top();
				int n = Math.min( text.length(), (int) ((t - TEXT) / .05f) + 1 );
				words.visible = true;
				if (n != typed){
					typed = n;
					words.text( text.substring( 0, n ) );
					words.setPos( x, y );
				}
				words.alpha( 1 - smooth( BREAK, BREAK + .25f, t ) );
			}
			if (broken) for (Shard s : shards) s.step( t - BREAK );
		}

		private class Shard {
			final Image image;
			float vx, vy, spin;

			Shard( int col, int row ){
				float tw = title.texture.width, th = title.texture.height;
				int x0 = (int) (col * tw / COLS), x1 = (int) ((col + 1) * tw / COLS);
				int y0 = (int) (row * th / ROWS), y1 = (int) ((row + 1) * th / ROWS);
				image = new Image( TITLE, x0, y0, x1 - x0, y1 - y0 );
				image.scale.set( title.width / tw );
				image.origin.set( (x1 - x0) / 2f, (y1 - y0) / 2f );
				image.x = title.x + x0 * image.scale.x;
				image.y = title.y + y0 * image.scale.y;
				image.visible = false;
				add( image );
			}

			void fly(){
				image.visible = true;
				vx = (image.x - title.x - title.width / 2f) * 1.7f + Random.Float( -45, 45 );
				vy = (image.y - title.y - title.height / 2f) * 1.2f + Random.Float( -80, -20 );
				spin = Random.Float( -260, 260 );
			}

			void step( float age ){
				float dt = Math.min( Game.elapsed, .1f );
				vy += 420 * dt;
				image.x += vx * dt;
				image.y += vy * dt;
				image.angle += spin * dt;
				image.alpha( Math.max( 0, Math.min( 1, 1 - (age - .55f) / .65f ) ) );
			}
		}
	}

	private static Image solid( int argb ){
		return new Image( TextureCache.createSolid( argb ) );
	}

	/** The whole screen, drawn by a program; a plain dark violet if the device can't make the program. */
	private static class Veil extends Image {

		private final Class<? extends FxScript> type;
		private final float[] p = new float[4];
		private float time, part;

		Veil( float w, float h, Class<? extends FxScript> type ){
			super( TextureCache.createSolid( 0xFFFFFFFF ) );
			this.type = type;
			width = w;
			height = h;
			updateVertices();
		}

		void set( float time, float part, float... p ){
			this.time = time;
			this.part = part;
			System.arraycopy( p, 0, this.p, 0, p.length );
		}

		@Override
		protected NoosaScript script(){
			FxScript s = FxScript.ready( type );
			if (s == null){
				hardlight( 0x140828 );
				alpha( type == FxScript.Intro.class ? .7f * smooth( 0, .13f, part ) * (1 - smooth( .9f, 1f, part )) : .25f * p[0] );
				return super.script();
			}
			s.set( time, part, width, height, 1f, p, 0, null, null );
			return s;
		}
	}

	/** His name, which flickers and is cut in two; without the program it only fades. */
	private static class Title extends Image {

		private final float[] p = new float[4];
		private float time;

		Title( float w, float most ){
			super( TITLE );
			float k = Math.min( w / width, most / height );
			width *= k;
			height *= k;
			updateVertices();
		}

		void place( float x, float y ){
			this.x = Math.round( x );
			this.y = Math.round( y );
		}

		void set( float time, float glitch, float cut, float fade ){
			this.time = time;
			p[0] = glitch;
			p[1] = cut;
			p[2] = fade;
			visible = fade > .001f && cut < .999f;
		}

		@Override
		protected NoosaScript script(){
			FxScript s = FxScript.ready( FxScript.Glitch.class );
			if (s == null){
				alpha( p[2] * (1 - p[1]) );
				return super.script();
			}
			s.set( time, 1f, width, height, 1f, p, 0, null, null );
			return s;
		}
	}
}
