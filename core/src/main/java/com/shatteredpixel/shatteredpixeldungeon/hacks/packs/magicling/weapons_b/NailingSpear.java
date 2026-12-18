/*
 * Shattered Lab, content pack "Magic Ling: weapons II".
 * NailingSpear: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), folder spdtomlpd. Tier 5, reach 2; hits near a wall hurt more.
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
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;

public class NailingSpear extends PackWeapon {

	{
		image = WeaponsBSheet.NAILING_SPEAR;
		hitSound = Assets.Sounds.HIT_STAB;
		hitSoundPitch = 1f;

		tier = 5;
		RCH = 2;
	}

	@Override
	public int min(int lvl) {
		return 4 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 30 + lvl*4;
	}

	//+30% when a wall is within a tile of the target
	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (nearWall(defender)) damage = Math.round(damage * 1.3f);
		return super.proc(attacker, defender, damage);
	}

	private boolean nearWall(Char defender) {
		for (int i : PathFinder.NEIGHBOURS9) {
			int pos = defender.pos + i;
			if (Dungeon.level.insideMap(pos)) {
				int terrain = Dungeon.level.map[pos];
				if (terrain == Terrain.WALL || terrain == Terrain.WALL_DECO) return true;
			}
		}
		return false;
	}

	private transient int aimReachBonus = 0;

	@Override
	public int reachFactor(Char owner) {
		return super.reachFactor(owner) + aimReachBonus;
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target) {
		return 2;
	}

	//stud-driving: the aim reaches one tile farther, and the target is struck twice, the second time by the
	//off-hand weapon if there is one
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		aimReachBonus = 1;
		final Char enemy;
		try {
			enemy = aim(hero, target);
		} finally {
			aimReachBonus = 0;
		}
		if (enemy == null) return;
		hero.sprite.attack(enemy.pos, new Callback() {
			@Override
			public void call() {
				beforeAbilityUsed(hero, enemy);
				AttackIndicator.target(enemy);
				hero.attack(enemy, 1f, 0f, Char.INFINITE_ACCURACY);
				if (enemy.isAlive()) {
					com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon off = hero.belongings.secondWep();
					if (off != null) {
						hero.belongings.abilityWeapon = off;
						hero.attack(enemy, 1f, 0f, Char.INFINITE_ACCURACY);
						hero.belongings.abilityWeapon = NailingSpear.this;
					} else {
						hero.attack(enemy, 1f, 0f, Char.INFINITE_ACCURACY);
					}
				}
				if (!enemy.isAlive()) onAbilityKill(hero, enemy);
				Invisibility.dispel();
				hero.spendAndNext(hero.attackDelay());
				afterAbilityUsed(hero);
			}
		});
	}
}
