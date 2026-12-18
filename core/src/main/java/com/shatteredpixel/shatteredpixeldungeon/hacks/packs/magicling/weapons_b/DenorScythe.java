/*
 * Shattered Lab, content pack "Magic Ling: weapons II".
 * DenorScythe: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), folder spdtomlpd. Tier 4; sweeps every enemy in reach when three or more stand there.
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

import java.util.ArrayList;
import java.util.HashSet;

public class DenorScythe extends PackWeapon {

	public static final int EXTRA_REACH = 1;

	{
		image = WeaponsBSheet.DENOR_SCYTHE;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 0.9f;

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
	public int STRReq(int lvl) {
		return super.STRReq(lvl) + 1;
	}

	@Override
	public int reachFactor(Char owner) {
		int reach = super.reachFactor(owner);
		if (owner != null && owner.buff(ExtendedReach.class) != null) reach += EXTRA_REACH;
		return reach;
	}

	@Override
	public String targetingPrompt() {
		return null;
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target) {
		return 1;
	}

	//blade dance: longer reach for a while, and it costs no turn
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		beforeAbilityUsed(hero, null);
		Buff.affect(hero, ExtendedReach.class, 10f + buffedLvl() * 2);
		hero.sprite.operate(hero.pos);
		hero.spendAndNext(0f);
		afterAbilityUsed(hero);
	}

	@Override
	public String abilityInfo() {
		return Messages.get(this, "ability_desc", 10 + 2 * (levelKnown ? buffedLvl() : 0));
	}

	//targets already struck by the current sweep, so that sweeping blows do not recurse
	private transient HashSet<Integer> swept = new HashSet<>();

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (swept == null) swept = new HashSet<>();
		if (!swept.contains(defender.id())) {
			ArrayList<Char> enemies = enemiesInReach(attacker);
			if (enemies.size() >= 3) {
				swept.add(defender.id());
				try {
					for (Char enemy : enemies) {
						if (!swept.contains(enemy.id()) && enemy.isAlive()) {
							swept.add(enemy.id());
							attacker.attack(enemy, 1f, 0f, Char.INFINITE_ACCURACY);
						}
					}
				} finally {
					swept.clear();
				}
			}
		}
		return super.proc(attacker, defender, damage);
	}

	@Override
	protected float speedMultiplier(Char owner) {
		float multi = super.speedMultiplier(owner);
		if (owner != null && enemiesInReach(owner).size() >= 3) multi += 0.66f;
		return multi;
	}

	private ArrayList<Char> enemiesInReach(Char attacker) {
		int radius = reachFactor(attacker);
		ArrayList<Char> list = new ArrayList<>();
		for (Char ch : Actor.chars()) {
			if (ch.alignment == Char.Alignment.ENEMY && ch != attacker && ch.isAlive()
					&& !attacker.isCharmedBy(ch)
					&& Dungeon.level.heroFOV[ch.pos]
					&& Dungeon.level.distance(attacker.pos, ch.pos) <= radius) {
				list.add(ch);
			}
		}
		return list;
	}

	public static class ExtendedReach extends FlavourBuff {

		{
			type = buffType.POSITIVE;
		}

		@Override
		public int icon() {
			return BuffIndicator.COMBO;
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", dispTurns(), EXTRA_REACH);
		}
	}
}
