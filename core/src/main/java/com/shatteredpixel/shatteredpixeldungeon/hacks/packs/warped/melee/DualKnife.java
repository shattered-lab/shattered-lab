/*
 * Shattered Lab, content pack "Warped: melee weapons".
 * DualKnife: from Warped Pixel Dungeon (GabriWar, GPLv3), via Sprouted Pixel Dungeon.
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

public class DualKnife extends PackWeapon {

	{
		image = MeleeSheet.DUAL_KNIFE;
		hitSound = Assets.Sounds.HIT_STAB;
		hitSoundPitch = 1.1f;

		tier = 2;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		//second blade: an extra strike for 25-50% of the attacker's damage roll
		int exdmg = attacker.damageRoll();
		defender.damage(Random.Int(exdmg/4, exdmg/2), this);
		return super.proc(attacker, defender, damage);
	}

	private static int cutPercent(int level){
		return Math.min(100, 65 + 5 * level);
	}

	//two unmissable strikes in the time of one, each at a share of full damage
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		strike(hero, target, (h, enemy) -> {
			final float share = cutPercent(buffedLvl()) / 100f;
			if (h.attack(enemy, share, 0, Char.INFINITE_ACCURACY)){
				SpatialSound.play(Assets.Sounds.HIT_STAB, enemy, 1f, 1.1f);
			}
			if (enemy.isAlive() && h.attack(enemy, share, 0, Char.INFINITE_ACCURACY)){
				SpatialSound.play(Assets.Sounds.HIT_STAB, enemy, 1f, 1.4f);
				Wound.hit(enemy);
			}
			if (!enemy.isAlive()) onAbilityKill(h, enemy);
		});
	}

	@Override
	public String abilityInfo() {
		return Messages.get(this, levelKnown ? "ability_desc" : "typical_ability_desc", cutPercent(levelKnown ? buffedLvl() : 0));
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return cutPercent(level) + "%";
	}
}
