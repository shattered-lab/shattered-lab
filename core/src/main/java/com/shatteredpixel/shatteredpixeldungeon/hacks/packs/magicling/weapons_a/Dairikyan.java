/*
 * Shattered Lab, content pack "Magic Ling: weapons I".
 * Dairikyan: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * Tier 3, very fast (2.5x). Its Duelist ability only works while the hero is below 40% health.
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

public class Dairikyan extends MLWeapon {

	{
		image = MLSheet.DAIRIKYAN;
		tier = 3;
		ACC = 1.24f;
		DLY = 0.4f;
	}

	@Override
	public int min(int lvl) {
		return 8 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 12 + lvl*2;
	}

	//a desperate flurry: 1.2x damage, only when badly hurt, and it may leave the Duelist with a rush of adrenaline
	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		if (hero.HP / (float)hero.HT >= 0.4f){
			GLog.w( Messages.get( this, "ability_cant_use" ) );
			return;
		}
		strike( hero, target, (h, enemy) -> {
			if (h.attack( enemy, 1.2f, 0, Char.INFINITE_ACCURACY )){
				Sample.INSTANCE.play( Assets.Sounds.HIT_STRONG );
				if (!enemy.isAlive()) onAbilityKill( h, enemy );
			}
			if (Random.Float() <= 0.1f) Buff.affect( h, Adrenaline.class, 3f );
		} );
	}

	@Override
	public String abilityInfo() {
		return Messages.get( this, "ability_desc" );
	}
}
