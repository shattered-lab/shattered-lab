/*
 * Shattered Lab, content pack "Summoning: Abyss".
 * GhostChicken: ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3),
 * based on Shattered Pixel Dungeon by Evan Debenham (actors/mobs/GhostChicken.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.abyss;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

public class GhostChicken extends AbyssalMob {

	{
		spriteClass = AbyssSprites.GhostChickenSprite.class;

		HP = HT = 4;
		defenseSkill = 40;
		baseSpeed = 3f;

		EXP = 20;
		maxLvl = 30;

		lootChance = 0.1f;

		properties.add(Property.DEMONIC);
		properties.add(Property.UNDEAD);
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(1 + abyssLevel() * 2, 4 + abyssLevel() * 4);
	}

	@Override
	public int attackProc(Char enemy, int damage) {
		Buff.prolong(enemy, TimedShrink.class, 2.5f + abyssLevel() * 2.5f);
		return super.attackProc(enemy, damage);
	}

	@Override
	public int attackSkill(Char target) {
		return 42;
	}

	//4.0.2 asks isInvulnerable twice per damage call (Mob.damage and Char.damage), the fork once: count one per hit
	private boolean inDamage, hitCounted;

	@Override
	public void damage(int dmg, Object src) {
		inDamage = true;
		hitCounted = false;
		try {
			super.damage(dmg, src);
		} finally {
			inDamage = false;
		}
	}

	@Override
	public boolean isInvulnerable(Class effect) {
		if (inDamage) {
			if (hitCounted) return true;
			hitCounted = true;
		}
		if (isAlive()) {
			HP--;
			if (HP <= 0) {
				die(Dungeon.hero());
			} else if (Dungeon.hero() != null) {
				aggro(Dungeon.hero());
			}
		}
		return true;
	}

	@Override
	public void hitSound(float pitch) {
		Sample.INSTANCE.play(Assets.Sounds.PUFF, 1, pitch);
	}

	@Override
	public float attackDelay() {
		return super.attackDelay() * 0.25f;
	}

	@Override
	public Item createLoot() {
		return Generator.random();
	}
}
