/*
 * Shattered Lab, content pack "Summoning: Abyss".
 * Trappet: ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3),
 * based on Shattered Pixel Dungeon by Evan Debenham (actors/mobs/Trappet.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.abyss;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.CorrosionTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.CursingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DisarmingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DisintegrationTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DistortionTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FlashingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FrostTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GrimTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GuardianTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.PitfallTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.RockfallTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.StormTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.WarpingTrap;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class Trappet extends AbyssalMob implements Callback {

	private static final float TIME_TO_ZAP = 1f;

	{
		spriteClass = AbyssSprites.TrappetSprite.class;

		HP = HT = 125;
		defenseSkill = 36;
		viewDistance = Light.DISTANCE;

		EXP = 20;
		maxLvl = 30;

		loot = Gold.class;
		lootChance = 0.45f;

		properties.add(Property.DEMONIC);
		properties.add(Property.UNDEAD);
	}

	@Override
	public int attackSkill(Char target) {
		return 34 + abyssLevel();
	}

	@Override
	public int drRoll() {
		int n = 7 + abyssLevel() * 10;
		return super.drRoll() + Random.NormalIntRange(Math.round(0.2f * n), Math.round(0.8f * n));
	}

	@Override
	protected boolean canAttack(Char enemy) {
		return new Ballistica(pos, enemy.pos, Ballistica.MAGIC_BOLT).collisionPos == enemy.pos;
	}

	@Override
	protected boolean doAttack(Char enemy) {
		if (sprite != null && (sprite.visible || (enemy.sprite != null && enemy.sprite.visible))) {
			sprite.zap(enemy.pos);
			return false;
		} else {
			zap();
			return true;
		}
	}

	@SuppressWarnings("unchecked")
	protected static final Class<? extends Trap>[] TRAPS = new Class[]{
			FrostTrap.class, StormTrap.class, CorrosionTrap.class, CalamityTrap.class, DisintegrationTrap.class,
			RockfallTrap.class, FlashingTrap.class, GuardianTrap.class, AbyssFlameTrap.class,
			DisarmingTrap.class, WraithTrap.class, WarpingTrap.class, CursingTrap.class, GrimTrap.class,
			PitfallTrap.class, DistortionTrap.class
	};

	private static ArrayList<Integer> spawningPoints(int center) {
		ArrayList<Integer> points = new ArrayList<>();
		for (int n : PathFinder.NEIGHBOURS8) {
			int cell = center + n;
			if (Dungeon.level.insideMap(cell)
					&& Dungeon.level.passable[cell]
					&& Actor.findChar(cell) == null
					&& Party.heroAt(cell) == null) {
				points.add(cell);
			}
		}
		return points;
	}

	public void zap() {
		spend(TIME_TO_ZAP);
		Invisibility.dispel(this);
		Char enemy = this.enemy;
		if (enemy == null) return;

		if (hit(this, enemy, true)) {
			ArrayList<Integer> points = spawningPoints(enemy.pos);
			if (!points.isEmpty()) {
				Trap t = Reflection.newInstance(Random.element(TRAPS));
				int cell = Random.element(points);
				Dungeon.level.setTrap(t, cell);
				Dungeon.level.map[t.pos] = t.visible ? Terrain.TRAP : Terrain.SECRET_TRAP;
				t.reveal();
			} else {
				Trap t = Reflection.newInstance(Random.element(TRAPS));
				Dungeon.level.setTrap(t, enemy.pos);
				t.activate();
			}

			if (Party.isHero(enemy) && !enemy.isAlive()) {
				//the trap itself already called Dungeon.fail; a second call (as the fork does) wrote a second rankings record
				Badges.validateDeathFromEnemyMagic();
				GLog.n(Messages.get(this, "bolt_kill"));
			}
		} else if (enemy.sprite != null) {
			enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
		}
	}

	public void onZapComplete() {
		zap();
		next();
	}

	@Override
	public void call() {
		next();
	}

	@Override
	public Item createLoot() {
		//the fork's Gold.goldFromEnemy(): (10 + 10*depth .. 17 + 13*depth), Adventurer x0.75 has no hero class here
		Gold g = new Gold();
		g.quantity(Random.Int(10 + Dungeon.depth * 10, 17 + Dungeon.depth * 13));
		return g;
	}
}
