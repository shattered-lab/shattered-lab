/*
 * Shattered Lab, content pack "Warped: weapons II".
 * ForceGlove: from Warped Pixel Dungeon (GabriWar, GPLv3), where it came from Re-ARranged Pixel Dungeon.
 * Tier 6 glove with reach 2: close hits knock the enemy away, and its ability pulls a far enemy in.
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
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Door;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing;
import com.watabou.noosa.Image;
import java.text.DecimalFormat;

public class ForceGlove extends WeaponB {

	{
		image = MeleeBSheet.FORCE_GLOVE;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 1.2f;

		tier = 6;
		RCH = 2;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		int dmg = super.proc( attacker, defender, damage );
		if (Dungeon.level.adjacent( attacker.pos, defender.pos )) {
			dmg = Math.round(damage*0.5f);
			//trace a ballistica to our target (which will also extend past them)
			Ballistica trajectory = new Ballistica(attacker.pos, defender.pos, Ballistica.STOP_TARGET);
			//trim it to just be the part that goes past them
			trajectory = new Ballistica(trajectory.collisionPos, trajectory.path.get(trajectory.path.size()-1), Ballistica.PROJECTILE);
			//knock them back along that ballistica
			WandOfBlastWave.throwChar(defender, trajectory, 20, true, true, attacker);
		}
		return dmg;
	}

	@Override
	public int max(int lvl) {
		return  5*tier +    //30 base
				lvl*tier;   //level scaling
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		if (target == null || target == -1){
			return;
		}
		int range = 4+buffedLvl();
		if (Dungeon.level.distance(hero.pos, target) > range || Dungeon.level.distance(hero.pos, target) <= 1){
			GLog.w(Messages.get(this, "ability_bad_position"));
			return;
		}
		Ballistica chain = new Ballistica(hero.pos, target, Ballistica.STOP_TARGET);
		Char ch = Actor.findChar(target);
		if (ch == null || ch == hero || !Dungeon.level.heroFOV[target]) {
			GLog.w( Messages.get(this, "no_target") );
			return;
		}
		if (ch.properties().contains(Char.Property.IMMOVABLE)) {
			GLog.w( Messages.get(this, "immovable") );
			return;
		}
		int bestPos = -1;
		for (int i : chain.subPath(1, chain.dist)){
			//prefer the earliest point on the path
			if (!Dungeon.level.solid[i]
					&& Actor.findChar(i) == null
					&& (!Char.hasProp(ch, Char.Property.LARGE) || Dungeon.level.openSpace[i])){
				bestPos = i;
				break;
			}
		}
		if (bestPos == -1) {
			GLog.i(Messages.get(this, "does_nothing"));
			return;
		}

		final int pulledPos = bestPos;
		final int finalDist = Dungeon.level.distance(target, bestPos);
		beforeAbilityUsed(hero, ch);
		WandOfBlastWave.BlastWave.blast(target);
		SpatialSound.play(Assets.Sounds.BLAST, target);
		hero.sprite.zap(target);
		Actor.add(new Pushing(ch, ch.pos, pulledPos, new Callback() {
			public void call() {
				ch.pos = pulledPos;
				Dungeon.level.occupyCell(ch);
				Dungeon.observe();
				GameScene.updateFog();
				ch.damage(Random.NormalIntRange(finalDist, 2*finalDist), hero);
				if (ch.isAlive()) {
					Buff.prolong(ch, Paralysis.class, 1 + finalDist/2f);
				} else {
					onAbilityKill(hero, ch);
				}
			}
		}));
		hero.spendAndNext(1f);
		afterAbilityUsed(hero);
	}

	@Override
	public String abilityInfo() {
		int range = levelKnown ? 4+buffedLvl() : 4;
		return Messages.get(this, levelKnown ? "ability_desc" : "typical_ability_desc", range);
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return Integer.toString(4 + level);
	}
}

