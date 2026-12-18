/*
 * Shattered Lab, content pack "Magic Ling: weapons II".
 * BloodDagger: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), folder fiveend. Tier 2; every hit lengthens its reach.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_b;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee.PackWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.*;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

public class BloodDagger extends PackWeapon {

	public static final int MAX_STACKS = 3;

	{
		image = WeaponsBSheet.BLOOD_DAGGER;
		hitSound = Assets.Sounds.HIT_STAB;
		hitSoundPitch = 1.1f;

		tier = 2;
	}

	@Override
	public int min(int lvl) {
		return 2 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 15 + lvl*3;
	}

	//reach follows the live stacks, so nothing lingers after the buff ends or the weapon is swapped
	@Override
	public int reachFactor(Char owner) {
		int reach = super.reachFactor(owner);
		RchGet buff = owner == null ? null : owner.buff(RchGet.class);
		return buff == null ? reach : reach + buff.stacks();
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (damage > 0) {
			Buff.prolong(attacker, RchGet.class, 5 + buffedLvl()).gainStack();
		}
		return super.proc(attacker, defender, damage);
	}

	@Override
	public String statsInfo() {
		return Messages.get(this, "stats_desc", 5 + (isIdentified() ? buffedLvl() : 0));
	}

	@Override
	public String targetingPrompt() {
		return null;
	}

	//a blood offering: 5 health for full reach at once
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		if (hero.HP <= 5) {
			GLog.w(Messages.get(this, "ability_low_hp"));
			return;
		}
		beforeAbilityUsed(hero, null);
		hero.damage(5, this);
		RchGet buff = Buff.prolong(hero, RchGet.class, 5 + buffedLvl());
		buff.count = MAX_STACKS;
		hero.sprite.operate(hero.pos);
		GLog.p(Messages.get(this, "ability_used"));
		hero.spendAndNext(Actor.TICK);
		afterAbilityUsed(hero);
	}

	public static class RchGet extends FlavourBuff {

		{
			type = buffType.POSITIVE;
		}

		public int count = 0;
		private static final String COUNT = "count";

		public int stacks() {
			return Math.min(MAX_STACKS, count);
		}

		public void gainStack() {
			count = Math.min(MAX_STACKS, count + 1);
		}

		@Override
		public int icon() {
			return BuffIndicator.MOMENTUM;
		}

		@Override
		public float iconFadePercent() {
			return Math.max(0, 1f - visualcooldown() / 12f);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", stacks(), dispTurns());
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(COUNT, count);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			count = bundle.getInt(COUNT);
		}
	}
}
