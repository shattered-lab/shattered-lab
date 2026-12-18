/*
 * Shattered Lab, content pack "Magic Ling: weapons II".
 * SpikedChakram: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), folder spdtomlpd. Tier 2; stronger while shielded, and its ability hurls it at a distant enemy.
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
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;

public class SpikedChakram extends PackWeapon {

	{
		image = WeaponsBSheet.SPIKED_CHAKRAM;
		hitSound = Assets.Sounds.HIT_SLASH;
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

	//while the wielder holds a shield: 1 to 3+level extra damage and the same range of armor
	@Override
	public int damageRoll(Char owner) {
		int dmg = super.damageRoll(owner);
		if (owner.shielding() > 0) dmg += Random.IntRange(1, 3 + buffedLvl());
		return dmg;
	}

	@Override
	public int defenseFactor(Char owner) {
		return owner.shielding() > 0 ? 3 + buffedLvl() : 0;
	}

	@Override
	public String statsInfo() {
		return Messages.get(this, "stats_desc", 3 + (isIdentified() ? buffedLvl() : 0));
	}

	//a thrown wheel: only at enemies 2 to 8 tiles away, hits more easily, and leaves the target bleeding
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		if (target == null) return;
		final Char enemy = Actor.findChar(target);
		if (enemy == null || enemy == hero || hero.isCharmedBy(enemy) || !Dungeon.level.heroFOV[target]
				|| enemy.alignment == hero.alignment) {
			GLog.w(Messages.get(this, "ability_no_target"));
			return;
		}
		int dist = Dungeon.level.distance(hero.pos, enemy.pos);
		if (dist <= 1) {
			GLog.w(Messages.get(this, "ability_melee_forbid"));
			return;
		}
		if (dist > 8) {
			GLog.w(Messages.get(this, "ability_range_exceed"));
			return;
		}
		beforeAbilityUsed(hero, enemy);
		AttackIndicator.target(enemy);
		MissileSprite visual = (MissileSprite) hero.sprite.parent.recycle(MissileSprite.class);
		visual.reset(hero.pos, enemy.pos, this, new Callback() {
			@Override
			public void call() {
				if (hero.attack(enemy, 1f, 0, 1.5f)) {
					int dealt = damageRoll(hero);
					if (dealt > 0 && enemy.isAlive()) {
						Buff.affect(enemy, Bleeding.class).set(Math.round(dealt * 0.5f), SpikedChakram.class);
					}
					Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
				} else {
					Splash.at(enemy.pos, 0xCC99FFFF, 1);
				}
				Invisibility.dispel();
				hero.spendAndNext(hero.attackDelay());
				afterAbilityUsed(hero);
			}
		});
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(MeleeWeapon.class, "prompt");
	}
}
