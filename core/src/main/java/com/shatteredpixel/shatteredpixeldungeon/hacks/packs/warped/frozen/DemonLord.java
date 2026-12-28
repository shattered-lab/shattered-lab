/*
 * Shattered Lab, content pack "Warped: Frozen Caves".
 * DemonLord: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon by Evan
 * Debenham), which reworked the Unleashed Pixel Dungeon (FthrNature) boss into a set piece. Like Goo it
 * telegraphs its big move: it draws in a breath, the cone it will cover is marked for three turns, then it
 * exhales a freezing blast. Below half health two ice demons claw out of the floor beside it and it
 * breathes more often.
 *
 * Changes from the fork, for 4.0.2 and a hero arriving with Halls strength: health 300 -> 450 (600 with
 * the "badder bosses" challenge), defense 35 -> 28, accuracy 45 -> 40, armor 0-16 -> 0-14; damage 18-36 and
 * the breath (20-40 plus chill) as in the fork. It seals only its own hall, so it can be summoned anywhere.
 * Its minions are the "Warped: monsters I" ice demons while that pack is on, ice guardians otherwise. Its
 * reward is a random artifact (a ring when none are left) in place of the fork's climate crystal, which
 * needs Warped's climate system; the way out opens when it dies (no worn key).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.frozen;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a.IceDemon;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class DemonLord extends Mob {

	{
		spriteClass = FrozenSprites.DemonLordSprite.class;

		HP = HT = Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 600 : 450;
		defenseSkill = 28;

		EXP = 30;
		maxLvl = 34;

		properties.add(Property.BOSS);
		properties.add(Property.DEMONIC);
		properties.add(Property.ICY);

		resistances.add(Burning.class);

		immunities.add(Sleep.class);
		immunities.add(Terror.class);
		immunities.add(Vertigo.class);
	}

	public static final int BREATH_RANGE = 4;
	private static final float BREATH_ARC = 70f;
	//turns of warning between drawing in the breath and letting it go
	private static final int BREATH_CHARGE = 3;

	//the cell the breath is aimed at while it is drawn in, -1 when not
	private int breathCell = -1;
	private int breathCooldown = 3;
	//turns left before the drawn-in breath is released
	private int breathTurns = 0;

	public boolean enraged() {
		return HP * 2 <= HT;
	}

	public boolean breathing() {
		return breathCell != -1;
	}

	//only its own hall is sealed by the fight
	private static boolean inHall() {
		return Dungeon.level instanceof FrozenBossLevel;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(18, 36);
	}

	@Override
	public int attackSkill(Char target) {
		return 40;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 14);
	}

	@Override
	public int attackProc(Char enemy, int damage) {
		damage = super.attackProc(enemy, damage);
		if (enemy instanceof Hero && Random.Int(3) == 0) {
			Buff.prolong(enemy, Chill.class, 4f);
		}
		return damage;
	}

	@Override
	protected boolean act() {
		if (state != SLEEPING && inHall()) {
			Dungeon.level.seal();
		}

		if (paralysed <= 0) {
			if (breathCell != -1) {
				if (--breathTurns > 0) {
					holdBreath();
				} else {
					breathe();
				}
				return true;
			}
			if (breathCooldown > 0) {
				breathCooldown--;
			} else if (state == HUNTING && enemy != null && enemy.isAlive()
					&& fieldOfView != null && enemy.pos < fieldOfView.length && fieldOfView[enemy.pos]
					&& Dungeon.level.distance(pos, enemy.pos) <= BREATH_RANGE
					&& Random.Int(enraged() ? 2 : 3) == 0) {
				inhale(enemy.pos);
				return true;
			}
		}

		return super.act();
	}

	private ConeAOE cone() {
		Ballistica aim = new Ballistica(pos, breathCell, Ballistica.STOP_SOLID | Ballistica.IGNORE_SOFT_SOLID);
		return new ConeAOE(aim, BREATH_RANGE, BREATH_ARC,
				Ballistica.STOP_SOLID | Ballistica.STOP_TARGET | Ballistica.IGNORE_SOFT_SOLID);
	}

	//three turns of warning: the whole cone is marked and frosts over, so there is time to get out
	private void inhale(int target) {
		breathCell = target;
		breathTurns = BREATH_CHARGE;
		if (sprite instanceof FrozenSprites.DemonLordSprite) {
			((FrozenSprites.DemonLordSprite) sprite).inhale(cone().cells, breathTurns);
		}
		if (Dungeon.level.heroFOV[pos]) {
			sprite.showStatus(CharSprite.WARNING, Messages.get(this, "!!!"));
			GLog.n(Messages.get(this, "inhale"));
		}
		spend(TICK);
	}

	//still drawing in: the marks stay up and the count runs down over its head
	private void holdBreath() {
		if (sprite instanceof FrozenSprites.DemonLordSprite) {
			((FrozenSprites.DemonLordSprite) sprite).holdBreath(cone().cells, breathTurns);
		}
		if (Dungeon.level.heroFOV[pos]) {
			sprite.showStatus(CharSprite.WARNING, Integer.toString(breathTurns));
		}
		spend(TICK);
	}

	private void breathe() {
		ConeAOE cone = cone();
		breathCell = -1;
		breathCooldown = enraged() ? 3 : 5;

		if (sprite instanceof FrozenSprites.DemonLordSprite) {
			((FrozenSprites.DemonLordSprite) sprite).breathe(cone.cells);
		}
		SpatialSound.play(Assets.Sounds.BLAST, pos, 1f, 0.6f);
		SpatialSound.play(Assets.Sounds.SHATTER, pos, 1f, 0.7f);
		if (Dungeon.level.heroFOV[pos]) {
			PixelScene.shake(5, 0.6f);
			GameScene.flash(0x3A6EA8);
		}

		for (int cell : cone.cells) {
			Char ch = Actor.findChar(cell);
			if (ch == null || ch == this || ch.alignment == alignment) continue;
			ch.damage(Random.NormalIntRange(20, 40), this);
			if (ch.isAlive()) {
				Buff.prolong(ch, Chill.class, enraged() ? 8f : 5f);
			} else if (Party.isHero(ch)) {
				Badges.validateDeathFromEnemyMagic();
				Dungeon.fail(this);
				GLog.n(Messages.get(this, "breath_kill"));
			}
		}

		spend(attackDelay());
	}

	//below half health: two minions claw their way out of the floor beside it
	private void enrage() {
		BossHealthBar.bleed(true);
		yell(Messages.get(this, "rage"));
		SpatialSound.play(Assets.Sounds.CHALLENGE, pos);
		breathCooldown = 0;

		boolean demons = FrozenBranch.packOn("warped_mobs_a");
		int summoned = 0;
		for (int n : PathFinder.NEIGHBOURS8) {
			if (summoned >= 2) break;
			int cell = pos + n;
			if (!Dungeon.level.passable[cell] || Dungeon.level.solid[cell] || Actor.findChar(cell) != null) continue;
			Mob minion = demons ? new IceDemon() : new IceGuardian();
			minion.pos = cell;
			minion.state = minion.HUNTING;
			GameScene.add(minion);
			Buff.affect(minion, Minion.class);
			CellEmitter.get(cell).burst(SnowParticle.FACTORY, 12);
			summoned++;
		}
	}

	@Override
	public void damage(int dmg, Object src) {
		if (!BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss(this);
			if (inHall()) Dungeon.level.seal();
		}
		boolean wasEnraged = enraged();
		super.damage(dmg, src);
		if (isAlive() && enraged() && !wasEnraged) {
			enrage();
		}
		LockedFloor lock = Dungeon.hero() == null ? null : Dungeon.hero().buff(LockedFloor.class);
		if (lock != null && src != null && !isImmune(src.getClass()) && !isInvulnerable(src.getClass())) {
			if (Dungeon.isChallenged(Challenges.STRONGER_BOSSES)) LockedFloor.addTimeToAll(dmg);
			else LockedFloor.addTimeToAll(dmg * 1.5f);
		}
	}

	@Override
	public void die(Object cause) {
		super.die(cause);

		if (inHall()) Dungeon.level.unseal();
		GameScene.bossSlain();

		//its minions do not outlive it
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (mob.isAlive() && mob.buff(Minion.class) != null) {
				mob.die(this);
			}
		}

		if (inHall()) {
			((FrozenBossLevel) Dungeon.level).openExit();
			Dungeon.level.drop(reward(), pos).sprite.drop();
		}

		yell(Messages.get(this, "die"));
	}

	//the fork drops a climate crystal (an artifact of its climate system): here an artifact the run has
	//not had yet, or a ring when none are left
	private static Item reward() {
		Item it = Generator.randomArtifact();
		if (it == null) it = Generator.random(Generator.Category.RING);
		return it;
	}

	@Override
	public void notice() {
		super.notice();
		if (!BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss(this);
			if (inHall()) Dungeon.level.seal();
			yell(Messages.get(this, "notice"));
		}
	}

	//marks the ice demons it calls up, which die with it
	public static class Minion extends Buff {
		{
			revivePersists = true;
		}
	}

	private static final String BREATH_CELL = "breath_cell";
	private static final String BREATH_COOLDOWN = "breath_cooldown";
	private static final String BREATH_TURNS = "breath_turns";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(BREATH_CELL, breathCell);
		bundle.put(BREATH_COOLDOWN, breathCooldown);
		bundle.put(BREATH_TURNS, breathTurns);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		breathCell = bundle.contains(BREATH_CELL) ? bundle.getInt(BREATH_CELL) : -1;
		breathCooldown = bundle.getInt(BREATH_COOLDOWN);
		breathTurns = bundle.getInt(BREATH_TURNS);
		if (breathCell != -1 && breathTurns <= 0) breathTurns = 1;
		if (state != SLEEPING) BossHealthBar.assignBoss(this);
		if (enraged()) BossHealthBar.bleed(true);
	}
}
