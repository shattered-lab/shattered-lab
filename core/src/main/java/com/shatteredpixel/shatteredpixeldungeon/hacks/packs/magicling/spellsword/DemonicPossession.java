/*
 * Shattered Lab, content pack "Magic Ling: the spell swordswoman".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * DemonicPossession: every turn a random harmful effect. The fork's list also had its venom, frost burning and its worst blizzard, which this game doesn't have.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.spellsword;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Daze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.Hits;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon.HalomethaneBurning;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import java.util.ArrayList;

public class DemonicPossession extends Buff {

	{
		type = buffType.NEGATIVE;
		announced = true;
	}

	private static final Class<?>[] DEBUFFS = {
			Weakness.class, Vulnerable.class, Cripple.class, Blindness.class, Terror.class, Vertigo.class, Slow.class,
			Daze.class, Hex.class, Chill.class, Paralysis.class, Roots.class, Amok.class, Frost.class, Charm.class,
			Burning.class, Poison.class, Ooze.class, Corrosion.class, HalomethaneBurning.class
	};

	int left, turns = 2, drain;

	void setup( Hero by, int left, int turns, int drain ){
		sourceHeroId = by.id();
		this.left = left;
		this.turns = turns;
		this.drain = drain;
	}

	@Override
	public boolean act(){
		if (!target.isAlive() || left <= 0){
			detach();
			return true;
		}
		fx( true );
		harm();
		Hero hero = sourceHero();
		if (drain > 0 && target.isAlive()){
			target.damage( drain, new Hits.True( hero ) );
			Splash.at( target.pos, 0x8FD8FF, 3 );
			if (hero.isAlive()) hero.HP = Math.min( hero.HT, hero.HP + (drain <= 4 ? 1 : 2) );
		}
		if (!target.isAlive() || --left <= 0){
			detach();
			return true;
		}
		spend( TICK );
		return true;
	}

	@SuppressWarnings("unchecked")
	private void harm(){
		ArrayList<Class<?>> pool = new ArrayList<>();
		for (Class<?> c : DEBUFFS) if (!target.isImmune( c )) pool.add( c );
		if (pool.isEmpty()) return;
		Class<?> c = Random.element( pool );
		if (c == Charm.class)               Buff.affect( target, Charm.class, turns ).object = sourceHero().id();
		else if (c == Poison.class)         Buff.affect( target, Poison.class ).extend( turns );
		else if (c == Ooze.class)           Buff.affect( target, Ooze.class ).extend( turns );
		else if (c == Corrosion.class){
			Corrosion old = target.buff( Corrosion.class );
			if (old != null) old.extend( turns );
			else Buff.affect( target, Corrosion.class ).set( turns, 1 );
		}
		else if (c == Burning.class){
			Burning old = target.buff( Burning.class );
			if (old != null) old.extend( turns );
			else Buff.affect( target, Burning.class ).reignite( target, turns );
		}
		else if (c == HalomethaneBurning.class){
			HalomethaneBurning b = Buff.affect( target, HalomethaneBurning.class );
			b.left += turns;
		}
		else Buff.affect( target, (Class<? extends FlavourBuff>) c, turns );
	}

	/** PackClass.onMobDie: what she possesses passes it on to its own kind, 7x7 around. */
	static void died( Mob mob ){
		DemonicPossession was = mob.buff( DemonicPossession.class );
		if (was == null) return;
		Hero hero = was.sourceHero();
		SpellFx.burst( mob.pos, SpellFx.CHILL, 7 * DungeonTilemap.SIZE, .55f );
		int spread = 0;
		for (Mob other : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (other == mob || !other.isAlive() || other.alignment != Char.Alignment.ENEMY || !SwordMoves.square( mob.pos, other.pos, 3 )) continue;
			Buff.affect( other, DemonicPossession.class ).setup( hero, hero.pointsInTalent( Talent.DEMONIC_ENDLESS ) + 8, was.turns, was.drain );
			spread++;
		}
		if (spread > 0) GLog.i( Messages.get( DemonicPossession.class, "spread", spread ) );
	}

	@Override
	public void fx( boolean on ){
		if (!on) return;
		SpellFx.outline( target, DemonicPossession.class, true );
		SpellFx.sigil( target, DemonicPossession.class );
	}

	@Override
	public int icon(){ return SpellSheet.BUFF_POSSESSION; }

	@Override
	public String iconTextDisplay(){ return Integer.toString( left ); }

	@Override
	public String desc(){ return Messages.get( this, "desc", turns, left ); }

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( "left", left );
		bundle.put( "turns", turns );
		bundle.put( "drain", drain );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		left = bundle.getInt( "left" );
		turns = bundle.getInt( "turns" );
		drain = bundle.getInt( "drain" );
	}
}
