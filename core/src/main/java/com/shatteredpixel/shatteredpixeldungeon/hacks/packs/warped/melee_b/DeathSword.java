/*
 * Shattered Lab, content pack "Warped: weapons II".
 * DeathSword: from Warped Pixel Dungeon (GabriWar, GPLv3), where it came from Re-ARranged Pixel Dungeon.
 * Tier 4 unique sword whose level follows the hero's; every kill of a mob near the hero's level adds permanent maximum health (up to a cap).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee_b;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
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
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.watabou.noosa.Image;

public class DeathSword extends WeaponB {

	{
		image = MeleeBSheet.DEATH_SWORD;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1f;
		levelKnown = true;

		tier = 4;
		unique = true;
		bones = false;
	}

	@Override
	public int max(int lvl) {
		return  5*tier +        //20 base, down from 25
				lvl*(tier+1);   //+5 per level
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (attacker instanceof Hero
				&& damage >= defender.HP
				&& defender instanceof Mob
				&& ((Hero) attacker).lvl <= ((Mob) defender).maxLvl + 2) {
			Buff.affect(attacker, MaxHPBoost.class).kill();
		}
		return super.proc(attacker, defender, damage);
	}

	@Override
	public int level() {
		int level = Party.holder(this) == null ? 0 : Party.holder(this).lvl/5;
		if (curseInfusionBonus) level += 1 + level/6;
		return level;
	}

	@Override
	public String desc() {
		if (Dungeon.hero() != null && Dungeon.hero().buff(MaxHPBoost.class) != null) {
			return Messages.get(this, "desc_hero", Dungeon.hero().buff(MaxHPBoost.class).HTBonus(), 15+Dungeon.hero().lvl*5);
		} else {
			return Messages.get(this, "desc");
		}
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	//the stolen health is kept as a permanent boost of the hero's maximum health
	public static class MaxHPBoost extends Buff {
		{
			type = buffType.POSITIVE;
		}

		private int stack = 0;

		public void kill() {
			Hero hero = Party.of(this);
			if (stack >= 15 + hero.lvl*5) return;
			stack++;
			hero.HTBoost++;
			hero.updateHT(true);
		}

		public int HTBonus() {
			return stack;
		}

		@Override
		public boolean act() {
			spend(TICK*100);
			return true;
		}

		@Override
		public int icon() {
			return BuffIndicator.NONE;
		}

		private static final String STACK = "stack";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(STACK, stack);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			stack = bundle.getInt(STACK);
		}
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target){
		return 2;
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	private int boost(int lvl){ return 6 + 2 * lvl; }

	//a reaping: a heavy certain cut, and a quarter of what it takes flows back into the wielder
	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		strike(hero, target, (h, enemy) -> {
			int before = enemy.HP + enemy.shielding();
			if (h.attack( enemy, 1f, augment.damageFactor(boost(buffedLvl())), Char.INFINITE_ACCURACY )){
				int dealt = Math.max( 0, before - (enemy.isAlive() ? enemy.HP + enemy.shielding() : 0) );
				int heal = Math.min( dealt / 4, h.HT - h.HP );
				if (heal > 0){
					h.HP += heal;
					h.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( heal ), FloatingText.HEALING );
				}
				if (enemy.sprite != null) enemy.sprite.emitter().burst( ShadowParticle.UP, 6 );
				Wound.hit( enemy );
				SpatialSound.play( Assets.Sounds.HIT_STRONG, enemy, 1f, 0.8f );
				SpatialSound.play( Assets.Sounds.GHOST, enemy, 0.7f, 1.2f );
				if (!enemy.isAlive()) onAbilityKill( h, enemy );
			}
		});
	}

	@Override
	public String abilityInfo() {
		return boostInfo(boost(levelKnown ? buffedLvl() : 0));
	}

	@Override
	public String upgradeAbilityStat(int level){
		return boostStat(level, boost(level));
	}
}

