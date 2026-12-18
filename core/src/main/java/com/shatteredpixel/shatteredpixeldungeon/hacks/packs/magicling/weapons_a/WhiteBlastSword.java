/*
 * Shattered Lab, content pack "Magic Ling: weapons I".
 * WhiteBlastSword: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * Tier 5. Each blow lifts the enemy (a short levitation, with a 7 turn cooldown); levitating enemies lose half their armour.
 * Duelist ability: a double strike. The fork's floating paralysis on the wielder, its follow-up swing on a miss and its
 * judgement skill are left out.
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

public class WhiteBlastSword extends MLWeapon {

	{
		image = MLSheet.WHITE_BLAST;
		tier = 5;
	}

	@Override
	public int STRReq(int lvl) {
		int req = (7 + tier * 2) - (int)(Math.sqrt(8 * lvl + 1) - 1) / 2;
		if (masteryPotionBonus){
			req -= 2;
		}
		return req;
	}

	@Override
	public int min(int lvl) {
		return 3 + lvl * 2;
	}

	@Override
	public int max(int lvl) {
		return 25 + lvl * 6;
	}

	@Override
	public int proc( Char attacker, Char defender, int damage ) {
		if (defender.buff( Levitation.class ) != null){
			damage += defender.drRoll() / 2;
		}
		if (attacker.buff( LevitationCooldown.class ) == null){
			Buff.affect( defender, Levitation.class, 1f );
			Buff.affect( attacker, LevitationCooldown.class, 7f );
		}
		return super.proc( attacker, defender, damage );
	}

	public static class LevitationCooldown extends FlavourBuff {
	}

	@Override
	protected int baseChargeUse( Hero hero, Char target ){
		return 2;
	}

	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		strike( hero, target, (h, enemy) -> {
			Buff.affect( enemy, Levitation.class, 1f );
			for (int i = 0; i < 2 && enemy.isAlive(); i++){
				h.attack( enemy, 1f, 0, Char.INFINITE_ACCURACY );
			}
			if (!enemy.isAlive()) onAbilityKill( h, enemy );
		} );
	}

	@Override
	public String abilityInfo() {
		return Messages.get( this, "ability_desc" );
	}
}
