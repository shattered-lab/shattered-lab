/*
 * Shattered Lab, content pack "Magic Ling: BZMDR".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * DeathDamage: death damage (the fork's DeathBuff), 0 to 100. Every 2 points make the hero take 1% more damage. At
 * 100 it stays for 108 turns and is gone then. Without new death damage it falls by 6 after 72 turns and by 3
 * every 36 turns after that.
 * Change from the fork: it was one number for the whole game, here every hero of a shared game has an own one.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bzmdr;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public class DeathDamage extends Buff {

	public static final int CAP = 100, LOCK = 108, FIRST_FALL = 72, NEXT_FALL = 36;

	private int level, quiet, lock;
	private boolean locked;

	{
		type = buffType.NEGATIVE;
		announced = true;
	}

	public int level(){ return level; }
	public boolean locked(){ return locked; }

	public static int of( Hero hero ){
		DeathDamage d = hero == null ? null : hero.buff( DeathDamage.class );
		return d == null ? 0 : d.level;
	}

	/** More of it, or less with a negative number. */
	public static void add( Hero hero, int amount ){
		if (hero == null || !hero.isAlive()) return;
		DeathDamage d = hero.buff( DeathDamage.class );
		if (d == null){
			if (amount <= 0) return;
			d = Buff.affect( hero, DeathDamage.class );
		}
		if (d.locked) return;
		d.quiet = 0;
		d.set( d.level + amount );
	}

	/** The talisman of life and death: 0 and 100 change places. Gives the new number. */
	public static int reverse( Hero hero ){
		int now = CAP - of( hero );
		DeathDamage d = hero.buff( DeathDamage.class );
		if (now > 0 && d == null) d = Buff.affect( hero, DeathDamage.class );
		if (d == null) return 0;
		d.locked = false;
		d.lock = d.quiet = 0;
		d.set( now );
		return now;
	}

	public static void clear( Hero hero ){
		Buff.detach( hero, DeathDamage.class );
	}

	private void set( int value ){
		level = Math.max( 0, Math.min( CAP, value ) );
		if (level == CAP){
			locked = true;
			lock = LOCK;
		}
		if (level == 0) detach();
		BuffIndicator.refreshHero();
	}

	/** PackClasses.damageTaken */
	public static int raise( Hero hero, int dmg ){
		DeathDamage d = dmg <= 0 || hero == null ? null : hero.buff( DeathDamage.class );
		return d == null ? dmg : (int) Math.ceil( dmg * (1f + d.bonus() / 100f) );
	}

	public int bonus(){
		return level / 2;
	}

	@Override
	public boolean act(){
		if (!target.isAlive()){
			detach();
			return true;
		}
		spend( TICK );
		if (locked){
			if (--lock < 0) detach();
			return true;
		}
		quiet++;
		int fall = quiet == FIRST_FALL ? 6 : quiet > FIRST_FALL && (quiet - FIRST_FALL) % NEXT_FALL == 0 ? 3 : 0;
		if (fall > 0) set( level - fall );
		return true;
	}

	@Override
	public int icon(){ return BuffIndicator.CORRUPT; }

	@Override
	public void tintIcon( Image icon ){ icon.hardlight( 1f, .35f, .45f ); }

	@Override
	public float iconFadePercent(){ return (CAP - level) / (float) CAP; }

	@Override
	public String iconTextDisplay(){ return level + "%"; }

	@Override
	public String desc(){
		String s = Messages.get( this, "desc" ) + "\n\n" + Messages.get( this, "level", level );
		if (locked) return s + "\n" + Messages.get( this, "locked", Math.max( 0, lock ) );
		s += "\n" + Messages.get( this, "bonus", bonus() );
		if (quiet > 0) s += "\n" + Messages.get( this, "decay_in", quiet < FIRST_FALL ? FIRST_FALL - quiet : NEXT_FALL - (quiet - FIRST_FALL) % NEXT_FALL );
		return s;
	}

	private static final String LEVEL = "level", QUIET = "quiet", LOCKED = "locked", LOCK_LEFT = "lock";

	@Override
	public void storeInBundle( Bundle b ){
		super.storeInBundle( b );
		b.put( LEVEL, level );
		b.put( QUIET, quiet );
		b.put( LOCKED, locked );
		b.put( LOCK_LEFT, lock );
	}

	@Override
	public void restoreFromBundle( Bundle b ){
		super.restoreFromBundle( b );
		level = b.getInt( LEVEL );
		quiet = b.getInt( QUIET );
		locked = b.getBoolean( LOCKED );
		lock = b.getInt( LOCK_LEFT );
	}
}
