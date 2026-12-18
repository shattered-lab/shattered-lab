/*
 * Shattered Lab, content pack "Magic Ling: weapons II".
 * DoorPlank: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), folder spdtomlpd. Tier 5; adds armor and a bonus blow based on the wielder's health, with an execution ability.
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
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.utils.Callback;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;

public class DoorPlank extends PackWeapon {

	{
		image = WeaponsBSheet.DOOR_PLANK;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 1f;

		tier = 5;
	}

	@Override
	public int min(int lvl) {
		return 4 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 20 + lvl*3;
	}

	@Override
	public int defenseFactor(Char owner) {
		return 3 + 2 * buffedLvl();
	}

	@Override
	public String statsInfo() {
		return Messages.get(this, "stats_desc", isIdentified() ? 3 + 2 * buffedLvl() : 3, 10 + (isIdentified() ? buffedLvl() : 0));
	}

	//a bonus blow worth a share of the wielder's own maximum health
	@Override
	public int proc(Char attacker, Char defender, int damage) {
		int extra = Math.round((0.1f + 0.01f * buffedLvl()) * attacker.HT);
		if (extra > 0) defender.damage(extra, attacker);
		return super.proc(attacker, defender, damage);
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target) {
		return 2;
	}

	private static boolean boss(Char ch) {
		return ch.properties().contains(Char.Property.BOSS) || ch.properties().contains(Char.Property.MINIBOSS);
	}

	//cleave the door: a boss takes a double blow, anything else weaker than the hero in health is finished
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		final Char enemy = aim(hero, target);
		if (enemy == null) return;
		if (enemy.alignment == Char.Alignment.NEUTRAL || enemy.isInvulnerable(getClass())) {
			GLog.w(Messages.get(this, "ability_no_target"));
			return;
		}
		if (!boss(enemy) && enemy.HP >= hero.HP) {
			GLog.w(Messages.get(this, "ability_cannot_execute"));
			return;
		}
		hero.sprite.attack(enemy.pos, new Callback() {
			@Override
			public void call() {
				beforeAbilityUsed(hero, enemy);
				AttackIndicator.target(enemy);
				if (boss(enemy)) {
					if (hero.attack(enemy, 2f, 0f, Char.INFINITE_ACCURACY) && !enemy.isAlive()) onAbilityKill(hero, enemy);
				} else if (enemy.isAlive()) {
					enemy.damage(enemy.HP, hero);
					if (enemy.sprite != null) enemy.sprite.showStatus(CharSprite.NEGATIVE, Messages.get(DoorPlank.class, "executed"));
					if (!enemy.isAlive()) onAbilityKill(hero, enemy);
				}
				Invisibility.dispel();
				hero.spendAndNext(hero.attackDelay());
				afterAbilityUsed(hero);
			}
		});
	}
}
