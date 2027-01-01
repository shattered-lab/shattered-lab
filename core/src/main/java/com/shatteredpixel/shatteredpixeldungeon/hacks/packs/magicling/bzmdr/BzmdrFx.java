/*
 * Shattered Lab, content pack "Magic Ling: BZMDR".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * BzmdrFx: the blows of BZMDR (the fork's BzmdrSkillFx, BzmdrMeteorFx, BzmdrHuangquanFx and BzmdrLastGiftClockFx),
 * each a square drawn by its own small program. Where the graphics chip refuses a program, purple particles over the
 * same place stand in for it; the cells in danger are always marked by WarnCell, never only by these effects.
 * Changes from the fork: the falling star and the rings of Huangquan are drawn on the map and not over the whole
 * screen, which is much less work for a phone; the ends of the slash over a hit target don't run on past it.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bzmdr;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.NetEvents;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PurpleParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackFx;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

public class BzmdrFx extends Image {

	static final int SIZE = DungeonTilemap.SIZE;

	private static final int RING = 0, SWORD_QI = 1, SLASH = 2, RIFT = 3, SLAM = 4, PATROL = 5, QI_BURST = 6,
			METEOR = 7, IMPACT = 8, STAR = 9, AFTERSHOCK = 10, JUDGMENT = 11, STRIKE = 12, DOOMSDAY = 13, CHARGE = 14,
			GIFT = 15, CLOCK = 16, HUANGQUAN = 17;

	@SuppressWarnings("unchecked")
	private static final Class<? extends FxScript>[] SCRIPTS = new Class[]{
			FxScript.Ring.class, FxScript.SwordQi.class, FxScript.SlashImpact.class, FxScript.RiftCross.class,
			FxScript.IntroSlam.class, FxScript.Patrol.class, FxScript.QiBurst.class, FxScript.MeteorFall.class,
			FxScript.MeteorImpact.class, FxScript.StarVolley.class, FxScript.Aftershock.class, FxScript.FinalJudgment.class,
			FxScript.FinalStrike.class, FxScript.Doomsday.class, FxScript.DoomsdayCharge.class, FxScript.GiftBlast.class,
			FxScript.Clock.class, FxScript.Huangquan.class
	};

	//data: kind, center x and y, width, height (pixels of the map), 4 numbers of the effect, angle, seconds, seconds to
	//wait, and for rays their angles and lengths; an effect without an end has 0 seconds and goes with stop(kind)
	private static final int HEAD = 12;

	private static final BzmdrFx[] running = new BzmdrFx[SCRIPTS.length];

	private final int kind;
	private final float[] p, rays, lens;
	private final float aim, life;
	private float wait, time;
	private boolean checked;

	private BzmdrFx( float[] d ){
		super( TextureCache.createSolid( 0xFFFFFFFF ) );
		kind = (int) d[0];
		width = Math.min( d[3], 1024 );
		height = Math.min( d[4], 1024 );
		updateVertices();
		x = d[1] - width / 2f;
		y = d[2] - height / 2f;
		p = new float[]{ d[5], d[6], d[7], d[8] };
		aim = d[9];
		life = d[10];
		wait = d[11];
		int n = (d.length - HEAD) / 2;
		rays = new float[n];
		lens = new float[n];
		for (int i = 0; i < n; i++){
			rays[i] = d[HEAD + i];
			lens[i] = d[HEAD + n + i];
		}
		visible = wait <= 0;
	}

	public static void show( float[] d ){
		if (Dungeon.level == null || d.length == 0) return;
		if (d.length == 1){
			int k = (int) -d[0] - 1;
			if (k < 0 || k >= running.length || running[k] == null) return;
			running[k].killAndErase();
			running[k] = null;
			return;
		}
		if (d.length < HEAD || d.length > HEAD + 16 || d[0] < 0 || d[0] >= SCRIPTS.length || d[3] <= 0 || d[4] <= 0) return;
		BzmdrFx fx = new BzmdrFx( d );
		if (fx.life <= 0){
			BzmdrFx old = running[fx.kind];
			if (old != null && old.alive && old.parent != null && old.x == fx.x && old.y == fx.y){
				System.arraycopy( fx.p, 0, old.p, 0, 4 );
				return;
			}
			if (old != null) old.killAndErase();
			running[fx.kind] = fx;
		}
		//the rings of Huangquan are for a blinded hero
		if (fx.kind == HUANGQUAN) GameScene.effectOverFog( fx );
		else GameScene.effect( fx );
	}

	@Override
	public void update(){
		super.update();
		float step = Math.min( Game.elapsed, 0.1f );
		if (wait > 0){
			wait -= step;
			visible = wait <= 0;
			return;
		}
		if (!checked){
			checked = true;
			if (FxScript.ready( SCRIPTS[kind] ) == null){
				plain();
				killAndErase();
				return;
			}
		}
		time += step;
		if (life > 0 && time >= life) killAndErase();
	}

	//no program for it on this device
	private void plain(){
		Emitter e = GameScene.emitter();
		if (e == null) return;
		boolean muted = NetEvents.muted;
		NetEvents.muted = true;
		float w = Math.min( width, 9 * SIZE ), h = Math.min( height, 9 * SIZE );
		float cx = x + width / 2f, cy = y + height / 2f;
		if (kind == METEOR){ cx = x + p[0]; cy = y + p[1]; w = h = SIZE; }
		e.pos( cx - w / 2f, cy - h / 2f, w, h );
		e.burst( PurpleParticle.BURST, (int) Math.min( 60, 6 + w * h / 400f ) );
		NetEvents.muted = muted;
	}

	@Override
	public void draw(){
		if (checked && wait <= 0) super.draw();
	}

	@Override
	protected NoosaScript script(){
		FxScript s = FxScript.ready( SCRIPTS[kind] );
		if (s == null) return super.script();
		s.set( time, life > 0 ? time / life : 1f, width, height, kind == METEOR || kind == CLOCK ? 1f : SIZE, p, aim, rays, lens );
		return s;
	}

	// what the boss shows

	private static void spawn( int kind, float cx, float cy, float w, float h, float p0, float p1, float p2, float p3,
			float aim, float life, float wait, float[] rays, float[] lens ){
		int n = rays == null ? 0 : rays.length;
		float[] d = new float[HEAD + 2 * n];
		float[] head = { kind, cx, cy, w, h, p0, p1, p2, p3, aim, life, wait };
		System.arraycopy( head, 0, d, 0, HEAD );
		for (int i = 0; i < n; i++){
			d[HEAD + i] = rays[i];
			d[HEAD + n + i] = lens[i];
		}
		PackFx.show( PackFx.BZMDR, d );
	}

	//a square around a cell, half is in cells
	private static void at( int kind, int cell, float half, float p0, float p1, float p2, float p3, float aim, float life, float wait, float[] rays, float[] lens ){
		if (Dungeon.level == null || cell < 0 || cell >= Dungeon.level.length()) return;
		PointF c = DungeonTilemap.tileCenterToWorld( cell );
		float size = (half * 2f + 1.2f) * SIZE;
		spawn( kind, c.x, c.y, size, size, p0, p1, p2, p3, aim, life, wait, rays, lens );
	}

	//a square around some cells; what: 0 the larger half goes to the program, 1 both halves do
	private static void around( int kind, int[] cells, int what, float p1, float aim, float life ){
		if (cells == null || cells.length == 0) return;
		int w = Dungeon.level.width(), x0 = w, y0 = Integer.MAX_VALUE, x1 = -1, y1 = -1;
		for (int c : cells){
			x0 = Math.min( x0, c % w );
			x1 = Math.max( x1, c % w );
			y0 = Math.min( y0, c / w );
			y1 = Math.max( y1, c / w );
		}
		float hw = (x1 - x0 + 1) / 2f, hh = (y1 - y0 + 1) / 2f, half = Math.max( hw, hh ), size = (half * 2f + 1.2f) * SIZE;
		spawn( kind, (x0 + x1 + 1) / 2f * SIZE, (y0 + y1 + 1) / 2f * SIZE, size, size,
				what == 1 ? hw : half, what == 1 ? hh : p1, 0, 0, aim, life, 0, null, null );
	}

	private static float longest( float[] lens ){
		float max = 0.5f;
		for (float l : lens) max = Math.max( max, l );
		return max;
	}

	public static void ring( int cell, float radius, float life ){ at( RING, cell, radius, 0, radius, 0, 0, 0, life, 0, null, null ); }
	public static void swordQi( int cell, float[] angles, float[] lens, float life ){
		at( SWORD_QI, cell, longest( lens ), 0, 0, 0, 0, 0, life, 0, angles, lens );
	}
	public static void slash( int cell, float angle, float life, float wait ){ at( SLASH, cell, 1.4f, 0, 0, 0, 0, angle, life, wait, null, null ); }
	public static void riftCross( int[] cells, float life ){ around( RIFT, cells, 0, 0, Random.Float( 10f ), life ); }
	public static void slam( int cell, float radius, float life ){ at( SLAM, cell, radius, radius, 0, 0, 0, 0, life, 0, null, null ); }
	public static void patrol( int cell, boolean arrives ){ at( PATROL, cell, 1.5f, 1.5f, arrives ? 1 : 0, 0, 0, 0, .42f, 0, null, null ); }
	public static void qiBurst( int[] cells, float life ){ around( QI_BURST, cells, 1, 0, 0, life ); }
	public static void starVolley( int cell, float[] angles, float[] lens, float spread, float aim, float life ){
		float max = longest( lens );
		at( STAR, cell, max, max, spread, lens[4], 5, aim, life, 0, angles, lens );
	}
	public static void aftershock( int[] cells, float life ){ around( AFTERSHOCK, cells, 0, 0, 0, life ); }
	public static void judgment( int[] cells, float life ){ around( JUDGMENT, cells, 0, 0, 0, life ); }
	public static void strike( int[] cells, boolean x, float life ){ around( STRIKE, cells, 0, x ? 1 : 0, 0, life ); }
	public static void charge( int cell, float life ){ at( CHARGE, cell, 1.7f, 1.7f, 0, 0, 0, 0, life, 0, null, null ); }
	public static void giftBlast( int cell, float life ){ at( GIFT, cell, 4.5f, 4.5f, 0, 0, 0, 0, life, 0, null, null ); }

	public static void doomsday( int[] cells, int fallback, float life ){
		if (cells == null || cells.length == 0) at( DOOMSDAY, fallback, 5.5f, 5.5f, 5.5f, 0, 0, 0, life, 0, null, null );
		else around( DOOMSDAY, cells, 1, 0, 0, life );
	}

	/** A star falls slantwise onto the cell for a good second, then bursts. */
	public static void meteor( int cell ){
		float away = 10.5f * SIZE, size = 11.5f * SIZE;
		PointF c = DungeonTilemap.tileCenterToWorld( cell );
		spawn( METEOR, c.x - away + size / 2f, c.y - away + size / 2f, size, size, away, away, 0, 0, 0, 1.15f, 0, null, null );
		at( IMPACT, cell, .9f, .9f, 0, 0, 0, 0, .55f, 1.15f, null, null );
	}

	public static void huangquan( int cell ){ at( HUANGQUAN, cell, 5.2f, 0, 0, 0, 0, 0, 0, 0, null, null ); }

	/** The clock under the last gift: how many turns are left. */
	public static void clock( int turns ){
		float w = Dungeon.level.width() * SIZE, h = Dungeon.level.height() * SIZE;
		spawn( CLOCK, w / 2f, h / 2f, w, h, turns, 0, 0, 0, 0, 0, 0, null, null );
	}

	public static void stopHuangquan(){ PackFx.show( PackFx.BZMDR, -HUANGQUAN - 1 ); }
	public static void stopClock(){ PackFx.show( PackFx.BZMDR, -CLOCK - 1 ); }
}
