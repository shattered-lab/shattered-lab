/*
 * Shattered Lab. Adapted from Sprouted Pixel Dungeon by dachhack, GPL-3.0-or-later.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class ZotPhase extends Mob {
	// Use the original arena depth instead of the arena's Lab room id.
	private static final int FORK_DEPTH = 99;
	int owner = -1;

	{
		spriteClass = ZotSprites.Phase.class;
		HP = HT = 1000;
		defenseSkill = 40 + FORK_DEPTH / 2;
		baseSpeed = 2f;
		EXP = 36;
		maxLvl = Integer.MAX_VALUE - 10;
		loot = Generator.Category.SCROLL;
		lootChance = .33f;
		resistances.add(Electricity.class);
	}

	@Override public int damageRoll() { return Random.NormalIntRange(115, 160 + FORK_DEPTH / 2); }
	@Override public int attackSkill(Char target) { return 100 + FORK_DEPTH; }
	@Override public float attackDelay() { return .5f; }
	@Override public int drRoll() { return super.drRoll() + 4; }
	@Override public void damage(int damage, Object source) { super.damage(Zot.guardedDamage(damage, source), source); }

	@Override
	protected boolean canAttack(Char enemy) {
		return super.canAttack(enemy) || new Ballistica(pos, enemy.pos, Ballistica.PROJECTILE).collisionPos == enemy.pos;
	}

	@Override
	protected boolean doAttack(Char enemy) {
		if (Dungeon.level.adjacent(pos, enemy.pos)) return super.doAttack(enemy);

		spend(2f);
		Invisibility.dispel(this);
		boolean visible = sprite != null && (Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[enemy.pos]);
		if (hit(this, enemy, true)) {
			int damage = Random.IntRange(80 + FORK_DEPTH, 160 + 2 * FORK_DEPTH);
			if (Dungeon.level.water[enemy.pos] && !enemy.flying) damage = (int) (damage * 1.5f);
			enemy.damage(damage, new Electricity());
			if (enemy.sprite != null && visible) {
				enemy.sprite.centerEmitter().burst(SparkParticle.FACTORY, 3);
				enemy.sprite.flash();
			}
			if (Party.isHero(enemy)) {
				PixelScene.shake(2, .3f);
				if (!enemy.isAlive()) {
					Dungeon.fail(this);
					GLog.n(Messages.get(this, "kill", name()));
				}
			}
		} else if (enemy.sprite != null && visible) {
			enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
		}
		if (visible) {
			sprite.zap(enemy.pos, this::next);
			return false;
		}
		return true;
	}

	@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("zot_owner", owner); }
	@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); owner = b.getInt("zot_owner"); }
}
