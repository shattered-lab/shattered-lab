/*
 * Shattered Lab, content pack "Warped: melee weapons".
 * MageStaff: from Warped Pixel Dungeon (GabriWar, GPLv3), via Sprouted Pixel Dungeon.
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

public class MageStaff extends PackWeapon {

	{
		image = MeleeSheet.MAGE_STAFF;
		hitSound = Assets.Sounds.HIT;
		hitSoundPitch = 1f;

		tier = 2;
		DLY = 1.5f; //~0.67x speed
	}

	@Override
	public int max(int lvl) {
		return  7*(tier+1) +    //21 base, up from 15
				lvl*(tier+1);   //scaling unchanged
	}

	//a bolt of force down a line of 3: cannot miss, ignores armour, shoves the target one step back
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
		MagicMissile.boltFromChar(hero.sprite.parent, MagicMissile.FORCE, hero.sprite, cell, null);
		SpatialSound.play(Assets.Sounds.ZAP, hero, 1f, 0.8f);
		SpatialSound.play(Assets.Sounds.HIT_MAGIC, enemy, 1f, 1f);
		if (enemy.isAlive() && !Pushing.pushingExistsForChar(enemy)){
			int from = bolt.dist > 0 ? bolt.path.get(bolt.dist - 1) : hero.pos;
			Ballistica shove = new Ballistica(cell, cell + (cell - from), Ballistica.MAGIC_BOLT);
			com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave.throwChar(enemy, shove, 1, true, false, hero);
		}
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
