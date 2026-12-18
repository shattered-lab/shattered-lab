/*
 * Shattered Lab, content pack "Magic Ling: weapons II".
 * TwoStick: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), folder fiveend. Tier 2, fast; other attack speed bonuses count double for it.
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
import com.shatteredpixel.shatteredpixeldungeon.effects.Wound;

public class TwoStick extends PackWeapon {

	{
		image = WeaponsBSheet.TWO_STICK;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 1.2f;

		tier = 2;
		DLY = 0.8f;
	}

	@Override
	public int min(int lvl) {
		return 2 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 10 + lvl*2;
	}

	//every bonus or penalty to attack speed from elsewhere (Ring of Furor, Sword Dance) is doubled
	@Override
	protected float speedMultiplier(Char owner) {
		float multi = super.speedMultiplier(owner);
		return 1f + (multi - 1f) * 2f;
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target) {
		return 2;
	}

	//a smash that cannot miss and leaves a surviving target paralysed
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		strike(hero, target, (h, enemy) -> {
			if (h.attack(enemy, 1f, 0f, Char.INFINITE_ACCURACY)) Wound.hit(enemy);
			if (enemy.isAlive()) {
				Buff.affect(enemy, Paralysis.class, 4 + buffedLvl());
			} else {
				onAbilityKill(h, enemy);
			}
		});
	}

	@Override
	public String abilityInfo() {
		return Messages.get(this, "ability_desc", 4 + (levelKnown ? buffedLvl() : 0));
	}
}
