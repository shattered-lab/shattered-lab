/*
 * Shattered Lab, content pack "Antiworld: heretic".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The heretic's knife (one of the fork's unlock items, here a library item): a tier 3 weapon whose hits make
 * the target bleed for a third of the damage. The duelist's "butterfly knife" hits every adjacent enemy for
 * 150% damage, with a 20% chance that the wielder bleeds too.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.heretic;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class HereticKnife extends MeleeWeapon {

	{
		image = HereticSheet.HERETIC_KNIFE;
		tier = 3;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage){
		Buff.affect(defender, Bleeding.class).set(Math.max(1, damage / 3));
		return super.proc(attacker, defender, damage);
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target){
		return 2;
	}

	@Override
	protected void duelistAbility(final Hero hero, Integer target){
		final ArrayList<Char> enemies = new ArrayList<>();
		for (Char c : Actor.chars()){
			if (c.isAlive() && c.alignment == Char.Alignment.ENEMY && Dungeon.level.distance(hero.pos, c.pos) == 1) enemies.add(c);
		}
		if (enemies.isEmpty()) return;
		beforeAbilityUsed(hero, enemies.get(0));
		for (Char c : enemies){
			if (hero.isAlive() && c.isAlive()) hero.attack(c, 1.5f, 0, 1f);
		}
		if (hero.isAlive() && Random.Float() < .2f) Buff.affect(hero, Bleeding.class).set(4);
		afterAbilityUsed(hero);
		if (hero.isAlive()){
			if (hero.sprite == null){
				hero.spendAndNext(hero.attackDelay());
				return;
			}
			hero.busy();
			hero.sprite.attack(enemies.get(0).pos, new Callback(){
				@Override
				public void call(){
					hero.spendAndNext(hero.attackDelay());
				}
			});
		}
	}

	@Override
	public String abilityInfo(){
		return Messages.get(this, "ability_desc");
	}
}
