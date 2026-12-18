/*
 * Shattered Lab, content pack "Re-ARranged: trinkets, spells & katanas".
 * Nunchaku: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * Tier 2 and twice as fast as a normal weapon; hits sometimes cripple. The fork's Duelist ability parried
 * the next attacks through Hero code; here Swing is a whirl that strikes every adjacent enemy for half
 * damage and cripples them, which needs nothing outside the pack.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.ExtrasSheet;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee.PackWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Nunchaku extends PackWeapon {

	{
		image = ExtrasSheet.NUNCHAKU;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 1f;

		tier = 2;
		DLY = 0.5f; //2x speed
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (Random.Float() < (1f+buffedLvl())/(10f+buffedLvl())) {
			Buff.affect(defender, Cripple.class, 3f);
		}
		return super.proc( attacker, defender, damage );
	}

	@Override
	public int max(int lvl) {
		return Math.round(2.5f*(tier+1)) +
				lvl*Math.round(0.5f*(tier+1));
	}

	@Override
	public String targetingPrompt() {
		return null;
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		hero.belongings.abilityWeapon = this;
		ArrayList<Char> targets = new ArrayList<>();
		for (Char ch : enemiesNear(hero, 1)) {
			if (hero.canAttack(ch)) targets.add(ch);
		}
		hero.belongings.abilityWeapon = null;

		if (targets.isEmpty()) {
			GLog.w(Messages.get(MeleeWeapon.class, "ability_no_target"));
			return;
		}

		hero.sprite.attack(hero.pos, new Callback() {
			@Override
			public void call() {
				beforeAbilityUsed(hero, targets.get(0));
				new Flare( 5, 14 ).color( 0xCCCCCC, true ).show( hero.sprite, 0.4f ).angularSpeed = 720;
				Sample.INSTANCE.play(Assets.Sounds.HIT_CRUSH, 1f, 1.2f);
				for (Char ch : targets) {
					if (hero.attack(ch, 0.5f, 0, Char.INFINITE_ACCURACY) && ch.isAlive()) {
						Buff.affect(ch, Cripple.class, 5f);
					}
					if (!ch.isAlive()) onAbilityKill(hero, ch);
				}
				Invisibility.dispel();
				hero.spendAndNext(hero.attackDelay());
				afterAbilityUsed(hero);
			}
		});
	}

	@Override
	public String abilityInfo() {
		return Messages.get(this, levelKnown ? "ability_desc" : "typical_ability_desc");
	}
}
