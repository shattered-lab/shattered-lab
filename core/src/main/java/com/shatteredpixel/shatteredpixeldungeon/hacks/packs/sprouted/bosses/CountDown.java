/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F actors/buffs/CountDown.java): the shadow bandit's mark. It counts down 6 turns, telling each one; then
 * the marked one loses a quarter of their health and every shadow bandit on the level heals by an eighth of
 * that health.
 * Port note: the fork drew its own clock icon; Lab shows the game's time icon in red, with the turns left.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public class CountDown extends Buff {

	public static final int TICKS = 6;

	{
		type = buffType.NEGATIVE;
	}

	public int ticks = 0;

	@Override
	public int icon() {
		return BuffIndicator.TIME;
	}

	@Override
	public void tintIcon( Image icon ) {
		icon.hardlight( 1f, 0.2f, 0.2f );
	}

	@Override
	public float iconFadePercent() {
		return Math.max( 0, Math.min( 1, ticks / (float) TICKS ) );
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString( TICKS - ticks );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", TICKS - ticks );
	}

	@Override
	public boolean act() {
		if (target.isAlive()) {
			ticks++;
			GLog.w( Messages.get( CountDown.class, "tick", TICKS - ticks ) );
			if (ticks > TICKS - 1) {
				GLog.w( Messages.get( CountDown.class, "up" ) );
				if (target.sprite != null) target.sprite.emitter().burst( ShadowParticle.CURSE, 6 );
				int heal = target.HT / 8;
				target.damage( target.HT / 4, this );
				for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
					if (mob instanceof BanditKing && mob.isAlive()) {
						if (mob.sprite != null) mob.sprite.emitter().burst( Speck.factory( Speck.HEALING ), 1 );
						mob.HP = Math.min( mob.HP + heal, mob.HT );
					}
				}
				GLog.w( Messages.get( CountDown.class, "feed" ) );
				detach();
			}
		}
		if (!target.isAlive() && Party.isHero(target)) {
			Dungeon.fail( this );
			GLog.n( Messages.get( CountDown.class, "ondeath" ) );
		}
		spend( TICK );
		return true;
	}

	private static final String TICKS_KEY = "ticks";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( TICKS_KEY, ticks );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		ticks = bundle.getInt( TICKS_KEY );
	}
}
