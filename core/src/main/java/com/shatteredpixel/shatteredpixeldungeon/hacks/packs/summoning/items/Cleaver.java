/*
 * Shattered Lab, content pack "Summoning: items".
 * Cleaver: from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Melee weapon, tier 2: clumsy, but a hit can behead a wounded enemy outright (done in proc, the fork did it in the damage roll). Not ported: its no surprise attacks, which need a change to the hero; the warrior special is replaced by a Duelist ability.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.effects.Wound;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee.PackWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.utils.Random;

public class Cleaver extends PackWeapon {

	{
		image = SummonSheet.CLEAVER;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 0.8f;

		tier = 2;
		ACC = 0.66f; //0.66x accuracy
	}

	@Override
	public int min(int lvl) {
		return tier - 1 + lvl / 2;
	}

	@Override
	public int max(int lvl) {
		//10 base, down from 15
		return 5 * tier + lvl * 3;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (attacker instanceof Hero && defender instanceof Mob && !defender.isImmune(Grim.class)) {
			int left = defender.HP - damage;
			//no point in rolling if the enemy is dead already
			if (left > 0) {
				//scales from 0 to 40% by how low the enemy's health is, plus 5% per level
				float maxChance = 0.4f + 0.05f * Math.max(0, buffedLvl());
				float low = (defender.HT - left) / (float) defender.HT;
				if (Random.Float() < maxChance * low * low) {
					//what is left of the enemy, less if it resists such magic
					damage += Math.round(left * defender.resist(Grim.class));
				}
			}
		}
		return super.proc(attacker, defender, damage);
	}

	//a heavy chop: unmissable and half again as strong as a normal hit
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		strike(hero, target, (h, enemy) -> {
			if (h.attack(enemy, 1.5f, 0, Char.INFINITE_ACCURACY)) {
				Wound.hit(enemy);
				PixelScene.shake(2, 0.25f);
				SpatialSound.play(Assets.Sounds.HIT_SLASH, enemy, 1f, 0.7f);
			}
			if (!enemy.isAlive()) onAbilityKill(h, enemy);
		});
	}

	@Override
	public String abilityInfo() {
		return Messages.get(this, "ability_desc");
	}
}
