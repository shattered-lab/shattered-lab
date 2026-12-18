/*
 * Shattered Lab, content pack "Summoning: Abyss".
 * DarkestElf: ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3),
 * based on Shattered Pixel Dungeon by Evan Debenham (actors/mobs/DarkestElf.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.abyss;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class DarkestElf extends AbyssalMob {

	{
		spriteClass = AbyssSprites.DarkestElfSprite.class;

		HP = HT = 145;
		defenseSkill = 19;

		EXP = 20;
		maxLvl = 30;

		loot = PotionOfHealing.class;
		lootChance = 0.2f;

		properties.add(Property.UNDEAD);

		HUNTING = new Hunting();
	}

	public boolean summoning = false;
	private Emitter summoningEmitter = null;
	public int summoningPos = -1;

	private boolean firstSummon = true;

	private NecroSlime mySkeleton;
	private int storedSkeletonID = -1;

	public NecroSlime minion() {
		if (storedSkeletonID != -1) {
			Actor ch = Actor.findById(storedSkeletonID);
			storedSkeletonID = -1;
			if (ch instanceof NecroSlime) {
				mySkeleton = (NecroSlime) ch;
			}
		}
		return mySkeleton;
	}

	@Override
	protected boolean act() {
		if (summoning && state != HUNTING) {
			summoning = false;
			updateSpriteState();
		}
		return super.act();
	}

	@Override
	public void updateSpriteState() {
		super.updateSpriteState();

		if (summoning && summoningEmitter == null && summoningPos != -1) {
			summoningEmitter = CellEmitter.get(summoningPos);
			summoningEmitter.pour(Speck.factory(Speck.RATTLE), 0.2f);
			if (sprite != null) sprite.zap(summoningPos);
		} else if (!summoning && summoningEmitter != null) {
			summoningEmitter.on = false;
			summoningEmitter = null;
		}
	}

	@Override
	public int drRoll() {
		int n = 5 + abyssLevel() * 7;
		return super.drRoll() + Random.NormalIntRange(Math.round(0.2f * n), Math.round(0.8f * n));
	}

	@Override
	public float lootChance() {
		return super.lootChance() * ((6f - Dungeon.LimitedDrops.NECRO_HP.count) / 6f);
	}

	@Override
	public void spend(float time) {
		super.spend(time / (2f + abyssLevel() * 0.5f));
	}

	@Override
	public Item createLoot() {
		Dungeon.LimitedDrops.NECRO_HP.count++;
		return super.createLoot();
	}

	@Override
	public void die(Object cause) {
		minion();

		if (mySkeleton != null && mySkeleton.isAlive()) {
			mySkeleton.die(null);
		}

		if (summoningEmitter != null) {
			summoningEmitter.on = false;
			summoningEmitter = null;
		}

		super.die(cause);
	}

	private static final String SUMMONING = "summoning";
	private static final String FIRST_SUMMON = "first_summon";
	private static final String SUMMONING_POS = "summoning_pos";
	private static final String MY_SKELETON = "my_skeleton";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(SUMMONING, summoning);
		bundle.put(FIRST_SUMMON, firstSummon);
		if (summoning) {
			bundle.put(SUMMONING_POS, summoningPos);
		}
		if (mySkeleton != null) {
			bundle.put(MY_SKELETON, mySkeleton.id());
		}
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		summoning = bundle.getBoolean(SUMMONING);
		if (bundle.contains(FIRST_SUMMON)) firstSummon = bundle.getBoolean(FIRST_SUMMON);
		if (summoning) {
			summoningPos = bundle.getInt(SUMMONING_POS);
		}
		if (bundle.contains(MY_SKELETON)) {
			storedSkeletonID = bundle.getInt(MY_SKELETON);
		}
	}

	public void onZapComplete() {
		if (mySkeleton == null || !mySkeleton.isAlive()) {
			next();
			return;
		}

		if (mySkeleton.HP < mySkeleton.HT) {
			if (sprite != null && mySkeleton.sprite != null
					&& (sprite.visible || mySkeleton.sprite.visible) && sprite.parent != null) {
				sprite.parent.add(new Beam.HealthRay(sprite.center(), mySkeleton.sprite.center()));
			}

			mySkeleton.HP = Math.min(mySkeleton.HP + 20 + abyssLevel() * 10, mySkeleton.HT);
			if (mySkeleton.sprite != null) {
				mySkeleton.sprite.emitter().burst(Speck.factory(Speck.HEALING), 1);
			}
		} else if (mySkeleton.buff(Adrenaline.class) == null) {
			if (sprite != null && mySkeleton.sprite != null
					&& (sprite.visible || mySkeleton.sprite.visible) && sprite.parent != null) {
				sprite.parent.add(new Beam.HealthRay(sprite.center(), mySkeleton.sprite.center()));
			}

			Buff.affect(mySkeleton, Adrenaline.class, 3f + abyssLevel() * 3f);
		}

		next();
	}

	private class Hunting extends Mob.Hunting {

		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			enemySeen = enemyInFOV;

			minion();

			if (summoning) {
				if (Actor.findChar(summoningPos) != null) {
					int pushPos = pos;
					for (int c : PathFinder.NEIGHBOURS8) {
						int dest = summoningPos + c;
						if (Dungeon.level.insideMap(dest)
								&& Actor.findChar(dest) == null
								&& Dungeon.level.passable[dest]
								&& Dungeon.level.trueDistance(pos, dest) > Dungeon.level.trueDistance(pos, pushPos)) {
							pushPos = dest;
						}
					}

					if (pushPos != pos) {
						Char ch = Actor.findChar(summoningPos);
						Actor.addDelayed(new Pushing(ch, ch.pos, pushPos), -1);

						ch.pos = pushPos;
						Dungeon.level.occupyCell(ch);
					} else {
						Char blocker = Actor.findChar(summoningPos);
						if (blocker != null && blocker.alignment != alignment) {
							blocker.damage(Random.NormalIntRange(18, 39), DarkestElf.this);
						}

						spend(TICK);
						return true;
					}
				}

				summoning = firstSummon = false;

				mySkeleton = new NecroSlime();
				mySkeleton.pos = summoningPos;
				GameScene.add(mySkeleton);
				Dungeon.level.occupyCell(mySkeleton);
				for (Buff b : buffs(ChampionEnemy.class)) {
					Buff.affect(mySkeleton, b.getClass());
				}
				Sample.INSTANCE.play(Assets.Sounds.BONES);
				if (summoningEmitter != null) {
					summoningEmitter.burst(Speck.factory(Speck.RATTLE), 5);
					summoningEmitter.on = false;
					summoningEmitter = null;
				}
				if (sprite != null) sprite.idle();

				if (buff(Corruption.class) != null) {
					Buff.affect(mySkeleton, Corruption.class);
				}

				spend(TICK);
				return true;
			}

			if (mySkeleton != null
					&& (!mySkeleton.isAlive()
					|| !Dungeon.level.mobs.contains(mySkeleton)
					|| mySkeleton.alignment != alignment)) {
				mySkeleton = null;
			}

			if (enemySeen && enemy != null && Dungeon.level.distance(pos, enemy.pos) <= 4 && mySkeleton == null) {
				summoningPos = -1;
				for (int c : PathFinder.NEIGHBOURS8) {
					int cell = enemy.pos + c;
					if (Dungeon.level.insideMap(cell)
							&& Actor.findChar(cell) == null
							&& Dungeon.level.passable[cell]
							&& fieldOfView[cell]
							&& (summoningPos == -1
							|| Dungeon.level.trueDistance(pos, cell) < Dungeon.level.trueDistance(pos, summoningPos))) {
						summoningPos = cell;
					}
				}

				if (summoningPos != -1) {
					summoning = true;
					summoningEmitter = CellEmitter.get(summoningPos);
					summoningEmitter.pour(Speck.factory(Speck.RATTLE), 0.2f);

					if (sprite != null) sprite.zap(summoningPos);

					spend(firstSummon ? TICK : 2 * TICK);
				} else {
					spend(TICK);
				}

				return true;
			} else if (enemySeen && enemy != null && mySkeleton != null) {
				target = enemy.pos;
				spend(TICK);

				if (!fieldOfView[mySkeleton.pos]) {
					if (!Dungeon.level.adjacent(mySkeleton.pos, enemy.pos)) {
						int telePos = -1;
						for (int c : PathFinder.NEIGHBOURS8) {
							int cell = enemy.pos + c;
							if (Dungeon.level.insideMap(cell)
									&& Actor.findChar(cell) == null
									&& Dungeon.level.passable[cell]
									&& fieldOfView[cell]
									&& (telePos == -1
									|| Dungeon.level.trueDistance(pos, cell) < Dungeon.level.trueDistance(pos, telePos))) {
								telePos = cell;
							}
						}

						if (telePos != -1) {
							ScrollOfTeleportation.appear(mySkeleton, telePos);
							mySkeleton.teleportSpend();

							if (sprite != null && sprite.visible) {
								sprite.zap(telePos);
								return false;
							} else {
								onZapComplete();
							}
						}
					}

					return true;
				} else {
					if (mySkeleton.HP < mySkeleton.HT || mySkeleton.buff(Adrenaline.class) == null) {
						if (sprite != null && sprite.visible) {
							sprite.zap(mySkeleton.pos);
							return false;
						} else {
							onZapComplete();
						}
					}
				}

				return true;
			} else {
				return super.act(enemyInFOV, justAlerted);
			}
		}
	}
}
