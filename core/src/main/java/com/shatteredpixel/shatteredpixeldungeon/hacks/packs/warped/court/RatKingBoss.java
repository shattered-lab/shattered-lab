/*
 * Shattered Lab, content pack "Warped: the Rat King's court".
 * RatKingBoss: the Rat King when the hero leaves with the amulet, five forms and a last stand,
 * from Warped Pixel Dungeon (GabriWar, GPLv3), which took it from Rat King Adventure (Trashbox Bobylev, GPLv3).
 * Where the fork speaks of the only hero, here it is the hero he fights, or the nearest one; the last stand lies on
 * every hero. Mended against the fork: both of his marked bolts fly below half health, he heals up to his own
 * health and not by what his victim lacks, and his bombs are cleared away with a change of form.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.court;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blizzard;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Inferno;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.SmokeScreen;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bee;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Eye;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Tengu;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Wraith;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfCorrosion;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLightning;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfPrismaticLight;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Javelin;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.CorrosionTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.CursingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DisarmingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DisintegrationTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DistortionTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FlashingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FrostTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GrimTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.RockfallTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;

public class RatKingBoss extends Mob {

	public static final int EMPEROR = 0;
	public static final int GLADIATOR = 1;
	public static final int BATTLEMAGE = 2;
	public static final int ASSASSIN = 3;
	public static final int SNIPER = 4;

	private static final int MIN_SUMMON_CD = 7;
	private static final int MAX_SUMMON_CD = 13;
	private static final int MIN_ABILITY_CD = 7;
	private static final int MAX_ABILITY_CD = 12;

	public enum MagicAttack {
		MAGIC_MISSILE( 0xFFFFFF, MagicMissile.MAGIC_MISSILE ),
		FIREBLAST( 0xff7f00, MagicMissile.FIRE_CONE ),
		FROST( 0x66b3ff, MagicMissile.FROST ),
		CORROSION( 0xae7b49, MagicMissile.CORROSION ),
		POISON( 0x57135d, MagicMissile.WARD ),
		LIGHTNING( 0x87e6e6, MagicMissile.WARD ),
		BLAST_WAVE( 0xb3a284, MagicMissile.FORCE ),
		PRISMATIC( 0xcccccc, MagicMissile.RAINBOW ),
		RED_FIRE( 0xff0000, MagicMissile.BLOOD_CONE ),
		RAT_KING( 0xffc61a, MagicMissile.ELMO );

		final int color;
		final int boltType;

		MagicAttack( int color, int boltType ) {
			this.color = color;
			this.boltType = boltType;
		}
	}

	public int phase = -1;
	public MagicAttack attack;
	public boolean magicPrepare = false;
	public boolean phase2Notice = false;
	public boolean phase3Notice = false;
	public int[] magicCastPos = {-1, -1};
	public int phantomSpearPositions = -1;
	public boolean haventSeen = true;

	private float summonCooldown;
	private float abilityCooldown = 0;
	private final ArrayList<Integer> targetedCells = new ArrayList<>();
	private int lastHeroPos;
	private final ArrayList<Class<? extends Mob>> summons = new ArrayList<>();

	{
		HP = HT = Dungeon.isChallenged( Challenges.STRONGER_BOSSES )
				? 3600 + Challenges.activeChallenges()*275
				: 2400 + Challenges.activeChallenges()*180;
		defenseSkill = Dungeon.isChallenged( Challenges.STRONGER_BOSSES ) ? 40 : 35;

		EXP = 100;

		spriteClass = RatKingBossSprite.class;

		HUNTING = new Hunting();
		state = HUNTING;
		alignment = Alignment.ENEMY;

		viewDistance = 12;

		properties.add( Property.BOSS );
		properties.add( Property.MINIBOSS );

		immunities.add( Frost.class );
		immunities.add( Sleep.class );

		resistances.add( Terror.class );
		resistances.add( Charm.class );
		resistances.add( Vertigo.class );
		resistances.add( Cripple.class );
		resistances.add( Paralysis.class );
		resistances.add( Corrosion.class );
		resistances.add( Chill.class );
		resistances.add( Frost.class );
		resistances.add( Roots.class );
		resistances.add( Slow.class );
	}

	//the hero he fights
	private Hero hero() {
		return enemy instanceof Hero ? (Hero) enemy : Party.nearestOrFirst( pos );
	}

	public boolean phase3() {
		return phase3Notice;
	}

	//in his last stand he fights with every challenge on
	private boolean isChallenged( int mask ) {
		return phase3() || Dungeon.isChallenged( mask );
	}

	private void fillSummons() {
		boolean swarm = Dungeon.isChallenged( Challenges.SWARM_INTELLIGENCE );
		for (int i = 0; i < (swarm ? 6 : 8); i++) {
			if (i >= (swarm ? 3 : 6)) summons.add( ThreadRipper.class );
			if (swarm && i >= 4) summons.add( EmperorAlbino.class );
			summons.add( EmperorRat.class );
		}
		Random.shuffle( summons );
	}

	// ===== numbers =====

	@Override
	protected boolean canAttack( Char enemy ) {
		if (phase == BATTLEMAGE || phase == EMPEROR) return false;
		if (phase == SNIPER) {
			return super.canAttack( enemy )
					|| new Ballistica( pos, enemy.pos, Ballistica.PROJECTILE ).collisionPos == enemy.pos;
		}
		return super.canAttack( enemy );
	}

	@Override
	public float attackDelay() {
		float delay = super.attackDelay();
		Hero h = hero();
		//Hero.attackDelay uses up this buff and gives back no time at all
		if (h != null && h.buff( Talent.LethalMomentumTracker.class ) == null) delay *= h.attackDelay();
		return phase == ASSASSIN ? delay * 0.5f : delay;
	}

	@Override
	public float speed() {
		float speed = super.speed();
		Hero h = hero();
		if (h != null && h.sprite != null) speed *= h.speed();
		if (phase == GLADIATOR) return speed * 1.25f;
		if (phase == ASSASSIN) return speed * 1.5f;
		return speed;
	}

	@Override
	public int attackSkill( Char target ) {
		if (phase3() || (HP < HT*0.5f && phase == SNIPER)) return INFINITE_ACCURACY;
		if (target instanceof Wraith) return 160;
		return 45;
	}

	@Override
	public int drRoll() {
		int dr;
		if (phase == GLADIATOR) dr = HP < HT*0.5f ? Random.NormalIntRange( 15, 40 ) : Random.NormalIntRange( 10, 32 );
		else dr = Random.NormalIntRange( 0, 22 );
		return super.drRoll() + dr;
	}

	@Override
	public int damageRoll() {
		switch (phase) {
			case GLADIATOR:
				//(as in the fork, his last stand is below half health and never gets to its own 69-100)
				return HP < HT*0.5f ? Random.NormalIntRange( 58, 77 ) : Random.NormalIntRange( 36, 48 );
			case ASSASSIN:
				return phase3() ? Random.NormalIntRange( 20, 45 ) : Random.NormalIntRange( 12, 28 );
			case SNIPER:
				return phase3() ? Random.NormalIntRange( 3, 15 ) : Random.NormalIntRange( 8, 20 );
			default:
				return super.damageRoll();
		}
	}

	@Override
	protected void spend( float time ) {
		if (buff( Vertigo.class ) != null) time *= 0.333f;
		super.spend( time );
	}

	@Override
	public boolean isImmune( Class effect ) {
		if (phase3() && effect != PhaseTracker.class) return true;
		return super.isImmune( effect );
	}

	// ===== hits =====

	private void curse( Char enemy, float degrade, float vulnerable, float charm ) {
		if (isChallenged( Challenges.NO_SCROLLS ) && Random.Int( 2 ) == 0) {
			Buff.prolong( enemy, PowerfulDegrade.class, degrade );
		}
		if (isChallenged( Challenges.NO_ARMOR ) && Random.Int( 2 ) == 0) {
			Buff.prolong( enemy, Vulnerable.class, vulnerable );
			Buff.prolong( enemy, Charm.class, charm ).object = id();
		}
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		if (phase == GLADIATOR) {
			curse( enemy, 3f, 3f, 2f );
			if (isChallenged( Challenges.NO_FOOD ) && Random.Int( 2 ) == 0) {
				if (enemy instanceof Hero && enemy.buff( Hunger.class ) != null) {
					enemy.buff( Hunger.class ).affectHunger( -30 );
				}
				int heal = Math.min( Math.round( damage*0.75f ), HT - HP );
				//in the last stand nothing brings him back
				if (heal > 0 && isAlive() && !phase3()) {
					HP += heal;
					sprite.emitter().start( Speck.factory( Speck.HEALING ), 0.4f, 1 );
					sprite.showStatus( CharSprite.POSITIVE, Integer.toString( heal ) );
				}
			}
		} else if (phase == ASSASSIN) {
			if (Dungeon.level.adjacent( pos, enemy.pos )) ((Hunting) HUNTING).teleport();
			else curse( enemy, 5f, 2f, 3f );
		} else if (phase == SNIPER) {
			Buff.prolong( enemy, Vulnerable.class, 4f );
			Weapon.Enchantment ench;
			//the game's own enchantments only: those of the packs may expect a hero's weapon
			do {
				ench = Weapon.Enchantment.random();
			} while (ench.getClass().getName().contains( ".hacks." ));
			ench.proc( new SpiritBow(), this, enemy, damageRoll() );
			curse( enemy, 5f, 2f, 3f );
		}
		return super.attackProc( enemy, damage );
	}

	@Override
	public void damage( int dmg, Object src ) {
		//the last stand is untouchable
		if (phase3()) return;
		dmg = (int) (dmg * Math.max( 0.45f, HP * 1f / HT ));
		for (Hero h : Party.heroes) {
			LockedFloor lock = h.buff( LockedFloor.class );
			if (lock != null && !isImmune( src.getClass() )) lock.addTime( dmg*1.5f );
		}
		if (phase == ASSASSIN) dmg = (int) (dmg * 1.75f);
		if (HP - dmg <= 1) {
			dmg = 0;
			HP = 1;
			GameScene.flash( 0xFFFF00 );
			yell( Messages.get( this, "enraged_2" ) );
			phase3Notice = true;
			phase = -1;
			Buff.detach( this, PhaseTracker.class );
			Buff.affect( this, PhaseTracker.class, 0 );
			for (Hero h : Party.heroes) {
				if (h.isAlive()) Buff.affect( h, LastStand.class, LastStand.duration() );
			}
		}
		super.damage( dmg, src );
		if (HP < HT*0.5f && !phase2Notice) {
			BossHealthBar.bleed( true );
			GameScene.flash( 0xFFFF00 );
			yell( Messages.get( this, "enraged" ) );
			phase2Notice = true;
		}
	}

	@Override
	public void notice() {
		super.notice();
		Buff.affect( this, PhaseTracker.class, 0 );
		if (!BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss( this );
			if (HP <= HT/2) BossHealthBar.bleed( true );
			if (HP == HT) {
				for (Char ch : Actor.chars()) {
					if (ch instanceof DriedRose.GhostHero) ((DriedRose.GhostHero) ch).sayBoss();
				}
			} else {
				yell( Messages.get( this, "notice_have" ) );
			}
		}
	}

	@Override
	public void die( Object cause ) {
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (mob.alignment == Alignment.ENEMY && mob != this) {
				mob.maxLvl = -2;
				mob.die( cause );
			}
		}
		phase = -1;
		if (sprite instanceof RatKingBossSprite) ((RatKingBossSprite) sprite).changeSprite( phase );
		for (Hero h : Party.heroes) {
			//the boss arena is a rematch and settles nothing between them
			if (Dungeon.branch == CourtBranch.ID) Buff.affect( h, KingSlain.class );
			LastStand stand = h.buff( LastStand.class );
			if (stand != null) stand.over();
		}

		GameScene.bossSlain();
		Dungeon.level.unseal();

		super.die( cause );
	}

	// ===== forms =====

	public void changePhase() {
		if (++phase > SNIPER) phase = EMPEROR;
		if (sprite instanceof RatKingBossSprite) ((RatKingBossSprite) sprite).changeSprite( phase );
	}

	public static class PhaseTracker extends FlavourBuff {
		@Override
		public void detach() {
			Char ch = target;
			super.detach();
			if (!(ch instanceof RatKingBoss) || !ch.isAlive() || Dungeon.level == null) return;
			RatKingBoss king = (RatKingBoss) ch;
			king.changePhase();
			Sample.INSTANCE.play( Assets.Sounds.CHALLENGE, 2f, 0.85f );
			Buff.affect( king, PhaseTracker.class,
					(Dungeon.isChallenged( Challenges.STRONGER_BOSSES ) ? 35 : 20) / (king.phase3() ? 2 : 1) );
			king.clearTricks();
		}
	}

	//the last form's bombs, shockers and wraiths go with it
	private void clearTricks() {
		for (Heap heap : Dungeon.level.heaps.valueList()) {
			for (Item i : heap.items.toArray( new Item[0] )) {
				if (i instanceof Tengu.ShockerAbility.ShockerItem || i instanceof Tengu.BombAbility.BombItem) heap.remove( i );
			}
		}
		for (Blob blob : Dungeon.level.blobs.values().toArray( new Blob[0] )) {
			if (blob instanceof Tengu.ShockerAbility.ShockerBlob) blob.fullyClear();
		}
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (mob instanceof Wraith && mob.alignment == Alignment.ENEMY) mob.die( null );
		}
		ArrayList<Char> throwers = new ArrayList<>( Party.heroes );
		throwers.add( this );
		for (Char c : throwers) {
			for (Buff b : new ArrayList<>( c.buffs() )) {
				if (b instanceof Tengu.ShockerAbility || b instanceof Tengu.BombAbility) b.detach();
			}
		}
	}

	public static class LastStand extends FlavourBuff {

		static int duration() {
			return Dungeon.isChallenged( Challenges.STRONGER_BOSSES ) ? 80 : 60;
		}

		//ended by his death, and not the other way round
		void over() {
			ended = true;
			detach();
		}

		private boolean ended = false;

		@Override
		public void detach() {
			Char ch = target;
			boolean ranOut = !ended && visualcooldown() <= 1;
			super.detach();
			if (!ranOut || Dungeon.level == null) return;
			for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
				if (mob instanceof RatKingBoss && mob.isAlive() && ((RatKingBoss) mob).phase3()) {
					mob.sprite.flash();
					mob.sprite.bloodBurstA( ch.sprite.center(), ch.HT*2 );
					Sample.INSTANCE.play( Assets.Sounds.BLAST );
					mob.die( ch );
				}
			}
		}

		@Override
		public int icon() {
			return BuffIndicator.TIME;
		}

		@Override
		public void tintIcon( Image icon ) {
			float color = 1 - Math.max( 0, (duration() - visualcooldown()*1.2f) / duration() );
			icon.hardlight( color, color, 0 );
		}

		@Override
		public float iconFadePercent() {
			return Math.max( 0, (duration() - visualcooldown()) / duration() );
		}
	}

	public static class SniperCurse extends FlavourBuff {
	}

	// ===== turns =====

	@Override
	protected boolean getCloser( int target ) {
		boolean result = super.getCloser( target );
		if (!result) {
			int count = 32;
			int to;
			do {
				to = Dungeon.level.randomRespawnCell( this );
				if (count-- <= 0) break;
			} while (to == -1 || Dungeon.level.distance( to, pos ) < (count/3));

			if (to != -1) {
				if (Dungeon.level.heroFOV[pos]) CellEmitter.get( pos ).burst( Speck.factory( Speck.WOOL ), 6 );
				pos = to;
				sprite.place( pos );
				sprite.visible = Dungeon.level.heroFOV[pos];
				if (Dungeon.level.heroFOV[pos]) CellEmitter.get( pos ).burst( Speck.factory( Speck.WOOL ), 6 );
			}
		}
		return result;
	}

	@Override
	protected boolean act() {
		//his last stand is counted on the heroes: one that ran out while they were off the floor
		//found no king to end, so he falls when next he acts
		if (phase3() && !Party.anyHero( h -> h.buff( LastStand.class ) != null )) {
			die( Party.nearestOrFirst( pos ) );
			return true;
		}
		if (Dungeon.level.heroFOV[pos] && haventSeen) {
			notice();
			haventSeen = false;
		}
		if (phase == EMPEROR || phase3()) {
			while (summonCooldown <= 0) {
				if (!summon()) break;
			}
			if (summonCooldown > 0) summonCooldown--;
		}
		return super.act();
	}

	private boolean summon() {
		Hero h = hero();
		if (h == null) return false;
		int cell = -1;
		for (int i : PathFinder.NEIGHBOURS8) {
			if (Actor.findChar( pos+i ) == null && Dungeon.level.passable[pos+i]
					&& (cell == -1 || Dungeon.level.trueDistance( h.pos, cell ) > Dungeon.level.trueDistance( h.pos, pos+i ))) {
				cell = pos + i;
			}
		}
		if (cell == -1) return false;

		if (summons.isEmpty()) fillSummons();
		Class<? extends Mob> cls = summons.remove( 0 );
		summons.add( cls );
		Mob rat = Reflection.newInstance( cls );
		rat.pos = cell;
		GameScene.add( rat );
		Actor.addDelayed( new Pushing( rat, pos, rat.pos ), -1 );
		rat.beckon( h.pos );

		summonCooldown += Random.NormalFloat( MIN_SUMMON_CD, MAX_SUMMON_CD );
		if (HP < HT*0.5f) new DistortionTrap().set( pos ).activate();
		return true;
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		if (phase == SNIPER) {
			if (sprite != null && (sprite.visible || enemy.sprite.visible)) {
				((RatKingBossSprite) sprite).shoot( enemy.pos );
				return false;
			}
			zap();
			return true;
		}
		return super.doAttack( enemy );
	}

	private void zap() {
		spend( phase3() ? 0.5f : 1f );
		if (enemy != null) attack( enemy );
	}

	public void onZapComplete() {
		zap();
		next();
	}

	//RKA's rat-king ability, kept only as the name of what the rat ray does
	public static class RoyalWrath {}

	private static void telegraph( int cell, int color ) {
		TargetedCell t = new TargetedCell();
		t.reset( cell, Actor.now() + 1.5f );
		t.hardlight( color );
		GameScene.effect( t );
	}

	//the sun's ray in the king's gold
	private void ratRay( PointF from, PointF to ) {
		Beam ray = new Beam.SunRay( from, to );
		ray.tint( 1f, 1f, 0xC6 / 255f, 1f );
		sprite.parent.add( ray );
	}

	private void killed( Char ch ) {
		if (ch instanceof Hero && !ch.isAlive()) {
			Dungeon.fail( this );
			GLog.n( Messages.get( Char.class, "kill", name() ) );
		}
	}

	private static void around( int cell, int amount, Class<? extends Blob> blob ) {
		for (int i : PathFinder.NEIGHBOURS4) {
			if (Dungeon.level.insideMap( cell+i ) && !Dungeon.level.solid[cell+i]) {
				GameScene.add( Blob.seed( cell+i, amount, blob ) );
			}
		}
	}

	//a battlemage's bolt lands
	void land( MagicAttack attack, int cell ) {
		boolean strong = isChallenged( Challenges.STRONGER_BOSSES );
		Char ch = Actor.findChar( cell );
		switch (attack) {
			case MAGIC_MISSILE:
				if (ch != null) ch.damage( Random.NormalIntRange( 19, 38 ), new WandOfMagicMissile() );
				break;
			case FIREBLAST:
				around( cell, 3, Fire.class );
				if (strong) GameScene.add( Blob.seed( cell, 40, Inferno.class ) );
				if (ch != null) ch.damage( Random.NormalIntRange( 13, 29 ), new WandOfFireblast() );
				break;
			case FROST:
				around( cell, 3, Freezing.class );
				if (strong) GameScene.add( Blob.seed( cell, 40, Blizzard.class ) );
				if (ch != null) {
					ch.damage( Random.NormalIntRange( 9, 24 ), new WandOfFrost() );
					if (ch.isAlive()) Buff.affect( ch, FrostBurn.class ).reignite( ch );
				}
				break;
			case POISON:
				if (ch != null) {
					ch.damage( Random.NormalIntRange( 6, 26 ), new Poison() );
					if (ch.isAlive()) Buff.affect( ch, Poison.class ).set( 20 );
				}
				if (strong) GameScene.add( Blob.seed( cell, 200, ToxicGas.class ) );
				break;
			case LIGHTNING:
				if (ch != null) {
					ch.sprite.centerEmitter().burst( SparkParticle.FACTORY, 5 );
					ch.damage( Random.NormalIntRange( 30, 56 ), new WandOfLightning() );
					if (ch.sprite.parent != null) ch.sprite.parent.addToFront( new Lightning( ch.pos, ch.pos, null ) );
				}
				if (strong) around( cell, 3, Electricity.class );
				break;
			case CORROSION:
				if (ch != null) {
					ch.damage( Random.NormalIntRange( 10, 25 ), new WandOfCorrosion() );
					if (ch.isAlive()) Buff.affect( ch, Corrosion.class ).set( 3, 6 );
				}
				if (strong) GameScene.add( Blob.seed( cell, 100, CorrosiveGas.class ) );
				break;
			case PRISMATIC:
				if (ch != null) {
					ch.damage( Random.NormalIntRange( 12, 27 ), new WandOfPrismaticLight() );
					if (ch.isAlive()) Buff.affect( ch, Blindness.class, 10f );
				}
				if (strong) GameScene.add( Blob.seed( cell, 100, SmokeScreen.class ) );
				break;
			case BLAST_WAVE:
				WandOfBlastWave.BlastWave.blast( cell );
				for (int i : PathFinder.NEIGHBOURS4) {
					Char c = Actor.findChar( cell+i );
					if (c == null || c == this) continue;
					Ballistica path = new Ballistica( pos, c.pos, Ballistica.STOP_TARGET );
					path = new Ballistica( path.collisionPos, path.path.get( path.path.size()-1 ), Ballistica.PROJECTILE );
					WandOfBlastWave.throwChar( c, path, 3, true, true, this );
					if (strong) Buff.affect( c, Paralysis.class, 1f );
				}
				break;
			case RED_FIRE:
				around( cell, 3, GodSlayerFire.class );
				if (strong) GameScene.add( Blob.seed( cell, 400, Inferno.class ) );
				if (ch != null) ch.damage( Random.NormalIntRange( 19, 41 ), new RoyalWrath() );
				break;
			case RAT_KING:
				ratRay( sprite.center(), DungeonTilemap.raisedTileCenterToWorld( cell ) );
				if (ch != null) {
					ch.damage( Random.NormalIntRange( 56, 100 ), new RoyalWrath() );
					if (ch.isAlive()) Buff.affect( ch, PowerfulDegrade.class, 20f );
				}
				break;
		}
		if (ch != null) killed( ch );
	}

	//the Rat King is always hunting
	public class Hunting extends Mob.Hunting {

		private final Class<?>[] trapClasses = new Class<?>[]{
				FrostTrap.class, CorrosionTrap.class, DisintegrationTrap.class,
				RockfallTrap.class, FlashingTrap.class,
				DisarmingTrap.class, CursingTrap.class, GrimTrap.class, DistortionTrap.class };

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {

			enemySeen = enemyInFOV;
			if (enemyInFOV && !isCharmedBy( enemy ) && canAttack( enemy )) {
				target = enemy.pos;
				return doAttack( enemy );
			}
			if (enemy == null) {
				enemy = chooseEnemy();
				//if nothing else can be targeted, target a hero
				if (enemy == null) enemy = Party.nearestOrFirst( pos );
			}
			target = enemy.pos;

			//(as in the fork, the beams take a turn of their own)
			if (phase > -1 && HP < HT*0.5f) doYogLasers();
			if (phase == GLADIATOR) return doCharging();
			if (phase == BATTLEMAGE) return doMagic();
			if (phase == ASSASSIN) return doRogue();
			if (phase == SNIPER) return doSniper();
			if (phase3()) return doCharging();

			spend( TICK );
			return true;
		}

		private boolean doCharging() {
			int oldPos = pos;
			if (target != -1 && getCloser( target )) {
				spend( 1 / speed() );
				return moveSprite( oldPos, pos );
			}
			spend( TICK );
			return true;
		}

		private boolean doMagic() {
			if (!magicPrepare || attack == null) {
				ArrayList<MagicAttack> spells = new ArrayList<>( Arrays.asList(
						MagicAttack.MAGIC_MISSILE, MagicAttack.FIREBLAST, MagicAttack.FROST,
						MagicAttack.POISON, MagicAttack.BLAST_WAVE, MagicAttack.LIGHTNING ) );
				if (Dungeon.isChallenged( Challenges.DARKNESS ))     spells.add( MagicAttack.PRISMATIC );
				if (Dungeon.isChallenged( Challenges.NO_HERBALISM )) spells.add( MagicAttack.RED_FIRE );
				if (Dungeon.isChallenged( Challenges.NO_HEALING ))   spells.add( MagicAttack.CORROSION );
				if (Dungeon.isChallenged( Challenges.NO_SCROLLS ))   spells.add( MagicAttack.RAT_KING );
				if (phase3()) spells = new ArrayList<>( Arrays.asList( MagicAttack.values() ) );
				attack = Random.element( spells );
				//below half health a second bolt falls beside the first
				magicCastPos = new int[]{ HP < HT*0.5f ? enemy.pos + PathFinder.NEIGHBOURS8[Random.Int( 8 )] : -1, enemy.pos };
				for (int cell : magicCastPos) if (cell != -1) telegraph( cell, attack.color );
				magicPrepare = true;
				spend( TICK );
				return true;
			}

			final MagicAttack spell = attack;
			final ArrayList<Integer> cells = new ArrayList<>();
			for (int cell : magicCastPos) if (cell != -1) cells.add( cell );
			magicPrepare = false;
			if (cells.isEmpty()) {
				spend( TICK );
				return true;
			}
			final int[] flying = { cells.size() };
			sprite.zap( cells.get( cells.size()-1 ), () -> {
				sprite.idle();
				for (final int cell : cells) {
					MagicMissile.boltFromChar( sprite.parent, spell.boltType, sprite, cell, () -> {
						land( spell, cell );
						if (--flying[0] == 0) {
							spend( TICK );
							next();
						}
					} );
				}
			} );
			Sample.INSTANCE.play( Assets.Sounds.ZAP );
			return false;
		}

		private boolean doRogue() {
			if (HP < HT*0.5f || Random.Int( 3 ) == 0 || phantomSpearPositions != -1) return teleport();
			return doCharging();
		}

		//aims a phantom spear; the next time he throws it, vanishes, and leaves one of Tengu's tricks
		boolean teleport() {
			final Char prey = enemy != null ? enemy : Party.nearestOrFirst( pos );
			sprite.operate( prey.pos, () -> sprite.idle() );
			if (phantomSpearPositions == -1) {
				PathFinder.buildDistanceMap( prey.pos, BArray.or( Dungeon.level.passable, Dungeon.level.avoid, null ),
						isChallenged( Challenges.DARKNESS ) ? 0 : 1 );
				ArrayList<Integer> near = new ArrayList<>();
				for (int i = 0; i < PathFinder.distance.length; i++) {
					if (PathFinder.distance[i] < Integer.MAX_VALUE && i != pos) near.add( i );
				}
				int aim = near.isEmpty() ? prey.pos : Random.element( near );
				Ballistica path = new Ballistica( pos, aim, Ballistica.STOP_CHARS | Ballistica.STOP_TARGET );
				int cell = path.collisionPos;
				if (cell != prey.pos && path.dist > 0) {
					//a miss flies on
					cell = new Ballistica( path.path.get( path.dist-1 ), cell, Ballistica.MAGIC_BOLT ).collisionPos;
				}
				phantomSpearPositions = cell;
				Ballistica line = new Ballistica( pos, cell, Ballistica.STOP_TARGET );
				for (int l = 0; l < Math.min( line.dist + 2, line.path.size() ); l++) {
					telegraph( line.path.get( l ), 0xa9ded3 );
				}
				spend( TICK );
				return true;
			}

			final int spear = phantomSpearPositions;
			phantomSpearPositions = -1;
			Game.runOnRenderThread( () -> {
				MissileSprite m = (MissileSprite) sprite.parent.recycle( MissileSprite.class );
				GameScene.effect( m );
				m.reset( sprite, spear, new Javelin(), () -> {
					Char ch = Actor.findChar( spear );
					if (ch != null && ch != RatKingBoss.this) {
						attack( ch );
						Buff.detach( ch, Light.class );
						if (isChallenged( Challenges.DARKNESS ) && ch.isAlive()) Buff.affect( ch, Blindness.class, 10f );
					}
					next();
				} );

				CellEmitter.bottom( pos ).burst( Speck.factory( Speck.WOOL, true ), 5 );
				Sample.INSTANCE.play( Assets.Sounds.PUFF );
				int to = pos;
				for (int tries = 0; tries < 50; tries++) {
					int cell = Dungeon.level.randomDestination( RatKingBoss.this );
					if (Actor.findChar( cell ) == null) {
						to = cell;
						break;
					}
				}
				ScrollOfTeleportation.appear( RatKingBoss.this, to );
				Actor.addDelayed( new Trick( prey ), 1 );
			} );
			return false;
		}

		private void doYogLasers() {
			//delay fire on a rooted hero
			if (!enemy.rooted) {
				boolean burnt = false;
				HashSet<Char> affected = new HashSet<>();
				for (int i : targetedCells) {
					Ballistica b = new Ballistica( i, lastHeroPos, Ballistica.WONT_STOP );
					ratRay( DungeonTilemap.raisedTileCenterToWorld( i ), DungeonTilemap.raisedTileCenterToWorld( b.collisionPos ) );
					for (int p : b.path) {
						Char ch = Actor.findChar( p );
						if (ch != null && (ch.alignment != alignment || ch instanceof Bee)) affected.add( ch );
						if (Dungeon.level.flamable[p]) {
							Dungeon.level.destroy( p );
							GameScene.updateMap( p );
							burnt = true;
						}
					}
				}
				if (burnt) Dungeon.observe();
				for (Char ch : affected) {
					//(the fork's numbers: softer with Badder Bosses, and in the last stand)
					ch.damage( isChallenged( Challenges.STRONGER_BOSSES )
							? Random.NormalIntRange( 40, 69 ) : Random.NormalIntRange( 60, 121 ), new Eye.DeathGaze() );
					if (isChallenged( Challenges.NO_SCROLLS ) && ch instanceof Hero && ch.isAlive()) {
						Buff.affect( ch, PowerfulDegrade.class, 12f );
					}
					if (Dungeon.level.heroFOV[pos]) {
						ch.sprite.flash();
						CellEmitter.center( pos ).burst( Speck.factory( Speck.COIN ), Random.IntRange( 2, 3 ) );
					}
					killed( ch );
				}
				targetedCells.clear();
			}

			if (abilityCooldown <= 0 && HP < HT*0.8f) {
				lastHeroPos = enemy.pos;
				int beams = (int) (4 + (HP * 1f / HT)*4);
				for (int i = 0; i < beams; i++) {
					targetedCells.add( Random.Int( Dungeon.level.width() ) + Dungeon.level.width()*2 );
				}
				for (int i : targetedCells) {
					for (int p : new Ballistica( i, lastHeroPos, Ballistica.WONT_STOP ).path) telegraph( p, 0xFF0000 );
				}
				spend( TICK*1.5f );
				Party.interruptAll();
				abilityCooldown += Random.NormalFloat( MIN_ABILITY_CD - 2*(1 - (HP * 1f / HT)), MAX_ABILITY_CD - 5*(1 - (HP * 1f / HT)) );
			} else {
				spend( TICK );
			}
			if (abilityCooldown > 0) abilityCooldown--;
		}

		//his prey is out of sight: after a few turns it is brought before him
		private boolean doSniper() {
			SniperCurse curse = enemy.buff( SniperCurse.class );
			if (curse == null) {
				Buff.affect( enemy, SniperCurse.class, 6f );
			} else if (curse.cooldown() < 2 && enemy.buff( MagicImmune.class ) == null) {
				int best = enemy.pos;
				for (int i : PathFinder.NEIGHBOURS8) {
					if (Dungeon.level.passable[pos+i] && Actor.findChar( pos+i ) == null
							&& Dungeon.level.trueDistance( pos+i, enemy.pos ) > Dungeon.level.trueDistance( best, enemy.pos )) {
						best = pos+i;
					}
				}
				if (best != enemy.pos) {
					ScrollOfTeleportation.appear( enemy, best );
					if (enemy instanceof Hero) {
						((Hero) enemy).interrupt();
						Dungeon.observe();
					}
				}
			}
			for (int i = Random.IntRange( 1, 4 ); i > 0; i--) {
				int cell = Dungeon.level.randomDestination( RatKingBoss.this );
				if (Actor.findChar( cell ) != null) continue;
				Trap t = (Trap) Reflection.newInstance( Random.element( trapClasses ) );
				Level.set( cell, Terrain.TRAP );
				Dungeon.level.setTrap( t, cell ).reveal();
				GameScene.updateMap( cell );
			}
			spend( TICK );
			return true;
		}
	}

	//a turn after he vanishes: a bomb or a shocker at the one he hunts
	private class Trick extends Actor {
		private final Char prey;

		Trick( Char prey ) {
			this.prey = prey;
		}

		@Override
		protected boolean act() {
			if (RatKingBoss.this.isAlive() && prey.isAlive() && sprite != null && sprite.parent != null
					&& phase == ASSASSIN && buff( Tengu.BombAbility.class ) == null) {
				if (Random.Int( 2 ) == 0) Tengu.throwBomb( RatKingBoss.this, prey );
				else Tengu.throwShocker( RatKingBoss.this, prey );
			}
			Actor.remove( this );
			return true;
		}
	}

	// ===== text and save =====

	@Override
	public String description() {
		String s = phase3() ? Messages.get( this, "phase3" ) : super.description();
		switch (phase) {
			case EMPEROR:
				s += "\n\n" + Messages.get( this, "emperor" );
				if (Dungeon.isChallenged( Challenges.SWARM_INTELLIGENCE )) s += "\n" + Messages.get( this, "faster_summons" );
				break;
			case GLADIATOR:
				s += "\n\n" + Messages.get( this, "gladiator" );
				if (Dungeon.isChallenged( Challenges.NO_FOOD )) s += "\n" + Messages.get( this, "healing" );
				break;
			case BATTLEMAGE:
				s += "\n\n" + Messages.get( this, "battlemage" );
				break;
			case ASSASSIN:
				s += "\n\n" + Messages.get( this, "assassin" );
				if (Dungeon.isChallenged( Challenges.DARKNESS )) s += "\n" + Messages.get( this, "dark" );
				break;
			case SNIPER:
				s += "\n\n" + Messages.get( this, "sniper" );
				break;
		}
		if (Dungeon.isChallenged( Challenges.NO_SCROLLS ))      s += "\n\n" + Messages.get( this, "runes" );
		if (Dungeon.isChallenged( Challenges.STRONGER_BOSSES )) s += "\n\n" + Messages.get( this, "bad_boss" );
		if (Dungeon.isChallenged( Challenges.NO_ARMOR ))        s += "\n\n" + Messages.get( this, "armor" );
		return s;
	}

	private static final String PHASE = "phase";
	private static final String UNSEEN = "unseen";
	private static final String ATTACK = "attack";
	private static final String MAGIC_POS = "magicPos";
	private static final String SPEAR_POS = "spearPos";
	private static final String SUMMONS = "summons";
	private static final String SUMMON_CD = "summonCD";
	private static final String ABILITY_CD = "abilityCD";
	private static final String TARGETED_CELLS = "targetCells";
	private static final String TARGETED_DEST = "targetDest";
	private static final String MAGIC_PREPARE = "magicOn";
	private static final String PHASE2 = "phase2";
	private static final String PHASE3 = "phase3";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( PHASE, phase );
		bundle.put( UNSEEN, haventSeen );
		if (attack != null) bundle.put( ATTACK, attack );
		bundle.put( MAGIC_POS, magicCastPos );
		bundle.put( SPEAR_POS, phantomSpearPositions );
		bundle.put( SUMMONS, summons.toArray( new Class[0] ) );
		bundle.put( SUMMON_CD, summonCooldown );
		bundle.put( ABILITY_CD, abilityCooldown );
		int[] cells = new int[targetedCells.size()];
		for (int i = 0; i < cells.length; i++) cells[i] = targetedCells.get( i );
		bundle.put( TARGETED_CELLS, cells );
		bundle.put( TARGETED_DEST, lastHeroPos );
		bundle.put( MAGIC_PREPARE, magicPrepare );
		bundle.put( PHASE2, phase2Notice );
		bundle.put( PHASE3, phase3Notice );
	}

	@Override
	@SuppressWarnings("unchecked")
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		phase = bundle.getInt( PHASE );
		haventSeen = bundle.getBoolean( UNSEEN );
		if (bundle.contains( ATTACK )) attack = bundle.getEnum( ATTACK, MagicAttack.class );
		magicCastPos = bundle.getIntArray( MAGIC_POS );
		phantomSpearPositions = bundle.getInt( SPEAR_POS );
		summons.clear();
		for (Class<?> c : bundle.getClassArray( SUMMONS )) if (c != null) summons.add( (Class<? extends Mob>) c );
		summonCooldown = bundle.getFloat( SUMMON_CD );
		abilityCooldown = bundle.getFloat( ABILITY_CD );
		targetedCells.clear();
		for (int i : bundle.getIntArray( TARGETED_CELLS )) targetedCells.add( i );
		lastHeroPos = bundle.getInt( TARGETED_DEST );
		magicPrepare = bundle.getBoolean( MAGIC_PREPARE );
		phase2Notice = bundle.getBoolean( PHASE2 );
		phase3Notice = bundle.getBoolean( PHASE3 );
		//he notices once, so a save loaded mid-fight takes its health bar back here
		if (!haventSeen) {
			BossHealthBar.assignBoss( this );
			if (HP <= HT/2) BossHealthBar.bleed( true );
		}
	}
}
