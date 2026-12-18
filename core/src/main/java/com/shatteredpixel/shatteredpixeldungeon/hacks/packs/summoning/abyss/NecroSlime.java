/*
 * Shattered Lab, content pack "Summoning: Abyss".
 * NecroSlime: ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3),
 * based on Shattered Pixel Dungeon by Evan Debenham (actors/mobs/Slime.java & DarkestElf.NecroSlime).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.abyss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items.WandOfBounceBeams;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items.WandOfCrystalBullet;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.GooBlob;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLightning;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLivingEarth;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfPrismaticLight;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfTransfusion;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Door;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SlimeSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;

public class NecroSlime extends Mob {

	private static final float SPLIT_DELAY = 1f;

	private static final HashSet<Class<?>> ELEMENT_WANDS = new HashSet<>();
	static {
		ELEMENT_WANDS.add(WandOfBlastWave.class);
		ELEMENT_WANDS.add(WandOfBounceBeams.class);
		ELEMENT_WANDS.add(WandOfFireblast.class);
		ELEMENT_WANDS.add(WandOfFrost.class);
		ELEMENT_WANDS.add(WandOfLightning.class);
		ELEMENT_WANDS.add(WandOfLivingEarth.class);
		ELEMENT_WANDS.add(WandOfMagicMissile.class);
		ELEMENT_WANDS.add(WandOfPrismaticLight.class);
		ELEMENT_WANDS.add(WandOfTransfusion.class);
		ELEMENT_WANDS.add(WandOfCrystalBullet.class);
	}

	{
		spriteClass = SlimeSprite.class;

		HP = HT = 64;
		defenseSkill = 23;

		EXP = 12;
		maxLvl = 25;

		loot = GooBlob.class;
		lootChance = 0.1f;

		state = HUNTING;

		properties.add(Property.ACIDIC);
		properties.add(Property.DEMONIC);
		properties.add(Property.INORGANIC);

		immunities.add(ChampionEnemy.Blazing.class);
		immunities.add(ChampionEnemy.Giant.class);
	}

	public int generation = 0;

	private static final String GENERATION = "generation";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(GENERATION, generation);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		generation = bundle.getInt(GENERATION);
		if (generation > 0) EXP = 0;
	}

	@Override
	public float spawningWeight() {
		return 0;
	}

	void teleportSpend() {
		spend(TICK);
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(15, 20);
	}

	@Override
	public void damage(int dmg, Object src) {
		if (src instanceof Wand) {
			for (Class<?> c : ELEMENT_WANDS) {
				if (c.isAssignableFrom(src.getClass())) {
					dmg *= 3;
					break;
				}
			}
		}
		super.damage(dmg, src);
	}

	@Override
	public int defenseProc(Char enemy, int damage) {
		if (HP >= damage + 2 && HT > 1) {
			ArrayList<Integer> candidates = new ArrayList<>();
			boolean[] passable = Dungeon.level.passable;

			int[] neighbours = {pos + 1, pos - 1, pos + Dungeon.level.width(), pos - Dungeon.level.width()};
			for (int n : neighbours) {
				if (Dungeon.level.insideMap(n) && passable[n] && Actor.findChar(n) == null) {
					candidates.add(n);
				}
			}

			if (!candidates.isEmpty()) {
				NecroSlime clone = split();
				HP = HT;
				HT = Math.max(1, (int) (HT * 0.8f));
				clone.HT = clone.HP = HT;
				clone.pos = Random.element(candidates);
				clone.state = clone.HUNTING;
				Dungeon.level.occupyCell(clone);

				if (Dungeon.level.map[clone.pos] == Terrain.DOOR) {
					Door.enter(clone.pos);
				}

				GameScene.add(clone, SPLIT_DELAY);
				Actor.addDelayed(new Pushing(clone, pos, clone.pos), -1);

				HP = HT;
			}
		}

		return super.defenseProc(enemy, damage);
	}

	@Override
	public int attackSkill(Char target) {
		return 38;
	}

	private NecroSlime split() {
		NecroSlime clone = new NecroSlime();
		clone.generation = generation + 1;
		clone.EXP = 0;
		if (buff(Burning.class) != null) {
			Buff.affect(clone, Burning.class).reignite(clone);
		}
		if (buff(Poison.class) != null) {
			Buff.affect(clone, Poison.class).set(2);
		}
		if (buff(Corruption.class) != null) {
			Buff.affect(clone, Corruption.class);
		}
		return clone;
	}
}
