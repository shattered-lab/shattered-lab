/*
 * Shattered Lab, content pack "Warped: weapons II".
 * Spade: from Warped Pixel Dungeon (GabriWar, GPLv3), where it came from Re-ARranged Pixel Dungeon.
 * Tier 5 unique battle spade: quick, digs like the shovel, and its ability hurls a boulder at an enemy.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee_b;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.effects.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.*;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee.PackWeapon;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;

public class Spade extends Shovel {

	{
		defaultAction = AC_DIG;

		image = MeleeBSheet.SPADE;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1.1f;

		tier = 5;
		DLY = 0.8f; //1.25x speed

		unique = true;
		bones = false;
	}

	private static final int THROW_RANGE = 3;

	@Override
	protected int baseChargeUse(Hero hero, Char target){
		return 2;
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	protected int boulderBoost(int lvl){
		return 6 + lvl;
	}

	//a boulder dug out of the floor and thrown: a heavy hit that shoves the target back a tile
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		if (target == null) return;
		Char enemy = Actor.findChar(target);
		if (enemy == null || enemy == hero || hero.isCharmedBy(enemy) || !Dungeon.level.heroFOV[target]) {
			GLog.w(Messages.get(MeleeWeapon.class, "ability_no_target"));
			return;
		}
		Ballistica traj = new Ballistica(hero.pos, target, Ballistica.PROJECTILE);
		if (traj.collisionPos.intValue() != target.intValue() || Dungeon.level.distance(hero.pos, target) > THROW_RANGE){
			GLog.w(Messages.get(MeleeWeapon.class, "ability_target_range"));
			return;
		}
		beforeAbilityUsed(hero, enemy);

		CellEmitter.bottom(hero.pos).burst(EarthParticle.FACTORY, 8);
		SpatialSound.play(Assets.Sounds.TRAMPLE, hero, 1f, 0.9f);
		hero.sprite.zap(target);
		int dmg = augment.damageFactor(damageRoll(hero)) + augment.damageFactor(boulderBoost(buffedLvl()));
		dmg = proc(hero, enemy, dmg);
		enemy.damage(dmg, this);
		SpatialSound.play(Assets.Sounds.ROCKS, enemy, 1f, 1.1f);
		CellEmitter.get(target).burst(EarthParticle.FACTORY, 6);
		PixelScene.shake(2, 0.3f);
		if (enemy.isAlive()){
			Ballistica push = new Ballistica(enemy.pos, enemy.pos + (enemy.pos - hero.pos), Ballistica.MAGIC_BOLT);
			WandOfBlastWave.throwChar(enemy, push, 1, false, true, this);
		} else {
			onAbilityKill(hero, enemy);
		}

		Invisibility.dispel();
		hero.spendAndNext(hero.attackDelay());
		afterAbilityUsed(hero);
	}

	@Override
	public String abilityInfo() {
		int boost = boulderBoost(levelKnown ? buffedLvl() : 0);
		return boostInfo(boost, THROW_RANGE);
	}

	@Override
	public String upgradeAbilityStat(int level){
		return boostStat(level, boulderBoost(level));
	}
}

