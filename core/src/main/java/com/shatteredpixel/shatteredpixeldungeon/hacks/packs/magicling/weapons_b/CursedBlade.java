/*
 * Shattered Lab, content pack "Magic Ling: weapons II".
 * CursedBlade: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), folder spdtomlpd. Tier 3; multiplies the damage it deals and, through a watcher buff, the damage its wielder takes.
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

public class CursedBlade extends PackWeapon {

	{
		image = WeaponsBSheet.CURSED_BLADE;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 1f;

		tier = 3;
	}

	@Override
	public int min(int lvl) {
		return 5 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 25 + lvl*5;
	}

	//doubles every 5 levels
	public long cursedCost() {
		return 1L << Math.min(1 + (isIdentified() ? buffedLvl() / 5 : 0), 16);
	}

	@Override
	public void activate(Char ch) {
		super.activate(ch);
		Buff.affect(ch, Curse.class);
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (attacker.buff(CursedSword.class) == null) {
			damage = (int) Math.min(damage * cursedCost(), 1000000L);
		}
		return super.proc(attacker, defender, damage);
	}

	@Override
	public String statsInfo() {
		return Messages.get(this, "stats_desc", cursedCost());
	}

	@Override
	public String targetingPrompt() {
		return null;
	}

	//Silent Hex: suppress the curse for 20 turns, or end the suppression early (no charge)
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		if (hero.buff(CursedSword.class) != null) {
			Buff.detach(hero, CursedSword.class);
			updateQuickslot();
		} else {
			beforeAbilityUsed(hero, null);
			Buff.affect(hero, CursedSword.class, CursedSword.DURATION);
			hero.sprite.operate(hero.pos);
			hero.spendAndNext(hero.attackDelay());
			afterAbilityUsed(hero);
		}
	}

	//the wielder takes the same multiplier on whatever health they lose
	public static class Curse extends Buff {

		private int lastHP = -1;
		private static final String LAST = "last";

		@Override
		public boolean act() {
			CursedBlade blade = target instanceof Hero && ((Hero) target).belongings.weapon() instanceof CursedBlade
					? (CursedBlade) ((Hero) target).belongings.weapon() : null;
			if (blade == null) {
				detach();
				return true;
			}
			if (lastHP > target.HP && target.buff(CursedSword.class) == null) {
				long extra = (blade.cursedCost() - 1) * (lastHP - target.HP);
				target.damage((int) Math.min(extra, 100000L), this);
			}
			lastHP = target.HP;
			spend(TICK);
			return true;
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(LAST, lastHP);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			lastHP = bundle.getInt(LAST);
		}
	}

	public static class CursedSword extends FlavourBuff {

		public static final float DURATION = 20f;

		{
			type = buffType.POSITIVE;
		}

		@Override
		public int icon() {
			return BuffIndicator.HEX;
		}

		@Override
		public float iconFadePercent() {
			return Math.max(0, (DURATION - visualcooldown()) / DURATION);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", dispTurns());
		}
	}
}
