/*
 * Shattered Lab, content pack "Magic Ling: weapons II".
 * ClearSword: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), folder legend. A legendary tier 5 blade (library only); the fork's coin shop value is dropped.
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
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;

import java.util.ArrayList;

public class ClearSword extends PackWeapon {

	{
		image = WeaponsBSheet.CLEAR_SWORD;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 0.9f;

		tier = 5;
		ACC = 0.9f;
		DLY = 1.2f;
	}

	@Override
	public int min(int lvl) {
		return 5 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 40 + lvl*7;
	}

	private static float healthBonus(Char hero) {
		float life = hero.HP / (float) hero.HT;
		if (life <= 0.34f) return 0f;
		return Math.min(0.33f, (life - 0.34f) / 0.66f * 0.33f);
	}

	private transient boolean sweeping = false;

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (attacker instanceof Hero) {
			if (Random.Int(100) < 15 + 2 * buffedLvl()) {
				Buff.affect(defender, Bleeding.class).set(damage * 0.1f, getClass());
			}
			damage += Math.round(damage * healthBonus(attacker));
			//the blade carries on to the other enemies in reach, at 75%
			if (!sweeping && damage > 0) {
				sweeping = true;
				try {
					int reach = reachFactor(attacker);
					for (Char ch : enemiesNear((Hero) attacker, reach)) {
						if (ch != defender && ch.isAlive()) attacker.attack(ch, 0.75f, 0f, 1f);
					}
				} finally {
					sweeping = false;
				}
			}
		}
		return super.proc(attacker, defender, damage);
	}

	@Override
	public String statsInfo() {
		int life = Dungeon.hero() == null ? 100 : Math.round(Dungeon.hero().HP * 100f / Dungeon.hero().HT);
		int bonus = Dungeon.hero() == null ? 0 : Math.round(healthBonus(Dungeon.hero()) * 100f);
		return Messages.get(this, "xdesc", 15 + 2 * (isIdentified() ? buffedLvl() : 0), life, bonus);
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target) {
		return 3;
	}

	//soul harvest: 125% weapon damage as magic to every enemy within 3 tiles of the target, which are also
	//made vulnerable and weak for 9 turns
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		final Char focus = aim(hero, target);
		if (focus == null) return;
		final int magicDamage = (int) (1.25f * Random.NormalIntRange(min(), max()));
		final ArrayList<Char> targets = new ArrayList<>();
		for (Char ch : Actor.chars()) {
			if (ch.alignment == Char.Alignment.ENEMY && ch.isAlive() && !hero.isCharmedBy(ch)
					&& Dungeon.level.heroFOV[ch.pos] && Dungeon.level.distance(focus.pos, ch.pos) <= 3) {
				targets.add(ch);
			}
		}
		hero.sprite.zap(focus.pos);
		MagicMissile.boltFromChar(hero.sprite.parent, MagicMissile.BLOOD_CONE, hero.sprite, focus.pos, new Callback() {
			@Override
			public void call() {
				beforeAbilityUsed(hero, focus);
				Sample.INSTANCE.play(Assets.Sounds.HIT_MAGIC);
				for (Char ch : targets) {
					if (!ch.isAlive()) continue;
					ch.damage(magicDamage, ClearSword.this);
					Buff.prolong(ch, Vulnerable.class, 9f);
					Buff.prolong(ch, Weakness.class, 9f);
					if (ch.sprite != null) ch.sprite.showStatus(CharSprite.NEGATIVE, Integer.toString(magicDamage));
				}
				hero.spendAndNext(hero.attackDelay());
				afterAbilityUsed(hero);
			}
		});
	}
}
