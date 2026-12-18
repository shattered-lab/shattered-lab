/*
 * Shattered Lab, content pack "Summoning: Abyss".
 * BlinkingMan: ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3),
 * based on Shattered Pixel Dungeon by Evan Debenham (actors/mobs/BlinkingMan.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.abyss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class BlinkingMan extends AbyssalMob {

	public int blinkCooldown = 0;

	{
		spriteClass = AbyssSprites.BlinkingManSprite.class;

		HP = HT = 80;
		defenseSkill = 60;
		viewDistance = Light.DISTANCE;
		baseSpeed = 0.75f;
		flying = true;

		EXP = 20;
		maxLvl = 30;

		loot = Generator.Category.SCROLL;
		lootChance = 0.25f;

		properties.add(Property.DEMONIC);
		properties.add(Property.UNDEAD);

		immunities.add(Charm.class);
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(5 + abyssLevel() * 2, 16 + abyssLevel() * 7);
	}

	@Override
	public int attackProc(Char enemy, int damage) {
		damage = super.attackProc(enemy, damage);

		if (Random.Int(2) == 0) {
			Ballistica trajectory = new Ballistica(pos, enemy.pos, Ballistica.STOP_TARGET);
			trajectory = new Ballistica(trajectory.collisionPos, trajectory.path.get(trajectory.path.size() - 1), Ballistica.PROJECTILE);
			WandOfBlastWave.throwChar(enemy, trajectory, Random.Int(1, 2), false, true, this);
		}

		return damage;
	}

	@Override
	protected boolean canAttack(Char enemy) {
		Ballistica attack = new Ballistica(pos, enemy.pos, Ballistica.PROJECTILE);
		return !Dungeon.level.adjacent(pos, enemy.pos) && attack.collisionPos == enemy.pos;
	}

	@Override
	protected boolean getCloser(int target) {
		if (fieldOfView != null && target >= 0 && target < fieldOfView.length
				&& fieldOfView[target] && Dungeon.level.distance(pos, target) <= 3 && blinkCooldown <= 0) {
			blink();
			spend(-1 / speed());
			return true;
		} else {
			blinkCooldown--;
			return super.getFurther(target);
		}
	}

	@Override
	public float attackDelay() {
		return super.attackDelay() * 0.4f;
	}

	public void blink() {
		Ballistica route = null;
		for (int tries = 0; tries < 16; tries++) {
			int direction = PathFinder.NEIGHBOURS8[Random.Int(8)];
			int start = pos + direction;
			if (!Dungeon.level.insideMap(start) || target < 0 || target >= Dungeon.level.length()) continue;
			Ballistica candidate = new Ballistica(start, target, Ballistica.PROJECTILE);
			if (candidate.dist > 0) {
				route = candidate;
				break;
			}
		}
		if (route == null) {
			blinkCooldown = Random.IntRange(1, 6);
			return;
		}

		int cell = route.collisionPos;

		if (Actor.findChar(cell) != null && cell != this.pos) {
			cell = route.path.get(route.dist - 1);
		}

		if (Dungeon.level.avoid[cell] || Actor.findChar(cell) != null) {
			ArrayList<Integer> candidates = new ArrayList<>();
			for (int n : PathFinder.NEIGHBOURS8) {
				int c = route.collisionPos + n;
				if (Dungeon.level.insideMap(c) && Dungeon.level.passable[c] && Actor.findChar(c) == null) {
					candidates.add(c);
				}
			}
			if (!candidates.isEmpty()) {
				cell = Random.element(candidates);
			} else {
				blinkCooldown = Random.IntRange(1, 6);
				return;
			}
		}

		ScrollOfTeleportation.appear(this, cell);
		blinkCooldown = Random.IntRange(1, 6);
	}

	@Override
	public int attackSkill(Char target) {
		return 45 + abyssLevel() * 3;
	}

	@Override
	public int drRoll() {
		int n = 9 + abyssLevel() * 6;
		return super.drRoll() + Random.NormalIntRange(Math.round(0.2f * n), Math.round(0.8f * n));
	}

	@Override
	@SuppressWarnings("unchecked")
	public Item createLoot() {
		Class<? extends Scroll> lootCls;
		do {
			lootCls = (Class<? extends Scroll>) Random.oneOf(Generator.Category.SCROLL.classes);
		} while (lootCls == ScrollOfIdentify.class || lootCls == ScrollOfUpgrade.class);

		return Reflection.newInstance(lootCls);
	}

	private static final String BLINK_CD = "blink_cd";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(BLINK_CD, blinkCooldown);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		blinkCooldown = bundle.getInt(BLINK_CD);
	}
}
