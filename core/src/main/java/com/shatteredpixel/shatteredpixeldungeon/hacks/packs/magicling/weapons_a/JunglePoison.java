/*
 * Shattered Lab, content pack "Magic Ling: weapons I".
 * JunglePoison: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * Tier 3, very fast, every blow poisons. Duelist ability: roots, weakens and poisons every enemy in sight.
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
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;

import java.util.ArrayList;
import com.watabou.utils.Callback;

public class JunglePoison extends MLWeapon {

	{
		image = MLSheet.JUNGLE;
		tier = 3;
		DLY = 0.5f;
	}

	@Override
	public int min(int lvl) {
		return 6 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 12 + lvl * 2;
	}

	@Override
	public int proc( Char attacker, Char defender, int damage ) {
		Buff.affect( defender, Poison.class ).extend( 2 * level() + 3 );
		Poison poison = defender.buff( Poison.class );
		if (poison != null){
			float left = Integer.parseInt( poison.iconTextDisplay() );
			if (left >= defender.HT / 3f){
				Buff.affect( defender, Roots.class, left );
				Buff.affect( defender, Blindness.class, left );
			}
		}
		return super.proc( attacker, defender, damage );
	}

	@Override
	protected int baseChargeUse( Hero hero, Char target ){
		return 4;
	}

	@Override
	public String targetingPrompt() {
		return null;
	}

	@Override
	public boolean useTargeting() {
		return false;
	}

	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		ArrayList<Char> targets = new ArrayList<>( enemiesNear( hero, 99 ) );
		if (targets.isEmpty()){
			GLog.w( Messages.get( this, "ability_no_target" ) );
			return;
		}
		hero.sprite.attack( hero.pos, new Callback() {
			@Override
			public void call() {
				beforeAbilityUsed( hero, null );
				int duration = 2 + level() * 2;
				int poison = 10 + level() * 5;
				for (Char ch : targets){
					if (!ch.isAlive()) continue;
					Buff.affect( ch, Roots.class, duration );
					Buff.affect( ch, Weakness.class, duration );
					Buff.affect( ch, Poison.class ).extend( poison );
					ch.sprite.centerEmitter().burst( Speck.factory( Speck.TOXIC ), 4 );
				}
				Invisibility.dispel();
				hero.spendAndNext( hero.attackDelay() );
				afterAbilityUsed( hero );
			}
		} );
	}

	@Override
	public String abilityInfo() {
		int lvl = levelKnown ? level() : 0;
		return Messages.get( this, levelKnown ? "ability_desc" : "typical_ability_desc", 2 + lvl * 2, 10 + lvl * 5 );
	}
}
