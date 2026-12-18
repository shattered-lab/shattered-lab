/* Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class PiraLand extends Mob {

	{
		spriteClass = PiraLandSprite.class;

		//in Boss rush the depth is the fork floor of the festival (21), as the fork's HP formula expects
		HP = HT = 35 * Math.max(1, com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush.rushFloor()
				? com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush.forkDepth() : Dungeon.depth)/5;

		defenseSkill = 15;

		EXP = 8;
		maxLvl = 21;

		state = SLEEPING;
		loot = Gold.class;
		lootChance = 0.6f;
	}

	public boolean supercharged = false;

	@Override
	public void move(int step, boolean travelling) {
		super.move(step, travelling);
		supercharged = Dungeon.level.water[pos];
	}

	private static final String SUPERCHARGED = "supercharged";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(SUPERCHARGED, supercharged);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		supercharged = bundle.getBoolean(SUPERCHARGED);
	}

	@Override
	public float speed() {
		return super.speed() * (supercharged ? 1.1f : 1);
	}

	@Override
	public int damageRoll() {
		return com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush.rushFloor()
				? Random.NormalIntRange(24, 30) : Random.NormalIntRange(12, 18);
	}

	@Override
	public int attackSkill( Char target ) {
		return 20;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 6);
	}
}
