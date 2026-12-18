/*
 * Shattered Lab, content pack "Warped: weapons II".
 * MinersTool: from Warped Pixel Dungeon (GabriWar, GPLv3), where it came from Re-ARranged Pixel Dungeon.
 * Tier 5 unique spade-pickaxe: strong against the inorganic, and its ability brings the roof down on every enemy nearby.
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

public class MinersTool extends Spade {

	{
		defaultAction = AC_DIG;

		image = MeleeBSheet.MINERS_TOOL;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1.1f;

		tier = 5;
		DLY = 0.8f; //1.25x speed

		unique = true;
		bones = false;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		int dmg = super.proc( attacker, defender, damage );
		if (defender.properties().contains(Char.Property.INORGANIC)) dmg *= 1.25f;
		return dmg;
	}

	private static final int COLLAPSE_RANGE = 2;

	@Override
	public String targetingPrompt() {
		return null;
	}

	private int rockBoost(int lvl){
		return 4 + lvl;
	}

	//the roof comes down on every enemy within 2 tiles: rocks fall and what stands under them is crippled
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		ArrayList<Char> struck = enemiesNear(hero, COLLAPSE_RANGE);
		if (struck.isEmpty()){
			GLog.w(Messages.get(MeleeWeapon.class, "ability_no_target"));
			return;
		}
		beforeAbilityUsed(hero, null);

		hero.sprite.operate(hero.pos);
		SpatialSound.play(Assets.Sounds.ROCKS, hero, 1f, 0.8f);
		PixelScene.shake(4, 0.6f);
		for (int n : PathFinder.NEIGHBOURS9){
			int c = hero.pos + n;
			if (c >= 0 && c < Dungeon.level.length() && !Dungeon.level.solid[c] && Dungeon.level.heroFOV[c]){
				CellEmitter.get(c).burst(EarthParticle.FACTORY, 3);
			}
		}
		for (Char ch : struck){
			CellEmitter.get(ch.pos).burst(Speck.factory(Speck.ROCK), 4);
			int dmg = Math.round(augment.damageFactor(damageRoll(hero)) * 0.75f) + augment.damageFactor(rockBoost(buffedLvl()));
			dmg = proc(hero, ch, dmg);
			ch.damage(dmg, this);
			if (ch.isAlive()){
				Buff.prolong(ch, Cripple.class, 2f);
			} else {
				onAbilityKill(hero, ch);
			}
		}

		Invisibility.dispel();
		hero.spendAndNext(hero.attackDelay());
		afterAbilityUsed(hero);
	}

	@Override
	public String abilityInfo() {
		int boost = rockBoost(levelKnown ? buffedLvl() : 0);
		int lo = Math.round((levelKnown ? augment.damageFactor(min()) : min(0))*0.75f)+boost;
		int hi = Math.round((levelKnown ? augment.damageFactor(max()) : max(0))*0.75f)+boost;
		return Messages.get(this, levelKnown ? "ability_desc" : "typical_ability_desc", lo, hi, COLLAPSE_RANGE);
	}

	@Override
	public String upgradeAbilityStat(int level){
		int boost = rockBoost(level);
		return (Math.round(augment.damageFactor(min(level))*0.75f)+boost) + "-" + (Math.round(augment.damageFactor(max(level))*0.75f)+boost);
	}
}

