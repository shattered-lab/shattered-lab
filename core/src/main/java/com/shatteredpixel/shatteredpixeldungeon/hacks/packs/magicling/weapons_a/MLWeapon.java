/*
 * Shattered Lab, content pack "Magic Ling: weapons I".
 * MLWeapon: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * Shared helpers of the ported weapons: Sword-style cleave charge use and a sweep over everything in reach.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_a;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee.PackWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.watabou.utils.Callback;

import java.util.ArrayList;

public abstract class MLWeapon extends PackWeapon {

	//cleave-style: free while a cleave chain is running
	protected int cleaveChargeUse( Hero hero ){
		return hero.buff( Sword.CleaveTracker.class ) != null ? 0 : 1;
	}

	//a swing at everything in reach (as the Whip does); "each" runs after each struck enemy
	protected void sweep( Hero hero, Body each ){
		ArrayList<Char> targets = new ArrayList<>();
		Char closest = null;
		hero.belongings.abilityWeapon = this;
		for (Char ch : Actor.chars()){
			if (ch.alignment == Char.Alignment.ENEMY
					&& !hero.isCharmedBy( ch )
					&& Dungeon.level.heroFOV[ch.pos]
					&& hero.canAttack( ch )){
				targets.add( ch );
				if (closest == null || Dungeon.level.trueDistance( hero.pos, closest.pos ) > Dungeon.level.trueDistance( hero.pos, ch.pos )){
					closest = ch;
				}
			}
		}
		hero.belongings.abilityWeapon = null;
		if (targets.isEmpty()){
			GLog.w( Messages.get( this, "ability_no_target" ) );
			return;
		}
		final Char first = closest;
		hero.sprite.attack( hero.pos, new Callback() {
			@Override
			public void call() {
				beforeAbilityUsed( hero, first );
				for (Char ch : targets){
					AttackIndicator.target( ch );
					hero.attack( ch, 1f, 0, Char.INFINITE_ACCURACY );
					if (each != null && ch.isAlive()) each.run( hero, ch );
					if (!ch.isAlive()) onAbilityKill( hero, ch );
				}
				Invisibility.dispel();
				hero.spendAndNext( hero.attackDelay() );
				afterAbilityUsed( hero );
			}
		} );
	}
}
