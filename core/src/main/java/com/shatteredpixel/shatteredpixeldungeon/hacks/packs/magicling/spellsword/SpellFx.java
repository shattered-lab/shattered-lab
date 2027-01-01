/*
 * Shattered Lab, content pack "Magic Ling: the spell swordswoman".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * SpellFx: the looks of her moves and abilities. Changes from the fork: the hero fades in after a rift and isn't shrunk into it, the danger sign is a word over the enemy, the sigil of possession is drawn under the creatures by the floor effects.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.spellsword;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BloodParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackFx;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bzmdr.FxScript;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.RectF;
import java.util.ArrayList;

public class SpellFx extends Image {

	public static final int MOON = 0, SLASH = 1, BLOOD = 2, CHILL = 3, TEAR = 4, RING = 5, TIME = 6, KINETIC = 7, FLASH = 8,
			OUTLINE = 9, SIGIL = 10, SHELL = 11;
	private static final int RIFT = 20;

	@SuppressWarnings("unchecked")
	private static final Class<? extends FxScript>[] SCRIPTS = new Class[]{
			SpellScript.Moon.class, SpellScript.Slash.class, SpellScript.Blood.class, SpellScript.Chill.class,
			SpellScript.Tear.class, SpellScript.Ring.class, SpellScript.Ring.class, SpellScript.Ring.class,
			SpellScript.Flash.class, SpellScript.Outline.class, SpellScript.Sigil.class, SpellScript.Shell.class
	};

	protected final int kind;
	private final float seed, delay, life;
	protected final float[] p = new float[4], more = new float[4];
	protected float age, flip;
	private boolean checked;

	//cx, cy: the middle, in pixels of the map; no life: until it's taken away
	private SpellFx( int kind, float cx, float cy, float w, float h, float angle, float delay, float life ){
		super( TextureCache.createSolid( 0xFFFFFFFF ) );
		this.kind = kind;
		this.delay = delay;
		this.life = life;
		this.angle = angle;
		seed = Random.Float( 8f );
		size( w, h );
		x = cx - w / 2f;
		y = cy - h / 2f;
	}

	protected void size( float w, float h ){
		if (width == w && height == h) return;
		width = w;
		height = h;
		updateVertices();
		originToCenter();
	}

	// one look after the other: everyone in a shared game sees these

	private static void send( float... data ){
		PackFx.show( PackFx.SPELL, data );
	}

	/** PackFx: kind, middle, size, angle, delay and seconds, or a rift with its cells and talents. */
	public static void show( float[] d ){
		if (Dungeon.level == null || d.length < 6) return;
		if (d[0] == RIFT){
			int n = Dungeon.level.length(), from = (int) d[1], to = (int) d[2];
			if (from < 0 || to < 0 || from >= n || to >= n) return;
			rift( from, to, (int) d[3], (int) d[4], (int) d[5] );
			return;
		}
		if (d.length < 8 || d[0] < 0 || d[0] >= OUTLINE || d[3] <= 0 || d[3] > 512 || d[4] <= 0 || d[4] > 512 || d[7] <= 0) return;
		if (d[0] == MOON && d.length >= 10) GameScene.effect( new Moon( new PointF( d[1], d[2] ), new PointF( d[8], d[9] ), null ) );
		else if (d[0] != MOON) GameScene.effect( new SpellFx( (int) d[0], d[1], d[2], d[3], d[4], d[5], d[6], Math.min( d[7], 5f ) ) );
	}

	static void burst( int cell, int kind, float size, float life ){
		PointF c = DungeonTilemap.tileCenterToWorld( cell );
		send( kind, c.x, c.y, size, size, 0, 0, life );
	}

	static void slash( PointF at ){
		send( SLASH, at.x, at.y, 58, 26, (Random.Int( 2 ) == 0 ? -38f : 38f) + Random.Float( -6f, 6f ), 0, .34f );
	}

	/** Flies like a thrown weapon; then is called in any case, also where nothing can be drawn. */
	static void moon( PointF from, PointF to, Callback then ){
		if (GameScene.effectsGroup() == null){
			then.call();
			return;
		}
		PackFx.send( PackFx.SPELL, MOON, from.x, from.y, 28, 28, 0, 0, 1, to.x, to.y );
		GameScene.effect( new Moon( from, to, then ) );
	}

	static void rift( Hero hero, int from, int to, int swift, int curved, int kinetic ){
		send( RIFT, from, to, swift, curved, kinetic );
		if (hero.sprite == null) return;
		hero.sprite.interruptMotion();
		hero.sprite.place( to );
		if (hero.sprite.parent == null) return;
		hero.sprite.alpha( 0 );
		hero.sprite.parent.add( new AlphaTweener( hero.sprite, 1, 0.3f ) );
	}

	private static void rift( int from, int to, int swift, int curved, int kinetic ){
		PointF a = DungeonTilemap.tileCenterToWorld( from ), b = DungeonTilemap.tileCenterToWorld( to );
		float boost = Math.min( 1f, swift / 4f );
		over( new SpellFx( TEAR, a.x, a.y, 20 + 6 * boost, 34 + 10 * boost, 0, 0, .55f ) );
		ArrayList<Integer> way = new Ballistica( from, to, Ballistica.STOP_TARGET ).path;
		for (int i = 1; i < way.size() && i < 24 && way.get( i ) != to; i++){
			PointF c = DungeonTilemap.tileCenterToWorld( way.get( i ) ), before = DungeonTilemap.tileCenterToWorld( way.get( i - 1 ) );
			over( new SpellFx( TEAR, c.x, c.y, 12, 22, PointF.angle( before, c ) * 57.2958f + 90f, 0.015f * i, .28f ) );
		}
		over( new SpellFx( TEAR, b.x, b.y, 24 + 6 * boost, 40 + 10 * boost, 0, .14f, .62f ) );
		over( new SpellFx( RING, b.x, b.y, 42 + 10 * boost, 42 + 10 * boost, 0, .16f, .5f ) );
		over( new SpellFx( FLASH, b.x, b.y, 32, 32, 0, .16f, .26f ) );
		for (int i = 0; curved > 0 && i <= curved && i < 6; i++)
			over( new SpellFx( TIME, b.x, b.y, 38 + 12 * i, 38 + 12 * i, 0, .22f + .1f * i, .6f + .1f * i ) );
		for (int i = 0; kinetic > 0 && i <= kinetic / 2 && i < 4; i++)
			over( new SpellFx( KINETIC, b.x, b.y, 34 + 10 * i, 34 + 10 * i, 0, .24f + .12f * i, .5f + .08f * i ) );
	}

	//a rift through walls must not disappear in the dark between them
	private static void over( SpellFx fx ){ GameScene.effectOverFog( fx ); }

	// looks that stay with a creature as long as it has a buff; the buffs exist on every device

	private static final ArrayList<On> worn = new ArrayList<>();

	static void outline( Char ch, Class<? extends Buff> of, boolean red ){ put( ch, of, OUTLINE, red ); }
	static void shell( Char ch, Class<? extends Buff> of ){ put( ch, of, SHELL, false ); }
	static void sigil( Char ch, Class<? extends Buff> of ){ put( ch, of, SIGIL, false ); }

	private static void put( final Char ch, final Class<? extends Buff> of, final int kind, final boolean red ){
		if (ch == null || ch.sprite == null) return;
		Game.runOnRenderThread( () -> {
			Group scene = GameScene.effectsGroup();
			if (scene == null || ch.sprite == null) return;
			synchronized (worn){
				for (int i = worn.size() - 1; i >= 0; i--){
					On old = worn.get( i );
					if (!old.alive || old.parent == null || old.scene != scene) worn.remove( i );
					else if (old.sprite == ch.sprite && old.kind == kind && old.of == of) return;
				}
				On fx = new On( ch.sprite, of, kind, red, scene );
				worn.add( fx );
				if (kind == SIGIL){
					Emitter floor = GameScene.floorEmitter();
					if (floor != null){
						floor.pos( 0, 0 );
						floor.autoKill = false;
						fx.floor = floor;
						floor.add( fx );
						floor.on = false;
						return;
					}
				}
				GameScene.effect( fx );
			}
		} );
	}

	private static class On extends SpellFx {
		private final CharSprite sprite;
		private final Class<? extends Buff> of;
		private final Group scene;
		private Emitter floor;

		On( CharSprite sprite, Class<? extends Buff> of, int kind, boolean red, Group scene ){
			super( kind, 0, 0, 1, 1, 0, 0, 0 );
			this.sprite = sprite;
			this.of = of;
			this.scene = scene;
			more[2] = red ? 1 : 0;
			follow();
		}

		private void follow(){
			float w = sprite.width(), h = sprite.height();
			if (kind == SIGIL) size( 26, 26 );
			else if (kind == SHELL) size( Math.max( 16, w + 4 ), Math.max( 18, h + 4 ) );
			else size( w + 4, h + 4 );
			PointF c = sprite.center();
			x = c.x - width / 2f;
			y = c.y - height / 2f + (kind == SIGIL ? h / 2f - 3 : 0);
			visible = sprite.visible && sprite.am > 0.3f;
			if (kind == OUTLINE && sprite.texture != null){
				RectF f = sprite.frame();
				p[0] = f.left;
				p[1] = f.top;
				p[2] = sprite.texture.width;
				p[3] = sprite.texture.height;
				more[0] = w;
				more[1] = h;
				flip = sprite.flipHorizontal ? 1 : 0;
				if (texture != sprite.texture) texture = sprite.texture;
			}
		}

		@Override
		public void update(){
			super.update();
			if (sprite.parent == null || sprite.ch == null || sprite.ch.buff( of ) == null || !sprite.ch.isAlive()){
				if (floor != null){
					floor.autoKill = true;
					floor.killAndErase();
				}
				killAndErase();
				return;
			}
			follow();
		}
	}

	private static class Moon extends SpellFx {
		private final Callback then;
		private final PointF from, way;
		private final float time;
		private boolean arrived;

		Moon( PointF from, PointF to, Callback then ){
			super( MOON, from.x, from.y, 28, 28, (float) Math.toDegrees( Math.atan2( to.y - from.y, to.x - from.x ) ), 0, 0 );
			this.then = then;
			this.from = new PointF( x, y );
			way = PointF.diff( to, from );
			time = Math.max( .1f, Math.min( way.length() / 240f, 3f ) );
		}

		@Override
		public void update(){
			super.update();
			float done = Math.min( 1f, age / time );
			x = from.x + way.x * done;
			y = from.y + way.y * done;
			scale.set( 1f + .08f * done );
			if (done < 1f || arrived) return;
			arrived = true;
			killAndErase();
			if (then != null) then.call();
		}
	}

	/** Snow over the whole storm, for as long as it lasts. */
	static void storm( final Char ch, final Blizzard storm ){
		Game.runOnRenderThread( () -> {
			Group scene = GameScene.effectsGroup();
			if (scene == null || ch.sprite == null) return;
			for (int i = 0; i < scene.length; i++){
				com.watabou.noosa.Gizmo g = scene.members.get( i );
				if (g instanceof Snow && g.alive && ((Snow) g).ch == ch) return;
			}
			scene.add( new Snow( ch ) );
		} );
	}

	private static class Snow extends Emitter {
		private final Char ch;

		Snow( Char ch ){
			this.ch = ch;
			pour( FLAKES, 0.07f );
		}

		@Override
		public void update(){
			Blizzard storm = ch.buff( Blizzard.class );
			if (storm == null || storm.left() <= 0) on = false;
			super.update();
			if (!on && countLiving() == 0) killAndErase();
		}

		//never more than about 22 new flakes at once, however large the storm
		@Override
		protected void emit( int index ){
			Blizzard storm = ch.buff( Blizzard.class );
			if (storm == null || Dungeon.level == null) return;
			int x0 = storm.x0(), x1 = storm.x1(), y0 = storm.y0(), y1 = storm.y1();
			float chance = 22f / Math.max( 1, (x1 - x0 + 1) * (y1 - y0 + 1) );
			for (int cy = y0; cy <= y1; cy++) for (int cx = x0; cx <= x1; cx++){
				int cell = cx + cy * Dungeon.level.width();
				if (Random.Float() >= chance || !Dungeon.level.heroFOV[cell] || Dungeon.level.solid[cell]) continue;
				FLAKES.emit( this, index, (cx + Random.Float( .1f, .9f )) * DungeonTilemap.SIZE, (cy + Random.Float( .1f, .9f )) * DungeonTilemap.SIZE );
			}
		}
	}

	private static final Emitter.Factory FLAKES = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ){
			((Flake) emitter.recycle( Flake.class )).reset( x, y );
		}

		@Override
		public boolean lightMode(){ return true; }
	};

	public static class Flake extends PixelParticle {
		void reset( float x, float y ){
			revive();
			left = lifespan = Random.Float( 0.7f, 1.2f );
			speed.set( Random.Float( -24f, -10f ), Random.Float( 34f, 56f ) );
			this.x = x - speed.x * lifespan;
			this.y = y - speed.y * lifespan;
			size( Random.Float( 1.5f, 2.6f ) );
			color( 0x86B4E2 );
			am = 0;
		}

		@Override
		public void update(){
			super.update();
			float q = left / lifespan;
			am = Math.min( 1f, (1f - q) * 6f ) * Math.min( 1f, q / .35f );
		}
	}

	// drawing

	@Override
	public void update(){
		super.update();
		if (!checked){
			checked = true;
			if (FxScript.ready( SCRIPTS[kind] ) == null) plain();
		}
		age += Math.min( Game.elapsed, 0.1f );
		if (life > 0 && age >= delay + life) killAndErase();
	}

	//no program for it on this device: a few particles; what stays with a creature shows by its buff icon
	private void plain(){
		if (kind >= OUTLINE || kind == TIME || kind == KINETIC) return;
		Emitter e = GameScene.emitter();
		if (e == null) return;
		float w = Math.min( width, 112 );
		e.pos( x + width / 2f - w / 2f, y + height / 2f - w / 2f, w, w );
		e.burst( kind == BLOOD ? BloodParticle.BURST : MagicMissile.MagicParticle.FACTORY, (int) Math.min( 30, 4 + w / 4 ) );
	}

	private boolean glows(){ return kind >= RING && kind <= FLASH; }

	@Override
	public void draw(){
		if (!checked || age < delay || FxScript.ready( SCRIPTS[kind] ) == null) return;
		if (glows()) Blending.setLightMode();
		super.draw();
		if (glows()) Blending.setNormalMode();
	}

	@Override
	protected NoosaScript script(){
		FxScript s = FxScript.ready( SCRIPTS[kind] );
		if (s == null) return super.script();
		float done = life > 0 ? Math.max( 0, Math.min( 1f, (age - delay) / life ) ) : 1f;
		if (kind < OUTLINE){
			p[0] = seed;
			p[1] = 1f - done;
			p[2] = kind - RING;
		}
		s.set( age, done, width, height, 1f, p, flip, more, null );
		return s;
	}
}
