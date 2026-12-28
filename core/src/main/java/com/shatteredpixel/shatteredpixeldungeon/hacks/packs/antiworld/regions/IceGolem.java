// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.DeathMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.WornKey;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.List;

public class IceGolem extends Mob {
	public static final int GOLEM_HP = 75, CORE_HP = 25;
	private boolean mobile, defeated;
	private float shardCooldown = 2, icicleCooldown = 4;
	private int[] pending = new int[0];
	private boolean shard;

	{
		HP = HT = GOLEM_HP;
		EXP = 10;
		defenseSkill = 8;
		spriteClass = ColdSprites.Golem.class;
		properties.add(Property.BOSS);
		properties.add(Property.IMMOVABLE);
	}

	public boolean mobilePhase() { return mobile; }
	private boolean inOwnArena() { return Dungeon.level instanceof IceGolemLevel; }

	private void applyPhase() {
		baseSpeed = mobile ? 2f : 1f;
		if (mobile) properties.remove(Property.IMMOVABLE);
		else properties.add(Property.IMMOVABLE);
		if (sprite instanceof ColdSprites.Golem) ((ColdSprites.Golem) sprite).setMobile(mobile);
	}

	@Override protected boolean getCloser(int target) { return mobile && super.getCloser(target); }
	@Override protected boolean getFurther(int target) { return mobile && super.getFurther(target); }
	@Override public int damageRoll() { return mobile ? Random.NormalIntRange(2, 5) : Random.NormalIntRange(3, 7); }
	@Override public int attackSkill(Char target) { return 12; }
	@Override public int drRoll() { return super.drRoll() + Random.NormalIntRange(2, 5); }
	@Override public void notice() { super.notice(); startFight(); }

	private void startFight() {
		if (!inOwnArena() || Dungeon.hero() == null) return;
		if (!BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss(this);
			BossHealthBar.bleed(mobile);
			Dungeon.level.seal();
			yell(Messages.get(this, "notice"));
		}
	}

	@Override
	public void damage(int damage, Object source) {
		if (defeated) return;
		startFight();
		int before = HP;
		boolean wasMobile = mobile;
		super.damage(Math.max(0, Math.round(damage * .7f)), source);
		if (!mobile && HP <= 0) changePhase();
		LockedFloor lock = inOwnArena() && Dungeon.hero() != null ? Dungeon.hero().buff(LockedFloor.class) : null;
		if (lock != null && source != null && !isImmune(source.getClass()) && !isInvulnerable(source.getClass()))
			LockedFloor.addTimeToAll(Math.max(0, wasMobile == mobile ? before - HP : before) * 1.5f);
	}

	@Override
	protected void spend(float time) {
		float before = cooldown();
		super.spend(time);
		advanceCooldowns(Math.max(0, cooldown() - before));
	}

	private void advanceCooldowns(float elapsed) {
		shardCooldown = Math.max(0, shardCooldown - elapsed);
		icicleCooldown = Math.max(0, icicleCooldown - elapsed);
	}

	@Override
	protected boolean act() {
		if (paralysed > 0) {
			if (pending.length != 0) showWarnings(2f);
			return super.act();
		}
		if (pending.length != 0) {
			resolve();
			spend(TICK);
			return true;
		}
		if (state == HUNTING && Dungeon.hero() != null && Dungeon.hero().isAlive() && Dungeon.hero().invisible <= 0) {
			Ballistica ray = new Ballistica(pos, Dungeon.hero().pos, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID);
			if (ray.collisionPos == Dungeon.hero().pos && pos != Dungeon.hero().pos) {
				if (icicleCooldown <= 0) {
					ArrayList<Integer> cells = new ArrayList<>(), nearby = new ArrayList<>();
					int target = Dungeon.hero().pos;
					cells.add(target);
					for (int offset : PathFinder.NEIGHBOURS8) {
						int cell = target + offset;
						if (Dungeon.level.insideMap(cell) && !Dungeon.level.solid[cell] && cell != pos) nearby.add(cell);
					}
					int extras = Math.min(mobile ? 2 : 1, Math.max(0, nearby.size() - 1));
					for (int i = 0; i < extras; i++) cells.add(nearby.remove(Random.Int(nearby.size())));
					warn(false, cells);
					icicleCooldown = mobile ? 3 : 7;
					return true;
				}
				if (!mobile && shardCooldown <= 0 && ray.dist > 0) {
					warn(true, ray.subPath(1, ray.dist));
					shardCooldown = 5;
					return true;
				}
			}
		}
		return super.act();
	}

	private void warn(boolean isShard, List<Integer> cells) {
		shard = isShard;
		pending = cells.stream().mapToInt(i -> i).toArray();
		float delay = Math.max(1f, Party.cooldown()) + .01f;
		showWarnings(delay);
		GLog.w(Messages.get(this, shard ? "shard_warn" : "icicle_warn"));
		Party.interruptAll();
		spendConstant(delay);
		advanceCooldowns(delay);
	}

	private void showWarnings(float delay) {
		for (int p : pending) if (Dungeon.level.insideMap(p)) GameScene.targetedCell(p, delay);
	}

	private void clearWarnings() {
		synchronized (TargetedCell.cells) {
			for (int p : pending) {
				TargetedCell marker = TargetedCell.cells.get(p);
				if (marker != null) marker.time = Actor.now() - 1;
			}
		}
		pending = new int[0];
	}

	private void resolve() {
		int[] targets = pending;
		clearWarnings();
		int impact = pos;
		for (int p : targets) {
			if (!Dungeon.level.insideMap(p) || Dungeon.level.solid[p]) {
				if (shard) break;
				continue;
			}
			impact = p;
			if (Dungeon.level.heroFOV[p]) CellEmitter.center(p).burst(SnowParticle.FACTORY, shard ? 3 : 12);
			Char ch = Actor.findChar(p);
			if (ch != null && ch != this) {
				if (Party.isHero(ch) && Dungeon.branch == 0) {
					Statistics.qualifiedForBossChallengeBadge = false;
					Statistics.bossScores[0] -= 100;
				}
				ch.damage(shard ? Random.NormalIntRange(4, 8) : Random.NormalIntRange(3, 6), shard ? new IceShard() : new Icicle());
				if (Party.isHero(ch) && !ch.isAlive()) Dungeon.fail(this);
				if (shard) break;
			}
		}
		if (shard && impact != pos && sprite != null && sprite.parent != null && Dungeon.level.heroFOV[pos])
			MagicMissile.boltFromChar(sprite.parent, MagicMissile.FROST, sprite, impact, null);
	}

	public static class IceShard {}
	public static class Icicle {}

	private boolean changePhase() {
		if (mobile) return false;
		mobile = true;
		clearWarnings();
		HP = HT = CORE_HP;
		DeathMark.DeathMarkTracker mark = buff(DeathMark.DeathMarkTracker.class);
		if (mark != null) mark.detachOnDeath();
		applyPhase();
		shardCooldown = 0;
		icicleCooldown = 1;
		if (inOwnArena() && sprite != null) {
			BossHealthBar.assignBoss(this, true);
			BossHealthBar.bleed(true);
			sprite.burst(0xA9EFFF, 12);
		}
		yell(Messages.get(this, "phase_two"));
		return true;
	}

	@Override
	public void die(Object cause) {
		if (defeated || changePhase()) return;
		defeated = true;
		clearWarnings();
		super.die(cause);
		if (inOwnArena()) {
			Dungeon.level.unseal();
			if (Dungeon.hero().isAlive()) GameScene.bossSlain();
			Dungeon.level.drop(new IceShards().quantity(3), pos).sprite.drop();
			if (Dungeon.branch == 0) {
				Dungeon.level.drop(new WornKey(Dungeon.depth), pos).sprite.drop();
				Badges.validateBossSlain();
				if (Statistics.qualifiedForBossChallengeBadge) Badges.validateBossChallengeCompleted();
				Statistics.bossScores[0] += 1000;
				com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.jasg.JasgBranch.offerAfterIceGolem(com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules.on(com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.rules.AntiworldRules.HARD));
			}
		}
		yell(Messages.get(this, "defeated"));
	}

	@Override public void updateSpriteState() { super.updateSpriteState(); applyPhase(); }

	@Override
	public void storeInBundle(Bundle b) {
		super.storeInBundle(b);
		b.put("core", mobile);
		b.put("shard_cd", shardCooldown);
		b.put("icicle_cd", icicleCooldown);
		b.put("warned_shard", shard);
		b.put("warned", pending);
	}

	@Override
	public void restoreFromBundle(Bundle b) {
		super.restoreFromBundle(b);
		mobile = b.getBoolean("core");
		applyPhase();
		shardCooldown = b.getFloat("shard_cd");
		icicleCooldown = b.getFloat("icicle_cd");
		shard = b.getBoolean("warned_shard");
		pending = b.contains("warned") ? b.getIntArray("warned") : new int[0];
	}
}
