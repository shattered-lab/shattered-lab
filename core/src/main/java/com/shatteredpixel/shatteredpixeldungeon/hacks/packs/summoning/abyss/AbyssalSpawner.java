/*
 * Shattered Lab, content pack "Summoning: Abyss".
 * AbyssalSpawner: ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3),
 * based on Shattered Pixel Dungeon by Evan Debenham (actors/mobs/AbyssalSpawner.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.abyss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class AbyssalSpawner extends AbyssalMob {

	{
		spriteClass = AbyssSprites.AbyssalSpawnerSprite.class;

		HP = HT = 320;
		defenseSkill = 0;

		EXP = 50;
		maxLvl = 30;

		state = PASSIVE;

		properties.add(Property.IMMOVABLE);
		properties.add(Property.MINIBOSS);
		properties.add(Property.DEMONIC);
		properties.add(Property.INORGANIC);
		properties.add(Property.UNDEAD);

		immunities.add(Paralysis.class);
		immunities.add(Amok.class);
		immunities.add(Sleep.class);
		immunities.add(Terror.class);
		immunities.add(Vertigo.class);
	}

	@Override
	public void beckon(int cell) {
		//do nothing
	}

	@Override
	public boolean reset() {
		return true;
	}

	public float spawnCooldown = 0;
	public boolean spawnRecorded = false;

	@Override
	protected boolean act() {
		spawnCooldown--;
		if (spawnCooldown <= 0) {
			ArrayList<Integer> candidates = new ArrayList<>();
			for (int n : PathFinder.NEIGHBOURS8) {
				int cell = pos + n;
				if (Dungeon.level.insideMap(cell) && Dungeon.level.passable[cell] && Actor.findChar(cell) == null) {
					candidates.add(cell);
				}
			}

			if (!candidates.isEmpty()) {
				Mob spawn = Dungeon.level.createMob();
				if (spawn != null) {
					spawn.pos = Random.element(candidates);
					spawn.state = spawn.HUNTING;

					Dungeon.level.occupyCell(spawn);

					GameScene.add(spawn, 1);
					if (sprite != null && sprite.visible) {
						Actor.addDelayed(new Pushing(spawn, pos, spawn.pos), -1);
					}

					spawnCooldown = Math.max(4, 50 - Dungeon.depth);
				}
			}
		}
		return super.act();
	}

	@Override
	public void damage(int dmg, Object src) {
		if (dmg >= 40) {
			dmg = 40 + (int) (Math.sqrt(8 * (dmg - 40) + 1) - 1) / 2;
		}
		spawnCooldown -= dmg;
		super.damage(dmg, src);
	}

	public static final String SPAWN_COOLDOWN = "spawn_cooldown";
	public static final String SPAWN_RECORDED = "spawn_recorded";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(SPAWN_COOLDOWN, spawnCooldown);
		bundle.put(SPAWN_RECORDED, spawnRecorded);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		spawnCooldown = bundle.getFloat(SPAWN_COOLDOWN);
		spawnRecorded = bundle.getBoolean(SPAWN_RECORDED);
	}
}
