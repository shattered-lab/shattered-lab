/*
 * Shattered Lab, content pack "Experienced: Black Mimic".
 * BlackMimic: from Experienced Pixel Dungeon Redone (TrashboxBobylev, GPLv3),
 * based on Shattered Pixel Dungeon (Evan Debenham, GPLv3).
 *
 * The Darkened Mimic superboss. Uses DM-300's pylon supercharge structure with
 * five abilities (corrosive gas, falling rocks, Tengu bomb, DistortionTrap summon,
 * mirror clone / GoldenMimic), wire shielding, hero-matched speed and attack delay,
 * and wall tunneling while supercharged.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.mimic;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GoldenMimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Tengu;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.EarthParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.EndlessCycles;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.LloydsBeacon;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DistortionTrap;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Rect;
import com.watabou.utils.RectF;

import java.util.ArrayList;

public class BlackMimic extends Mob {

	//Fork's explicit EXP table for cycles 0..4 (cycle 5 dropped as it exceeds int)
	public static final int[] CYCLE_EXP = { 2000, 6000, 500000, 25000000, 2100000000 };

	{
		spriteClass = BlackMimicSprite.class;

		int powerLevel = Dungeon.hero() != null ? Dungeon.hero().lvl : 0;

		//Base cycle-0 HP; EndlessCycles.statMod applies the cycle multiplier on Mob.onAdd()
		HP = HT = 900 + powerLevel * 32;
		int cycle = EndlessCycles.cycleNow();
		EXP = CYCLE_EXP[Math.min(cycle, CYCLE_EXP.length - 1)];
		maxLvl = 999;
		defenseSkill = 20 + powerLevel / 3 * 2;

		properties.add(Property.BOSS);
		properties.add(Property.INORGANIC);
		properties.add(Property.DEMONIC);
		properties.add(Property.UNDEAD);
		properties.add(Property.LARGE);
	}

	@Override
	public int damageRoll() {
		int lvl = Dungeon.hero() != null ? Dungeon.hero().lvl : 0;
		return Random.NormalIntRange(lvl * 4, lvl * 32);
	}

	@Override
	public int attackSkill(Char target) {
		int lvl = Dungeon.hero() != null ? Dungeon.hero().lvl : 0;
		return 30 + Math.round(lvl * 1.25f);
	}

	@Override
	public int drRoll() {
		int lvl = Dungeon.hero() != null ? Dungeon.hero().lvl : 0;
		return super.drRoll() + Random.NormalIntRange(Math.round(lvl * 0.8f), Math.round(lvl * 2.25f));
	}

	public int pylonsActivated = 0;
	public boolean supercharged = false;
	public boolean chargeAnnounced = false;
	public boolean isCopy = false;

	private int turnsSinceLastAbility = -1;
	private int abilityCooldown = Random.NormalIntRange(MIN_COOLDOWN, MAX_COOLDOWN);

	private static final int MIN_COOLDOWN = 1;
	private static final int MAX_COOLDOWN = 6;

	private int lastAbility = 0;
	private static final int NONE = 0;
	private static final int GAS = 1;
	private static final int ROCKS = 2;
	private static final int BOMB = 3;
	private static final int SUMMON = 4;
	private static final int MIRROR = 5;

	private static final String PYLONS_ACTIVATED = "pylons_activated";
	private static final String SUPERCHARGED = "supercharged";
	private static final String CHARGE_ANNOUNCED = "charge_announced";

	private static final String TURNS_SINCE_LAST_ABILITY = "turns_since_last_ability";
	private static final String ABILITY_COOLDOWN = "ability_cooldown";

	private static final String LAST_ABILITY = "last_ability";
	private static final String COPY = "fool";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(PYLONS_ACTIVATED, pylonsActivated);
		bundle.put(SUPERCHARGED, supercharged);
		bundle.put(CHARGE_ANNOUNCED, chargeAnnounced);
		bundle.put(TURNS_SINCE_LAST_ABILITY, turnsSinceLastAbility);
		bundle.put(ABILITY_COOLDOWN, abilityCooldown);
		bundle.put(LAST_ABILITY, lastAbility);
		bundle.put(COPY, isCopy);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		pylonsActivated = bundle.getInt(PYLONS_ACTIVATED);
		supercharged = bundle.getBoolean(SUPERCHARGED);
		chargeAnnounced = bundle.getBoolean(CHARGE_ANNOUNCED);
		turnsSinceLastAbility = bundle.getInt(TURNS_SINCE_LAST_ABILITY);
		abilityCooldown = bundle.getInt(ABILITY_COOLDOWN);
		lastAbility = bundle.getInt(LAST_ABILITY);
		isCopy = bundle.getBoolean(COPY);

		if (!isCopy && turnsSinceLastAbility != -1) {
			BossHealthBar.assignBoss(this);
			if (!supercharged && pylonsActivated == 2) BossHealthBar.bleed(true);
		}
	}

	@Override
	protected boolean act() {
		GameScene.add(Blob.seed(pos, 0, FallingRocks.class));
		GameScene.add(Blob.seed(pos, 0, CorrosoGas.class));

		//ability logic only triggers if not supercharged (or if this is a copy)
		if (!supercharged || isCopy) {
			if (turnsSinceLastAbility >= 0) turnsSinceLastAbility++;

			if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()) {
				fieldOfView = new boolean[Dungeon.level.length()];
				Dungeon.level.updateFieldOfView(this, fieldOfView);
			}

			boolean canReach;
			if (enemy == null) {
				if (Dungeon.level.adjacent(pos, Dungeon.hero().pos)) {
					canReach = true;
				} else {
					canReach = (Dungeon.findStep(this, Dungeon.hero().pos, Dungeon.level.openSpace, fieldOfView, true) != -1);
				}
			} else {
				if (Dungeon.level.adjacent(pos, enemy.pos)) {
					canReach = true;
				} else {
					canReach = (Dungeon.findStep(this, enemy.pos, Dungeon.level.openSpace, fieldOfView, true) != -1);
				}
			}

			if (state != HUNTING) {
				if (Dungeon.hero().invisible <= 0 && canReach) {
					beckon(Dungeon.hero().pos);
				}
			} else {

				if (enemy == null) enemy = Dungeon.hero();

				if (!canReach) {

					if (fieldOfView[enemy.pos] && turnsSinceLastAbility >= MIN_COOLDOWN) {

						//the fork rolls GAS or SUMMON here but always vents; the roll steers the next ability
						lastAbility = Random.oneOf(GAS, SUMMON);
						turnsSinceLastAbility = 0;
						if (!Dungeon.isChallenged(Challenges.STRONGER_BOSSES)) {
							spend(TICK);
						}

						if (!isCopy) {
							GLog.w(Messages.get(this, "vent"));
						}
						if (sprite != null && (sprite.visible || (enemy.sprite != null && enemy.sprite.visible))) {
							sprite.zap(enemy.pos);
							return false;
						} else {
							ventGas(enemy);
							Sample.INSTANCE.play(Assets.Sounds.GAS);
							return true;
						}

					}

				} else {
					if (turnsSinceLastAbility > abilityCooldown) {

						if (lastAbility == NONE) {
							lastAbility = Random.IntRange(1, 5);
						} else if (lastAbility == GAS) {
							lastAbility = Random.IntRange(2, 5);
						} else if (lastAbility == ROCKS) {
							lastAbility = Random.IntRange(3, 5);
						} else {
							lastAbility = Random.IntRange(0, 5);
						}

						//doesn't spend a turn if enemy is at a distance
						if (Dungeon.level.adjacent(pos, enemy.pos)) {
							spend(TICK);
						}

						turnsSinceLastAbility = 0;
						abilityCooldown = Random.NormalIntRange(MIN_COOLDOWN, MAX_COOLDOWN);
						abilityCooldown = Math.max(0, abilityCooldown - pylonsActivated * 2);

						if (lastAbility == GAS) {
							if (!isCopy) {
								GLog.w(Messages.get(this, "vent"));
							}
							if (sprite != null && (sprite.visible || (enemy.sprite != null && enemy.sprite.visible))) {
								sprite.zap(enemy.pos);
								return false;
							} else {
								ventGas(enemy);
								Sample.INSTANCE.play(Assets.Sounds.GAS);
								return true;
							}
						} else if (lastAbility == ROCKS) {
							if (!isCopy) {
								GLog.w(Messages.get(this, "rocks"));
							}
							if (sprite instanceof BlackMimicSprite && (sprite.visible || (enemy.sprite != null && enemy.sprite.visible))) {
								((BlackMimicSprite) sprite).slam(enemy.pos);
								return false;
							} else {
								dropRocks(enemy);
								Sample.INSTANCE.play(Assets.Sounds.ROCKS);
								return true;
							}
						} else if (lastAbility == BOMB) {
							if (!isCopy) {
								GLog.w(Messages.get(this, "bomb"));
							}
							if (sprite instanceof BlackMimicSprite && (sprite.visible || (enemy.sprite != null && enemy.sprite.visible))) {
								((BlackMimicSprite) sprite).throww(enemy.pos);
								return false;
							} else {
								if (sprite != null && sprite.parent != null) {
									Tengu.throwBomb(this, Dungeon.hero());
								}
								return true;
							}
						} else if (lastAbility == SUMMON) {
							if (!isCopy) {
								GLog.w(Messages.get(this, "summon"));
							}
							int summonAmount = 1;
							if (Dungeon.isChallenged(Challenges.STRONGER_BOSSES)) {
								summonAmount = Random.Int(1, 3);
							}
							for (int i = 0; i < summonAmount; i++) {
								DistortionTrap trap = new DistortionTrap();
								if (Dungeon.level instanceof BlackMimicLevel) {
									int tries = 0;
									do {
										trap.pos = Dungeon.level.pointToCell(Random.element(BlackMimicLevel.mainArena.getPoints()));
									} while ((!Dungeon.level.openSpace[trap.pos] || Dungeon.level.map[trap.pos] == Terrain.EMPTY_SP) && ++tries < 200);
									if (Dungeon.level.openSpace[trap.pos] && Dungeon.level.map[trap.pos] != Terrain.EMPTY_SP) {
										trap.activate();
									}
								} else {
									int cell = Dungeon.level.randomRespawnCell(null);
									if (cell != -1) {
										trap.pos = cell;
										trap.activate();
									}
								}
							}
							return true;
						} else {
							ArrayList<Integer> respawnPoints = new ArrayList<>();

							for (int i = 0; i < PathFinder.NEIGHBOURS8.length; i++) {
								int p = pos + PathFinder.NEIGHBOURS8[i];
								if (Dungeon.level.insideMap(p) && Actor.findChar(p) == null && Dungeon.level.passable[p]) {
									respawnPoints.add(p);
								}
							}
							if (!respawnPoints.isEmpty()) {
								float chance = 0.5f;
								if (isCopy) chance /= 2;
								int index = Random.index(respawnPoints);
								if (Random.Float() < chance) {
									BlackMimic mimic = new BlackMimic();
									mimic.isCopy = true;
									GameScene.add(mimic);
									ScrollOfTeleportation.appear(mimic, respawnPoints.get(index));
								} else {
									GoldenMimic mimic = new GoldenMimic();
									mimic.setLevel(Dungeon.scalingDepth());
									GameScene.add(mimic);
									ScrollOfTeleportation.appear(mimic, respawnPoints.get(index));
								}
							}
						}
					}
				}
			}
		} else {

			if (!chargeAnnounced) {
				yell(Messages.get(this, "supercharged"));
				chargeAnnounced = true;
			}

			if (state == WANDERING && Dungeon.hero().invisible <= 0) {
				beckon(Dungeon.hero().pos);
				state = HUNTING;
				enemy = Dungeon.hero();
			}

		}

		return super.act();
	}

	@Override
	protected Char chooseEnemy() {
		Char enemy = super.chooseEnemy();
		if (supercharged && enemy == null) {
			enemy = Dungeon.hero();
		}
		return enemy;
	}

	@Override
	public void move(int step, boolean travelling) {
		super.move(step, travelling);

		if (travelling) PixelScene.shake(supercharged ? 6 : 1, 0.25f);

		if (Dungeon.level.map[step] == Terrain.INACTIVE_TRAP && state == HUNTING) {

			//don't gain energy from cells that are energized
			if (BlackMimicLevel.PylonEnergy.volumeAt(pos, BlackMimicLevel.PylonEnergy.class) > 0) {
				return;
			}

			if (Dungeon.level.heroFOV[step]) {
				if (buff(Barrier.class) == null && !isCopy) {
					GLog.w(Messages.get(this, "shield"));
				}
				Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
				if (sprite != null) {
					sprite.emitter().start(SparkParticle.STATIC, 0.05f, 20);
				}
			}

			Buff.affect(this, Barrier.class).setShield(30 + (HT - HP) / 10);

		}
	}

	@Override
	public float speed() {
		return (Dungeon.hero() != null ? Dungeon.hero().speed() : super.speed()) * (supercharged ? 3 : 1);
	}

	@Override
	public float attackDelay() {
		return Dungeon.hero() != null ? Dungeon.hero().attackDelay() : super.attackDelay();
	}

	@Override
	public void notice() {
		super.notice();
		//as in the fork, only the real boss starts its ability clock: copies never use abilities
		if (!isCopy && turnsSinceLastAbility < 0) {
			turnsSinceLastAbility = 0;
		}
		if (!isCopy && !BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss(this);
			yell(Messages.get(this, "notice"));
			for (Char ch : Actor.chars()) {
				if (ch instanceof DriedRose.GhostHero) {
					((DriedRose.GhostHero) ch).sayBoss();
				}
			}
		}
	}

	public void onZapComplete() {
		ventGas(enemy);
		next();
	}

	public void ventGas(Char target) {
		if (target != null) {
			Party.interruptAll();

			int gasVented = 0;
			int strength = Dungeon.scalingDepth() / 2;

			Ballistica trajectory = new Ballistica(pos, target.pos, Ballistica.STOP_TARGET);

			//the fork vents along the whole ray past the target (subPath(0, collisionPos) clamps to the full path)
			for (int i : trajectory.subPath(0, trajectory.path.size() - 1)) {
				GameScene.add(((CorrosoGas) Blob.seed(i, 200, CorrosoGas.class)).setStrength(strength));
				gasVented += 20;
			}

			GameScene.add(((CorrosoGas) Blob.seed(trajectory.collisionPos, 290, CorrosoGas.class)).setStrength(strength));

			if (gasVented < 250) {
				int toVentAround = (int) Math.ceil((250 - gasVented) / 8f);
				for (int i : PathFinder.NEIGHBOURS8) {
					int cell = trajectory.collisionPos + i;
					if (Dungeon.level.insideMap(cell)) {
						GameScene.add(((CorrosoGas) Blob.seed(cell, toVentAround, CorrosoGas.class)).setStrength(strength));
					}
				}
			}
		}
	}

	public void onSlamComplete() {
		dropRocks(enemy);
		next();
	}

	public void onThrowComplete() {
		if (enemy != null && sprite != null && sprite.parent != null) {
			Tengu.throwBomb(this, enemy);
		}
		next();
	}

	public void dropRocks(Char target) {
		if (target != null) {
			Party.interruptAll();
			final int rockCenter;

			if (Dungeon.level.adjacent(pos, target.pos)) {
				int oppositeAdjacent = target.pos + (target.pos - pos);
				Ballistica trajectory = new Ballistica(target.pos, oppositeAdjacent, Ballistica.MAGIC_BOLT);
				WandOfBlastWave.throwChar(target, trajectory, 2, false, true, getClass());
				if (Party.isHero(target)) {
					Party.interruptAll();
				}
				rockCenter = trajectory.path.get(Math.min(trajectory.dist, 2));
			} else {
				rockCenter = target.pos;
			}

			//delayed actor gives fine-grained control over when rocks seed vs. when the hero acts
			Actor a = new Actor() {

				{
					actPriority = HERO_PRIO + 1;
				}

				@Override
				protected boolean act() {
					int safeCell;
					int tries = 0;
					do {
						safeCell = rockCenter + PathFinder.NEIGHBOURS8[Random.Int(8)];
					} while ((safeCell == pos
							|| !Dungeon.level.insideMap(safeCell)
							|| (Dungeon.level.solid[safeCell] && Random.Int(2) == 0)
							|| (Blob.volumeAt(safeCell, BlackMimicLevel.PylonEnergy.class) > 0 && Random.Int(2) == 0))
							&& ++tries < 40);

					int start = rockCenter - Dungeon.level.width() * 3 - 3;
					int cellPos;
					for (int y = 0; y < 7; y++) {
						cellPos = start + Dungeon.level.width() * y;
						for (int x = 0; x < 7; x++) {
							if (!Dungeon.level.insideMap(cellPos)) {
								cellPos++;
								continue;
							}
							if (!Dungeon.level.solid[cellPos] && cellPos != safeCell && Random.Int(Dungeon.level.distance(rockCenter, cellPos)) == 0) {
								GameScene.add(Blob.seed(cellPos, 1, FallingRocks.class));
							}
							cellPos++;
						}
					}
					Actor.remove(this);
					return true;
				}
			};
			Actor.addDelayed(a, Math.min(target.cooldown(), 2 * TICK));
		}
	}

	private boolean invulnWarned = false;

	@Override
	public void damage(int dmg, Object src) {
		switch (pylonsActivated) {
			case 1:
				dmg = (int) (dmg * 0.66d);
				break;
			case 2:
				dmg = (int) (dmg * 0.33d);
				break;
		}
		super.damage(dmg, src);
		if (src != null && isInvulnerable(src.getClass())) {
			return;
		}

		LockedFloor lock = Dungeon.hero() != null ? Dungeon.hero().buff(LockedFloor.class) : null;
		if (lock != null && (src == null || !isImmune(src.getClass()))) {
			LockedFloor.addTimeToAll(dmg);
		}

		if (Dungeon.level instanceof BlackMimicLevel && !isCopy) {
			int threshold = HT / 3 * (2 - pylonsActivated);
			if (HP < threshold) {
				HP = threshold;
				supercharge();
			}
		}
	}

	@Override
	public boolean isInvulnerable(Class effect) {
		if (supercharged && !invulnWarned) {
			invulnWarned = true;
			GLog.w(Messages.get(this, "charging_hint"));
		}
		if (isCopy) return true;
		return supercharged || super.isInvulnerable(effect);
	}

	public void supercharge() {
		if (!(Dungeon.level instanceof BlackMimicLevel)) return;
		supercharged = true;
		((BlackMimicLevel) Dungeon.level).activatePylon();
		pylonsActivated++;

		spend(1f);
		yell(Messages.get(this, "charging"));
		if (sprite != null) {
			sprite.showStatus(CharSprite.POSITIVE, Messages.get(this, "invulnerable"));
		}
		chargeAnnounced = false;
	}

	public boolean isSupercharged() {
		return supercharged;
	}

	public void loseSupercharge() {
		if (isCopy) return;
		supercharged = false;
		if (sprite != null) {
			sprite.resetColor();
		}

		if (pylonsActivated < 2) {
			yell(Messages.get(this, "charge_lost"));
		} else {
			yell(Messages.get(this, "pylons_destroyed"));
			BossHealthBar.bleed(true);
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					Music.INSTANCE.fadeOut(0.5f, new Callback() {
						@Override
						public void call() {
							Music.INSTANCE.play(Assets.Music.CAVES_BOSS_FINALE, true);
						}
					});
				}
			});
		}
	}

	@Override
	public boolean isAlive() {
		if (Dungeon.level instanceof BlackMimicLevel && !isCopy) {
			return HP > 0 || pylonsActivated < 2;
		}
		return super.isAlive();
	}

	@Override
	public void die(Object cause) {
		super.die(cause);
		if (!isCopy) {
			if (Dungeon.level instanceof BlackMimicLevel) {
				GameScene.bossSlain();
				Dungeon.level.unseal();

				//Amulet drop intentionally omitted (hero already holds Amulet or fights via Library)
				if (Dungeon.hero() != null) {
					LloydsBeacon beacon = Dungeon.hero().belongings.getItem(LloydsBeacon.class);
					if (beacon != null) {
						beacon.upgrade();
					}
				}

				for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (mob.isAlive()) {
						mob.die(Dungeon.hero());
					}
				}

				Game.runOnRenderThread(new Callback() {
					@Override
					public void call() {
						Music.INSTANCE.fadeOut(0.25f, new Callback() {
							@Override
							public void call() {
							}
						});
					}
				});
			}

			if (!(Dungeon.level instanceof BlackMimicLevel)) {
				//off the arena nothing else kills the invulnerable copies: they go with the boss
				for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (mob instanceof BlackMimic && ((BlackMimic) mob).isCopy && mob.isAlive()) mob.die(cause);
				}
			}

			yell(Messages.get(this, "defeated"));
		}
	}

	@Override
	protected boolean getCloser(int target) {
		if (super.getCloser(target)) {
			return true;
		} else {

			if (rooted || target == pos) {
				return false;
			}

			int bestpos = pos;
			for (int i : PathFinder.NEIGHBOURS8) {
				int next = pos + i;
				if (Dungeon.level.insideMap(next) && Dungeon.level.openSpace[next] && Actor.findChar(next) == null &&
						Dungeon.level.distance(bestpos, target) > Dungeon.level.distance(next, target)) {
					bestpos = next;
				}
			}
			if (bestpos != pos) {
				move(bestpos);
				return true;
			}

			if (!supercharged || state != HUNTING || Dungeon.level.adjacent(pos, target)) {
				return false;
			}

			for (int i : PathFinder.NEIGHBOURS8) {
				int next = pos + i;
				if (Dungeon.level.insideMap(next) && Actor.findChar(next) == null &&
						Dungeon.level.trueDistance(bestpos, target) > Dungeon.level.trueDistance(next, target)) {
					bestpos = next;
				}
			}
			if (bestpos != pos) {
				Sample.INSTANCE.play(Assets.Sounds.ROCKS);

				Rect gate = BlackMimicLevel.gate;
				for (int i : PathFinder.NEIGHBOURS9) {
					int cell = pos + i;
					if (!Dungeon.level.insideMap(cell)) continue;
					if (Dungeon.level.map[cell] == Terrain.WALL || Dungeon.level.map[cell] == Terrain.WALL_DECO) {
						Point p = Dungeon.level.cellToPoint(cell);
						if (p.y < gate.bottom && p.x > gate.left - 2 && p.x < gate.right + 2) {
							continue; //don't break the gate or walls around the gate
						}
						Level.set(cell, Terrain.EMPTY_DECO);
						GameScene.updateMap(cell);
					}
				}
				Dungeon.level.cleanWalls();
				Dungeon.observe();
				spend(2f);

				bestpos = pos;
				for (int i : PathFinder.NEIGHBOURS8) {
					int next = pos + i;
					if (Dungeon.level.insideMap(next) && Actor.findChar(next) == null && Dungeon.level.openSpace[next] &&
							Dungeon.level.trueDistance(bestpos, target) > Dungeon.level.trueDistance(next, target)) {
						bestpos = next;
					}
				}

				if (bestpos != pos) {
					move(bestpos);
				}
				PixelScene.shake(12, 1f);

				return true;
			}

			return false;
		}
	}

	@Override
	public String description() {
		String desc = super.description();
		if (supercharged) {
			desc += "\n\n" + Messages.get(this, "desc_supercharged");
		}
		if (isCopy) {
			desc += "\n\n" + Messages.get(this, "desc_clone");
		}
		return desc;
	}

	{
		immunities.add(Sleep.class);
		immunities.add(Paralysis.class);
		immunities.add(CorrosoGas.class);

		resistances.add(Terror.class);
		resistances.add(Charm.class);
		resistances.add(Vertigo.class);
		resistances.add(Cripple.class);
		resistances.add(Chill.class);
		resistances.add(Frost.class);
		resistances.add(Roots.class);
		resistances.add(Slow.class);
	}

	public static class FallingRocks extends Blob {

		{
			alwaysVisible = true;
		}

		@Override
		protected void evolve() {
			boolean rocksFell = false;

			int cell;
			for (int i = area.left; i < area.right; i++) {
				for (int j = area.top; j < area.bottom; j++) {
					cell = i + j * Dungeon.level.width();
					off[cell] = cur[cell] > 0 ? cur[cell] - 1 : 0;

					if (off[cell] > 0) {
						volume += off[cell];
					}

					if (cur[cell] > 0 && off[cell] == 0) {
						CellEmitter.get(cell).start(Speck.factory(Speck.ROCK), 0.07f, 10);

						Char ch = Actor.findChar(cell);
						if (ch != null && !(ch instanceof BlackMimic)) {
							Buff.prolong(ch, Paralysis.class, 3);
						}

						rocksFell = true;
					}
				}
			}

			if (rocksFell) {
				PixelScene.shake(3, 0.7f);
				Sample.INSTANCE.play(Assets.Sounds.ROCKS);
			}
		}

		@Override
		public void use(BlobEmitter emitter) {
			super.use(emitter);

			emitter.bound = new RectF(0, -0.2f, 1, 0.4f);
			emitter.pour(EarthParticle.FALLING, 0.1f);
		}

		@Override
		public String tileDesc() {
			return Messages.get(this, "desc");
		}
	}

	public static class CorrosoGas extends CorrosiveGas {
		//Uses 4.0.2 CorrosiveGas.setStrength(int) and inherits its save keys
	}
}
