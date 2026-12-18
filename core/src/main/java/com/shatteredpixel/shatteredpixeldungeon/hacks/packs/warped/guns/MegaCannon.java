/*
 * Shattered Lab, content pack "Warped: SPS guns".
 * MegaCannon: from Warped Pixel Dungeon (GabriWar, GPLv3), ported there from SPS-PD (hmdzl001).
 * An arm cannon that needs no bullets: worn, it gains a charge each turn (up to 3), and every blow with it
 * adds one; a shot that can't miss releases all charges in one blast. A freshly found one is cursed, so it
 * stays on the arm until the curse is lifted. Differences from Warped: blows charge it up to its maximum
 * only (Warped had no limit), it won't fire without a charge, and the blast meets armor (and the bullet
 * modifications) as every shot does.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.guns;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

public class MegaCannon extends SpsGun {

	{
		image = WarpedGunSheet.MEGA_CANNON;
		max_round = 3;
		DLY = 0.75f;

		cursed = true;
	}

	//SPS stats: 1-5 per charge, +1/+3 per upgrade
	@Override
	public int bulletMin(int lvl) {
		return 1 + lvl + sharpshooting();
	}

	@Override
	protected int baseBulletMax(int lvl) {
		return 5 + 3 * lvl;
	}

	//one blast a shot: an inscription can't double the charge
	@Override
	public int shotPerShoot() {
		return 1;
	}

	//no bullets, so no reload
	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.remove(AC_RELOAD);
		return actions;
	}

	@Override
	public int bulletUse() {
		return 0;
	}

	@Override
	public void reload(Hero hero) {
		usesTargeting = false;
		GLog.w(Messages.get(MegaCannon.class, "not_charged"));
	}

	//a blow with it charges it
	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (round < maxRound()) round(round + 1);
		return super.proc(attacker, defender, damage);
	}

	@Override
	public boolean doEquip(Hero hero) {
		if (super.doEquip(hero)) {
			Buff.affect(hero, CannonCharger.class);
			return true;
		}
		return false;
	}

	@Override
	public boolean doUnequip(Hero hero, boolean collect, boolean single) {
		if (super.doUnequip(hero, collect, single)) {
			Buff.detach(hero, CannonCharger.class);
			round(0);
			return true;
		}
		return false;
	}

	@Override
	protected String shotInfo() {
		int lvl = levelKnown ? buffedLvl() : 0;
		return Messages.get(MegaCannon.class, "charge_desc",
				augment.damageFactor(bulletMin(lvl)), augment.damageFactor(bulletMax(lvl)), round, maxRound());
	}

	@Override
	public Bullet knockBullet() {
		return new CannonShot();
	}

	public class CannonShot extends SpsShot {

		{
			image = WarpedGunSheet.MEGA_CANNON_AMMO;
		}

		//SPS gave this shot 100 accuracy: it can't miss
		@Override
		public float accuracyFactor(Char owner, Char target) {
			return Float.POSITIVE_INFINITY;
		}

		//every stored charge adds a roll of the shot's damage
		@Override
		public int damageRoll(Char owner) {
			int dmg = 0;
			for (int i = 0; i < round; i++) dmg += bulletDamage();
			return dmg;
		}

		@Override
		public void onShoot() {
			super.onShoot();
			round(0);
		}
	}

	//gains a charge each turn while the cannon is worn
	public static class CannonCharger extends Buff {

		@Override
		public boolean act() {
			if (target instanceof Hero && ((Hero) target).belongings.weapon() instanceof MegaCannon) {
				MegaCannon cannon = (MegaCannon) ((Hero) target).belongings.weapon();
				if (cannon.round() < cannon.maxRound()) {
					cannon.round(cannon.round() + 1);
				}
			} else {
				detach();
			}
			spend(TICK);
			return true;
		}
	}
}
