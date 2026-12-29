/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.sprites;

import java.lang.reflect.Field;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.NetEvents;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.Net;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.DarkBlock;
import com.shatteredpixel.shatteredpixeldungeon.effects.EmoIcon;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.GlowBlock;
import com.shatteredpixel.shatteredpixeldungeon.effects.IceBlock;
import com.shatteredpixel.shatteredpixeldungeon.effects.ShieldHalo;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.effects.TorchHalo;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.CharHealthIndicator;
import com.watabou.glwrap.Matrix;
import com.watabou.glwrap.Vertexbuffer;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.noosa.tweeners.PosTweener;
import com.watabou.noosa.tweeners.Tweener;
import com.watabou.utils.Callback;
import com.watabou.utils.GameMath;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.nio.Buffer;
import java.util.ArrayList;
import java.util.HashSet;

public class CharSprite extends MovieClip implements Tweener.Listener, MovieClip.Listener {
	
	// Color constants for floating text
	public static final int DEFAULT		= 0xFFFFFF;
	public static final int POSITIVE	= 0x00FF00;
	public static final int NEGATIVE	= 0xFF0000;
	public static final int WARNING		= 0xFF8800;
	public static final int NEUTRAL		= 0xFFFF00;
	
	public static final float DEFAULT_MOVE_INTERVAL = 0.1f;
	private static float moveInterval = DEFAULT_MOVE_INTERVAL;
	private static final float FLASH_INTERVAL	= 0.05f;

	//the amount the sprite is raised from flat when viewed in a raised perspective
	protected float perspectiveRaise    = 6 / 16f; //6 pixels

	//the width and height of the shadow are a percentage of sprite size
	//offset is the number of pixels the shadow is moved down or up (handy for some animations)
	protected boolean renderShadow  = false;
	protected float shadowWidth     = 1.2f;
	protected float shadowHeight    = 0.25f;
	protected float shadowOffset    = 0.25f;

	public boolean visibleOutOfFFOV = false;

	public enum State {
		BURNING, LEVITATING, INVISIBLE, PARALYSED, FROZEN, ILLUMINATED, CHILLED, DARKENED, MARKED, HEALING, SHIELDED, HEARTS, GLOWING, AURA
	}
	
	protected Animation idle;
	protected Animation run;
	protected Animation attack;
	protected Animation operate;
	protected Animation zap;
	protected Animation die;
	
	protected Callback animCallback;
	
	protected PosTweener motion;
	
	protected Emitter burning;
	protected Emitter chilled;
	protected Emitter marked;
	protected Emitter levitation;
	protected Emitter healing;
	protected Emitter hearts;
	
	protected IceBlock iceBlock;
	protected DarkBlock darkBlock;
	protected GlowBlock glowBlock;
	protected TorchHalo light;
	protected ShieldHalo shield;
	protected AlphaTweener invisible;
	protected Flare aura;
	
	protected EmoIcon emo;
	protected CharHealthIndicator health;

	private Tweener jumpTweener;
	private Callback jumpCallback;

	protected float flashTime = 0;
	
	protected boolean sleeping = false;

	public Char ch;

	//used to prevent the actor associated with this sprite from acting until movement completes
	public volatile boolean isMoving = false;
	
	//SHD: with the dungeon light (hacks/light) steps and blows move the picture a little, never the character,
	//and who is dead falls apart. Both are null without it
	public com.shatteredpixel.shatteredpixeldungeon.hacks.light.Poise poise;
	public com.shatteredpixel.shatteredpixeldungeon.hacks.light.Crumble crumble;

	public CharSprite() {
		super();
		listener = this;
	}
	
	@Override
	public void play(Animation anim) {
		//Shouldn't interrupt the dying animation
		if (curAnim == null || curAnim != die) {
			super.play(anim);
			if (skin != null) skin.follow( this, anim ); //SHD
		}
	}

	private Skin skin; //SHD: what it looks like while it's something else (pack cram_yokai), or null
	public synchronized void skin( Skin skin ){ this.skin = skin; if (skin != null) skin.follow( this, curAnim ); } //SHD
	public boolean wears( Skin skin ){ return this.skin == skin; } //SHD
	protected float shadowCenter(){ return width / 2f; } //SHD
	protected void drawBehind(){} //SHD: between the shadow and the sprite
	protected com.watabou.noosa.Image behind(){ return null; } //SHD: the picture drawn there, in its place
	private final com.watabou.noosa.Image[] outline = new com.watabou.noosa.Image[2]; //SHD
	public com.watabou.noosa.Image[] outline(){ outline[0] = skin != null ? skin : this; outline[1] = skin != null ? null : behind(); return outline; } //SHD: what throws a shadow and is seen in the water
	
	//coop: the pose of a monster can announce its next attack (charging, pumping up ...), so an online client
	//has to show the same one as the host. "" for the usual ones, which the client plays by itself.
	public String pose(){
		if (curAnim == null) return "";
		for (Class<?> c = getClass(); c != CharSprite.class; c = c.getSuperclass()){
			for (Field f : c.getDeclaredFields()){
				if (f.getType() == Animation.class && value(f) == curAnim){
					//only poses which last, not one-off animations
					return curAnim.looped || f.getName().equals("crumple") ? f.getName() : "";
				}
			}
		}
		return "";
	}

	//coop client: takes over the pose and the direction of the host's sprite
	public void applyPose( String pose, boolean flip ){
		flipHorizontal = flip;
		if (pose.isEmpty()){
			if (!pose().isEmpty()) idle();
			return;
		}
		for (Class<?> c = getClass(); c != CharSprite.class; c = c.getSuperclass()){
			for (Field f : c.getDeclaredFields()){
				if (f.getType() == Animation.class && f.getName().equals(pose)){
					Animation anim = (Animation) value(f);
					if (anim != null && anim != curAnim) play(anim);
					return;
				}
			}
		}
	}

	private Object value( Field f ){
		try {
			f.setAccessible(true);
			return f.get(this);
		} catch (IllegalAccessException e){
			return null;
		}
	}

	//intended to be used for placing a character in the game world
	public void link( Char ch ) {
		linkVisuals( ch );
		crumble = null; //SHD
		
		this.ch = ch;
		ch.sprite = this;
		
		place( ch.pos );
		turnTo( ch.pos, Random.Int( Dungeon.level.length() ) );
		renderShadow = true;
		
		if (!(ch instanceof Hero)) {
			if (health == null) {
				health = new CharHealthIndicator(ch);
			} else {
				health.target(ch);
			}
		}

		ch.updateSpriteState();
	}

	@Override
	public void destroy() {
		super.destroy();
		if (ch != null && ch.sprite == this){
			ch.sprite = null;
		}
	}

	//used for just updating a sprite based on a given character, not linking them or placing in the game
	public void linkVisuals( Char ch ){
		//do nothing by default
	}
	
	public PointF worldToCamera( int cell ) {
		
		final int csize = DungeonTilemap.SIZE;
		
		return new PointF(
			PixelScene.align(Camera.main, ((cell % Dungeon.level.width()) + 0.5f) * csize - width() * 0.5f),
			PixelScene.align(Camera.main, ((cell / Dungeon.level.width()) + 1.0f) * csize - height() - csize * perspectiveRaise)
		);
	}
	
	public void place( int cell ) {
		if (keepsGliding( cell )) return;
		point( worldToCamera( cell ) );
	}

	//online client: Char.pos is always the cell the host said, but the picture walks evenly. The steps of others are
	//shown a little later, at the pace in which they arrive. The own hero walks ahead of the host along the way it
	//will take, at the speed of the game alone; the steps of the host only confirm it.
	private static final float GLIDE_MIN = 0.1f, GLIDE_MAX = 0.45f;
	//after a frame which took too long the sprite walks on instead of jumping ahead
	private static final float GLIDE_FRAME = 0.04f;
	private static final int GLIDE_PAUSE = 800;		//ms, after this the next step belongs to another walk
	private static final int PREDICTION_LASTS = 1500;	//ms without an answer
	private static final int MAX_AHEAD = 5;

	//cells the sprite still has to walk to
	private final ArrayList<Integer> glide = new ArrayList<>();
	private PointF glideAt;
	private float glideTime = GLIDE_MIN;	//seconds per cell
	private float glideSpeed = 0;			//cells per second
	private long lastGlide = 0;
	private boolean glideHurry = false;

	//own hero: cells shown before the host has confirmed them, and the rest of the way
	private final ArrayList<Integer> ahead = new ArrayList<>();
	private final ArrayList<Integer> plan = new ArrayList<>();
	private int confirmed = -1;
	private long confirmedAt = 0;
	//how far it may be ahead: far while the host keeps up, a single step while it waits for somebody
	private static int lead = 2;

	private void addGlide( int to ){
		if (glide.isEmpty()){
			glideAt = point();
			glideSpeed = 0;
		}
		glide.add( to );
		isMoving = true;
		play( run );
	}

	private void glide( int from, int to ){
		long now = System.currentTimeMillis();
		long gap = now - lastGlide;
		lastGlide = now;
		if (gap < GLIDE_PAUSE){
			glideTime += (GameMath.gate( GLIDE_MIN, gap / 1000f, GLIDE_MAX ) - glideTime) * 0.3f;
		} else {
			glideTime = Math.min( glideTime, 0.15f );
		}
		glideHurry = false;
		if (!ahead.isEmpty()){
			int i = ahead.indexOf( to );
			if (i >= 0){
				//only as far ahead as this connection needs to walk without a stop
				float left = glide.isEmpty() ? 0 : glide.size() - 1 + cellsBetween( glideAt, worldToCamera( glide.get(0) ) );
				if (now - confirmedAt > 450 || left > 2.5f) lead = Math.max( lead - 1, 1 );
				else if (left < 1.5f) lead = Math.min( lead + 1, MAX_AHEAD );
				confirmedAt = now;
				confirmed = to;
				ahead.subList( 0, i+1 ).clear();
				walkAhead();
				return;
			}
			walkBack();
		}
		confirmed = to;
		addGlide( to );
	}

	/** The own hero starts to walk right away, the host's answer is still on its way. */
	public void predictWalk( int from, java.util.List<Integer> way ){
		if (way.isEmpty() || !ahead.isEmpty() || !visible || parent == null) return;
		//the end of the last walk may still be shown, but nothing else
		if (glide.isEmpty() ? isMoving : glide.get( glide.size()-1 ) != from) return;
		confirmed = from;
		confirmedAt = System.currentTimeMillis();
		glideHurry = false;
		plan.clear();
		plan.addAll( way );
		walkAhead();
	}

	private void walkAhead(){
		while (ahead.size() < lead && !plan.isEmpty()){
			int next = plan.remove( 0 );
			//somebody stepped into the way meanwhile, the host will look for another one
			if (Actor.findChar( next ) != null){
				plan.clear();
				return;
			}
			ahead.add( next );
			addGlide( next );
		}
	}

	/** The player chose another goal, the rest of the way isn't known anymore. */
	public void forgetPlan(){
		plan.clear();
	}

	private void dropPrediction(){
		glide.removeAll( ahead );
		ahead.clear();
		plan.clear();
	}

	//the same way back to the last confirmed cell, not straight through a corner
	private void walkBack(){
		ArrayList<Integer> back = new ArrayList<>( ahead );
		back.removeAll( glide );
		boolean onWay = glide.isEmpty() || ahead.contains( glide.get( 0 ) );
		dropPrediction();
		if (!onWay) return;
		for (int i = back.size()-1; i >= 0; i--) addGlide( back.get( i ) );
		if (confirmed != -1) addGlide( confirmed );
	}

	/** The host didn't go on: back to where the hero really is. */
	public void predictionFailed(){
		plan.clear();
		if (ahead.isEmpty()) return;
		walkBack();
		if (ch != null && (glide.isEmpty() || glide.get( glide.size()-1 ) != ch.pos)) addGlide( ch.pos );
		if (ch != null) confirmed = ch.pos;
	}

	//true if the sprite is on its way to this cell anyway, or ahead of it. Every state of the host places all sprites
	private boolean keepsGliding( int cell ){
		if (glide.isEmpty() && ahead.isEmpty()) return false;
		if (cell == confirmed) return true;
		stopGlide();
		return false;
	}

	private void stopGlide(){
		if (glide.isEmpty() && ahead.isEmpty()) return;
		glide.clear();
		dropPrediction();
		isMoving = false;
	}

	private void updateGlide(){
		if (!ahead.isEmpty() && System.currentTimeMillis() - confirmedAt > PREDICTION_LASTS){
			lead = 1;
			predictionFailed();
		}
		if (glide.isEmpty()) return;

		float time = Math.min( Game.elapsed, GLIDE_FRAME );
		float cells = glide.size() - 1 + cellsBetween( glideAt, worldToCamera( glide.get(0) ) );
		if (glideHurry){
			glideSpeed = 2f / GLIDE_MIN;
		} else if (!ahead.isEmpty() || !plan.isEmpty()){
			//the own way: the speed of the game alone, slower only if the host doesn't keep up
			float speed = (plan.isEmpty() ? 1f : GameMath.gate( 0.3f, cells / 1.5f, 1f )) / GLIDE_MIN;
			glideSpeed = glideSpeed == 0 ? speed : glideSpeed + (speed - glideSpeed) * Math.min( 1f, time * 10 );
		} else {
			//in balance there is always about one cell left, more means the sprite is too far behind
			float speed = GameMath.gate( 0.6f, cells, 3f ) / glideTime;
			glideSpeed = glideSpeed == 0 ? speed : glideSpeed + (speed - glideSpeed) * Math.min( 1f, time * 10 );
		}
		float way = time * glideSpeed;
		while (way > 0 && !glide.isEmpty()){
			PointF next = worldToCamera( glide.get(0) );
			float left = cellsBetween( glideAt, next );
			if (next.x > glideAt.x + 0.5f) flipHorizontal = false;
			else if (next.x < glideAt.x - 0.5f) flipHorizontal = true;
			if (left <= way){
				glideAt = next;
				way -= left;
				glide.remove( 0 );
				GameScene.sortMobSprites();
			} else {
				glideAt = PointF.inter( glideAt, next, way / left );
				way = 0;
			}
		}
		point( glideAt );

		if (glide.isEmpty()){
			isMoving = false;
			glideHurry = false;
			//the hero runs on for a moment, see HeroSprite.update()
			if (!(ch instanceof Hero) && looping()) idle();
		}
	}

	private static float cellsBetween( PointF a, PointF b ){
		return Math.max( Math.abs( a.x - b.x ), Math.abs( a.y - b.y ) ) / DungeonTilemap.SIZE;
	}
	
	public void showStatus( int color, String text, Object... args ) {
		showStatusWithIcon(color, text, FloatingText.NO_ICON, args);
	}

	public void showStatusWithIcon( int color, String text, int icon, Object... args ) {
		if (args.length > 0) {
			text = Messages.format( text, args );
		}
		if (Net.isHost()) NetEvents.status( ch, color, text, icon );
		if (visible) {
			float x = destinationCenter().x;
			float y = destinationCenter().y - height()/2f;
			int pos = DungeonTilemap.worldToTile(x, y + height(), Dungeon.level.width());
			if (ch != null) {
				FloatingText.show( x, y, pos, text, color, icon, true );
			} else {
				FloatingText.show( x, y, -1, text, color, icon, true );
			}
		}
	}
	
	public void idle() {
		play(idle);
	}
	
	//coop: back to the idle animation after a walk. In one step: the game's own thread may start an attack right
	//now, and if its animation was replaced the game would wait for the end of it forever
	public synchronized void stopWalking() {
		if (!isMoving && looping()) idle();
	}

	public void move( int from, int to ) {
		if (Net.isHost()) NetEvents.move( ch, from, to );

		if (Net.isClient()){
			glide( from, to );
			if (visible && Dungeon.level.water[from] && ch != null && !ch.flying) {
				GameScene.ripple( from );
			}
			return;
		}

		turnTo( from , to );

		play( run );
		
		motion = new PosTweener( this, worldToCamera( to ), moveInterval );
		motion.listener = this;
		//before the tweener is added: the render thread could finish it right away, and the hero would then
		//count as moving forever, with the actor thread waiting for the end
		isMoving = true;
		parent.add( motion );

		if (visible && Dungeon.level.water[from] && ch != null && !ch.flying) {
			GameScene.ripple( from );
		}

	}
	
	public static void setMoveInterval( float interval){
		moveInterval = interval;
	}
	
	//returns where the center of this sprite will be after it completes any motion in progress
	public PointF destinationCenter(){
		PosTweener motion = this.motion;
		if (motion != null && motion.elapsed >= 0){
			return new PointF(motion.end.x + width()/2f, motion.end.y + height()/2f);
		} else if (!glide.isEmpty()){
			PointF end = worldToCamera( glide.get( glide.size()-1 ) );
			return new PointF(end.x + width()/2f, end.y + height()/2f);
		} else {
			return center();
		}
	}
	
	public void interruptMotion() {
		if (motion != null) {
			motion.stop(false);
		}
		stopGlide();
	}
	
	public void attack( int cell ) {
		attack( cell, null );
	}
	
	public synchronized void attack( int cell, Callback callback ) {
		if (Net.isHost()) NetEvents.anim( ch, "a", cell );
		animCallback = callback;
		turnTo( ch.pos, cell );
		play( attack );
		com.shatteredpixel.shatteredpixeldungeon.hacks.light.Poise.strike( this, cell, attack ); //SHD
	}
	
	public void operate( int cell ) {
		operate( cell, null );
	}
	
	public synchronized void operate( int cell, Callback callback ) {
		if (Net.isHost()) NetEvents.anim( ch, "o", cell );
		animCallback = callback;
		turnTo( ch.pos, cell );
		play( operate );
	}
	
	public void zap( int cell ) {
		zap( cell, null );
	}
	
	public synchronized void zap( int cell, Callback callback ) {
		if (Net.isHost()) NetEvents.anim( ch, "z", cell );
		animCallback = callback;
		turnTo( ch.pos, cell );
		play( zap );
	}
	
	/**
	 * Online coop client: plays an attack (a), operate (o) or zap (z) animation which happened on the host.
	 * Sprites may run game logic when these animations end, so they finish with a neutral listener here.
	 */
	public synchronized void playRemote( String kind, int cell ) {
		final Animation anim;
		switch (kind){
			case "a": anim = attack; break;
			case "o": anim = operate; break;
			case "z": anim = zap; break;
			case "f": flash(); return;
			default: anim = null;
		}
		if (anim == null || ch == null) return;
		//the walk is over on the host
		glideHurry = true;
		turnTo( ch.pos, cell );
		listener = new Listener() {
			@Override
			public void onComplete( Animation completed ) {
				listener = CharSprite.this;
				if (completed == anim) {
					idle();
				} else {
					CharSprite.this.onComplete( completed );
				}
			}
		};
		play( anim );
		if (anim == attack) com.shatteredpixel.shatteredpixeldungeon.hacks.light.Poise.strike( this, cell, anim ); //SHD
	}

	public void turnTo( int from, int to ) {
		int fx = from % Dungeon.level.width();
		int tx = to % Dungeon.level.width();
		if (tx > fx) {
			flipHorizontal = false;
		} else if (tx < fx) {
			flipHorizontal = true;
		}
	}

	public void jump( int from, int to, Callback callback ) {
		float distance = Math.max( 1f, Dungeon.level.trueDistance( from, to ));
		jump( from, to, distance * 2, distance * 0.1f, callback );
	}

	public void jump( int from, int to, float height, float duration,  Callback callback ) {
		if (Net.isHost()) NetEvents.jump( ch, from, to, height, duration );
		jumpCallback = callback;
		stopGlide();

		jumpTweener = new JumpTweener( this, worldToCamera( to ), height, duration );
		jumpTweener.listener = this;
		parent.add( jumpTweener );

		turnTo( from, to );
	}

	//used when a character gets back up after dying, e.g. a downed hero in coop
	public void revive() {
		crumble = null; //SHD
		play( idle, true );
	}

	public boolean showsDeath() {
		return curAnim != null && curAnim == die;
	}

	public void die() {
		if (!ahead.isEmpty()){
			stopGlide();
			if (ch != null) place( ch.pos );
		}
		sleeping = false;
		skin( null ); //SHD
		processStateRemoval( State.PARALYSED );
		play( die );

		hideEmo();
		
		if (health != null){
			health.killAndErase();
		}
	}
	
	public Emitter emitter() {
		Emitter emitter = GameScene.emitter();
		if (emitter != null) emitter.pos( this );
		return emitter;
	}
	
	public Emitter centerEmitter() {
		Emitter emitter = GameScene.emitter();
		if (emitter != null) emitter.pos( center() );
		return emitter;
	}
	
	public Emitter bottomEmitter() {
		Emitter emitter = GameScene.emitter();
		if (emitter != null) emitter.pos( x, y + height, width, 0 );
		return emitter;
	}
	
	public void burst( final int color, int n ) {
		if (visible) {
			Splash.at( center(), color, n );
		}
	}
	
	public void bloodBurstA( PointF from, int damage ) {
		if (visible) {
			com.shatteredpixel.shatteredpixeldungeon.hacks.light.Poise.struck( this, from, damage ); //SHD
			PointF c = center();
			int n = (int)Math.min( 9 * Math.sqrt( (double)damage / ch.HT ), 9 );
			Splash.at( c, PointF.angle( from, c ), 3.1415926f / 2, blood(), n );
		}
	}

	public int blood() {
		return 0xFFBB0000;
	}
	
	public void flash() {
		if (Net.isHost()) NetEvents.anim( ch, "f", -1 );
		ra = ba = ga = 1f;
		flashTime = FLASH_INTERVAL;
	}

	private final HashSet<State> stateAdditions = new HashSet<>();

	public void add( State state ) {
		//instant as it just changes an animation property that will get read later
		if (state == State.PARALYSED){
			paused = true;
		} else {
			synchronized (State.class) {
				stateRemovals.remove(state);
				stateAdditions.add(state);
			}
		}
	}

	private int auraColor = 0;
	private int auraRays = 0;

	//Aura needs color and ray count data too
	public void aura( int color, int nRays ){
		add(State.AURA);
		auraColor = color;
		auraRays = nRays;
	}

	protected synchronized void processStateAddition( State state ) {
		switch (state) {
			case BURNING:
				if (burning != null) burning.on = false;
				burning = emitter();
				burning.pour(FlameParticle.FACTORY, 0.06f);
				if (visible) {
					Sample.INSTANCE.play(Assets.Sounds.BURNING);
				}
				break;
			case LEVITATING:
				if (levitation != null) levitation.on = false;
				levitation = emitter();
				levitation.pour(Speck.factory(Speck.JET), 0.02f);
				break;
			case INVISIBLE:
				if (invisible != null) invisible.killAndErase();
				invisible = new AlphaTweener(this, 0.4f, 0.4f);
				if (parent != null) {
					parent.add(invisible);
				} else
					alpha(0.4f);
				break;
			case PARALYSED:
				paused = true;
				break;
			case FROZEN:
				if (iceBlock != null) iceBlock.killAndErase();
				iceBlock = IceBlock.freeze(this);
				break;
			case ILLUMINATED:
				if (light != null) light.putOut();
				GameScene.effect(light = new TorchHalo(this));
				break;
			case CHILLED:
				if (chilled != null) chilled.on = false;
				chilled = emitter();
				chilled.pour(SnowParticle.FACTORY, 0.1f);
				break;
			case DARKENED:
				if (darkBlock != null) darkBlock.killAndErase();
				darkBlock = DarkBlock.darken(this);
				break;
			case MARKED:
				if (marked != null) marked.on = false;
				marked = emitter();
				marked.pour(ShadowParticle.UP, 0.1f);
				break;
			case HEALING:
				if (healing != null) healing.on = false;
				healing = emitter();
				healing.pour(Speck.factory(Speck.HEALING), 0.5f);
				break;
			case SHIELDED:
				if (shield != null) shield.killAndErase();
				GameScene.effect(shield = new ShieldHalo(this));
				break;
			case HEARTS:
				if (hearts != null) hearts.on = false;
				hearts = emitter();
				hearts.pour(Speck.factory(Speck.HEART), 0.5f);
				break;
			case GLOWING:
				if (glowBlock != null) glowBlock.killAndErase();
				glowBlock = GlowBlock.lighten(this);
				break;
			case AURA:
				if (aura != null)   aura.killAndErase();
				float size = Math.max(width(), height());
				size = Math.max(size+4, 16);
				aura = new Flare(auraRays, size);
				aura.angularSpeed = 90;
				aura.color(auraColor, true);
				aura.visible = visible;

				if (parent != null) {
					aura.show(this, 0);
				}
				break;
		}
	}

	private final HashSet<State> stateRemovals = new HashSet<>();

	public void remove( State state ) {
		//instant as it just changes an animation property that will get read later
		if (state == State.PARALYSED){
			paused = false;
		} else {
			synchronized (State.class) {
				stateAdditions.remove(state);
				stateRemovals.add(state);
			}
		}
	}

	public void clearAura(){
		remove(State.AURA);
	}

	protected synchronized void processStateRemoval( State state ) {
		switch (state) {
			case BURNING:
				if (burning != null) {
					burning.on = false;
					burning = null;
				}
				break;
			case LEVITATING:
				if (levitation != null) {
					levitation.on = false;
					levitation = null;
				}
				break;
			case INVISIBLE:
				if (invisible != null) {
					invisible.killAndErase();
					invisible = null;
				}
				alpha(1f);
				break;
			case PARALYSED:
				paused = false;
				break;
			case FROZEN:
				if (iceBlock != null) {
					iceBlock.melt();
					iceBlock = null;
				}
				break;
			case ILLUMINATED:
				if (light != null) {
					light.putOut();
					light = null;
				}
				break;
			case CHILLED:
				if (chilled != null) {
					chilled.on = false;
					chilled = null;
				}
				break;
			case DARKENED:
				if (darkBlock != null) {
					darkBlock.lighten();
					darkBlock = null;
				}
				break;
			case MARKED:
				if (marked != null) {
					marked.on = false;
					marked = null;
				}
				break;
			case HEALING:
				if (healing != null) {
					healing.on = false;
					healing = null;
				}
				break;
			case SHIELDED:
				if (shield != null) {
					shield.putOut();
				}
				break;
			case HEARTS:
				if (hearts != null) {
					hearts.on = false;
					hearts = null;
				}
				break;
			case GLOWING:
				if (glowBlock != null){
					glowBlock.darken();
					glowBlock = null;
				}
				break;
			case AURA:
				if (aura != null){
					aura.killAndErase();
					aura = null;
				}
				break;
		}
	}
	
	@Override
	public void update() {
		if (paused && ch != null && curAnim != null && !curAnim.looped && !finished){
			//coop: finished first and in one step, otherwise an animation which starts right now would never end
			synchronized (this) {
				if (curAnim != null && !curAnim.looped && !finished){
					finished = true;
					listener.onComplete(curAnim);
				}
			}
		}
		
		super.update();
		updateGlide();
		if (skin != null) skin.updateWith( this ); //SHD
		if (ch != null) poise = com.shatteredpixel.shatteredpixeldungeon.hacks.light.Poise.follow( poise, this, ch, isMoving ); //SHD
		
		if (flashTime > 0 && (flashTime -= Game.elapsed) <= 0) {
			resetColor();
		}

		synchronized (State.class) {
			for (State s : stateAdditions) {
				processStateAddition(s);
			}
			stateAdditions.clear();
			for (State s : stateRemovals) {
				processStateRemoval(s);
			}
			stateRemovals.clear();
		}

		if (burning != null) {
			burning.visible = visible;
		}
		if (levitation != null) {
			levitation.visible = visible;
		}
		if (iceBlock != null) {
			iceBlock.visible = visible;
		}
		if (light != null) {
			light.visible = visible;
		}
		if (chilled != null) {
			chilled.visible = visible;
		}
		if (darkBlock != null) {
			darkBlock.visible = visible;
		}
		if (marked != null) {
			marked.visible = visible;
		}
		if (healing != null) {
			healing.visible = visible;
		}
		if (hearts != null) {
			hearts.visible = visible;
		}
		//shield fx updates its own visibility
		if (aura != null) {
			if (aura.parent == null) {
				aura.show(this, 0);
			}
			aura.visible = visible;
			aura.point(center());
		}
		if (glowBlock != null){
			glowBlock.visible =visible;
		}

		if (sleeping) {
			showSleep();
		} else {
			hideSleep();
		}
		synchronized (EmoIcon.class) {
			if (emo != null && emo.alive) {
				emo.visible = visible;
			}
		}
	}
	
	@Override
	public void resetColor() {
		super.resetColor();
		if (invisible != null){
			alpha(0.4f);
		}
	}
	
	public void showSleep() {
		synchronized (EmoIcon.class) {
			if (!(emo instanceof EmoIcon.Sleep)) {
				if (emo != null) {
					emo.killAndErase();
				}
				emo = new EmoIcon.Sleep(this);
				emo.visible = visible;
			}
		}
		idle();
	}
	
	public void hideSleep() {
		synchronized (EmoIcon.class) {
			if (emo instanceof EmoIcon.Sleep) {
				emo.killAndErase();
				emo = null;
			}
		}
	}
	
	public void showAlert() {
		synchronized (EmoIcon.class) {
			if (!(emo instanceof EmoIcon.Alert)) {
				if (emo != null) {
					emo.killAndErase();
				}
				emo = new EmoIcon.Alert(this);
				emo.visible = visible;
			}
		}
	}
	
	public void hideAlert() {
		synchronized (EmoIcon.class) {
			if (emo instanceof EmoIcon.Alert) {
				emo.killAndErase();
				emo = null;
			}
		}
	}

	public void showInvestigate() {
		synchronized (EmoIcon.class) {
			if (!(emo instanceof EmoIcon.Investigate)) {
				if (emo != null) {
					emo.killAndErase();
				}
				emo = new EmoIcon.Investigate(this);
				emo.visible = visible;
			}
		}
	}

	public void hideInvestigate() {
		synchronized (EmoIcon.class) {
			if (emo instanceof EmoIcon.Investigate) {
				emo.killAndErase();
				emo = null;
			}
		}
	}
	
	public void showLost() {
		synchronized (EmoIcon.class) {
			if (!(emo instanceof EmoIcon.Lost)) {
				if (emo != null) {
					emo.killAndErase();
				}
				emo = new EmoIcon.Lost(this);
				emo.visible = visible;
			}
		}
	}
	
	public void hideLost() {
		synchronized (EmoIcon.class) {
			if (emo instanceof EmoIcon.Lost) {
				emo.killAndErase();
				emo = null;
			}
		}
	}

	public void hideEmo(){
		synchronized (EmoIcon.class) {
			if (emo != null) {
				emo.killAndErase();
				emo = null;
			}
		}
	}
	
	@Override
	public void kill() {
		super.kill();
		
		hideEmo();
		
		for( State s : State.values()){
			processStateRemoval(s);
		}
		
		if (health != null){
			health.killAndErase();
		}
	}

	private float[] shadowMatrix = new float[16];

	@Override
	protected void updateMatrix() {
		super.updateMatrix();
		if (poise != null) poise.move( matrix ); //SHD
		Matrix.copy(matrix, shadowMatrix);
		Matrix.translate(shadowMatrix,
				shadowCenter() * (1f - shadowWidth), //SHD
				(height * (1f - shadowHeight)) + shadowOffset);
		Matrix.scale(shadowMatrix, shadowWidth, shadowHeight);
		if (poise != null) poise.lift( matrix ); //SHD: the shadow stays on the ground
	}

	@Override
	public void draw() {
		if (skin != null){ skin.drawAs( this ); return; } //SHD
		if (texture == null || (!dirty && buffer == null))
			return;

		if (renderShadow) {
			if (dirty) {
				((Buffer)verticesBuffer).position(0);
				verticesBuffer.put(vertices);
				if (buffer == null)
					buffer = new Vertexbuffer(verticesBuffer);
				else
					buffer.updateVertices(verticesBuffer);
				dirty = false;
			}

			NoosaScript script = NoosaScript.get();

			texture.bind();

			script.camera(camera());

			updateMatrix();

			script.uModel.valueM4(shadowMatrix);
			script.lighting(
					0, 0, 0, am * .6f,
					0, 0, 0, aa * .6f);

			script.drawQuad(buffer);
		}

		if (crumble != null) { //SHD
			updateMatrix();
			crumble.draw( this, matrix );
			return;
		}
		drawBehind(); //SHD
		super.draw();

	}

	@Override
	public void onComplete( Tweener tweener ) {
		if (tweener == jumpTweener) {

			if (visible && Dungeon.level.water[ch.pos] && !ch.flying) {
				GameScene.ripple( ch.pos );
			}
			if (jumpCallback != null) {
				jumpCallback.call();
			}
			GameScene.sortMobSprites();

		} else if (tweener == motion) {

			synchronized (this) {
				isMoving = false;

				motion.killAndErase();
				motion = null;
				//online clients only show the movement, the host handles what happens after it
				if (Net.isClient()) {
					if (looping()) idle();
				} else if (ch != null) {
					ch.onMotionComplete();
				}

				GameScene.sortMobSprites();
				notifyAll();
			}

		}
	}

	@Override
	public synchronized void onComplete( Animation anim ) {
		
		if (animCallback != null) {
			Callback executing = animCallback;
			animCallback = null;
			executing.call();
		} else if (Net.isClient()) {

			if (anim == attack || anim == operate) idle();

		} else {
			
			if (anim == attack) {
				
				idle();
				if (ch != null) ch.onAttackComplete(); //SHD
				
			} else if (anim == operate) {
				
				idle();
				if (ch != null) ch.onOperateComplete(); //SHD
				
			}
			
		}
	}

	private static class JumpTweener extends Tweener {

		public CharSprite visual;

		public PointF start;
		public PointF end;

		public float height;

		public JumpTweener( CharSprite visual, PointF pos, float height, float time ) {
			super( visual, time );

			this.visual = visual;
			start = visual.point();
			end = pos;

			this.height = height;
		}

		@Override
		protected void updateValues( float progress ) {
			float hVal = -height * 4 * progress * (1 - progress);
			visual.point( PointF.inter( start, end, progress ).offset( 0, hVal ) );
			visual.shadowOffset = 0.25f - hVal*0.8f;
		}
	}
}
