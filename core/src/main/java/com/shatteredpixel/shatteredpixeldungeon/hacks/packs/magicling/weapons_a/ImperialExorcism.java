/*
 * Shattered Lab, content pack "Magic Ling: weapons I".
 * ImperialExorcism: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * Tier 1. The fork gives it no ability; here the Duelist strikes twice as hard at undead and demonic enemies.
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

public class ImperialExorcism extends MLWeapon {

	{
		image = MLSheet.IMPERIAL;
		tier = 1;
	}

	@Override
	public int min(int lvl) {
		return 2 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 7 + lvl * 3;
	}

	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		strike( hero, target, (h, enemy) -> {
			boolean unholy = enemy.properties().contains( Char.Property.UNDEAD ) || enemy.properties().contains( Char.Property.DEMONIC );
			if (h.attack( enemy, unholy ? 2f : 1f, 0, Char.INFINITE_ACCURACY )){
				Sample.INSTANCE.play( Assets.Sounds.HIT_STRONG );
				if (!enemy.isAlive()) onAbilityKill( h, enemy );
			}
		} );
	}

	@Override
	public String abilityInfo() {
		return Messages.get( this, "ability_desc" );
	}
}
