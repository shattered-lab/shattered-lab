/*
 * Shattered Lab, content pack "Re-ARranged: Archer".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The sharpshooter's burst: while the button is there, he can fire 3 shots in quick succession from a bow
 * or a firearm at one cell, or at random enemies in sight when he taps himself. Killing an enemy brings
 * the button back at once; without a kill it returns after the cooldown (9 shots, fewer with focus shot).
 * Differences from the fork: bows take arrows from the backpack; the burst flags the fork kept on its
 * bullets (more accuracy, execution) are kept here in a list of the shots in flight, so the firearms
 * pack needs no change.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.archer;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.DeathMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Brute;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.Gun;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.tweeners.Tweener;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;

public class SharpShooterBuff extends Buff implements ActionIndicator.Action {

	{
		type = buffType.NEUTRAL;
		revivePersists = true;
	}

	//the shots of a burst that are in the air (not saved: a burst is over before the game can be saved)
	private static final HashSet<Object> BURST = new HashSet<>();

	public static boolean isBurst(Object shot) {
		return BURST.contains(shot);
	}

	@Override
	public boolean attachTo(Char target) {
		if (!(target instanceof Hero)) return false;

		ActionIndicator.setAction(this);
		return super.attachTo(target);
	}

	@Override
	public void detach() {
		ActionIndicator.clearAction(this);
		super.detach();
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);

		ActionIndicator.setAction(this);
	}

	@Override
	public String actionName() {
		return Messages.get(this, "action_name");
	}

	@Override
	public int actionIcon() {
		return ArcherClass.ICONS + ArcherSheet.ICON_SHARPSHOOTING;
	}

	@Override
	public int indicatorColor() {
		return 0x1F1F1F;
	}

	@Override
	public void doAction() {
		if (Party.of(this).belongings.weapon() == null) {
			GLog.w(Messages.get(SharpShooterBuff.class, "no_weapon"));
			return;
		}

		GameScene.selectCell(listener);
	}

	//the cell of a random enemy in sight that a shot can reach, or -1
	private static int randomDirection() {
		ArrayList<Integer> candidates = new ArrayList<>();
		for (Char ch : Actor.chars()) {
			if (ch.alignment != Char.Alignment.ENEMY) continue;
			if (!Dungeon.level.heroFOV[ch.pos]) continue;

			int cell = ch.pos;
			Ballistica aim = new Ballistica(Dungeon.hero().pos, cell, Ballistica.MAGIC_BOLT);
			if (cell == aim.collisionPos) {
				candidates.add(cell);
			}
		}
		if (candidates.isEmpty()) return -1;
		return Random.element(candidates);
	}

	//true while a shot belongs to a burst: its landing must not end the hero's turn (ArcherMissile.launch)
	public static boolean holdsTurn(Object shot) {
		return (shot instanceof BowWeapon.Arrow && ((BowWeapon.Arrow) shot).isBurst) || BURST.contains(shot);
	}

	//a shot of the burst has landed or could not be fired. The hero's turn ends only after the last one:
	//every shot used to end it on landing, so monsters acted while the other shots were still hitting them
	//(a crash when two shots land in the same frame). burst = {shots left, cast delay of a landed shot or -1}
	private static void shotDone(float[] burst, KindOfWeapon weapon) {
		if (--burst[0] > 0) return;
		if (burst[1] < 0) {
			Dungeon.hero().next();
			return;
		}
		Dungeon.hero().spendAndNext(burst[1]);
		if (weapon instanceof Gun && Dungeon.hero().hasTalent(Talent.PERFECT_SHOT)) {
			((Gun) weapon).manualReload(Dungeon.hero().pointsInTalent(Talent.PERFECT_SHOT), false);
		}
	}

	//one shot of a burst after delay seconds; direction -2 is a random enemy
	private void shoot(final KindOfWeapon weapon, float delay, final int direction, final float[] burst) {
		final boolean random = direction == -2;
		int dir = random ? randomDirection() : direction;
		if (dir == -1 || !hasAmmo(weapon)) {
			shotDone(burst, weapon);
			return;
		}
		final int dest = dir;

		Party.of(this).sprite.parent.add(new Tweener(Party.of(this).sprite.parent, delay) {
			@Override
			protected void updateValues(float progress) {
				Dungeon.hero().busy();
			}

			@Override
			protected void onComplete() {
				super.onComplete();
				if (weapon instanceof BowWeapon) {
					final BowWeapon.Arrow arrow = ((BowWeapon) weapon).knockArrow();
					arrow.isBurst = true;
					arrow.cast(Dungeon.hero(), dest, true, 0, new Callback() {
						@Override
						public void call() {
							burst[1] = arrow.castDelay(Dungeon.hero(), dest);
							shotDone(burst, weapon);
						}
					});
					arrow.throwSound();
				} else {
					final Gun gun = (Gun) weapon;
					final Gun.Bullet bullet = gun.knockBullet();
					BURST.add(bullet);
					ArcherMissile.launch(bullet, Dungeon.hero(), dest, false, 0, new Callback() {
						@Override
						public void call() {
							BURST.remove(bullet);
							burst[1] = bullet.castDelay(Dungeon.hero(), dest);
							shotDone(burst, weapon);
						}
					});
					bullet.throwSound();
				}
				Dungeon.hero().sprite.zap(dest);
			}
		});
	}

	private static boolean hasAmmo(KindOfWeapon weapon) {
		if (weapon instanceof Gun) return ((Gun) weapon).round() > 0;
		return ArrowItem.count(Dungeon.hero()) > 0;
	}

	CellSelector.Listener listener = new CellSelector.Listener() {
		@Override
		public void onSelect(Integer cell) {
			if (cell == null) return;

			KindOfWeapon weapon = Dungeon.hero().belongings.weapon();
			if (weapon == null) {
				return;
			}

			int shots = 3;
			float delay = 0.2f;

			if (weapon instanceof Gun) {
				shots = Math.min(shots, ((Gun) weapon).round());
				if (shots <= 0) {
					GLog.w(Messages.get(SharpShooterBuff.class, "no_bullet"));
					return;
				}
			} else if (weapon instanceof BowWeapon) {
				shots = Math.min(shots, ArrowItem.count(Dungeon.hero()));
				if (shots <= 0) {
					GLog.w(Messages.get(SharpShooterBuff.class, "no_arrow"));
					return;
				}
			} else {
				GLog.w(Messages.get(SharpShooterBuff.class, "no_weapon"));
				return;
			}

			float[] burst = {shots, -1f};
			for (int i = 0; i < shots; i++) {
				shoot(weapon, i * delay, cell == Dungeon.hero().pos ? -2 : cell, burst);
			}

			Buff.affect(target, SharpShootingCoolDown.class);
			detach();
		}

		@Override
		public String prompt() {
			return Messages.get(SpiritBow.class, "prompt");
		}
	};

	//a kill brings the button back at once
	public static void kill() {
		if (Dungeon.hero() != null && Dungeon.hero().buff(SharpShooterBuff.SharpShootingCoolDown.class) != null) {
			Dungeon.hero().buff(SharpShooterBuff.SharpShootingCoolDown.class).kill();
		}
	}

	//ranged lethality: an enemy a burst shot leaves with few hit points dies
	public static void rangedLethal(Char enemy, boolean isBurst, Weapon wep) {
		Hero hero = Dungeon.hero();
		if (enemy != null && isBurst && hero.hasTalent(Talent.RANGED_LETHALITY)
				&& enemy.isAlive()
				&& enemy.alignment == Char.Alignment.ENEMY
				&& !Char.hasProp(enemy, Char.Property.BOSS)
				&& !Char.hasProp(enemy, Char.Property.MINIBOSS)
				&& (enemy.HP / (float) enemy.HT) <= 0.1f * hero.pointsInTalent(Talent.RANGED_LETHALITY)) {
			enemy.HP = 0;
			if (enemy.buff(Brute.BruteRage.class) != null) {
				enemy.buff(Brute.BruteRage.class).detach();
			}
			if (!enemy.isAlive()) {
				SharpShooterBuff.kill();
				enemy.die(wep);
			} else {
				//helps with triggering any on-damage effects that need to activate
				enemy.damage(-1, wep);
				DeathMark.processFearTheReaper(enemy);
			}
			if (enemy.sprite != null) {
				enemy.sprite.showStatus(CharSprite.NEGATIVE, Messages.get(SharpShooterBuff.class, "executed"));
			}
		}
	}

	//channeling: a missile hit sometimes adds a bolt of lightning
	public static void channel(Char attacker, Char defender, int damage) {
		if (attacker instanceof Hero
				&& ((Hero) attacker).hasTalent(Talent.CHANNELING)
				&& Random.Float() < 0.1f * ((Hero) attacker).pointsInTalent(Talent.CHANNELING)
				&& !defender.isImmune(Electricity.class)) {
			defender.damage(Hero.heroDamageIntRange(Math.round(damage * 0.2f), Math.round(damage * 0.6f)), new Electricity());
			if (!defender.isAlive()) {
				SharpShooterBuff.kill();
			}
			ArrowPotions.thunderEffect(defender);
		}
	}

	//burst shots at range of a firearm: the extra accuracy of bullseye, which a bow gets in its own arrow
	public static float bulletAccuracy(Hero hero, KindOfWeapon wep, float accuracy) {
		if (wep instanceof Gun.Bullet && isBurst(wep) && hero.hasTalent(Talent.BULLSEYE)) {
			switch (hero.pointsInTalent(Talent.BULLSEYE)) {
				case 3:
					return Float.POSITIVE_INFINITY;
				case 2:
					return accuracy * 5;
				default:
					return accuracy * 2;
			}
		}
		return accuracy;
	}

	//burst shots of a firearm: ranged lethality after the shot (the fork did it in the bullet)
	public static void afterBurstShot(Hero hero, Char enemy, int dmg, KindOfWeapon wep) {
		if (wep instanceof Gun.Bullet && isBurst(wep)) {
			rangedLethal(enemy, true, (Weapon) wep);
		}
	}

	public static class SharpShootingCoolDown extends Buff {

		{
			type = buffType.NEUTRAL;
		}

		int shoot = 0;

		private static final String SHOOT = "shoot";

		private int maxShoot() {
			return 9 - 2 * Party.of(this).pointsInTalent(Talent.FOCUS_SHOT);
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);

			bundle.put(SHOOT, shoot);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);

			shoot = bundle.getInt(SHOOT);
		}

		@Override
		public int icon() {
			return BuffIndicator.TIME;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0x1F1F1F);
		}

		@Override
		public float iconFadePercent() {
			if (!Party.of(this).hasTalent(Talent.FOCUS_SHOT)) return super.iconFadePercent();

			int max = maxShoot();
			return Math.max(0, (max - shoot) / (float) max);
		}

		@Override
		public String iconTextDisplay() {
			if (!Party.of(this).hasTalent(Talent.FOCUS_SHOT)) return super.iconTextDisplay();

			return Integer.toString(maxShoot() - shoot);
		}

		@Override
		public String desc() {
			if (!Party.of(this).hasTalent(Talent.FOCUS_SHOT)) return super.desc();

			return Messages.get(this, "alt_desc", maxShoot() - shoot);
		}

		public void kill() {
			Buff.affect(target, SharpShooterBuff.class);
			detach();
		}

		public void hit() {
			if (!Party.of(this).hasTalent(Talent.FOCUS_SHOT)) return;

			shoot++;
			if (shoot >= 9 - 2 * Party.of(this).pointsInTalent(Talent.FOCUS_SHOT)) {
				kill();
			}
		}

		//a missile of the hero hit
		public static void missileHit(Char attacker) {
			if (Party.isHero(attacker)
					&& attacker.buff(SharpShooterBuff.SharpShootingCoolDown.class) != null
					&& ((Hero) attacker).hasTalent(Talent.FOCUS_SHOT)) {
				attacker.buff(SharpShooterBuff.SharpShootingCoolDown.class).hit();
			}
		}
	}
}
