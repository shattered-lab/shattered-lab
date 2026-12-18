/*
 * Shattered Lab, content pack "Warped: Frozen Caves".
 * IceGuardianCore: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon by Evan
 * Debenham), which took it from Remixed Dungeon's ice caves (NYRDS). The other half of the guardian pair,
 * on the branch's third floor: enormous health, but it loses 150 every time one of its guardians breaks,
 * and takes them all down with it when it falls. It carries the ice key for the caged kobold.
 *
 * Changes from the fork: no boss badge, and its drops (ice key, wand of frost +1) only in the Frozen Caves,
 * not when summoned in the Library.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.frozen;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class IceGuardianCore extends Mob {

	public static final int MAX_GUARDIANS = 4;

	{
		spriteClass = FrozenSprites.IceGuardianCoreSprite.class;

		HP = HT = 1000;
		defenseSkill = 10;

		baseSpeed = 0.5f;

		EXP = 25;
		maxLvl = 30;

		properties.add(Property.BOSS);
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
		return Random.NormalIntRange(13, 23);
	}

	@Override
	public int attackSkill(Char target) {
		return 26;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 11);
	}

	public static int guardians() {
		int n = 0;
		for (Mob mob : Dungeon.level.mobs) {
			if (mob instanceof IceGuardian && mob.isAlive()) n++;
		}
		return n;
	}

	@Override
	public void notice() {
		super.notice();
		if (!BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss(this);
		}
	}

	@Override
	public void damage(int dmg, Object src) {
		if (isAlive() && !BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss(this);
		}
		super.damage(dmg, src);
	}

	@Override
	public void die(Object cause) {
		super.die(cause);

		//without the core the ice holding the guardians together lets go
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (mob instanceof IceGuardian && mob.isAlive()) {
				mob.die(cause);
			}
		}

		if (Dungeon.level instanceof FrozenLevel) {
			Dungeon.level.drop(new IceKey(), pos).sprite.drop();
			Dungeon.level.drop(new WandOfFrost().upgrade(), pos).sprite.drop();
		}
		GameScene.bossSlain();

		yell(Messages.get(this, "die"));
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (state == HUNTING) BossHealthBar.assignBoss(this);
	}
}
