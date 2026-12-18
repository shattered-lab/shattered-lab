/*
 * Shattered Lab, content pack "Warped: SPS guns".
 * ShootGun: from Warped Pixel Dungeon (GabriWar, GPLv3), ported there from SPS-PD (hmdzl001).
 * A shotgun of strange technology. VOLLEY fires the whole magazine at once: the last round is a blast that
 * can't miss, hits everyone around the target, and tears off part of the health the target has lost.
 * The rounds before it are only the show, as in Warped (whose staggered volley is fired here all at once).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.guns;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.Gun;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class ShootGun extends SpsGun {

	public static final String AC_VOLLEY = "VOLLEY";

	{
		image = WarpedGunSheet.SHOOT_GUN;
		max_round = 3;
	}

	//SPS stats: 5-10, +3/+5 per upgrade
	@Override
	public int bulletMin(int lvl) {
		return 5 + 3 * lvl + sharpshooting();
	}

	@Override
	protected int baseBulletMax(int lvl) {
		return 10 + 5 * lvl;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		knockBack(attacker, defender);
		return super.proc(attacker, defender, damage);
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (isEquipped(hero)) {
			actions.add(actions.indexOf(AC_SHOOT) + 1, AC_VOLLEY);
		}
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (!action.equals(AC_VOLLEY)) {
			return;
		}
		if (!isEquipped(hero)) {
			usesTargeting = false;
			GLog.w(Messages.get(Gun.class, "not_equipped"));
		} else if (round <= 0) {
			execute(hero, AC_RELOAD);
		} else {
			usesTargeting = true;
			curUser = hero;
			curItem = this;
			GameScene.selectCell(volleyShooter);
		}
	}

	@Override
	public Bullet knockBullet() {
		return new ShotAmmo();
	}

	public class ShotAmmo extends VulnerableShot {

		{
			image = WarpedGunSheet.SHOOT_GUN_AMMO;
		}

		@Override
		public void cast(Hero user, int dst) {
			fired(user);
			super.cast(user, dst);
		}

		//the report, the smoke and the kick of a shot
		protected void fired(Hero user) {
			SpatialSound.play(Assets.Sounds.BLAST, user, 0.6f, 1.5f);
			if (user.sprite != null) user.sprite.centerEmitter().burst(SmokeParticle.FACTORY, 5);
			PixelScene.shake(1f, 0.15f);
		}
	}

	public class EndShotAmmo extends ShotAmmo {

		//SPS gave this shot 1000 accuracy: it can't miss
		@Override
		public float accuracyFactor(Char owner, Char target) {
			return Float.POSITIVE_INFINITY;
		}

		@Override
		public int proc(Char attacker, Char defender, int damage) {
			//a blast at every char around the target
			for (int n : PathFinder.NEIGHBOURS8) {
				Char ch = Actor.findChar(defender.pos + n);
				if (ch != null && ch != attacker && ch.isAlive()) {
					int dmg = Math.max(Random.NormalIntRange(min(), max()) - Random.IntRange(0, 1), 0);
					Buff.prolong(ch, Vulnerable.class, 5f);
					ch.damage(dmg, this);
				}
			}
			//and the target loses part of the health it has already lost: up to a third of its total (a sixth for bosses)
			boolean boss = defender.properties().contains(Char.Property.BOSS)
					|| defender.properties().contains(Char.Property.MINIBOSS);
			int burst = Math.min(defender.HT - defender.HP, defender.HT / (boss ? 6 : 3));
			if (burst > 0) defender.damage(burst, this);
			return super.proc(attacker, defender, damage);
		}

		//the whole magazine goes at once
		@Override
		public void onShoot() {
			super.onShoot();
			round(0);
		}

		@Override
		protected void fired(Hero user) {
			SpatialSound.play(Assets.Sounds.BLAST, user, 1f, 1.1f);
			if (user.sprite != null) user.sprite.centerEmitter().burst(SmokeParticle.FACTORY, 12);
			PixelScene.shake(3f, 0.3f);
		}

		@Override
		protected void onThrow(int cell) {
			CellEmitter.center(cell).burst(BlastParticle.FACTORY, 12);
			super.onThrow(cell);
		}
	}

	//every round but the last flies at the target and the enemies around it, for show; the last is the blast
	private void volley(Hero hero, int target) {
		EndShotAmmo last = new EndShotAmmo();
		int landing = last.throwPos(hero, target);
		ArrayList<Integer> marks = new ArrayList<>();
		Char aimed = Actor.findChar(landing);
		if (aimed != null) {
			marks.add(aimed.pos);
			for (int n : PathFinder.NEIGHBOURS8) {
				Char ch = Actor.findChar(aimed.pos + n);
				if (ch != null && ch != hero && ch.isAlive()) marks.add(ch.pos);
			}
		} else {
			marks.add(landing);
		}
		if (hero.sprite != null && hero.sprite.parent != null) {
			for (int i = 0; i < round - 1; i++) {
				((MissileSprite) hero.sprite.parent.recycle(MissileSprite.class)).reset(
						hero.sprite, marks.get((i + 1) % marks.size()), knockBullet(), null);
			}
		}
		last.cast(hero, target);
	}

	private final CellSelector.Listener volleyShooter = new CellSelector.Listener() {
		@Override
		public void onSelect(Integer target) {
			if (target != null && target != curUser.pos) {
				volley(curUser, target);
			}
		}

		@Override
		public String prompt() {
			return Messages.get(SpiritBow.class, "prompt");
		}
	};
}
