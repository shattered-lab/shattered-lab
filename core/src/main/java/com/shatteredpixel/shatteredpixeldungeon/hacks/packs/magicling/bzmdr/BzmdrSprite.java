/*
 * Shattered Lab, content pack "Magic Ling: BZMDR".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * BzmdrSprite: BZMDR, with the animations of both his forms (the fork's BZMDRBossSprite): purple, then red.
 * Change from the fork: what he does outside of walking and plain attacks is sent to the other devices of a shared
 * game, and a picture never takes the place of an attack that the game still waits for.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bzmdr;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackFx;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;

public class BzmdrSprite extends MobSprite {

	public static final String TEXTURE = "sprites/packs/magicling_bzmdr/bzmdr.png";
	static final int W = 43, H = 29;

	public static final int PRE_IDLE = 0, UNSHEATHE = 1, FLASH = 2, TEN_SLASH = 3, SWORD_QI = 4, TRANSITION = 5,
			RED_FLASH = 6, QI_BURST = 7, THROW = 8, STAR = 9, JUDGMENT = 10, CHARGE = 11, LAST_GIFT = 12, SWING = 13;

	private final Animation[] skills = new Animation[13];
	private final Animation[] calm, red;
	private boolean redForm;
	private int next;
	private float wait;
	private boolean wasGone;

	public BzmdrSprite(){
		super();
		texture( TEXTURE );
		TextureFilm f = new TextureFilm( texture, W, H );
		skills[PRE_IDLE] = anim( f, 5, true, 0, 3 );
		skills[UNSHEATHE] = anim( f, 10, false, 4, 14 );
		skills[FLASH] = anim( f, 14, false, 32, 34 );
		skills[TEN_SLASH] = anim( f, 14, false, 35, 41 );
		skills[SWORD_QI] = anim( f, 20, false, 42, 47 );
		skills[TRANSITION] = anim( f, 14, false, 48, 61 );
		skills[RED_FLASH] = anim( f, 14, false, 80, 82 );
		skills[QI_BURST] = anim( f, 14, false, 83, 88 );
		skills[THROW] = anim( f, 14, false, 89, 92 );
		skills[STAR] = anim( f, 14, false, 93, 98 );
		skills[JUDGMENT] = anim( f, 20, false, 55, 61 );
		skills[CHARGE] = anim( f, 14, false, 99, 99 );
		skills[LAST_GIFT] = anim( f, 14, false, 100, 105 );
		calm = new Animation[]{ anim( f, 10, true, 14, 21 ), anim( f, 16, true, 22, 27 ), anim( f, 14, false, 28, 31 ), anim( f, 14, false, 28, 31 ) };
		red = new Animation[]{ anim( f, 10, true, 62, 69 ), anim( f, 16, true, 70, 75 ), anim( f, 14, false, 76, 79 ), anim( f, 14, false, 76, 79 ) };
		//the fork has no frames of his death either: those of his last gift
		die = anim( f, 14, false, 100, 105 );
		zap = skills[SWORD_QI];
		form( false );
		play( idle );
	}

	static Animation anim( TextureFilm film, int fps, boolean looped, int from, int to ){
		Animation a = new Animation( fps, looped );
		Object[] frames = new Object[to - from + 1];
		for (int i = 0; i < frames.length; i++) frames[i] = from + i;
		a.frames( film, frames );
		return a;
	}

	private void form( boolean red ){
		redForm = red;
		Animation[] set = red ? this.red : calm;
		idle = set[0];
		run = set[1];
		attack = set[2];
	}

	public boolean redForm(){ return redForm; }

	@Override
	public void link( Char ch ){
		super.link( ch );
		if (ch instanceof BZMDR && ((BZMDR) ch).phaseTwo()){
			form( true );
			play( idle );
		}
	}

	private boolean anim( Animation a ){
		return curAnim == a;
	}

	@Override
	public void update(){
		super.update();
		//gone altogether, his health bar with him
		boolean gone = ch instanceof BZMDR && ((BZMDR) ch).hidden();
		if (gone) visible = false;
		else if (wasGone && ch != null && Dungeon.level != null) visible = Dungeon.level.heroFOV[ch.pos];
		wasGone = gone;
		if (wait > 0 && (wait -= Game.elapsed) <= 0) playSkill( next );
		//his second form, also when this device missed how he took it
		if (!redForm && ch instanceof BZMDR && ((BZMDR) ch).phaseTwo() && !((BZMDR) ch).changing()
				&& !anim( skills[TRANSITION] ) && !anim( attack ) && !anim( die )){
			form( true );
			if (!isMoving) play( idle );
		}
	}

	@Override
	public void draw(){
		if (ch instanceof BZMDR && ((BZMDR) ch).hidden()) return;
		super.draw();
	}

	@Override
	public synchronized void onComplete( Animation anim ){
		super.onComplete( anim );
		if (anim == die || anim == attack || anim == skills[CHARGE] || curAnim != anim) return;
		if (anim == skills[TRANSITION]) form( true );
		idle();
	}

	/** Shows one of his skills here and for everyone else. */
	public void skill( int what, float later ){
		if (ch != null) PackFx.send( PackFx.BZMDR_SPRITE, ch.id(), what, later );
		soon( what, later );
	}

	private void soon( int what, float later ){
		if (later <= 0){
			playSkill( what );
			return;
		}
		next = what;
		wait = later;
	}

	void playSkill( int what ){
		//the game waits for the end of an attack or a step, don't take their place
		if (anim( attack ) || isMoving || anim( die )) return;
		if (what == SWING) play( (redForm ? red : calm)[3] );
		else if (what >= 0 && what < skills.length) play( skills[what] );
	}

	public static void remote( float[] data ){
		if (data.length < 2) return;
		Actor a = Actor.findById( (int) data[0] );
		if (a instanceof BZMDR && ((BZMDR) a).sprite instanceof BzmdrSprite) ((BzmdrSprite) ((BZMDR) a).sprite).soon( (int) data[1], data.length > 2 ? data[2] : 0 );
	}
}
