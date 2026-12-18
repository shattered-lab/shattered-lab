/*
 * Shattered Lab, content pack "Warped: Frozen Caves".
 * BrownWolf: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon by Evan Debenham),
 * ported there from Unleashed Pixel Dungeon (FthrNature). A wolf of the Frozen Caves: waking one calls the
 * rest of the pack. The fork's hides and overworld herds (Warped-only systems) are left out.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.frozen;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.watabou.utils.Random;

public class BrownWolf extends Mob {

	{
		spriteClass = FrozenSprites.BrownWolfSprite.class;

		HP = HT = 110;
		defenseSkill = 26;

		EXP = 12;
		maxLvl = 29;

		loot = MysteryMeat.class;
		lootChance = 0.2f / 4f;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(20, 35);
	}

	@Override
	public int attackSkill(Char target) {
		return 38;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 18);
	}

	//waking one wolf calls the rest of the pack
	@Override
	protected boolean act() {
		boolean justAlerted = alerted;
		boolean result = super.act();

		if (justAlerted && Dungeon.level != null) {
			for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
				if (mob instanceof BrownWolf && mob != this && mob.isAlive()) {
					mob.beckon(target);
				}
			}
		}
		return result;
	}
}
