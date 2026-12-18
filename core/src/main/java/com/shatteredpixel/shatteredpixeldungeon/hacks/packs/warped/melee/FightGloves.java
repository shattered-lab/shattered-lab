/*
 * Shattered Lab, content pack "Warped: melee weapons".
 * FightGloves: from Warped Pixel Dungeon (GabriWar, GPLv3), via Sprouted Pixel Dungeon.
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

public class FightGloves extends PackWeapon {

	{
		image = MeleeSheet.FIGHTGLOVES;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 1.2f;

		tier = 2;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (Random.Int(100) < 20) {
			Buff.prolong(defender, Paralysis.class, 2);
		}
		return super.proc(attacker, defender, damage);
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target){
		return 2;
	}

	private static int jabPercent(int level){
		return Math.min(80, 50 + 4 * level);
	}

	//three jabs at a share of full damage each; if all three land the target is stunned for a turn
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		strike(hero, target, (h, enemy) -> {
			final float share = jabPercent(buffedLvl()) / 100f;
			int landed = 0;
			for (int i = 0; i < 3 && enemy.isAlive(); i++){
				if (h.attack(enemy, share, 0, Char.INFINITE_ACCURACY)){
					landed++;
					SpatialSound.play(Assets.Sounds.HIT_CRUSH, enemy, 1f, 1.1f + 0.2f * i);
				}
			}
			if (landed == 3 && enemy.isAlive()){
				Buff.prolong(enemy, Paralysis.class, 1f);
				Wound.hit(enemy);
			}
			if (!enemy.isAlive()) onAbilityKill(h, enemy);
		});
	}

	@Override
	public String abilityInfo() {
		return Messages.get(this, levelKnown ? "ability_desc" : "typical_ability_desc", jabPercent(levelKnown ? buffedLvl() : 0));
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return jabPercent(level) + "%";
	}
}
