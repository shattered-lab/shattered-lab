/*
 * Shattered Lab, content pack "Magic Ling: weapons I".
 * MagicTorch: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * Tier 3, inaccurate. Every blow sets the enemy aflame; wielding it lights the way (the vanilla Light buff replaces the fork's own).
 * Duelist ability: a heavy blow that dazes (1 charge on a surprised enemy, otherwise 4).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_a;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

public class MagicTorch extends MLWeapon {

	{
		image = MLSheet.TORCH;
		tier = 3;
		ACC = 0.8f;
	}

	@Override
	public int max(int lvl) {
		return 5 * tier + lvl * (tier + 2);
	}

	@Override
	public int STRReq(int lvl) {
		int req = (6 + tier * 3) - (int)(Math.sqrt(8 * lvl + 1) - 1) / 2;
		if (masteryPotionBonus){
			req -= 2;
		}
		return req;
	}

	@Override
	public void activate( Char ch ) {
		super.activate( ch );
		Buff.prolong( ch, Light.class, 100f );
	}

	@Override
	public int proc( Char attacker, Char defender, int damage ) {
		Buff.affect( defender, Burning.class ).reignite( defender, 4f + level() / 5f );
		return super.proc( attacker, defender, damage );
	}

	@Override
	protected int baseChargeUse( Hero hero, Char target ){
		if (target == null || (target instanceof Mob && ((Mob) target).surprisedBy( hero ))) {
			return 1;
		} else {
			return 4;
		}
	}

	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		strike( hero, target, (h, enemy) -> {
			if (h.attack( enemy, 1.3f, 0, Char.INFINITE_ACCURACY )){
				Sample.INSTANCE.play( Assets.Sounds.HIT_STRONG );
				if (enemy.isAlive()){
					Buff.affect( enemy, Daze.class, Daze.DURATION + 1f );
				} else {
					onAbilityKill( h, enemy );
				}
			}
		} );
	}

	@Override
	public String abilityInfo() {
		return Messages.get( this, "ability_desc" );
	}
}
