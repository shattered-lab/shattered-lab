/*
 * Shattered Lab, content pack "Summoning: Abyss".
 * Phantom: ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3),
 * based on Shattered Pixel Dungeon by Evan Debenham (actors/mobs/Phantom.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.abyss;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class Phantom extends AbyssalMob {

	{
		spriteClass = AbyssSprites.PhantomSprite.class;

		HP = HT = 112;
		defenseSkill = 36;

		EXP = 20;
		maxLvl = 30;

		loot = Random.oneOf(Generator.Category.WEAPON, Generator.Category.ARMOR);
		lootChance = 0.125f;

		properties.add(Property.INORGANIC);
		properties.add(Property.LARGE);
		properties.add(Property.UNDEAD);

		immunities.add(Miasma.class);

		HUNTING = new Hunting();
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(20 + abyssLevel() * 9, 55 + abyssLevel() * 13);
	}

	@Override
	public int attackSkill(Char target) {
		return 50 + abyssLevel() * 3;
	}

	@Override
	public int drRoll() {
		int n = 16 + abyssLevel() * 9;
		return super.drRoll() + Random.NormalIntRange(Math.round(0.2f * n), Math.round(0.8f * n));
	}

	@Override
	public float lootChance() {
		AbyssBranch.AbyssDrops drops = AbyssBranch.drops();
		int count = drops != null ? drops.phantomEquipDrops : 0;
		return super.lootChance() * (float) Math.pow(0.5f, count);
	}

	@Override
	public Item createLoot() {
		AbyssBranch.AbyssDrops drops = AbyssBranch.drops();
		if (drops != null) drops.phantomEquipDrops++;
		if (loot == Generator.Category.WEAPON) {
			return Generator.randomWeapon(6);
		} else {
			return Generator.randomArmor(6);
		}
	}

	public int ventCooldown = 0;

	private static final String VENT_COOLDOWN = "vent_cooldown";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(VENT_COOLDOWN, ventCooldown);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		ventCooldown = bundle.getInt(VENT_COOLDOWN);
	}

	@Override
	protected boolean act() {
		ventCooldown--;
		return super.act();
	}

	public void onZapComplete() {
		zap();
		next();
	}

	public void zap() {
		spend(TICK);
		ventCooldown = 5;
		if (enemy == null) return;

		Ballistica trajectory = new Ballistica(pos, enemy.pos, Ballistica.STOP_TARGET);
		for (int i : trajectory.subPath(0, trajectory.dist)) {
			GameScene.add(Blob.seed(i, 6, Miasma.class));
		}
	}

	private class Hunting extends Mob.Hunting {

		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			if (!enemyInFOV || canAttack(enemy)) {
				return super.act(enemyInFOV, justAlerted);
			} else {
				enemySeen = true;
				target = enemy.pos;

				int oldPos = pos;
				int dist = distance(enemy);

				if (ventCooldown <= 0 && dist >= 1 && Random.Int(Math.max(1, 40 / dist)) == 0) {
					if (sprite != null && (sprite.visible || (enemy.sprite != null && enemy.sprite.visible))) {
						sprite.zap(enemy.pos);
						return false;
					} else {
						zap();
						return true;
					}
				} else if (getCloser(target)) {
					spend(1 / speed());
					return moveSprite(oldPos, pos);
				} else if (ventCooldown <= 0) {
					if (sprite != null && (sprite.visible || (enemy.sprite != null && enemy.sprite.visible))) {
						sprite.zap(enemy.pos);
						return false;
					} else {
						zap();
						return true;
					}
				} else {
					spend(TICK);
					return true;
				}
			}
		}
	}
}
