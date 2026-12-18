/*
 * Shattered Lab, content pack "Re-ARranged: trinkets, spells & katanas".
 * Katana: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon, where five
 * katanas (one per tier) shared this code. A katana hits for 1 up to a high maximum, and its Duelist
 * ability, Flash Slash, is a free attack that gives weapon charges back if it kills. The fork also
 * counted katana pick-ups for its Samurai class unlock; that is left out.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee.PackWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

public abstract class Katana extends PackWeapon {

	{
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1.3f;
	}

	//weapon charges gained when Flash Slash kills
	protected abstract float flashEnergy();

	@Override
	public int min(int lvl) {
		return 1;
	}

	@Override
	public int max(int lvl) {
		return 5*(tier+2) + lvl*(tier+2);
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		final Char enemy = aim(hero, target);
		if (enemy == null) return;

		hero.sprite.attack(enemy.pos, new Callback() {
			@Override
			public void call() {
				beforeAbilityUsed(hero, enemy);
				AttackIndicator.target(enemy);
				if (hero.attack(enemy)) {
					Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
					if (!enemy.isAlive()){
						onAbilityKill(hero, enemy);
						Buff.affect(hero, MeleeWeapon.Charger.class).gainCharge(flashEnergy());
					}
				}
				Invisibility.dispel();
				hero.next(); //a free action
				afterAbilityUsed(hero);
			}
		});
	}

	@Override
	public String abilityInfo() {
		String energy = Messages.decimalFormat("#.##", flashEnergy());
		if (levelKnown){
			return Messages.get(this, "ability_desc", energy);
		} else {
			return Messages.get(this, "typical_ability_desc", energy);
		}
	}
}
