/*
 * Shattered Lab, content pack "Warped: weapons II".
 * UnholyBible: from Warped Pixel Dungeon (GabriWar, GPLv3), where it came from Re-ARranged Pixel Dungeon.
 * Tier 4, every hit curses the enemy with a random affliction; its ability makes the wielder strike harder and surer.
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
import com.watabou.noosa.Image;

public class UnholyBible extends WeaponB {

	{
		image = MeleeBSheet.UNHOLY_BIBLE;
		hitSound = Assets.Sounds.HIT;
		hitSoundPitch = 1.1f;

		tier = 4;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		switch (Random.Int(15)) {
			case 0: case 1: default:
				Buff.affect( defender, Weakness.class, 3f );
				break;
			case 2: case 3:
				Buff.affect( defender, Vulnerable.class, 3f );
				break;
			case 4:
				Buff.affect( defender, Cripple.class, 3f );
				break;
			case 5:
				Buff.affect( defender, Blindness.class, 3f );
				break;
			case 6:
				Buff.affect( defender, Terror.class, 3f );
				break;
			case 7: case 8: case 9:
				Buff.affect( defender, Amok.class, 3f );
				break;
			case 10: case 11:
				Buff.affect( defender, Slow.class, 3f );
				break;
			case 12: case 13:
				Buff.affect( defender, Hex.class, 3f );
				break;
			case 14:
				Buff.affect( defender, Paralysis.class, 3f );
				break;
		}
		if (Random.Float() < Math.min(0.01f*(1+buffedLvl()), 0.1f)) { //1% base, +1% per lvl, max 10%
			Buff.affect( defender, Doom.class );
		}
		if (attacker.buff(Demon.class) != null) {
			damage = Math.round(damage * 1.33f);
		}
		return super.proc(attacker, defender, damage);
	}

	@Override
	public float accuracyFactor(Char owner, Char target) {
		if (owner.buff(Demon.class) != null) return Char.INFINITE_ACCURACY;
		return super.accuracyFactor(owner, target);
	}

	@Override
	public int max(int lvl) {
		return  3*(tier) +          //12 base
				lvl*(tier-1);       //+3 per level
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		beforeAbilityUsed(hero, null);
		Buff.prolong(hero, Demon.class, 5+buffedLvl());
		((HeroSprite)hero.sprite).read();
		SpellSprite.show(hero, SpellSprite.BERSERK);
		hero.sprite.centerEmitter().start( Speck.factory( Speck.SCREAM ), 0.3f, 3 );
		SpatialSound.play( Assets.Sounds.CHALLENGE, hero );
		SpatialSound.play( Assets.Sounds.READ, hero );
		hero.spendAndNext(Actor.TICK);
		afterAbilityUsed(hero);
	}

	@Override
	public String targetingPrompt() {
		return null;
	}

	@Override
	public String abilityInfo() {
		int duration = levelKnown ? 6+buffedLvl() : 6;
		return Messages.get(this, levelKnown ? "ability_desc" : "typical_ability_desc", duration);
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return Integer.toString(6 + level);
	}

	//while it lasts, the wielder of the Unholy Bible never misses and hits a third harder
	public static class Demon extends FlavourBuff {

		{
			announced = true;
			type = buffType.POSITIVE;
		}

		@Override
		public int icon() {
			return BuffIndicator.WEAPON;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0.8f, 0.1f, 0.1f);
		}

		@Override
		public float iconFadePercent() {
			return Math.max(0, (6 - visualcooldown()) / 6);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", dispTurns());
		}
	}
}

