/*
 * Shattered Lab, content pack "Magic Ling: weapons II".
 * Lance: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), folder fiveend. Tier 4, reach 2; movement builds a charge that raises damage and accuracy. The fork's move listener is replaced by a buff that watches the hero's position, and the leaping strike by extra reach.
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

public class Lance extends PackWeapon {

	{
		image = WeaponsBSheet.LANCE;
		hitSound = Assets.Sounds.HIT_STAB;
		hitSoundPitch = 1f;

		tier = 4;
		RCH = 2;
	}

	@Override
	public int min(int lvl) {
		return 4 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 24 + lvl*4;
	}

	@Override
	public void activate(Char ch) {
		super.activate(ch);
		Buff.affect(ch, LanceCharge.class);
	}

	@Override
	public int damageRoll(Char owner) {
		int dmg = super.damageRoll(owner);
		LanceCharge charge = owner == null ? null : owner.buff(LanceCharge.class);
		if (charge != null) dmg = Math.round(dmg * (1f + charge.stacks * 0.01f));
		return dmg;
	}

	@Override
	public float accuracyFactor(Char owner, Char target) {
		float acc = super.accuracyFactor(owner, target);
		LanceCharge charge = owner == null ? null : owner.buff(LanceCharge.class);
		if (charge != null) acc *= (1f + charge.stacks * 0.01f);
		return acc;
	}

	@Override
	public int reachFactor(Char owner) {
		int reach = super.reachFactor(owner);
		LanceCharge charge = owner == null ? null : owner.buff(LanceCharge.class);
		return charge == null ? reach : reach + charge.reachBonus;
	}

	//the extra reach is good for one attack only
	@Override
	public int proc(Char attacker, Char defender, int damage) {
		LanceCharge charge = attacker == null ? null : attacker.buff(LanceCharge.class);
		if (charge != null) charge.reachBonus = 0;
		return super.proc(attacker, defender, damage);
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target) {
		return 1;
	}

	@Override
	public String targetingPrompt() {
		return null;
	}

	@Override
	public String statsInfo() {
		return Messages.get(this, "stats_desc");
	}

	//gather momentum at once and reach farther with the next attack
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		beforeAbilityUsed(hero, null);
		LanceCharge charge = Buff.affect(hero, LanceCharge.class);
		charge.stacks = Math.min(100, charge.stacks + 33);
		charge.lastPos = -1;
		charge.reachBonus = 1 + (int) (0.2f * buffedLvl());
		hero.sprite.operate(hero.pos);
		GLog.p(Messages.get(this, "ability_used"));
		hero.spendAndNext(Actor.TICK);
		afterAbilityUsed(hero);
	}

	@Override
	public String abilityInfo() {
		return Messages.get(this, "ability_desc", 1 + (levelKnown ? (int) (0.2f * buffedLvl()) : 0));
	}

	//one stack for every step; a turn spent standing still halves the stacks
	public static class LanceCharge extends Buff {

		{
			type = buffType.POSITIVE;
		}

		public int stacks = 0;
		public int reachBonus = 0;
		private int lastPos = -1;

		private static final String STACKS = "stacks";
		private static final String REACH = "reach";
		private static final String LAST = "last";

		@Override
		public int icon() {
			return stacks > 0 ? BuffIndicator.MOMENTUM : BuffIndicator.NONE;
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString(stacks);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", stacks, stacks, reachBonus);
		}

		@Override
		public boolean act() {
			if (!holdsLance()) {
				detach();
				return true;
			}
			if (lastPos != -1 && target.pos != lastPos) {
				stacks = Math.min(100, stacks + 1);
			} else if (lastPos != -1) {
				stacks /= 2;
			}
			lastPos = target.pos;
			spend(TICK);
			return true;
		}

		private boolean holdsLance() {
			return target instanceof Hero && ((Hero) target).belongings.weapon() instanceof Lance;
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(STACKS, stacks);
			bundle.put(REACH, reachBonus);
			bundle.put(LAST, lastPos);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			stacks = bundle.getInt(STACKS);
			reachBonus = bundle.getInt(REACH);
			lastPos = bundle.getInt(LAST);
		}
	}
}
