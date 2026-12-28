/*
 * Shattered Lab, content pack "Magic Ling: weapons II".
 * QuickSword: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), folder spdtomlpd. Tier 3; deals more damage the faster its wielder moves.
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
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;

public class QuickSword extends PackWeapon {

	{
		image = WeaponsBSheet.QUICK_SWORD;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1.2f;

		tier = 3;
	}

	@Override
	public int min(int lvl) {
		return 4 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 20 + lvl*3;
	}

	private float maxMultiplier() {
		return 1f + ((isIdentified() ? buffedLvl() : 0) + 1) * 0.5f;
	}

	//every 3% of extra movement speed adds 1% damage, up to (level + 1) * 50%
	private float multiplier(Char owner) {
		float speedBonus = 1f + (Math.max(1f, owner.speed()) - 1f) / 3f;
		return Math.min(speedBonus, maxMultiplier());
	}

	@Override
	public int damageRoll(Char owner) {
		return Math.round(super.damageRoll(owner) * multiplier(owner));
	}

	@Override
	public String statsInfo() {
		float current = Dungeon.hero() != null ? multiplier(Dungeon.hero()) : 1f;
		return Messages.get(this, "stats_desc", Math.round(current * 100) / 100f, maxMultiplier());
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target) {
		return 2;
	}

	//speed unbroken: one ordinary attack that takes no time; it cannot be chained
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		if (hero.buff(QuickStrikeTracker.class) != null) {
			GLog.w(Messages.get(this, "ability_chain_limit"));
			return;
		}
		final Char enemy = aim(hero, target);
		if (enemy == null) return;
		hero.sprite.attack(enemy.pos);
		beforeAbilityUsed(hero, null);
		AttackIndicator.target(enemy);
		if (hero.attack(enemy) && !enemy.isAlive()) onAbilityKill(hero, enemy);
		Invisibility.dispel();
		hero.spendAndNext(0f);
		Buff.affect(hero, QuickStrikeTracker.class, 0f);
		afterAbilityUsed(hero);
	}

	public static class QuickStrikeTracker extends FlavourBuff {
	}
}
