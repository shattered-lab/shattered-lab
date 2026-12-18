/*
 * Shattered Lab, content pack "Magic Ling: weapons II".
 * MorningStar: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), folder spdtomlpd. Tier 4; its hits cycle through weakness, vulnerability, blindness and paralysis.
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

import java.util.ArrayList;

public class MorningStar extends PackWeapon {

	{
		image = WeaponsBSheet.MORNING_STAR;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 1f;

		tier = 4;
	}

	@Override
	public int min(int lvl) {
		return 4 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 20 + lvl*5;
	}

	public int theDuration() {
		return (int) (2 + 0.3f * (isIdentified() ? buffedLvl() : 0));
	}

	private transient int nowBuff = 0;

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		inflict(defender, nowBuff);
		nowBuff++;
		return super.proc(attacker, defender, damage);
	}

	private void inflict(Char defender, int which) {
		switch (which % 4) {
			case 0: Buff.affect(defender, Weakness.class, theDuration()); break;
			case 1: Buff.affect(defender, Vulnerable.class, theDuration()); break;
			case 2: Buff.affect(defender, Blindness.class, theDuration()); break;
			default: Buff.affect(defender, Paralysis.class, theDuration());
		}
	}

	@Override
	public String statsInfo() {
		return Messages.get(this, "stats_desc", theDuration());
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target) {
		return 2;
	}

	//heavens' stars: all four afflictions at once, every negative effect on the target is lengthened,
	//and the blow grows 5% for each of them
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		strike(hero, target, (h, enemy) -> {
			for (int i = 0; i < 4; i++) inflict(enemy, i);
			if (h.attack(enemy, multiplier(enemy), 0f, Char.INFINITE_ACCURACY)) {
				Wound.hit(enemy);
				if (!enemy.isAlive()) onAbilityKill(h, enemy);
			}
		});
	}

	private float multiplier(Char defender) {
		float multiplier = 1f;
		ArrayList<Buff> bad = new ArrayList<>();
		for (Buff b : defender.buffs()) {
			if (b.type == Buff.buffType.NEGATIVE) bad.add(b);
		}
		for (Buff b : bad) {
			multiplier += 0.05f;
			if (b instanceof FlavourBuff) {
				Buff.affect(defender, ((FlavourBuff) b).getClass(), 3f);
			}
		}
		return multiplier;
	}
}
