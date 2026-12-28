/*
 * Shattered Lab, content pack "Re-ARranged: Gunner".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The Specialist's cloak: waiting in furrowed grass with no monster next to him makes him invisible until he
 * moves or attacks (GunnerClass.onRest). It is a kind of invisibility, so attacking dispels it. Ending it
 * gives the haste of "skillful runner". "Stealth master" +2 lets him cloak with enemies next to him; the
 * fork checked that in the rest but this buff refused to attach anyway, so the talent did nothing there.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.gunner;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

public class Cloaking extends Invisibility {

	{
		announced = true;
		type = buffType.POSITIVE;
	}

	@Override
	public boolean attachTo(Char target){
		boolean master = target instanceof Hero && ((Hero) target).pointsInTalent(Talent.STEALTH_MASTER) > 1;
		if (Dungeon.level != null && !master){
			for (Mob m : Dungeon.level.mobs){
				if (Dungeon.level.adjacent(m.pos, target.pos) && m.alignment != target.alignment){
					return false;
				}
			}
		}
		if (super.attachTo(target)){
			if (Dungeon.level != null){
				Sample.INSTANCE.play(Assets.Sounds.MELD);
				Dungeon.observe();
			}
			return true;
		} else {
			return false;
		}
	}

	@Override
	public void detach(){
		super.detach();
		if (target instanceof Hero){
			Hero hero = (Hero) target;
			if (hero.hasTalent(Talent.SKILLFUL_RUNNER) && hero.buff(GunnerClass.SkillfulRunnerCooldown.class) == null){
				Buff.prolong(hero, Haste.class, 2f * hero.pointsInTalent(Talent.SKILLFUL_RUNNER));
				Buff.affect(hero, GunnerClass.SkillfulRunnerCooldown.class, 30f);
			}
		}
		if (Party.of(this) != null && Dungeon.level != null) Dungeon.observe();
	}

	public int pos = -1;

	@Override
	public boolean act(){
		if (target.isAlive()){
			spend(TICK);
			if (pos == -1) pos = target.pos;
			if (pos != target.pos){
				detach();
			}
		} else {
			detach();
		}
		return true;
	}

	private static final String POS = "pos";

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(POS, pos);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		pos = bundle.getInt(POS);
	}

	@Override
	public int icon(){
		return BuffIndicator.INVISIBLE;
	}

	@Override
	public String desc(){
		return Messages.get(this, "desc");
	}

	@Override
	public float iconFadePercent(){
		return 0;
	}

	@Override
	public String iconTextDisplay(){
		return "";
	}
}
