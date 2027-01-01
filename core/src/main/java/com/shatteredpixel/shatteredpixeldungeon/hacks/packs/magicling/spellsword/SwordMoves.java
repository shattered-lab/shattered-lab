/*
 * Shattered Lab, content pack "Magic Ling: the spell swordswoman".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * SwordMoves: the six moves of the arcane sword saint, and the buffs they leave.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.spellsword;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ShieldBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.effects.Wound;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BloodParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.Hits;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import java.util.Arrays;

public final class SwordMoves {

	public static final int INSIGHT = 0, PARRY = 1, MOON = 2, MIO = 3, ASH = 4, ULTIMATE = 5, COUNT = 6;
	private static final int[] COST = { 6, 6, 9, 15, 0, 0 };
	private static final int[] COOLDOWN = { 15, 15, 10, 30, 20, 0 };
	private static final int MIO_USES = 2;

	private static final int ICE = 0x9BD9FF, ICE_LIGHT = 0xE0F0FF, GOLD = 0xFFE066, RED = 0xFF2A2A, VIOLET = 0xB58CFF;

	private SwordMoves(){}

	// how the hit of a move works, only while it happens

	enum Blow { PLAIN, MAGIC, TRUE }
	private static Blow blow = Blow.PLAIN;
	private static Hero striker;

	/** Hits.passesShields, Char.attack: the crescent moon of the ultimate deals true damage. */
	public static boolean trueBlow( Object src ){
		return blow == Blow.TRUE && src == striker;
	}

	static boolean magicBlow( Hero hero ){
		return hero == striker && blow != Blow.PLAIN;
	}

	private static boolean strike( Hero hero, Char target, int damage, Blow kind ){
		striker = hero;
		blow = kind;
		try {
			boolean hit = hero.attack( target, 0f, damage, 1f );
			SwordWill will = hero.buff( SwordWill.class );
			if (will != null) will.usedNow = 0;
			if (hit) SpellswordClass.magicEdge( hero, target );
			return hit;
		} finally {
			blow = Blow.PLAIN;
			striker = null;
		}
	}

	// numbers

	public static boolean ultimate( Hero hero ){
		return hero.buff( Ultimate.class ) != null;
	}

	public static int cost( Hero hero, int move ){
		return move == MIO && ultimate( hero ) ? 0 : COST[move];
	}

	static int moonMin( int will ){ return 12 + will; }
	static int moonMax( int will ){ return 36 + 3 * will; }

	public static String desc( Hero hero, int move ){
		SwordWill w = hero.buff( SwordWill.class );
		int will = w == null ? 0 : (int) w.will(), max = w == null ? SwordWill.BASE_MAX : w.max();
		String text;
		switch (move){
			case PARRY:
				int str = hero.STR * (ultimate( hero ) ? 2 : 1);
				text = Messages.get( SwordMoves.class, "desc_1", str, 2 * str );
				break;
			case MOON: text = Messages.get( SwordMoves.class, "desc_2", moonMin( will ), moonMax( will ) ); break;
			case ULTIMATE: return Messages.get( SwordMoves.class, "desc_5", max / 2, max / 3, max * 5 );
			default: text = Messages.get( SwordMoves.class, "desc_" + move );
		}
		return text + "\n\n" + Messages.get( SwordMoves.class, "ult_desc_" + move );
	}

	/** Why she can't use it now, or null. */
	public static String refusal( Hero hero, int move ){
		MagicPower magic = MagicPower.of( hero );
		SwordWill will = hero.buff( SwordWill.class );
		Cooldowns cooldowns = hero.buff( Cooldowns.class );
		if (magic == null || will == null) return Messages.get( MagicPower.class, "no_magic" );
		if (cooldowns != null && cooldowns.left[move] > 0) return Messages.get( SwordMoves.class, "cooldown", cooldowns.left[move] );
		if (move == ULTIMATE){
			if (ultimate( hero )) return Messages.get( SwordMoves.class, "ultimate_active" );
			return will.will() < will.max() ? Messages.get( SwordMoves.class, "ultimate_need_will" ) : null;
		}
		if (move == MIO && ultimate( hero )) return hero.buff( Ultimate.class ).mio > 0 ? null : Messages.get( SwordMoves.class, "mio_no_use" );
		return magic.magic() < COST[move] ? Messages.get( MagicPower.class, "no_magic" ) : null;
	}

	// using them

	public static void use( final Hero hero, final int move ){
		if (!hero.ready) return;
		String no = refusal( hero, move );
		if (no != null){
			GLog.w( no );
			return;
		}
		switch (move){
			case INSIGHT:
				MagicPower.of( hero ).spendMagic( COST[INSIGHT] );
				Buff.prolong( hero, Insight.class, 2f );
				GLog.p( Messages.get( SwordMoves.class, "insight_ready" ) );
				ready( hero, ICE, Assets.Sounds.SCAN );
				finish( hero, INSIGHT, false );
				break;
			case PARRY:
				MagicPower.of( hero ).spendMagic( COST[PARRY] );
				Buff.prolong( hero, Parry.class, 1f );
				GLog.p( Messages.get( SwordMoves.class, "parry_ready" ) );
				ready( hero, GOLD, Assets.Sounds.CHARGEUP );
				finish( hero, PARRY, false );
				break;
			case ASH: ash( hero ); break;
			case ULTIMATE: startUltimate( hero ); break;
			default:
				GameScene.selectCell( new CellSelector.Listener() {
					@Override
					public void onSelect( Integer cell ){
						if (cell != null) aimed( hero, move, cell );
					}

					@Override
					public String prompt(){
						return Messages.get( SwordMoves.class, move == MOON ? "prompt_moon" : "prompt_mio" );
					}
				} );
		}
	}

	/** The crescent moon and Mio at a chosen cell. */
	public static void aimed( final Hero hero, final int move, final int cell ){
		if (!hero.ready || refusal( hero, move ) != null || cell == hero.pos) return;
		final Char target = firstEnemy( hero, cell );
		if (move == MIO){
			if (target == null) return;
			if (!hero.canAttack( target )){
				GLog.w( Messages.get( SwordMoves.class, "mio_out_of_range" ) );
				return;
			}
		}
		hero.busy();
		hero.sprite.attack( target == null ? cell : target.pos, () -> {
			if (!hero.isAlive()) hero.next();
			else if (move == MOON) moon( hero, target, target == null ? cell : target.pos );
			else mio( hero, target );
		} );
	}

	private static Char firstEnemy( Hero hero, int cell ){
		Ballistica beam = new Ballistica( hero.pos, cell, Ballistica.PROJECTILE );
		for (int c : beam.subPath( 1, beam.dist )){
			Char ch = Actor.findChar( c );
			if (ch != null && ch != hero && (ch.alignment == Char.Alignment.ENEMY
					|| ch instanceof Mimic && ch.alignment == Char.Alignment.NEUTRAL)) return ch;
		}
		return null;
	}

	private static void moon( final Hero hero, final Char target, final int cell ){
		final SwordWill will = Buff.affect( hero, SwordWill.class );
		final int had = (int) will.will();
		final float spent = will.spendAll();
		Sample.INSTANCE.play( Assets.Sounds.ZAP, 0.8f, Random.Float( 0.96f, 1.05f ) );
		SpellFx.moon( hero.sprite.center(), target == null ? DungeonTilemap.tileCenterToWorld( cell ) : target.sprite.center(), () -> {
			boolean ultimate = ultimate( hero );
			boolean hit = target != null && target.isAlive()
					&& strike( hero, target, Random.NormalIntRange( moonMin( had ), moonMax( had ) ), ultimate ? Blow.TRUE : Blow.PLAIN );
			//mana after the hit, or the will it gives would be gone with the hit
			MagicPower.of( hero ).spendMagic( COST[MOON] );
			if (hit){
				will.add( spent + 3 );
				Splash.at( target.pos, ultimate ? 0xFFF2C8 : ICE, ultimate ? 14 : 8 );
				if (ultimate) GLog.i( Messages.get( SwordMoves.class, "moon_true_damage" ) );
			} else {
				Splash.at( cell, ICE, 4 );
			}
			Invisibility.dispel( hero );
			finish( hero, MOON, ultimate );
		} );
	}

	private static void mio( Hero hero, Char target ){
		SwordWill will = Buff.affect( hero, SwordWill.class );
		float had = will.spendAll();
		Ultimate ultimate = hero.buff( Ultimate.class );
		if (ultimate != null) ultimate.mio--;
		SpellFx.slash( target.sprite.center() );
		Splash.at( target.pos, ultimate != null ? 0xF0E8FF : VIOLET, 10 );
		CellEmitter.center( target.pos ).burst( SparkParticle.FACTORY, 8 );
		Sample.INSTANCE.play( Assets.Sounds.LIGHTNING, 0.7f, Random.Float( 0.96f, 1.05f ) );
		boolean hit = strike( hero, target, Random.NormalIntRange( 20, 50 ), Blow.MAGIC );
		if (ultimate == null) MagicPower.of( hero ).spendMagic( COST[MIO] );
		boolean killed = hit && !target.isAlive();
		if (killed){
			if (ultimate != null) ultimate.mio = MIO_USES;
			else will.add( had );
			GLog.p( Messages.get( SwordMoves.class, "mio_refresh" ) );
			flare( hero, 8, 40, 0xE0D0FF, 0.6f );
			Sample.INSTANCE.play( Assets.Sounds.EVOKE, 0.7f );
		}
		Invisibility.dispel( hero );
		int cooldown = Buff.affect( hero, Cooldowns.class ).left[MIO];
		finish( hero, MIO, true );
		if (killed || ultimate != null) Buff.affect( hero, Cooldowns.class ).left[MIO] = cooldown;
	}

	private static void ash( Hero hero ){
		int will = (int) Buff.affect( hero, SwordWill.class ).will();
		Buff.affect( hero, SwordWill.class ).spendAll();
		boolean ultimate = ultimate( hero );
		int damage = Math.round( hero.HT * 0.3f );
		int price = Math.min( Math.round( hero.HT * 0.3f * Math.max( 0f, 1f - will / 100f ) ), Math.max( 0, hero.HP - 1 ) );
		if (price > 0){
			hero.HP -= price;
			hero.sprite.showStatus( 0xFF6666, "-" + price );
		}
		hero.sprite.operate( hero.pos );
		SpellFx.burst( hero.pos, SpellFx.BLOOD, 7 * DungeonTilemap.SIZE, .55f );
		CellEmitter.center( hero.pos ).burst( BloodParticle.BURST, 14 );
		flare( hero, 6, 40, RED, 0.8f );
		Sample.INSTANCE.play( Assets.Sounds.BLAST, 0.7f, Random.Float( 0.96f, 1.05f ) );
		int total = 0;
		float turns = ultimate ? 20f : 10f;
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (mob.alignment != Char.Alignment.ENEMY || !square( hero.pos, mob.pos, 3 )) continue;
			mob.damage( damage, new Hits.True( hero ) );
			total += damage;
			Splash.at( mob.pos, RED, 8 );
			if (!mob.isAlive()) continue;
			Buff.affect( mob, Weakness.class, turns );
			Buff.affect( mob, ZeroDefense.class, turns );
			Buff.affect( mob, Paralysis.class, turns );
			Buff.affect( mob, Chill.class, turns );
		}
		if (total > 0) Buff.affect( hero, AshShield.class ).incShield( total );
		GLog.p( Messages.get( SwordMoves.class, "frost_ash" ) );
		Invisibility.dispel( hero );
		finish( hero, ASH, false );
	}

	static boolean square( int a, int b, int radius ){
		int w = Dungeon.level.width();
		return Math.abs( a % w - b % w ) <= radius && Math.abs( a / w - b / w ) <= radius;
	}

	private static void startUltimate( Hero hero ){
		int turns = Math.max( 1, hero.buff( SwordWill.class ).max() / 2 );
		Buff.affect( hero, Ultimate.class, turns );
		Arrays.fill( Buff.affect( hero, Cooldowns.class ).left, 0 );
		GLog.p( Messages.get( SwordMoves.class, "ultimate_on", turns ) );
		ready( hero, ICE, Assets.Sounds.MASTERY );
		flare( hero, 10, 64, ICE, 1.2f );
		BuffIndicator.refreshHero();
	}

	/** With the ice enchantment and the imperial sword, what uses up will takes no time. */
	static boolean freeTurn( Hero hero ){
		if (hero.subClass != HeroSubClass.ARCANE_SWORD_SAINT || hero.buff( MagicPower.IceMagic.class ) == null) return false;
		return SpellswordClass.imperial( hero.belongings.attackingWeapon() );
	}

	private static void finish( Hero hero, int move, boolean free ){
		Buff.affect( hero, Cooldowns.class ).left[move] = COOLDOWN[move];
		int mind = hero.pointsInTalent( Talent.SWORD_MIND );
		if (mind >= 2) MagicPower.of( hero ).gain( 1, true );
		if (mind > 0) Buff.affect( hero, SwordWill.class ).add( mind >= 3 ? 2 : 1 );
		BuffIndicator.refreshHero();
		if (free || (move == MOON || move == ASH) && freeTurn( hero )){
			hero.next();
			return;
		}
		//in the ultimate a move doesn't use up stopped time
		Swiftthistle.TimeBubble bubble = hero.buff( Swiftthistle.TimeBubble.class );
		if (bubble != null && ultimate( hero )) bubble.processTime( -Actor.TICK );
		hero.spendAndNext( Actor.TICK );
	}

	// when she's attacked: PackClass.evades and damageTaken

	static boolean insight( Hero hero, Char attacker ){
		if (hero.buff( Insight.class ) == null) return false;
		Buff.detach( hero, Insight.class );
		Buff.affect( hero, Swiftthistle.TimeBubble.class ).reset( ultimate( hero ) ? 4 : 2 );
		Buff.affect( hero, SwordWill.class ).add( 2 );
		if (hero.sprite != null) hero.sprite.showStatus( 0xA0E8FF, Messages.get( SwordWill.class, "gain", 2 ) );
		GLog.i( Messages.get( SwordMoves.class, "insight_dodge" ) );
		ready( hero, ICE_LIGHT, Assets.Sounds.CHARGEUP );
		if (attacker.sprite != null && attacker.sprite.visible){
			attacker.sprite.showStatus( 0xFF2626, Messages.get( SwordMoves.class, "danger" ) );
			flare( attacker, 6, 24, 0xFF2626, 0.45f );
		}
		return true;
	}

	static boolean parry( Hero hero, Char attacker, boolean physical ){
		if (hero.buff( Parry.class ) == null || !hero.isAlive()) return false;
		boolean ultimate = ultimate( hero );
		if (!ultimate && !physical) return false;
		if (attacker == null || attacker == hero) return ultimate;
		int damage = Random.NormalIntRange( hero.STR, hero.STR * 2 ) * (ultimate ? 2 : 1);
		flare( hero, 10, 48, RED, 0.65f );
		Splash.at( hero.pos, RED, 16 );
		Splash.at( attacker.pos, 0xFF6A50, 10 );
		if (attacker.sprite != null && attacker.sprite.parent != null) Wound.hit( attacker );
		Sample.INSTANCE.play( Assets.Sounds.HIT_PARRY, 1f, Random.Float( 0.96f, 1.05f ) );
		attacker.damage( damage, hero );
		if (attacker.isAlive()){
			if (!ultimate) Buff.affect( attacker, Paralysis.class, 3f );
			else if (!physical) Buff.affect( attacker, Vertigo.class, 3f );
		}
		return true;
	}

	// looks

	private static void ready( Hero hero, int color, String sound ){
		Splash.at( hero.pos, color, 8 );
		if (hero.sprite != null) hero.sprite.emitter().burst( MagicMissile.MagicParticle.FACTORY, 8 );
		flare( hero, 6, 26, color, 0.5f );
		Sample.INSTANCE.play( sound, 0.8f, Random.Float( 0.96f, 1.05f ) );
	}

	private static void flare( Char ch, int rays, float radius, int color, float time ){
		if (ch.sprite != null && ch.sprite.parent != null) new Flare( rays, radius ).color( color, true ).show( ch.sprite, time );
	}

	// buffs

	/** Dodges the next attack within 2 turns. */
	public static class Insight extends FlavourBuff {
		{
			type = buffType.POSITIVE;
			announced = true;
		}

		@Override
		public int icon(){ return BuffIndicator.FORESIGHT; }
	}

	/** Until her next turn. */
	public static class Parry extends FlavourBuff {
		{
			type = buffType.POSITIVE;
			announced = true;
			actPriority = HERO_PRIO + 1;
		}

		@Override
		public int icon(){ return BuffIndicator.DUEL_GUARD; }
	}

	public static class AshShield extends ShieldBuff {
		{ type = buffType.POSITIVE; }

		@Override
		public boolean act(){
			if (shielding() > 0) decShield( 1 );
			if (!target.isAlive() || shielding() <= 0) detach();
			spend( TICK );
			return true;
		}

		@Override
		public int icon(){ return BuffIndicator.ARMOR; }

		@Override
		public void tintIcon( Image icon ){ icon.hardlight( 1f, 0.4f, 0.4f ); }

		@Override
		public String iconTextDisplay(){ return Integer.toString( shielding() ); }

		@Override
		public String desc(){ return Messages.get( this, "desc", shielding() ); }

		@Override
		public void fx( boolean on ){
			if (on) target.sprite.add( CharSprite.State.SHIELDED );
			else if (target.shielding() == 0) target.sprite.remove( CharSprite.State.SHIELDED );
		}
	}

	public static class Cooldowns extends Buff {
		{ revivePersists = true; }

		int[] left = new int[COUNT];

		public int left( int move ){ return left[move]; }

		@Override
		public boolean act(){
			for (int i = 0; i < COUNT; i++) if (left[i] > 0) left[i]--;
			spend( TICK );
			return true;
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle( bundle );
			bundle.put( "left", left );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle( bundle );
			int[] stored = bundle.getIntArray( "left" );
			if (stored != null) System.arraycopy( stored, 0, left, 0, Math.min( COUNT, stored.length ) );
		}
	}

	/** Her will stays full, every move gets better. */
	public static class Ultimate extends FlavourBuff {
		{
			type = buffType.POSITIVE;
			announced = true;
		}

		int mio = MIO_USES;

		public int mioLeft(){ return mio; }

		@Override
		public void detach(){
			Char ch = target;
			super.detach();
			SwordWill will = ch.buff( SwordWill.class );
			if (will == null || !ch.isAlive()) return;
			int had = (int) will.will();
			float stored = will.spendAll();
			MagicPower magic = MagicPower.of( ch );
			if (magic != null) magic.gain( stored / 3f, true );
			Buff.affect( ch, Cooldowns.class ).left[ULTIMATE] = had * 5;
			if (ch.sprite != null){
				Splash.at( ch.pos, ICE, 16 );
				flare( ch, 8, 48, ICE, 0.8f );
			}
		}

		@Override
		public int icon(){ return SpellSheet.BUFF_ULTIMATE; }

		@Override
		public String desc(){ return Messages.get( this, "desc", dispTurns( visualcooldown() ), mio ); }

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle( bundle );
			bundle.put( "mio", mio );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle( bundle );
			mio = bundle.getInt( "mio" );
		}
	}
}
