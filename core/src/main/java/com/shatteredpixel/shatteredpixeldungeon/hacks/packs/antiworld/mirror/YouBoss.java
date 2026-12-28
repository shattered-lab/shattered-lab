/*
 * Shattered Lab, content pack "Antiworld: Mirror".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * YouBoss: You, the hero's reflection, the boss of the Mirror on floor 25. 2880 HP, 30-48 damage. It wakes
 * when it notices the hero (or is struck) and seals its floor.
 * First phase: it takes the form of one of the six heroes and changes to another every 4 turns; every
 * second turn it uses its form's skill: the warrior leaps next to the hero and strikes everyone around it
 * (32-48), the mage casts a dark bolt (25-42) that sets the hero on fire, the rogue turns invisible and steps
 * next to the hero, the huntress shoots (110% damage) and may sow a random seed by the hero, the duelist is
 * blessed and rushed for 5 turns, the cleric calls two amalgam ghosts or bees (12 monsters at most). The
 * log shows garbled lines now and then.
 * At 0 HP it does not die: it melts away, the music stops, and nothing can hurt it. As soon as the hero acts
 * again it comes back as its true self at full health: every turn it may call two amalgamic monsters (one
 * time in 4), and every second turn it uses a random skill of the six.
 * Killed, it gives no loot or experience (as in the fork); every other enemy on the floor vanishes (a thief
 * drops what it stole, which the fork lost), the floor opens and the last lines appear.
 * Away from its floor (summoned from the bestiary) it fights the same way, but never seals the floor or
 * changes the music.
 * Changes from the fork: the fork counts the hero's actions for the pause between the phases; this counts
 * the hero's time, which grows with each action the same way. The fork's ending choice after the last lines
 * (finish the run in the Mirror) is cut; the floor's way out leads back to the Antiworld door instead.
 * The fork's hard-coded Russian lines are in the pack's texts.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mirror;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Thief;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class YouBoss extends Mob {

	public static final int HEALTH = 2880, SUMMON_CAP = 12, GLITCHES = 5, END_LINES = 5;

	//the skills: by form in the first phase, at random in the second
	public static final int LEAP = 0, BOLT = 1, VANISH = 2, SHOT = 3, BLESS = 4, SUMMON = 5;

	//phase 1, 0 (the pause after the false death) or 2
	private int phase = 1, form = 0, turns = 0, actions = 0;
	private boolean started, defeated;
	//the pause: whether You has acted in it yet, and the hero's time then (the fork: the hero's action count)
	private boolean intermissionObserved;
	private float heroMark;

	{
		spriteClass = MirrorSprites.You.class;

		HP = HT = HEALTH;
		defenseSkill = 38;
		EXP = 0;
		maxLvl = 30;

		properties.add( Property.BOSS );
		state = SLEEPING;
	}

	public int phase(){
		return phase;
	}

	public int form(){
		return form;
	}

	public boolean started(){
		return started;
	}

	public boolean intermission(){
		return started && phase == 0;
	}

	//the music of floor 25: 0 before the fight, else the phase
	public int musicPhase(){
		return started ? phase : 0;
	}

	private static boolean inArena(){
		return Dungeon.level instanceof MirrorBossLevel;
	}

	private void start(){
		if (started) return;
		started = true;
		form = Random.Int( Mirror.FORMS );
		state = HUNTING;
		BossHealthBar.assignBoss( this );
		//the floor's music follows the seal
		if (inArena()) Dungeon.level.seal();
		syncArt();
	}

	@Override
	public void notice(){
		super.notice();
		start();
	}

	@Override
	public int attackSkill( Char target ){
		return 48;
	}

	@Override
	public int damageRoll(){
		return Random.NormalIntRange( 30, 48 );
	}

	@Override
	public int drRoll(){
		return super.drRoll() + Random.IntRange( 5, 12 );
	}

	@Override
	public boolean isInvulnerable( Class effect ){
		return intermission() || super.isInvulnerable( effect );
	}

	private void syncArt(){
		if (sprite instanceof MirrorSprites.You) ((MirrorSprites.You) sprite).form( phase == 2 ? MirrorSprites.You.PHASE_2 : form );
	}

	//the boss bar drops a dead boss at once: a dead stand-in hides it through the pause
	private static void hideBar(){
		YouBoss standIn = new YouBoss();
		standIn.HP = 0;
		BossHealthBar.assignBoss( standIn );
	}

	@Override
	public void updateSpriteState(){
		super.updateSpriteState();
		syncArt();
		if (intermission()){
			if (sprite instanceof MirrorSprites.You) ((MirrorSprites.You) sprite).hide();
			else if (sprite != null) sprite.visible = false;
			hideBar();
		} else if (started && !defeated){
			BossHealthBar.assignBoss( this );
		}
	}

	@Override
	public void damage( int dmg, Object src ){
		if (defeated || intermission()) return;
		start();
		int before = HP;
		super.damage( dmg, src );
		if (phase == 1 && HP <= 0) falseDeath();
		LockedFloor lock = Dungeon.hero().buff( LockedFloor.class );
		if (lock != null) LockedFloor.addTimeToAll( Math.max( 0, before - HP ) );
	}

	//the hero's own clock: it moves on with each of the hero's actions
	private static float heroTime(){
		return Actor.now() + Dungeon.hero().cooldown();
	}

	//saving pulls every actor's time back by the same amount; the mark goes with them
	@Override
	public void fixTime( float decrement ){
		super.fixTime( decrement );
		heroMark -= decrement;
	}

	//at 0 HP in the first phase: alive at 1 HP, unseen and untouchable until the hero acts again
	private void falseDeath(){
		if (phase != 1) return;
		phase = 0;
		HP = 1;
		intermissionObserved = false;
		heroMark = heroTime();
		if (sprite instanceof MirrorSprites.You) ((MirrorSprites.You) sprite).falseDeath();
		hideBar();
		if (inArena()){
			Game.runOnRenderThread( () -> Music.INSTANCE.fadeOut( 1f, () -> {
				if (intermission()) Music.INSTANCE.stop();
			} ) );
		}
	}

	private void secondPhase(){
		phase = 2;
		HP = HT;
		syncArt();
		if (sprite instanceof MirrorSprites.You) ((MirrorSprites.You) sprite).reappear();
		else if (sprite != null){
			sprite.visible = true;
			sprite.idle();
			sprite.flash();
		}
		BossHealthBar.assignBoss( this );
		if (inArena()) Game.runOnRenderThread( Dungeon.level::playLevelMusic );
	}

	@Override
	protected boolean act(){
		if (intermission()){
			if (!intermissionObserved){
				intermissionObserved = true;
				heroMark = heroTime();
			} else if (heroTime() > heroMark){
				secondPhase();
			}
			spend( TICK );
			return true;
		}
		if (!started || paralysed > 0 || !Dungeon.hero().isAlive()) return super.act();

		if (phase == 1){
			if (turns++ >= Mirror.FORM_TURNS){
				turns = 1;
				form = Mirror.nextForm( form, Random.Int( Mirror.FORMS - 1 ) );
				syncArt();
			}
			if (Random.Int( 6 ) == 0) GLog.i( Messages.get( this, "glitch_" + (Random.Int( GLITCHES ) + 1) ) );
		}
		int move = phase == 2 ? Random.Int( Mirror.FORMS ) : form;
		if (phase == 2 && Random.Int( 4 ) == 0){
			summon( true );
			spend( TICK );
			return true;
		}
		if ((actions++ % 2) == 0 && ability( move )){
			spend( TICK );
			if (sprite != null && sprite.visible && Dungeon.hero().isAlive()){
				sprite.zap( Dungeon.hero().pos, () -> {
					sprite.idle();
					next();
				} );
				return false;
			}
			return true;
		}
		return super.act();
	}

	private boolean line(){
		return new Ballistica( pos, Dungeon.hero().pos, Ballistica.MAGIC_BOLT ).collisionPos == Dungeon.hero().pos;
	}

	private void hurt( int min, int max, Object src ){
		Dungeon.hero().damage( Random.NormalIntRange( min, max ), src );
		if (!Dungeon.hero().isAlive()) Dungeon.fail( this );
	}

	//true if the skill was used
	private boolean ability( int skill ){
		int target = Dungeon.hero().pos;
		int dist = Dungeon.level.distance( pos, target );
		switch (skill){
			case LEAP: {
				if (dist > 6) return false;
				ArrayList<Integer> cells = Mirror.freeCells( target, 1 );
				if (cells.isEmpty()) return false;
				int p = cells.get( 0 );
				move( p, false );
				if (sprite != null) sprite.place( p );
				for (Char c : new ArrayList<>( Actor.chars() )){
					if (c != this && c.alignment != alignment && Dungeon.level.distance( pos, c.pos ) <= 1){
						c.damage( Random.NormalIntRange( 32, 48 ), this );
						if (Party.isHero(c) && !c.isAlive()) Dungeon.fail( this );
					}
				}
				return true;
			}
			case BOLT:
				if (!line()) return false;
				hurt( 25, 42, new Warlock.DarkBolt() );
				Buff.affect( Dungeon.hero(), Burning.class ).reignite( Dungeon.hero() );
				return true;
			case VANISH: {
				Buff.affect( this, Invisibility.class, 2f );
				ArrayList<Integer> cells = Mirror.freeCells( target, 2 );
				if (!cells.isEmpty()){
					move( cells.get( 0 ), false );
					if (sprite != null) sprite.place( pos );
				}
				return true;
			}
			case SHOT:
				if (!line()) return false;
				attack( Dungeon.hero(), 1.1f, 0f, 1f );
				for (int p : Mirror.freeCells( target, 2 )){
					if (Random.Int( 3 ) == 0 && Dungeon.level.map[p] == Terrain.EMPTY){
						Item seed = Generator.randomUsingDefaults( Generator.Category.SEED );
						if (seed instanceof Plant.Seed) Dungeon.level.plant( (Plant.Seed) seed, p );
						break;
					}
				}
				return true;
			case BLESS:
				Buff.prolong( this, Bless.class, 5f );
				Buff.prolong( this, Adrenaline.class, 5f );
				if (dist <= 1) attack( Dungeon.hero() );
				return true;
			default:
				return summon( false );
		}
	}

	public static int enemies( Mob except ){
		int count = 0;
		for (Mob m : Dungeon.level.mobs) if (m != except && m.alignment == Alignment.ENEMY) count++;
		return count;
	}

	//two monsters next to You, up to 12 enemies on the floor: ghosts and bees, or (second phase) the Mirror's own
	private boolean summon( boolean mirrorMobs ){
		int count = enemies( this );
		if (count >= SUMMON_CAP) return false;
		ArrayList<Integer> cells = Mirror.freeCells( pos, 5 );
		if (cells.isEmpty()) return false;
		for (int i = 0; i < Math.min( 2, Math.min( cells.size(), SUMMON_CAP - count ) ); i++){
			Mob m = mirrorMobs ? MirrorMobs.random() : Random.Int( 2 ) == 0 ? new MirrorMobs.Ghost() : new MirrorMobs.Bee();
			m.EXP = 0;
			Mirror.spawn( m, cells.get( i ) );
		}
		return true;
	}

	@Override
	public void die( Object cause ){
		if (defeated) return;
		if (phase == 1){
			falseDeath();
			return;
		}
		if (intermission()){
			HP = 1;
			return;
		}
		defeated = true;
		super.die( cause );
		if (!inArena()) return;
		((MirrorBossLevel) Dungeon.level).bossDefeated();
		GameScene.bossSlain();
		for (Mob m : new ArrayList<>( Dungeon.level.mobs )){
			if (m.alignment == Alignment.ENEMY){
				m.EXP = 0;
				//a thief's stolen item stays behind (the fork lost it with the thief)
				if (m instanceof Thief && ((Thief) m).item != null){
					Heap h = Dungeon.level.drop( ((Thief) m).item, m.pos );
					((Thief) m).item = null;
					if (h.sprite != null) h.sprite.drop();
				}
				m.destroy();
				if (m.sprite != null) m.sprite.die();
			}
		}
		StringBuilder text = new StringBuilder();
		for (int i = 1; i <= END_LINES; i++){
			String line = Messages.get( this, "end_" + i );
			GLog.i( line );
			if (i > 1) text.append( "\n\n" );
			text.append( line );
		}
		final String shown = text.toString();
		Game.runOnRenderThread( () -> GameScene.show( new WndMessage( shown ) ) );
	}

	private static final String PHASE = "phase";
	private static final String FORM = "form";
	private static final String TURNS = "turns";
	private static final String ACTIONS = "actions";
	private static final String STARTED = "started";
	private static final String OBSERVED = "intermission_observed";
	private static final String HERO_MARK = "hero_mark";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( PHASE, phase );
		bundle.put( FORM, form );
		bundle.put( TURNS, turns );
		bundle.put( ACTIONS, actions );
		bundle.put( STARTED, started );
		bundle.put( OBSERVED, intermissionObserved );
		bundle.put( HERO_MARK, heroMark );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		phase = bundle.getInt( PHASE );
		form = bundle.getInt( FORM );
		turns = bundle.getInt( TURNS );
		actions = bundle.getInt( ACTIONS );
		started = bundle.getBoolean( STARTED );
		intermissionObserved = bundle.getBoolean( OBSERVED );
		heroMark = bundle.getFloat( HERO_MARK );
	}
}
