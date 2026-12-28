/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (actors/buffs/FrostBurn.java). Cold fire: damage every turn, and the target slows down as with chill.
 * The fork slowed it in Char.spend; here it keeps the game's own Chill going for as long, which slows the
 * same way (10% per turn left, at most 50%). Left out: burning the hero's scrolls, the cold fire blob that
 * spreads over grass, the thief's stolen item.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class FrostBurn extends Buff implements Hero.Doom {

	public static final float DURATION = 8f;

	private float left;

	{
		type = buffType.NEGATIVE;
		announced = true;
	}

	private static final String LEFT = "left";

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(LEFT, left);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		left = bundle.getFloat(LEFT);
	}

	@Override
	public boolean act(){
		if (target.isAlive() && !target.isImmune(getClass())){
			int damage = Random.NormalIntRange(1, 2 + (Dungeon.scalingDepth() / 5) * 6 / 5);
			target.damage(damage, this);
			if (target.sprite != null && target.sprite.visible){
				target.sprite.emitter().burst(SnowParticle.FACTORY, 3);
			}
			if (Party.isHero(target) && !target.isAlive()){
				onDeath();
			}
		} else {
			detach();
		}

		spend(TICK);
		left -= TICK;
		if (left <= 0) detach();
		return true;
	}

	public void reignite(){
		reignite(DURATION);
	}

	public void reignite(float duration){
		left = duration;
		if (target != null && target.isAlive()) Buff.prolong(target, Chill.class, duration);
	}

	public float left(){
		return left;
	}

	@Override
	public int icon(){
		return BuffIndicator.FIRE;
	}

	@Override
	public void tintIcon(Image icon){
		icon.hardlight(0.4f, 0.75f, 1f);
	}

	@Override
	public float iconFadePercent(){
		return Math.max(0, (DURATION - left) / DURATION);
	}

	@Override
	public String iconTextDisplay(){
		return Integer.toString((int) left);
	}

	@Override
	public String desc(){
		return Messages.get(this, "desc", dispTurns(left));
	}

	@Override
	public void onDeath(){
		Dungeon.fail(this);
		GLog.n(Messages.get(this, "ondeath"));
	}
}
