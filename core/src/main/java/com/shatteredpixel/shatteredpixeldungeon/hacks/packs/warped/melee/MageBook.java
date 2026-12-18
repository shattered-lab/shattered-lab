/*
 * Shattered Lab, content pack "Warped: melee weapons".
 * MageBook: from Warped Pixel Dungeon (GabriWar, GPLv3), via Sprouted Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.effects.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.*;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class MageBook extends PackWeapon {

	{
		image = MeleeSheet.MAGEBOOK;
		hitSound = Assets.Sounds.HIT;
		hitSoundPitch = 1.1f;

		tier = 1;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (Random.Int(100) < 15) {
			Buff.prolong(defender, Paralysis.class, 2);
		}
		return super.proc(attacker, defender, damage);
	}

	//a bolt of the book's own magic, 3 tiles, cannot miss, ignores armour
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		if (target == null) return;
		Ballistica bolt = new Ballistica(hero.pos, target, Ballistica.MAGIC_BOLT);
		int cell = bolt.collisionPos;
		final Char enemy = Actor.findChar(cell);
		if (enemy == null || enemy == hero || hero.isCharmedBy(enemy) || !Dungeon.level.heroFOV[cell]){
			GLog.w(Messages.get(MeleeWeapon.class, "ability_no_target"));
			return;
		}
		if (Dungeon.level.distance(hero.pos, cell) > 3){
			GLog.w(Messages.get(MeleeWeapon.class, "ability_target_range"));
			return;
		}
		beforeAbilityUsed(hero, enemy);
		com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator.target(enemy);
		int dmg = damageRoll(hero) + augment.damageFactor(2 + buffedLvl());
		dmg = proc(hero, enemy, dmg);
		enemy.damage(dmg, this);
		hero.sprite.zap(cell);
		MagicMissile.boltFromChar(hero.sprite.parent, MagicMissile.MAGIC_MISSILE, hero.sprite, cell, null);
		SpatialSound.play(Assets.Sounds.ZAP, hero, 1f, 1.1f);
		SpatialSound.play(Assets.Sounds.READ, hero, 0.6f, 1.3f);
		if (enemy.sprite != null) enemy.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 4);
		Invisibility.dispel();
		if (!enemy.isAlive()) onAbilityKill(hero, enemy);
		hero.spendAndNext(hero.attackDelay());
		afterAbilityUsed(hero);
	}

	@Override
	public String abilityInfo() {
		return boostInfo(2 + (levelKnown ? buffedLvl() : 0));
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return boostStat(level, 2 + level);
	}
}
