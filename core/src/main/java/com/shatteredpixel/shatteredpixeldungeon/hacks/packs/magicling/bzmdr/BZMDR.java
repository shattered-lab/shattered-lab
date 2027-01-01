/*
 * Shattered Lab, content pack "Magic Ling: BZMDR".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * BZMDR: the keeper of balance under the tumulus. 500000 health, of which 5000 matter: below 498000 he takes his
 * second form, at 495000 he can't be hurt any more and gives his last gift, five deadly rounds after which he falls.
 * No hit takes more than 325 from him, and every 200 health he loses leave a cell of the breath of death.
 * First form: sword qi, a slash in a cross, a flash next to the hero, and every plain blow that hits strikes twice.
 * Second form: as fast as the hero, half of his blows are true damage, each plain blow brings death damage; a slam,
 * bursts of qi, thrown brews, falling stars after each skill (the good ones: standing under them takes death damage
 * away), five volleys of stars, doomsday or the final judgment, and once the two rings of Huangquan.
 * Changes from the fork: every hero of a shared game is a target of the skills that follow a hero, and his health
 * grows by dividing the damage, so his thresholds stay; the intro and the change of form happen in his own turn
 * (the fork froze the hero for it); what he became immune to in the first form is saved; Huangquan is shown again
 * after loading (the fork struck at once); away from his hall a blow of 500000 kills him (cheats); the special cases for the fork's flower wreath and unblessed ankh, its
 * coins and its portal are left out.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bzmdr;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ConfusionGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.SmokeScreen;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.StenchGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.coop.CoopBalance;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.Net;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PurpleParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.Hits;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon.HalomethaneBurning;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon.HalomethaneFire;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.BlizzardBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.CausticBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.InfernalBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.ShockingBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

public class BZMDR extends Mob implements Hits.Piercing {

	public static final int HEALTH = 500000, PHASE_TWO = 498000, HUANGQUAN = 496000, LAST_GIFT = 495000;
	public static final int MAX_HIT = 325, BREATH_PER_LOSS = 200, GIFT_ROUNDS = 5, GIFT_TURNS = 5;
	public static final float BLIND_TURNS = 6f;
	private static final int STAR_VOLLEYS = 5, STAR_RAYS = 5, STAR_SPREAD = 150;
	private static final int MIND_VISION_EVERY = 13, MIND_VISION_FOR = 4, BACKLASH = 250;
	private static final int COLOR_GIFT = 0x00FFFF;

	private static final List<Class<?>> DAMAGING = Arrays.asList( Bleeding.class, Poison.class, Burning.class,
			Corrosion.class, HalomethaneBurning.class, Ooze.class );
	private static final List<Class<? extends Potion>> BREWS = Arrays.asList( BlizzardBrew.class, InfernalBrew.class,
			ShockingBrew.class, CausticBrew.class, BlueFlame.class );

	public enum Act { NONE, TEN_SLASH, SWORD_QI, QI_BURST, SLAM, HUANGQUAN, STAR, DOOMSDAY, LAST_GIFT }

	//what goes on now; only Huangquan and the last gift go on after loading, other skills are forgotten as in the fork
	private Act act = Act.NONE;
	private int actTurns, lockStrikes, lockTurn, starHits;
	private int[] cells = {}, centers = {}, locked = {};
	private float[] angles, lens;
	private float aim;
	private final ArrayList<Delayed> pending = new ArrayList<>();
	private final ArrayList<Class<? extends Potion>> brews = new ArrayList<>();
	private Class<? extends Potion> thrown;
	private int thrownTo;
	private boolean trueHit, chaining, resumed, ending;
	private float rest;

	private boolean waiting, phaseTwo, changing, slammed, attacked, huangquanUsed, huangquanOn, giftOn, backlash, hidden;
	private int lost, breaths, turn, nextVision = MIND_VISION_EVERY, visionUntil, round, quadrant = -1, paralysisAt = -1;
	private int[] safe = {};
	private final HashSet<Class<?>> felt = new HashSet<>();
	private final LinkedHashSet<Class<?>> gained = new LinkedHashSet<>();

	{
		spriteClass = BzmdrSprite.class;
		HP = HT = HEALTH;
		defenseSkill = 50;
		baseSpeed = 2f;
		EXP = 0;
		maxLvl = 30;
		state = HUNTING;
		properties.add( Property.BOSS );
		Collections.addAll( immunities, Corruption.class, Sleep.class, MagicalSleep.class, ParalyticGas.class,
				ConfusionGas.class, StenchGas.class, SmokeScreen.class );
	}

	// what others ask

	public boolean phaseTwo(){ return phaseTwo; }
	public boolean changing(){ return changing; }
	public boolean hidden(){ return hidden; }
	public boolean lastGift(){ return giftOn; }
	public int round(){ return round; }
	public int breaths(){ return breaths; }
	public Act doing(){ return act; }
	public int[] marked(){ return cells; }
	public int[] safeCells(){ return safe; }
	public boolean backlash(){ return backlash; }

	@Override
	public boolean piercing(){ return trueHit; }

	//the boss bar: untouched until his first blow, then the 5000 health that matter
	public int barHealth(){ return attacked ? Math.max( 0, HP - LAST_GIFT ) : HT; }
	public int barMax(){ return attacked ? HEALTH - LAST_GIFT : HT; }

	private static BzmdrLevel arena(){
		return Dungeon.level instanceof BzmdrLevel ? (BzmdrLevel) Dungeon.level : null;
	}

	private BzmdrSprite body(){
		return sprite instanceof BzmdrSprite ? (BzmdrSprite) sprite : null;
	}

	private void skill( int what ){
		if (body() != null) body().skill( what, 0 );
	}

	/** BzmdrLevel: he appears with his scene. */
	void comes(){
		waiting = true;
	}

	//numbers

	@Override
	public int damageRoll(){
		return Math.round( Random.NormalFloat( 72, 108 ) ) + (phaseTwo ? weaponLevel() : 0);
	}

	@Override
	public int attackSkill( Char target ){ return 50; }

	@Override
	public int drRoll(){
		return super.drRoll() + Random.NormalIntRange( 36, 72 ) + (phaseTwo ? armorLevel() : 0);
	}

	@Override
	public float speed(){
		Hero h = phaseTwo ? foe() : null;
		return h == null ? super.speed() : Math.max( 1f, h.speed() );
	}

	@Override
	public float attackDelay(){
		Hero h = phaseTwo ? foe() : null;
		return h == null ? super.attackDelay() : Math.min( 1f, Math.max( .05f, h.attackDelay() ) );
	}

	private int weaponLevel(){
		Hero h = foe();
		return h == null || h.belongings.weapon() == null ? 0 : Math.max( 0, h.belongings.weapon().buffedLvl() );
	}

	private int armorLevel(){
		Hero h = foe();
		Armor a = h == null ? null : h.belongings.armor();
		return a == null ? 0 : Math.max( 0, a.buffedLvl() );
	}

	//the damage is divided instead
	@Override
	public float coopBossHpMult(){ return 1f; }

	// whom he sees

	private Hero foe(){
		Hero best = null;
		for (Hero h : Party.standing()){
			if (best == null || sees( h ) && !sees( best )
					|| sees( h ) == sees( best ) && Dungeon.level.distance( pos, h.pos ) < Dungeon.level.distance( pos, best.pos )) best = h;
		}
		return best;
	}

	private boolean sees( Hero h ){
		if (turn <= visionUntil) return true;
		return fieldOfView != null && fieldOfView.length == Dungeon.level.length() && fieldOfView[h.pos] && h.invisible <= 0;
	}

	private boolean seesAny(){
		for (Hero h : Party.standing()) if (sees( h )) return true;
		return false;
	}

	@Override
	public boolean surprisedBy( Char enemy, boolean attacking ){
		return !(enemy instanceof Hero && turn <= visionUntil) && super.surprisedBy( enemy, attacking );
	}

	private boolean prey( Char ch ){
		if (ch == null || ch == this || !ch.isAlive()) return false;
		return ch instanceof Hero ? Party.isStanding( (Hero) ch ) : ch.alignment == Alignment.ALLY;
	}

	private LinkedHashSet<Char> preyOn( int[] cells ){
		LinkedHashSet<Char> out = new LinkedHashSet<>();
		for (int c : cells) if (prey( Actor.findChar( c ) )) out.add( Actor.findChar( c ) );
		return out;
	}

	private boolean preyWithin( int radius ){
		return !preyOn( square( pos, radius ) ).isEmpty();
	}

	private boolean heroWithin( int radius ){
		for (Char c : preyOn( square( pos, radius ) )) if (c instanceof Hero) return true;
		return false;
	}

	// what he can't be hurt by

	private boolean still(){
		return waiting || changing || giftOn || hidden;
	}

	@Override
	public boolean isInvulnerable( Class effect ){
		return !ending && (waiting || changing || giftOn || hidden && effect != BZMDR.class) || super.isInvulnerable( effect );
	}

	@Override
	public boolean isImmune( Class effect ){
		if (phaseTwo && (effect == Burning.class || effect == HalomethaneBurning.class || effect == Ooze.class)) return true;
		return super.isImmune( effect );
	}

	private static boolean damaging( Class<?> c ){
		for (Class<?> d : DAMAGING) if (d.isAssignableFrom( c )) return true;
		return false;
	}

	@Override
	public synchronized boolean add( Buff buff ){
		boolean bad = buff.type == Buff.buffType.NEGATIVE;
		if (bad && phaseTwo && !damaging( buff.getClass() )) return false;
		if (!super.add( buff )) return false;
		if (bad){
			felt.add( buff.getClass() );
			if (buff instanceof Paralysis) paralysisAt = turn + 8;
		}
		return true;
	}

	//in the first form each debuff works on him once, then he is immune to it; to paralysis 8 turns after it began
	private void learn(){
		HashSet<Class<?>> now = new HashSet<>();
		for (Buff b : buffs()) if (b.type == Buff.buffType.NEGATIVE) now.add( b.getClass() );
		for (Class<?> c : new ArrayList<>( felt )){
			if (c == Paralysis.class || now.contains( c )) continue;
			immune( c );
			felt.remove( c );
		}
		felt.addAll( now );
		if (paralysisAt > 0 && turn >= paralysisAt){
			immune( Paralysis.class );
			felt.remove( Paralysis.class );
			paralysisAt = -1;
		}
	}

	private void immune( Class<?> c ){
		immunities.add( c );
		gained.add( c );
	}

	@Override
	public void damage( int dmg, Object src ){
		//summoned away from his hall, a blow as strong as his whole health fells him; only cheats hit like that
		if (arena() == null && dmg >= HT){
			ending = true;
			super.damage( dmg, src );
			ending = false;
			return;
		}
		if (still() && !ending) return;
		int floor = phaseTwo ? LAST_GIFT : PHASE_TWO;
		if (dmg > 0){
			dmg = Math.min( dmg, MAX_HIT );
			//several heroes: the same thresholds, less from each blow
			float mult = src == this ? 1f : Math.max( 1f, CoopBalance.bossHpMult() );
			if (mult > 1f){
				rest += dmg / mult;
				dmg = (int) rest;
				rest -= dmg;
			}
			dmg = Math.min( dmg, HP - floor );
			if (dmg <= 0) return;
			LockedFloor.addTimeToAll( dmg );
		}
		int before = HP;
		super.damage( dmg, src );
		int least = Math.max( floor, before - MAX_HIT );
		if (HP < least && before >= least) HP = least;
		if (HP < before){
			lost += before - HP;
			while (breaths < lost / BREATH_PER_LOSS && DeathBreath.spawnRandom()) breaths++;
		}
	}

	// his blows

	private void firstBlow(){
		if (attacked) return;
		attacked = true;
		yell( Messages.get( this, "yell_first_attack" ) );
	}

	@Override
	public boolean attack( Char enemy, float dmgMulti, float dmgBonus, float accMulti ){
		if (Party.standing().isEmpty()) return false;
		firstBlow();
		boolean hit;
		trueHit = phaseTwo && Random.Float() < .5f;
		try {
			hit = super.attack( enemy, dmgMulti, dmgBonus, accMulti );
		} finally {
			trueHit = false;
		}
		if (hit && enemy.isAlive()){
			again( enemy, 0 );
			if (backlash && !giftOn) damage( BACKLASH, this );
		}
		return hit;
	}

	@Override
	public int attackProc( Char enemy, int damage ){
		damage = super.attackProc( enemy, damage );
		if (phaseTwo && enemy instanceof Hero) DeathDamage.add( (Hero) enemy, 5 );
		return damage;
	}

	//first form: a blow or skill that hit a hero next to him is followed by one more plain blow
	private void again( Char target, float later ){
		if (phaseTwo || chaining || !(target instanceof Hero) || !prey( target ) || Dungeon.level.distance( pos, target.pos ) > 1) return;
		int cell = target.pos;
		chaining = true;
		try {
			super.attack( target, 1f, 0f, 1f );
		} finally {
			chaining = false;
		}
		if (body() != null) body().skill( BzmdrSprite.SWING, later );
		BzmdrFx.slash( cell, angle( pos, cell ) + Random.Float( -.4f, .4f ), .4f, later );
		hurt( target, 3, 6 );
		Sample.INSTANCE.play( Assets.Sounds.HIT_SLASH, 1.15f );
		PixelScene.shake( 1.4f, .28f );
	}

	private static void hurt( Char ch, int from, int to ){
		if (ch.sprite == null || ch.sprite.parent == null) return;
		ch.sprite.flash();
		ch.sprite.centerEmitter().burst( PurpleParticle.BURST, Random.IntRange( from, to ) );
	}

	/** Damage of a skill: always hits; magic, in the second form true damage half of the time. */
	private void strike( Char ch, int dmg ){
		if (!prey( ch )) return;
		firstBlow();
		if (ch.isInvulnerable( getClass() )) return;
		ch.damage( dmg, phaseTwo && Random.Float() < .5f ? new Hits.True( this ) : new Hits.Magic( this ) );
	}

	// his turn

	@Override
	protected boolean act(){
		if (!isAlive()) return super.act();
		if (Party.standing().isEmpty()){
			stopAll();
			spend( TICK );
			return true;
		}
		if (state != HUNTING) state = HUNTING;
		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()) fieldOfView = new boolean[Dungeon.level.length()];
		Dungeon.level.updateFieldOfView( this, fieldOfView );

		if (waiting) return scene( false );
		if (changing) return scene( true );
		if (phaseTwo && buff( Balance.class ) == null) Buff.affect( this, Balance.class );
		bar();

		turn++;
		if (turn >= nextVision){
			visionUntil = turn + MIND_VISION_FOR - 1;
			nextVision = turn + MIND_VISION_EVERY;
		}
		if (turn <= visionUntil) for (Hero h : Party.standing()) fieldOfView[h.pos] = true;
		learn();
		enemySeen = seesAny();
		if (sprite != null){
			sprite.hideAlert();
			sprite.hideLost();
		}
		if (paralysed > 0) return rest();

		tickPending();
		if (!isAlive()) return true;
		if (Party.standing().isEmpty()){
			stopAll();
			return rest();
		}
		if (thrown != null) return throwBrew();

		boolean busy = tickAct();
		if (!isAlive()) return true;
		if (Party.standing().isEmpty()){
			stopAll();
			return rest();
		}
		if (!phaseTwo && HP <= PHASE_TWO){
			secondForm();
			return scene( true );
		}
		if (busy) return rest();

		boolean ringsReady = phaseTwo && !huangquanUsed && HP < HUANGQUAN;
		if (!giftOn && !huangquanOn && !ringsReady && HP <= LAST_GIFT) startGift();
		if (act != Act.NONE) return rest();
		if (hidden){
			if (turn > lockTurn) tickLock();
			return rest();
		}
		if (phaseTwo){
			if (ringsReady){
				startHuangquan();
				return rest();
			}
			if (!slammed){
				startSlam();
				return rest();
			}
			if (!seesAny()){
				patrol();
				return rest();
			}
		}
		Hero h = foe();
		if (startSkill( h )) return rest();

		enemy = h;
		target = h.pos;
		if (Dungeon.level.adjacent( pos, h.pos )) return doAttack( h );
		int from = pos;
		if (getCloser( h.pos )){
			spend( 1 / speed() );
			return moveSprite( from, pos );
		}
		return rest();
	}

	private boolean rest(){
		spend( TICK );
		return true;
	}

	private void bar(){
		if (arena() != null && !BossHealthBar.isAssigned()) BossHealthBar.assignBoss( this );
	}

	//his turn lasts as long as the scene
	private boolean scene( boolean second ){
		BzmdrScenes.play( this, second, () -> {
			waiting = changing = false;
			bar();
			if (!second){
				notice();
				PixelScene.shake( 1f, 3f );
			}
			spend( TICK );
			next();
		} );
		return false;
	}

	@Override
	public void notice(){
		if (sprite != null) super.notice();
	}

	//nobody is left to fight
	private void stopAll(){
		act = Act.NONE;
		pending.clear();
		thrown = null;
		show();
		if (huangquanOn) BzmdrFx.stopHuangquan();
		if (giftOn) BzmdrFx.stopClock();
		WarnCell.release();
		if (giftOn){
			//a hero who is called back meets the same round again
			act = Act.LAST_GIFT;
			actTurns = Math.max( 1, actTurns );
			resumed = true;
		} else if (huangquanOn){
			act = Act.HUANGQUAN;
			resumed = true;
		}
	}

	private void hide(){
		hidden = true;
		invisible = 1;
	}

	private void show(){
		if (hidden) invisible = 0;
		hidden = false;
	}

	private void secondForm(){
		phaseTwo = changing = true;
		act = Act.NONE;
		pending.clear();
		thrown = null;
		show();
		gained.removeAll( DAMAGING );
		immunities.removeAll( DAMAGING );
		for (Buff b : new ArrayList<>( buffs() )) if (b.type == Buff.buffType.NEGATIVE && !damaging( b.getClass() )) b.detach();
		Buff.affect( this, Balance.class );
		Buff.detach( this, FlashCooldown.class );
		Buff.detach( this, TenSlashCooldown.class );
		Buff.detach( this, SwordQiCooldown.class );
		quadrant = -1;
		int w = Dungeon.level.width(), middle = w / 2 + Dungeon.level.height() / 2 * w;
		int to = landing( middle );
		if (to < 0) to = near( middle, 6 );
		jump( to );
	}

	private boolean startSkill( Hero h ){
		int dist = Dungeon.level.distance( pos, h.pos );
		if (!phaseTwo){
			if (buff( SwordQiCooldown.class ) == null && !preyWithin( 2 )){
				startSwordQi( h );
				return true;
			}
			if (buff( TenSlashCooldown.class ) == null && dist >= 1 && dist <= 2){
				startTenSlash( h );
				return true;
			}
			if (buff( FlashCooldown.class ) == null && !preyWithin( 1 )){
				int to = near( h.pos, 1 );
				if (to < 0) return false;
				Buff.affect( this, FlashCooldown.class, 8f );
				skill( BzmdrSprite.FLASH );
				jump( to );
				startTenSlash( h );
				return true;
			}
			return false;
		}
		if (buff( StarCooldown.class ) == null && dist >= 6){
			Buff.affect( this, StarCooldown.class, 20f );
			starHits = 0;
			angles = null;
			begin( Act.STAR, STAR_VOLLEYS * 2 );
			return true;
		}
		if (buff( QiBurstCooldown.class ) == null){
			Buff.affect( this, QiBurstCooldown.class, 6f );
			cells = Random.Int( 2 ) == 0 ? rect( h.pos, 2, 1 ) : rect( h.pos, 1, 2 );
			begin( Act.QI_BURST, 2 );
			warn( cells, WarnCell.QI_BURST );
			return true;
		}
		if (buff( ThrowCooldown.class ) == null && !heroWithin( 2 )){
			Buff.affect( this, ThrowCooldown.class, 15f );
			if (brews.isEmpty()){
				brews.addAll( BREWS );
				Random.shuffle( brews );
			}
			Class<? extends Potion> brew = brews.remove( 0 );
			int cell = h.pos;
			later( new int[]{ cell }, 1, WarnCell.WARN, () -> {
				if (giftOn) return;
				thrown = brew;
				thrownTo = cell;
			} );
			return true;
		}
		return false;
	}

	private void begin( Act what, int turns ){
		act = what;
		actTurns = turns;
	}

	private boolean tickAct(){
		switch (act){
			case TEN_SLASH: tenSlash(); return true;
			case SWORD_QI: swordQi(); return true;
			case QI_BURST: qiBurst(); return true;
			case SLAM: slam(); return true;
			case HUANGQUAN: huangquan(); return true;
			case STAR: star(); return true;
			case DOOMSDAY: doomsday(); return true;
			case LAST_GIFT: gift(); return true;
			default: return false;
		}
	}

	// first form

	private void startTenSlash( Hero h ){
		Buff.affect( this, TenSlashCooldown.class, 8f );
		cells = cross( h.pos, 1 );
		begin( Act.TEN_SLASH, 1 );
		warn( cells, WarnCell.DANGER );
	}

	private void tenSlash(){
		act = Act.NONE;
		firstBlow();
		skill( BzmdrSprite.TEN_SLASH );
		LinkedHashSet<Char> hit = preyOn( cells );
		for (Char ch : hit){
			strike( ch, Random.NormalIntRange( 72, 144 ) );
			hurt( ch, 4, 7 );
			again( ch, .45f );
		}
		Sample.INSTANCE.play( Assets.Sounds.HIT_SLASH, hit.isEmpty() ? 1f : 1.3f );
		PixelScene.shake( hit.isEmpty() ? .6f : 1.8f, hit.isEmpty() ? .2f : .35f );
		BzmdrFx.riftCross( cells, .55f );
		afterSkill();
	}

	private void startSwordQi( Hero h ){
		Buff.affect( this, SwordQiCooldown.class, 3f );
		float base = angle( pos, h.pos );
		angles = new float[3];
		for (int i = 0; i < 3; i++) angles[i] = base + (float) Math.toRadians( Random.IntRange( -60, 60 ) );
		cells = rays();
		begin( Act.SWORD_QI, 1 );
		warn( cells, WarnCell.WARN );
	}

	private void swordQi(){
		act = Act.NONE;
		firstBlow();
		skill( BzmdrSprite.SWORD_QI );
		LinkedHashSet<Char> hit = preyOn( cells );
		for (Char ch : hit){
			int cell = ch.pos;
			strike( ch, 72 );
			hurt( ch, 5, 9 );
			BzmdrFx.slash( cell, angle( pos, cell ) + Random.Float( -.55f, .55f ), .4f, 0 );
			again( ch, .3f );
		}
		Sample.INSTANCE.play( Assets.Sounds.HIT_SLASH, hit.isEmpty() ? 1f : 1.3f );
		PixelScene.shake( hit.isEmpty() ? .5f : 1.8f, hit.isEmpty() ? .15f : .35f );
		BzmdrFx.swordQi( pos, angles, lens, .55f );
		afterSkill();
	}

	//the cells of the rays from his place to the edge of the map; their lengths go to lens
	private int[] rays(){
		int w = Dungeon.level.width(), h = Dungeon.level.height();
		LinkedHashSet<Integer> out = new LinkedHashSet<>();
		lens = new float[angles.length];
		for (int i = 0; i < angles.length; i++){
			double dx = Math.cos( angles[i] ), dy = Math.sin( angles[i] );
			for (int step = 1; step <= w + h; step++){
				int x = pos % w + (int) Math.round( dx * step ), y = pos / w + (int) Math.round( dy * step );
				if (x < 0 || x >= w || y < 0 || y >= h) break;
				out.add( x + y * w );
				lens[i] = step;
			}
		}
		return array( out );
	}

	// second form

	private void startSlam(){
		List<Hero> heroes = Party.standing();
		centers = new int[heroes.size()];
		LinkedHashSet<Integer> all = new LinkedHashSet<>();
		for (int i = 0; i < centers.length; i++){
			centers[i] = push( heroes.get( i ), 10 );
			for (int c : square( centers[i], 2 )) all.add( c );
		}
		cells = array( all );
		begin( Act.SLAM, 5 );
		skill( BzmdrSprite.RED_FLASH );
		warn( cells, WarnCell.DANGER );
	}

	//throws the hero away from him and gives the cell where the hero will land
	private int push( Hero h, int power ){
		int w = Dungeon.level.width();
		int dx = Integer.compare( h.pos % w, pos % w ), dy = Integer.compare( h.pos / w, pos / w );
		if (dx == 0 && dy == 0) return h.pos;
		int far = h.pos, land = h.pos;
		boolean free = true;
		for (int i = 0; i < power; i++){
			int x = far % w + dx, y = far / w + dy;
			if (x < 0 || x >= w || y < 0 || y >= Dungeon.level.height()) break;
			far = x + y * w;
			if (!Dungeon.level.passable[far] || Actor.findChar( far ) != null) free = false;
			if (free) land = far;
		}
		if (far != h.pos) WandOfBlastWave.throwChar( h, new Ballistica( h.pos, far, Ballistica.MAGIC_BOLT ), power, false, false, this );
		return land;
	}

	private void slam(){
		if (--actTurns > 0) return;
		act = Act.NONE;
		slammed = true;
		jump( landing( centers[0] ) );
		skill( BzmdrSprite.QI_BURST );
		PixelScene.shake( 2f, 2f );
		for (int c : centers) BzmdrFx.slam( c, 2.5f, 1f );
		for (Char ch : preyOn( cells )){
			strike( ch, 108 );
			if (ch.isAlive()) Buff.affect( ch, Paralysis.class, 5f );
		}
		afterSkill();
	}

	private void qiBurst(){
		if (--actTurns > 0) return;
		act = Act.NONE;
		skill( BzmdrSprite.QI_BURST );
		for (Char ch : preyOn( cells )) strike( ch, 108 );
		BzmdrFx.qiBurst( cells, .6f );
		afterSkill();
	}

	//a star falls on each hero: 1 true damage, but 15 death damage less for one who is still there
	private void afterSkill(){
		if (!phaseTwo || giftOn || hidden || !isAlive()) return;
		for (Hero h : Party.standing()){
			int cell = h.pos;
			BzmdrFx.meteor( cell );
			later( new int[]{ cell }, 2, WarnCell.METEOR, () -> {
				Char ch = Actor.findChar( cell );
				if (giftOn || !(ch instanceof Hero) || !prey( ch )) return;
				ch.damage( 1, new Hits.True( this ) );
				DeathDamage.add( (Hero) ch, -15 );
			} );
		}
	}

	/** Blue flames, the fifth of his brews. */
	public static class BlueFlame extends InfernalBrew {
		@Override
		public void shatter( int cell ){
			splash( cell );
			if (Dungeon.level.heroFOV[cell]){
				Sample.INSTANCE.play( Assets.Sounds.SHATTER );
				Sample.INSTANCE.play( Assets.Sounds.BURNING );
			}
			for (int i : PathFinder.NEIGHBOURS9) if (!Dungeon.level.solid[cell + i]) GameScene.add( Blob.seed( cell + i, 7, HalomethaneFire.class ) );
		}
	}

	private boolean throwBrew(){
		Potion brew = com.watabou.utils.Reflection.newInstance( thrown );
		int cell = thrownTo;
		thrown = null;
		if (sprite != null) sprite.turnTo( pos, cell );
		skill( BzmdrSprite.THROW );
		afterSkill();
		if (sprite == null || sprite.parent == null || !Dungeon.level.heroFOV[pos] && !Dungeon.level.heroFOV[cell]){
			shatter( brew, cell );
			return rest();
		}
		brew.throwSound();
		((MissileSprite) sprite.parent.recycle( MissileSprite.class )).reset( sprite, cell, brew, () -> {
			shatter( brew, cell );
			spend( TICK );
			next();
		} );
		return false;
	}

	private void shatter( Potion brew, int cell ){
		brew.shatter( cell );
		for (Buff b : new ArrayList<>( buffs() )) if (b.type == Buff.buffType.NEGATIVE) b.detach();
		if (Dungeon.level.distance( pos, cell ) <= 3) damage( 30, this );
	}

	// the two rings of Huangquan: within 2 cells he is healed and takes all death damage away, from 3 to 5 cells the
	// hero gains 75 death damage, but every later blow costs him 250 health

	private void startHuangquan(){
		huangquanUsed = huangquanOn = true;
		for (Hero h : Party.standing()) Buff.affect( h, DarkEyes.class, BLIND_TURNS );
		begin( Act.HUANGQUAN, 1 );
		BzmdrFx.huangquan( pos );
	}

	private void huangquan(){
		if (resumed){
			resumed = false;
			BzmdrFx.huangquan( pos );
			return;
		}
		act = Act.NONE;
		BzmdrFx.stopHuangquan();
		skill( BzmdrSprite.TEN_SLASH );
		for (Hero h : Party.standing()){
			int d = Dungeon.level.distance( pos, h.pos );
			if (d <= 2){
				HP = HT;
				DeathDamage.clear( h );
			} else if (d <= 5){
				DeathDamage.add( h, 75 );
				backlash = true;
			}
		}
		BzmdrFx.ring( pos, 5.5f, .75f );
		huangquanOn = false;
		afterSkill();
	}

	// stars

	private void star(){
		actTurns--;
		Hero h = foe();
		if ((actTurns & 1) == 1){
			aim = angle( pos, h.pos );
			angles = new float[STAR_RAYS];
			for (int i = 0; i < STAR_RAYS; i++) angles[i] = aim + (float) Math.toRadians( -STAR_SPREAD / 2f + i * STAR_SPREAD / (STAR_RAYS - 1f) );
			cells = rays();
			warn( cells, WarnCell.WARN );
			return;
		}
		skill( BzmdrSprite.STAR );
		BzmdrFx.starVolley( pos, angles, lens, (float) Math.toRadians( STAR_SPREAD ), aim, .5f );
		boolean hit = false;
		for (Char ch : preyOn( cells )){
			hit |= ch instanceof Hero;
			int at = ch.pos;
			strike( ch, 144 );
			if (!ch.isAlive()) continue;
			int[] area = square( at, 1 );
			later( area, 1, WarnCell.DANGER, () -> {
				BzmdrFx.aftershock( area, .55f );
				for (Char c : preyOn( area )) strike( c, 108 );
			} );
		}
		if (hit) starHits++;
		if (Party.standing().isEmpty() || actTurns > 0) return;

		act = Act.NONE;
		if (starHits == 0){
			cells = breathCells();
			begin( Act.DOOMSDAY, 3 );
			skill( BzmdrSprite.CHARGE );
			BzmdrFx.charge( pos, 2.2f );
			warn( cells, WarnCell.DANGER );
			return;
		}
		if (starHits >= 2){
			int[] area = square( foe().pos, 2 );
			later( area, 2, WarnCell.DANGER, () -> {
				skill( BzmdrSprite.JUDGMENT );
				BzmdrFx.judgment( area, .85f );
				for (Char c : preyOn( area )) strike( c, 180 );
			} );
		}
		if (starHits >= STAR_VOLLEYS){
			hide();
			lockStrikes = 0;
			lockTurn = turn;
			lockOn();
		} else {
			afterSkill();
		}
	}

	private void lockOn(){
		List<Hero> heroes = Party.standing();
		locked = new int[heroes.size()];
		for (int i = 0; i < locked.length; i++) locked[i] = heroes.get( i ).pos;
	}

	//unseen, he strikes three times where each hero stood a turn ago
	private void tickLock(){
		boolean x = Random.Int( 2 ) != 0;
		LinkedHashSet<Char> hit = new LinkedHashSet<>();
		for (int c : locked){
			int[] area = x ? diagonal( c, 2 ) : cross( c, 2 );
			warn( area, WarnCell.DANGER );
			BzmdrFx.strike( area, x, .55f );
			hit.addAll( preyOn( area ) );
		}
		for (Char ch : hit){
			strike( ch, 108 );
			if (ch instanceof Hero && ch.isAlive()) DeathDamage.add( (Hero) ch, 20 );
		}
		if (Party.standing().isEmpty()) return;
		lockOn();
		if (++lockStrikes < 3) return;
		show();
		int to = near( foe().pos, 2 );
		jump( to < 0 ? near( pos, 2 ) : to );
		HP = Math.min( HT, HP + 1000 );
		skill( BzmdrSprite.JUDGMENT );
		afterSkill();
	}

	private static int[] breathCells(){
		LinkedHashSet<Integer> out = new LinkedHashSet<>();
		for (int c = 0; c < Dungeon.level.length(); c++){
			if (DeathBreath.at( c )) for (int i : square( c, 1 )) if (Dungeon.level.passable[i]) out.add( i );
		}
		return array( out );
	}

	private void doomsday(){
		if (--actTurns > 0){
			warn( cells, WarnCell.DANGER );
			return;
		}
		act = Act.NONE;
		for (Char ch : preyOn( cells )){
			firstBlow();
			if (ch.isInvulnerable( getClass() )) continue;
			if (Char.hit( this, ch, 1f, false )) ch.damage( 180, new Hits.True( this ) );
			else if (ch.sprite != null && ch.sprite.visible) ch.sprite.showStatus( CharSprite.NEUTRAL, ch.defenseVerb() );
		}
		skill( BzmdrSprite.QI_BURST );
		BzmdrFx.doomsday( cells, pos, 1f );
		afterSkill();
	}

	//while he sees nobody he goes from one quarter of the hall to the next
	private void patrol(){
		int w = Dungeon.level.width(), h = Dungeon.level.height();
		for (int i = 0; i < 4; i++){
			quadrant = (quadrant + 1) % 4;
			boolean left = quadrant == 0 || quadrant == 3, top = quadrant < 2;
			ArrayList<Integer> free = new ArrayList<>();
			for (int c = 0; c < Dungeon.level.length(); c++){
				if (c % w < w / 2 == left && c / w < h / 2 == top && free( c ) && !DeathBreath.at( c )) free.add( c );
			}
			if (free.isEmpty()) continue;
			int from = pos;
			jump( Random.element( free ) );
			BzmdrFx.patrol( from, false );
			BzmdrFx.patrol( pos, true );
			skill( BzmdrSprite.RED_FLASH );
			return;
		}
	}

	// the last gift: in each round the whole floor is deadly but one unmarked cell for each hero

	private void startGift(){
		giftOn = true;
		HP = LAST_GIFT;
		pending.clear();
		thrown = null;
		show();
		round = 0;
		begin( Act.LAST_GIFT, 0 );
		nextRound();
	}

	private void nextRound(){
		round++;
		actTurns = GIFT_TURNS;
		ArrayList<Integer> picked = new ArrayList<>();
		for (Hero h : Party.standing()) picked.add( safeFor( h.pos, picked ) );
		safe = array( picked );
		skill( BzmdrSprite.LAST_GIFT );
		showRound();
		PixelScene.shake( 1f, 2f );
	}

	private boolean isSafe( int cell ){
		for (int s : safe) if (s == cell) return true;
		return false;
	}

	//the unmarked cells are the safe ones. The marks of the first round stay for a turn, which teaches the rule
	private void showRound(){
		BzmdrFx.clock( actTurns );
		ArrayList<Integer> deadly = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++) if (Dungeon.level.passable[c] && !isSafe( c )) deadly.add( c );
		WarnCell.cells( COLOR_GIFT, round == 1 ? 2.5f : 2f, round == 1, deadly );
	}

	private void gift(){
		if (resumed){
			resumed = false;
			showRound();
			return;
		}
		WarnCell.release();
		actTurns--;
		if (actTurns > 0){
			BzmdrFx.clock( actTurns );
			return;
		}
		skill( BzmdrSprite.LAST_GIFT );
		BzmdrFx.stopClock();
		for (Hero h : Party.standing()) BzmdrFx.giftBlast( h.pos, .65f );
		for (Char ch : Actor.chars().toArray( new Char[0] )){
			if (!prey( ch ) || isSafe( ch.pos )) continue;
			ch.damage( Math.max( 1, Math.round( ch.HT * .75f ) ), new Hits.True( this ) );
		}
		if (Party.standing().isEmpty()) return;
		if (round < GIFT_ROUNDS) nextRound();
		else {
			ending = true;
			giftOn = false;
			HP = 0;
			die( this );
		}
	}

	//a cell that can be reached in the 5 turns, within 4 cells; the own one if there is none
	private int safeFor( int from, List<Integer> taken ){
		int w = Dungeon.level.width();
		boolean[] way = Dungeon.level.passable.clone();
		way[pos] = false;
		PathFinder.buildDistanceMap( from, way, GIFT_TURNS );
		ArrayList<Integer> found = new ArrayList<>();
		for (int c : square( from, 4 )){
			if (PathFinder.distance[c] == Integer.MAX_VALUE || c == from || taken.contains( c )) continue;
			if (!free( c ) || DeathBreath.at( c ) || Dungeon.level.getTransition( c ) != null) continue;
			found.add( c );
		}
		return found.isEmpty() ? from : Random.element( found );
	}

	@Override
	public void die( Object cause ){
		ending = true;
		stopAll();
		giftOn = huangquanOn = waiting = changing = false;
		super.die( cause );
		DeathBreath.clearAll();
		if (arena() != null) arena().finished();
	}

	// blows that come later

	private static class Delayed {
		int[] cells;
		int turns, color;
		Runnable then;
	}

	private void later( int[] cells, int turns, int color, Runnable then ){
		Delayed d = new Delayed();
		d.cells = cells;
		d.turns = turns;
		d.color = color;
		d.then = then;
		warn( cells, color );
		pending.add( d );
	}

	private void tickPending(){
		ArrayList<Delayed> due = new ArrayList<>();
		for (Delayed d : pending){
			if (--d.turns <= 0) due.add( d );
			else warn( d.cells, d.color );
		}
		pending.removeAll( due );
		for (Delayed d : due){
			if (!isAlive() || Party.standing().isEmpty()) return;
			d.then.run();
		}
	}

	// cells

	private static void warn( int[] cells, int color ){
		ArrayList<Integer> list = new ArrayList<>();
		for (int c : cells) list.add( c );
		WarnCell.cells( color, list );
	}

	private static float angle( int from, int to ){
		int w = Dungeon.level.width();
		return (float) Math.atan2( to / w - from / w, to % w - from % w );
	}

	private static int[] array( Collection<Integer> cells ){
		int[] out = new int[cells.size()];
		int i = 0;
		for (int c : cells) out[i++] = c;
		return out;
	}

	private static void put( Collection<Integer> out, int cell, int dx, int dy ){
		int w = Dungeon.level.width(), x = cell % w + dx, y = cell / w + dy;
		if (x >= 0 && x < w && y >= 0 && y < Dungeon.level.height()) out.add( x + y * w );
	}

	private static int[] rect( int cell, int rx, int ry ){
		LinkedHashSet<Integer> out = new LinkedHashSet<>();
		for (int dx = -rx; dx <= rx; dx++) for (int dy = -ry; dy <= ry; dy++) put( out, cell, dx, dy );
		return array( out );
	}

	private static int[] square( int cell, int r ){
		return rect( cell, r, r );
	}

	private static int[] cross( int cell, int r ){
		LinkedHashSet<Integer> out = new LinkedHashSet<>();
		for (int d = -r; d <= r; d++){
			put( out, cell, d, 0 );
			put( out, cell, 0, d );
		}
		return array( out );
	}

	private static int[] diagonal( int cell, int r ){
		LinkedHashSet<Integer> out = new LinkedHashSet<>();
		for (int d = -r; d <= r; d++){
			put( out, cell, d, d );
			put( out, cell, d, -d );
		}
		return array( out );
	}

	private boolean free( int cell ){
		return Dungeon.level.passable[cell] && cell != pos && Actor.findChar( cell ) == null;
	}

	private int near( int cell, int r ){
		ArrayList<Integer> found = new ArrayList<>();
		for (int c : square( cell, r )) if (free( c )) found.add( c );
		return found.isEmpty() ? -1 : Random.element( found );
	}

	private int landing( int cell ){
		return cell == pos || free( cell ) ? cell : near( cell, 2 );
	}

	private void jump( int cell ){
		if (cell < 0 || cell == pos) return;
		if (sprite != null && sprite.parent != null && ScrollOfTeleportation.teleportToLocation( this, cell )) return;
		pos = cell;
		if (sprite != null) sprite.place( cell );
		Dungeon.level.occupyCell( this );
	}

	// save

	private static final String[] FLAGS = { "waiting", "phase_two", "changing", "slammed", "attacked", "hq_used", "hq_on", "gift_on", "backlash", "hidden" };
	private static final String NUMBERS = "bz_numbers", SAFE = "bz_safe", GAINED = "bz_gained", FELT = "bz_felt";

	@Override
	public void storeInBundle( Bundle b ){
		super.storeInBundle( b );
		boolean[] f = { waiting, phaseTwo, changing, slammed, attacked, huangquanUsed, huangquanOn, giftOn, backlash, hidden };
		for (int i = 0; i < f.length; i++) b.put( FLAGS[i], f[i] );
		b.put( NUMBERS, new int[]{ lost, breaths, turn, nextVision, visionUntil, round, quadrant, paralysisAt, act == Act.LAST_GIFT ? actTurns : 0 } );
		b.put( SAFE, safe );
		b.put( GAINED, gained.toArray( new Class[0] ) );
		b.put( FELT, felt.toArray( new Class[0] ) );
	}

	@Override
	public void restoreFromBundle( Bundle b ){
		super.restoreFromBundle( b );
		boolean[] f = new boolean[FLAGS.length];
		for (int i = 0; i < f.length; i++) f[i] = b.getBoolean( FLAGS[i] );
		waiting = f[0]; phaseTwo = f[1]; changing = f[2]; slammed = f[3]; attacked = f[4];
		huangquanUsed = f[5]; huangquanOn = f[6]; giftOn = f[7]; backlash = f[8];
		//his hiding place is only kept for the picture on other devices
		hidden = f[9] && Net.isClient();
		int[] n = b.getIntArray( NUMBERS );
		if (n != null && n.length >= 9){
			lost = n[0]; breaths = n[1]; turn = n[2]; nextVision = n[3]; visionUntil = n[4];
			round = n[5]; quadrant = n[6]; paralysisAt = n[7]; actTurns = n[8];
		}
		if (b.contains( SAFE )) safe = b.getIntArray( SAFE );
		gained.clear();
		felt.clear();
		if (b.contains( GAINED )) for (Class c : b.getClassArray( GAINED )) if (c != null) immune( c );
		if (b.contains( FELT )) for (Class c : b.getClassArray( FELT )) if (c != null) felt.add( c );
		act = Act.NONE;
		resumed = giftOn || huangquanOn;
		if (giftOn) act = Act.LAST_GIFT;
		else if (huangquanOn) act = Act.HUANGQUAN;
		if (!waiting && arena() != null) BossHealthBar.assignBoss( this );
	}

	// buffs

	public static abstract class Cooldown extends FlavourBuff {
		private final float span;
		private final int color;

		Cooldown( float span, int color ){
			this.span = span;
			this.color = color;
			type = buffType.POSITIVE;
		}

		@Override public int icon(){ return BuffIndicator.TIME; }
		@Override public void tintIcon( Image icon ){ icon.hardlight( color ); }
		@Override public float iconFadePercent(){ return Math.max( 0, (span - visualcooldown()) / span ); }
	}

	public static class FlashCooldown extends Cooldown { public FlashCooldown(){ super( 8, 0x9B6BFF ); } }
	public static class TenSlashCooldown extends Cooldown { public TenSlashCooldown(){ super( 8, 0xB07AFF ); } }
	public static class SwordQiCooldown extends Cooldown { public SwordQiCooldown(){ super( 3, 0xC9A6FF ); } }
	public static class QiBurstCooldown extends Cooldown { public QiBurstCooldown(){ super( 6, 0x8A6BFF ); } }
	public static class ThrowCooldown extends Cooldown { public ThrowCooldown(){ super( 15, 0xA06BFF ); } }
	public static class StarCooldown extends Cooldown { public StarCooldown(){ super( 20, 0x8B7BFF ); } }

	/** His second form: as fast as the hero, and as strong as the hero's weapon and armor. */
	public static class Balance extends Buff {
		{
			type = buffType.POSITIVE;
		}

		@Override public int icon(){ return BuffIndicator.IMBUE; }
		@Override public void tintIcon( Image icon ){ icon.hardlight( 0xC9A6FF ); }

		@Override
		public String desc(){
			if (!(target instanceof BZMDR) || Dungeon.level == null) return Messages.get( this, "desc", "1", "1", 0, 0, 0, 0 );
			BZMDR b = (BZMDR) target;
			int w = b.weaponLevel(), a = b.armorLevel();
			return Messages.get( this, "desc", String.format( Locale.US, "%.2f", b.speed() ), String.format( Locale.US, "%.2f", b.attackDelay() ), w, w, a, a );
		}
	}
}
