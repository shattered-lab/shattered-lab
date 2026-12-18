/*
 * Shattered Lab, content pack "Magic Ling: weapons I".
 * SDBSword: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * Tier 4, slow. Point-blank blows poison, anything struck from afar turns to magic damage and bleeding. The Duelist ability
 * knocks the target back (the wand of blast wave's throw replaces the fork's own).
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
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;

public class SDBSword extends MLWeapon {

	{
		image = MLSheet.SDB;
		tier = 4;
		DLY = 1.5f;
	}

	@Override
	public int image() {
		return level() >= 6 ? MLSheet.HHB : MLSheet.SDB;
	}

	@Override
	public int min(int lvl) {
		return 5 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 25 + lvl * 6;
	}

	@Override
	protected int baseChargeUse( Hero hero, Char target ){
		return 2;
	}

	@Override
	public int proc( Char attacker, Char defender, int damage ) {
		if (Dungeon.level.distance( defender.pos, attacker.pos ) <= 1){
			int turns = damage / 3;
			if (turns > 0) Buff.affect( defender, Poison.class ).set( turns );
		} else {
			defender.damage( damage, this );
			defender.sprite.emitter().burst( Speck.factory( Speck.STAR ), 6 );
			if (damage / 3 > 0) Buff.affect( defender, Bleeding.class ).set( damage / 3 );
			return 0;
		}
		return super.proc( attacker, defender, damage );
	}

	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		strike( hero, target, (h, enemy) -> {
			boolean close = Dungeon.level.adjacent( h.pos, enemy.pos );
			if (h.attack( enemy, close ? 1.3f : 1f, 0, Char.INFINITE_ACCURACY )){
				Sample.INSTANCE.play( Assets.Sounds.HIT_STRONG );
				if (!enemy.isAlive()){
					onAbilityKill( h, enemy );
				} else if (close){
					Ballistica trajectory = new Ballistica( h.pos, enemy.pos, Ballistica.STOP_TARGET );
					trajectory = new Ballistica( trajectory.collisionPos, trajectory.path.get( trajectory.path.size() - 1 ), Ballistica.PROJECTILE );
					WandOfBlastWave.throwChar( enemy, trajectory, 3, true, true, h );
				}
			}
		} );
	}

	@Override
	public String abilityInfo() {
		return Messages.get( this, "ability_desc" );
	}
}
