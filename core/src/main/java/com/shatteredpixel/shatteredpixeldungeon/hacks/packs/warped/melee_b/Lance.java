/*
 * Shattered Lab, content pack "Warped: weapons II".
 * Lance: from Warped Pixel Dungeon (GabriWar, GPLv3), where it came from Re-ARranged Pixel Dungeon.
 * Tier 6 lance with reach 2; its Duelist ability dashes, and the next hit lands harder the farther it went.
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
import com.watabou.noosa.Image;
import java.text.DecimalFormat;

public class Lance extends WeaponB {

	{
		image = MeleeBSheet.LANCE;
		hitSound = Assets.Sounds.HIT_STAB;
		hitSoundPitch = 1.2f;

		tier = 6;
		RCH = 2;
	}

	@Override
	public int max(int lvl) {
		return  4*tier +    //24 base
				lvl*tier;   //+6 per +1
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		LanceBuff buff = attacker.buff(LanceBuff.class);
		if (buff != null) {
			damage *= 1+buff.getDamageFactor();
			buff.detach();
		}
		return super.proc( attacker, defender, damage );
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		usesTargeting = false;
		dashAbility(hero, target, this);
	}

	//a dash to an empty cell within range; the next hit is stronger the farther the dash
	public static void dashAbility(Hero hero, Integer target, WeaponB wep){
		if (target == null || target == -1){
			return;
		}
		int range = 3+wep.buffedLvl();
		if (Dungeon.level.distance(hero.pos, target) > range){
			GLog.w(Messages.get(wep, "ability_bad_position"));
			return;
		}
		Ballistica dash = new Ballistica(hero.pos, target, Ballistica.PROJECTILE);
		if (!dash.collisionPos.equals(target)
				|| Actor.findChar(target) != null
				|| (Dungeon.level.solid[target] && !Dungeon.level.passable[target])){
			GLog.w(Messages.get(wep, "ability_bad_position"));
			return;
		}

		wep.before(hero, null);
		Buff.affect(hero, LanceBuff.class).setDamageFactor(1+Dungeon.level.distance(hero.pos, target));
		hero.busy();
		SpatialSound.play(Assets.Sounds.MISS, hero);
		hero.sprite.emitter().start(Speck.factory(Speck.JET), 0.01f, Math.round(4 + 2*Dungeon.level.trueDistance(hero.pos, target)));
		hero.sprite.jump(hero.pos, target, 0, 0.1f, new Callback() {
			@Override
			public void call() {
				if (Dungeon.level.map[hero.pos] == Terrain.OPEN_DOOR) {
					Door.leave( hero.pos );
				}
				hero.pos = target;
				Dungeon.level.occupyCell(hero);
				hero.next();
			}
		});
		wep.after(hero);
	}

	@Override
	public String abilityInfo() {
		int range = levelKnown ? 3+buffedLvl() : 3;
		return Messages.get(this, levelKnown ? "ability_desc" : "typical_ability_desc", range);
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return Integer.toString(3 + level);
	}

	public static class LanceBuff extends Buff {

		{
			type = buffType.NEUTRAL;
			announced = false;
		}

		float damageFactor = 0;
		float maxDamage = 2f;

		public void setDamageFactor(float amount) {
			damageFactor = Math.min(maxDamage, damageFactor + 0.05f * amount);
		}

		public float getDamageFactor() {
			return damageFactor;
		}

		@Override
		public int icon() {
			return BuffIndicator.WEAPON;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0.2f, 1f, 0.2f);
		}

		@Override
		public float iconFadePercent() {
			return Math.max(0, 1f - damageFactor / maxDamage);
		}

		@Override
		public boolean act() {
			damageFactor -= 0.05f*TICK;
			spend(TICK);
			if (damageFactor <= 0) {
				detach();
			}
			//the buff is the lance's: it goes when no lance is in hand
			if (target instanceof Hero){
				Hero h = (Hero) target;
				if (!(h.belongings.weapon instanceof Lance || h.belongings.weapon instanceof LanceNShield
						|| h.belongings.secondWep instanceof Lance || h.belongings.secondWep instanceof LanceNShield)) {
					detach();
				}
			}
			return true;
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", new DecimalFormat("#.##").format(1+getDamageFactor()));
		}

		private static final String DAMAGE = "damage";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(DAMAGE, damageFactor);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			damageFactor = bundle.getFloat(DAMAGE);
		}
	}
}

