/*
 * Shattered Lab, content pack "Magic Ling: weapons II".
 * SerratedRuneSword: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), folder fiveend. Tier 4; its hits make the target bleed.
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

public class SerratedRuneSword extends PackWeapon {

	{
		image = WeaponsBSheet.SERRATED_RUNE_SWORD;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1f;

		tier = 4;
	}

	@Override
	public int min(int lvl) {
		return 4 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 25 + lvl*5;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (damage > 0) {
			float bleed = damage * 0.2f * Math.max(1f, Enchantment.genericProcChanceMultiplier(attacker));
			Buff.affect(defender, Bleeding.class).set(bleed, getClass());
		}
		return super.proc(attacker, defender, damage);
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target) {
		return 1;
	}

	//serrated cut: a target that already bleeds is blinded, paralysed, crippled and slowed
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		if (target == null) return;
		Char enemy = Actor.findChar(target);
		if (enemy == null || enemy == hero || hero.isCharmedBy(enemy) || !Dungeon.level.heroFOV[target]
				|| enemy.alignment == hero.alignment || enemy.isInvulnerable(getClass())) {
			GLog.w(Messages.get(this, "ability_no_target"));
			return;
		}
		if (enemy.buff(Bleeding.class) == null) {
			GLog.w(Messages.get(this, "ability_no_bleed"));
			return;
		}
		beforeAbilityUsed(hero, enemy);
		float duration = 5 + buffedLvl();
		Buff.affect(enemy, Blindness.class, duration);
		Buff.affect(enemy, Paralysis.class, duration);
		Buff.affect(enemy, Cripple.class, duration);
		Buff.affect(enemy, Slow.class, duration);
		if (enemy.sprite != null) enemy.sprite.flash();
		hero.sprite.operate(hero.pos);
		GLog.p(Messages.get(this, "ability_used"));
		hero.spendAndNext(Actor.TICK);
		afterAbilityUsed(hero);
	}

	@Override
	public String abilityInfo() {
		return Messages.get(this, "ability_desc", 5 + (levelKnown ? buffedLvl() : 0));
	}
}
