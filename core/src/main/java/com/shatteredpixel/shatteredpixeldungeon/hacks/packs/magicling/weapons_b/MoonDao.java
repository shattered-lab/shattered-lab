/*
 * Shattered Lab, content pack "Magic Ling: weapons II".
 * MoonDao: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), folder legend. A legendary tier 4 blade pair (library only).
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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;

public class MoonDao extends PackWeapon {

	{
		image = WeaponsBSheet.MOON_DAO;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1.3f;

		tier = 4;
		DLY = 0.5f;
	}

	@Override
	public int min(int lvl) {
		return 3 + lvl;
	}

	@Override
	public int max(int lvl) {
		return (int) (10 + lvl * 3.5);
	}

	//ambushing, or striking a chilled enemy, rolls from a quarter of the maximum up to the maximum
	@Override
	public int damageRoll(Char owner) {
		if (owner instanceof Hero) {
			Hero hero = (Hero) owner;
			Char enemy = hero.attackTarget();
			if (enemy instanceof Mob && (((Mob) enemy).surprisedBy(hero) || enemy.buff(Chill.class) != null)) {
				int damage = augment.damageFactor(Random.NormalIntRange(Math.round(max() * 0.25f), max()));
				int exStr = hero.STR() - STRReq();
				if (exStr > 0) damage += Hero.heroDamageIntRange(0, exStr);
				return damage;
			}
		}
		return super.damageRoll(owner);
	}

	//every blow shields the wielder (without stacking); an ambush chills the target
	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (attacker instanceof Hero) {
			Hero hero = (Hero) attacker;
			if (defender instanceof Mob && ((Mob) defender).surprisedBy(hero)) {
				Buff.affect(defender, Chill.class, 2 + buffedLvl() / 4f);
			}
			Buff.affect(attacker, Barrier.class).setShield(6 + buffedLvl());
		}
		return super.proc(attacker, defender, damage);
	}

	@Override
	public String statsInfo() {
		return Messages.get(this, "xdesc", 6 + (isIdentified() ? buffedLvl() : 0), 2 + (isIdentified() ? buffedLvl() / 4f : 0));
	}

	//only when the wielder is below 80% health: a 1.4x blow that cannot miss, and a shield of 10
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		if (hero.HP / (float) hero.HT >= 0.8f) {
			GLog.w(Messages.get(this, "ability_cant_use"));
			return;
		}
		strike(hero, target, (h, enemy) -> {
			if (h.attack(enemy, 1.4f, 0, Char.INFINITE_ACCURACY)) {
				Sample.INSTANCE.play(Assets.Sounds.HIT_SLASH);
				if (!enemy.isAlive()) onAbilityKill(h, enemy);
			}
			Buff.affect(h, Barrier.class).setShield(10);
		});
	}
}
