/*
 * Shattered Lab, content pack "Re-ARranged: Gunner".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The Outlaw's roulette of death: each bullet that hits adds a stack and resets its time (6 turns, +2 per
 * point of "perfect focusing"). At 6 stacks the next bullet kills a regular enemy outright, reloads the
 * equipped gun and clears the roulette; a boss or mini boss takes 20% more damage instead (GunTalents).
 * The fork drew a revolver cylinder per stack; here the game's mark icon fills from yellow to red, with the
 * stack count on it.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.gunner;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public class RouletteOfDeath extends Buff {

	{
		announced = true;
		type = buffType.POSITIVE;
	}

	private int maxDuration = 0;
	private int duration = 0;
	private int count = 0;

	public void hit(){
		int focus = target instanceof Hero ? ((Hero) target).pointsInTalent(Talent.PERFECT_FOCUSING) : 0;
		maxDuration = 6 + 2 * focus;
		duration = maxDuration;
		count++;
	}

	public boolean timeToDeath(){
		return count >= 6;
	}

	public boolean overHalf(){
		return count >= 3;
	}

	public int count(){
		return count;
	}

	public int duration(){
		return duration;
	}

	@Override
	public int icon(){
		return BuffIndicator.INVERT_MARK;
	}

	@Override
	public void tintIcon(Image icon){
		float f = Math.min(6, count) / 6f;
		icon.hardlight(1f, 1f - 0.8f * f, 0.2f);
	}

	@Override
	public float iconFadePercent(){
		return maxDuration <= 0 ? 0 : Math.max(0, (maxDuration - duration) / (float) maxDuration);
	}

	@Override
	public String iconTextDisplay(){
		return Integer.toString(count);
	}

	@Override
	public boolean act(){
		duration--;
		if (duration <= 0){
			detach();
		}
		spend(TICK);
		return true;
	}

	@Override
	public String desc(){
		return Messages.get(this, "desc", count, duration);
	}

	private static final String DURATION     = "duration";
	private static final String MAX_DURATION = "maxDuration";
	private static final String COUNT        = "count";

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(DURATION, duration);
		bundle.put(MAX_DURATION, maxDuration);
		bundle.put(COUNT, count);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		duration = bundle.getInt(DURATION);
		maxDuration = bundle.getInt(MAX_DURATION);
		count = bundle.getInt(COUNT);
	}
}
