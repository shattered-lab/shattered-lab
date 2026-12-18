/*
 * Shattered Lab, content pack "Summoning: Abyss".
 * AbyssalNightmare: ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3),
 * based on Shattered Pixel Dungeon by Evan Debenham (actors/mobs/AbyssalNightmare.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.abyss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blizzard;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ConfusionGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Inferno;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Regrowth;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.SmokeScreen;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.StenchGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.StormCloud;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Web;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Doom;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Drowsy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Eye;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Shaman;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Tengu;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogFist;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.fishing.FiringSnapper;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items.WandOfBounceBeams;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items.WandOfCrystalBullet;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items.WandOfStars;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.mobs.WardingWraith;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.AllyBolt;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.FrostBurn;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.MagicMissileMinion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLightning;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLivingEarth;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfPrismaticLight;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfTransfusion;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfWarding;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Blazing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Kinetic;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Shocking;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Vampiric;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DisintegrationTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GrimTrap;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ShadowCaster;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class AbyssalNightmare extends AbyssalMob {

	{
		spriteClass = AbyssSprites.AbyssalSprite.class;

		HP = HT = 620;
		defenseSkill = 0;

		EXP = 40;
		maxLvl = 30;

		flying = true;
		baseSpeed = 0.5f;

		loot = PotionOfHealing.class;
		lootChance = 0.1667f;

		properties.add(Property.INORGANIC);
		properties.add(Property.UNDEAD);
		properties.add(Property.DEMONIC);
		properties.add(Property.BOSS);
		properties.add(Property.LARGE);
	}

	private static final float SPLIT_DELAY = 1f;

	public int generation = 0;

	private static final String GENERATION = "generation";
	private static final String NIGHTMARE_EXP = "nightmare_exp";

	//a clone's halved EXP is saved (the fork saved nothing, so a clone went back to full EXP after a reload)
	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(GENERATION, generation);
		bundle.put(NIGHTMARE_EXP, EXP);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		generation = bundle.getInt(GENERATION);
		if (bundle.contains(NIGHTMARE_EXP)) EXP = bundle.getInt(NIGHTMARE_EXP);
	}

	@Override
	protected boolean act() {
		if (!spawned) {
			spawned = true;
			if (abyssLevel() > 0) {
				HP = HT = Math.round(HT * 1.25f * abyssLevel());
				defenseSkill += abyssLevel() * 3;
			}
		}

		int len = Dungeon.level.length();
		if (fieldOfView == null || fieldOfView.length != len) {
			fieldOfView = new boolean[len];
		}
		int w = Dungeon.level.width();
		int h = Dungeon.level.height();
		boolean[] borderBlocking = new boolean[len];
		for (int x = 0; x < w; x++) {
			borderBlocking[x] = true;
			borderBlocking[(h - 1) * w + x] = true;
		}
		for (int y = 0; y < h; y++) {
			borderBlocking[y * w] = true;
			borderBlocking[y * w + w - 1] = true;
		}
		ShadowCaster.castShadow(pos % w, pos / w, w, fieldOfView, borderBlocking, viewDistance);

		HP = Math.min(HP + 10, HT);

		boolean justAlerted = alerted;
		alerted = false;

		if (sprite != null) {
			if (justAlerted) {
				sprite.showAlert();
			} else {
				sprite.hideAlert();
				sprite.hideLost();
			}
		}

		if (paralysed > 0) {
			enemySeen = false;
			spend(TICK);
			return true;
		}

		enemy = chooseEnemy();

		boolean enemyInFOV = enemy != null && enemy.isAlive() && enemy.invisible <= 0;

		return state.act(enemyInFOV, justAlerted);
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(20 + abyssLevel() * 6, 36 + abyssLevel() * 14);
	}

	@Override
	public int attackSkill(Char target) {
		return 70 + abyssLevel() * 3;
	}

	@Override
	public int attackProc(Char enemy, int damage) {
		if (Random.Int(5) == 0) {
			tryClone();
		}
		return super.attackProc(enemy, damage);
	}

	public AbyssalNightmare tryClone() {
		ArrayList<Integer> candidates = new ArrayList<>();
		boolean[] solid = Dungeon.level.solid;

		int[] neighbours = {pos + 1, pos - 1, pos + Dungeon.level.width(), pos - Dungeon.level.width()};
		for (int n : neighbours) {
			if (Dungeon.level.insideMap(n) && !solid[n] && Actor.findChar(n) == null) {
				candidates.add(n);
			}
		}

		if (!candidates.isEmpty()) {
			AbyssalNightmare clone = split();
			clone.HP = HP;
			clone.pos = Random.element(candidates);
			clone.state = clone.HUNTING;

			Dungeon.level.occupyCell(clone);

			GameScene.add(clone, SPLIT_DELAY);
			Actor.addDelayed(new Pushing(clone, pos, clone.pos), -1);
			return clone;
		}
		return null;
	}

	private AbyssalNightmare split() {
		AbyssalNightmare clone = new AbyssalNightmare();
		clone.generation = generation + 1;
		clone.EXP = EXP / 2;
		if (buff(Corruption.class) != null) {
			Buff.affect(clone, Corruption.class);
		}
		return clone;
	}

	@Override
	protected boolean getCloser(int target) {
		if (super.getCloser(target)) {
			return true;
		} else {
			if (target == pos || Dungeon.level.adjacent(pos, target)) {
				return false;
			}

			int bestpos = pos;
			for (int i : PathFinder.NEIGHBOURS8) {
				int cand = pos + i;
				if (!Dungeon.level.insideMap(cand)) continue;
				PathFinder.buildDistanceMap(cand, BArray.or(Dungeon.level.passable, Dungeon.level.avoid, null));
				if (PathFinder.distance[cand] == Integer.MAX_VALUE) {
					continue;
				}
				if (Actor.findChar(cand) == null
						&& Dungeon.level.trueDistance(bestpos, target) > Dungeon.level.trueDistance(cand, target)) {
					bestpos = cand;
				}
			}
			if (bestpos != pos) {
				for (int i : PathFinder.CIRCLE8) {
					int c = pos + i;
					if (!Dungeon.level.insideMap(c)) continue;
					int t = Dungeon.level.map[c];
					if (t == Terrain.WALL || t == Terrain.WALL_DECO
							|| t == Terrain.DOOR || t == Terrain.SECRET_DOOR) {
						Level.set(c, Terrain.EMPTY);
						if (Dungeon.level.heroFOV[c]) {
							CellEmitter.bottom(c).burst(SmokeParticle.FACTORY, 12);
						}
						GameScene.updateMap(c);
					}
				}
				Dungeon.level.cleanWalls();
				Dungeon.observe();

				bestpos = pos;
				for (int i : PathFinder.NEIGHBOURS8) {
					int cand = pos + i;
					if (Dungeon.level.insideMap(cand) && Actor.findChar(cand) == null
							&& Dungeon.level.openSpace[cand]
							&& Dungeon.level.trueDistance(bestpos, target) > Dungeon.level.trueDistance(cand, target)) {
						bestpos = cand;
					}
				}

				if (bestpos != pos) {
					move(bestpos);
				}

				return true;
			}

			return false;
		}
	}

	{
		immunities.add(Blizzard.class);
		immunities.add(ConfusionGas.class);
		immunities.add(CorrosiveGas.class);
		immunities.add(Electricity.class);
		immunities.add(Fire.class);
		immunities.add(Freezing.class);
		immunities.add(Inferno.class);
		immunities.add(ParalyticGas.class);
		immunities.add(Regrowth.class);
		immunities.add(SmokeScreen.class);
		immunities.add(StenchGas.class);
		immunities.add(StormCloud.class);
		immunities.add(ToxicGas.class);
		immunities.add(Web.class);
		immunities.add(FiringSnapper.FireKeeper.class);
		immunities.add(YogWall.class);

		immunities.add(Burning.class);
		immunities.add(Charm.class);
		immunities.add(Chill.class);
		immunities.add(Frost.class);
		immunities.add(Ooze.class);
		immunities.add(Paralysis.class);
		immunities.add(Poison.class);
		immunities.add(Corrosion.class);
		immunities.add(Weakness.class);
		immunities.add(FrostBurn.class);
		immunities.add(TimedShrink.class);
		immunities.add(MagicalSleep.class);
		immunities.add(Vertigo.class);
		immunities.add(Terror.class);
		immunities.add(Vulnerable.class);
		immunities.add(Slow.class);
		immunities.add(Blindness.class);
		immunities.add(Cripple.class);
		immunities.add(Doom.class);
		immunities.add(Drowsy.class);
		immunities.add(Hex.class);
		immunities.add(Sleep.class);

		immunities.add(DisintegrationTrap.class);
		immunities.add(GrimTrap.class);

		immunities.add(WandOfBlastWave.class);
		immunities.add(WandOfBounceBeams.class);
		immunities.add(WandOfFireblast.class);
		immunities.add(WandOfFrost.class);
		immunities.add(WandOfLightning.class);
		immunities.add(WandOfLivingEarth.class);
		immunities.add(WandOfMagicMissile.class);
		immunities.add(WandOfPrismaticLight.class);
		immunities.add(WandOfTransfusion.class);
		immunities.add(WandOfWarding.Ward.class);
		immunities.add(WandOfCrystalBullet.class);
		immunities.add(WandOfStars.Star.class);

		immunities.add(Shaman.EarthenBolt.class);
		immunities.add(Warlock.DarkBolt.class);
		immunities.add(AllyBolt.class);
		immunities.add(Eye.DeathGaze.class);
		immunities.add(YogFist.DarkFist.DarkBolt.class);
		immunities.add(SpectreRat.DarkBolt.class);
		immunities.add(WardingWraith.DarkBolt.class);
		immunities.add(MagicMissileMinion.class);

		immunities.add(Tengu.FireAbility.FireBlob.class);

		immunities.add(Grim.class);
		immunities.add(Kinetic.class);
		immunities.add(Blazing.class);
		immunities.add(Shocking.class);
		immunities.add(Vampiric.class);
	}
}
