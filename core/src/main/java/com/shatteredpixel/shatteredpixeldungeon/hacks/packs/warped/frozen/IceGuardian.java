/*
 * Shattered Lab, content pack "Warped: Frozen Caves".
 * IceGuardian: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon by Evan
 * Debenham), which took it from Remixed Dungeon's ice caves (NYRDS). Half of an interlocking pair: each
 * guardian broken tears 150 health out of its core, and while the core lives the ice reforms guardians, up
 * to four at a time.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.frozen;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class IceGuardian extends Mob {

	public static final int CORE_DAMAGE_ON_DEATH = 150;

	{
		spriteClass = FrozenSprites.IceGuardianSprite.class;

		HP = HT = 70;
		defenseSkill = 30;

		baseSpeed = 0.7f;

		EXP = 5;
		maxLvl = 10;

		loot = MysteryMeat.class;
		lootChance = 0.2f / 4f;

		properties.add(Property.ICY);
		properties.add(Property.INORGANIC);

		immunities.add(Paralysis.class);
		immunities.add(ToxicGas.class);
		immunities.add(Terror.class);
		immunities.add(Amok.class);
		immunities.add(Blindness.class);
		immunities.add(MagicalSleep.class);
		immunities.add(Grim.class);
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(10, 15);
	}

	@Override
	public int attackSkill(Char target) {
		return 31;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 14);
	}

	@Override
	public void die(Object cause) {
		super.die(cause);

		//the core feels every guardian that falls, and reforms what it can
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (mob instanceof IceGuardianCore && mob.isAlive()) {
				mob.damage(CORE_DAMAGE_ON_DEATH, this);
				if (mob.isAlive()) {
					while (IceGuardianCore.guardians() < IceGuardianCore.MAX_GUARDIANS) {
						if (!reform(mob.pos)) break;
					}
				}
			}
		}
	}

	//a fresh guardian next to where this one fell, or else as close to the core as there is room;
	//false only if nothing within 3 steps of the core is free
	private boolean reform(int corePos) {
		int cell = freeNear(pos, 1);
		if (cell == -1) cell = freeNear(corePos, 3);
		if (cell == -1) return false;

		IceGuardian spawned = new IceGuardian();
		spawned.pos = cell;
		spawned.state = spawned.HUNTING;
		GameScene.add(spawned);
		CellEmitter.get(cell).burst(Speck.factory(Speck.LIGHT), 4);
		if (Dungeon.level.heroFOV[cell]) {
			GLog.w(Messages.get(IceGuardianCore.class, "form"));
		}
		return true;
	}

	private static int freeNear(int center, int range) {
		PathFinder.buildDistanceMap(center, BArray.not(Dungeon.level.solid, null), range);
		int best = -1;
		for (int c = 0; c < Dungeon.level.length(); c++) {
			if (PathFinder.distance[c] == Integer.MAX_VALUE || c == center) continue;
			if (!Dungeon.level.passable[c] || Dungeon.level.solid[c] || Actor.findChar(c) != null) continue;
			if (best == -1 || PathFinder.distance[c] < PathFinder.distance[best]) best = c;
		}
		return best;
	}
}
