/*
 * Shattered Lab, content pack "Warped: melee weapons".
 * LargeSword: from Warped Pixel Dungeon (GabriWar, GPLv3), via Re-ARranged Pixel Dungeon.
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
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class LargeSword extends PackWeapon {

	{
		image = MeleeSheet.LARGE_SWORD;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 0.8f;

		tier = 5;
		DLY = 2f; //0.5x speed
	}

	@Override
	public int max(int lvl) {
		return  Math.round(6.67f*(tier+1)) +    //40 base, up from 30
				lvl*Math.round(1.33f*(tier+1)); //+8 per level, up from +6
	}

	@Override
	public float accuracyFactor(Char owner, Char target) {
		float acc = super.accuracyFactor(owner, target);
		LargeSwordBuff buff = owner.buff(LargeSwordBuff.class);
		return buff == null ? acc : acc * buff.accuracyFactor;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		LargeSwordBuff buff = attacker.buff(LargeSwordBuff.class);
		if (buff != null) {
			damage *= buff.damageFactor;
			if (buff.damageFactor > 2) {
				for (int k : PathFinder.NEIGHBOURS8){
					Char ch = Actor.findChar( defender.pos+k );
					if (ch != null && ch != attacker && ch.alignment != Char.Alignment.ALLY){
						ch.damage(Math.round(damage * 0.4f), attacker);
					}
				}
				com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave.BlastWave.blast(defender.pos);
				SpatialSound.play( Assets.Sounds.BLAST, defender.pos );
			}
			buff.detach();
		}
		return super.proc( attacker, defender, damage );
	}

	//winds up: every stack raises the next hit's damage and accuracy, up to a cap that grows with the sword
	@Override
	public String targetingPrompt() {
		return null;
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		beforeAbilityUsed(hero, null);
		Buff.affect(hero, LargeSwordBuff.class).stack(buffedLvl(), 4 + buffedLvl());
		hero.sprite.operate(hero.pos);
		hero.spendAndNext(Actor.TICK);
		afterAbilityUsed(hero);
	}

	@Override
	public String abilityInfo() {
		return Messages.get(this, levelKnown ? "ability_desc" : "typical_ability_desc", 4 + (levelKnown ? buffedLvl() : 0));
	}

	public static class LargeSwordBuff extends Buff {

		{
			type = buffType.NEUTRAL;
			announced = false;
		}

		float damageFactor = 1;
		float accuracyFactor = 1;
		float maxDamage = 1;
		float maxAccuracy = 1;
		int stacks = 0;
		int pos = -1;

		public void stack(int lvl, int amount) {
			stacks += amount;
			maxDamage = 1.80f + 0.20f * (lvl + 1);
			maxAccuracy = 1.40f + 0.10f * (lvl + 1);
			damageFactor = Math.min(maxDamage, damageFactor + 0.20f * amount);
			accuracyFactor = Math.min(maxAccuracy, accuracyFactor + 0.10f * amount);
		}

		@Override
		public int icon() {
			return BuffIndicator.WEAPON;
		}

		@Override
		public void tintIcon(com.watabou.noosa.Image icon) {
			if (damageFactor <= 1.2f){
				icon.hardlight(0.5f, 1, 0);
			} else if (damageFactor <= 1.4f) {
				icon.hardlight(1, 1, 0);
			} else if (damageFactor <= 1.6f){
				icon.hardlight(1, 0.67f, 0);
			} else if (damageFactor <= 1.8f){
				icon.hardlight(1, 0.33f, 0);
			} else {
				icon.hardlight(1, 0, 0);
			}
		}

		@Override
		public float iconFadePercent() {
			return Math.max(0, 1 - (damageFactor - 1) / (maxDamage - 1));
		}

		//the stance is lost when the wielder moves or puts the sword away
		@Override
		public boolean act() {
			if (pos == -1) pos = target.pos;
			Hero hero = target instanceof Hero ? (Hero) target : null;
			if (pos != target.pos
					|| hero == null
					|| !(hero.belongings.weapon instanceof LargeSword || hero.belongings.secondWep instanceof LargeSword)) {
				detach();
				return true;
			}
			spend(TICK);
			return true;
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc",
					stacks,
					Math.round((damageFactor - 1) * 100),
					Math.round((maxDamage - 1) * 100),
					Math.round((accuracyFactor - 1) * 100),
					Math.round((maxAccuracy - 1) * 100));
		}

		private static final String DAMAGE_FACTOR = "damageFactor";
		private static final String ACCURACY_FACTOR = "accuracyFactor";
		private static final String MAX_DAMAGE = "maxDamage";
		private static final String MAX_ACCURACY = "maxAccuracy";
		private static final String STACKS = "stacks";
		private static final String POS = "pos";

		@Override
		public void storeInBundle(com.watabou.utils.Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(DAMAGE_FACTOR, damageFactor);
			bundle.put(ACCURACY_FACTOR, accuracyFactor);
			bundle.put(MAX_DAMAGE, maxDamage);
			bundle.put(MAX_ACCURACY, maxAccuracy);
			bundle.put(STACKS, stacks);
			bundle.put(POS, pos);
		}

		@Override
		public void restoreFromBundle(com.watabou.utils.Bundle bundle) {
			super.restoreFromBundle(bundle);
			damageFactor = bundle.getFloat(DAMAGE_FACTOR);
			accuracyFactor = bundle.getFloat(ACCURACY_FACTOR);
			maxDamage = bundle.getFloat(MAX_DAMAGE);
			maxAccuracy = bundle.getFloat(MAX_ACCURACY);
			stacks = bundle.getInt(STACKS);
			pos = bundle.getInt(POS);
		}
	}
}
