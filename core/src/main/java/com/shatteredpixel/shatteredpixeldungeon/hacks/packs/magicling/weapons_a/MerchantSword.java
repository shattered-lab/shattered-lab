/*
 * Shattered Lab, content pack "Magic Ling: weapons I".
 * MerchantSword: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * Tier 2. Duelist ability: a gold-fuelled strike. The fork's shop discount is left out (it needs a hook in the shops).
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
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Wraith;

public class MerchantSword extends MLWeapon {

	{
		image = MLSheet.MERCHANT;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 1f;
		tier = 2;
	}

	@Override
	public int min(int lvl) {
		return 2 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 15 + lvl*3;
	}

	//the damage multiplier from the gold carried: 100% + 0.1% per coin, at most 200%
	private float goldMulti(){
		return Math.min( 2f, 1f + 0.001f * Dungeon.gold );
	}

	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		strike( hero, target, (h, enemy) -> {
			if (h.attack( enemy, goldMulti(), 0, Char.INFINITE_ACCURACY )){
				Sample.INSTANCE.play( Assets.Sounds.HIT_STRONG );
				if (!enemy.isAlive() && !(enemy instanceof Wraith)){
					onAbilityKill( h, enemy );
					int area = Dungeon.depth / 5;
					int value = Random.IntRange( Math.max( 1, area ) * 20, Math.max( 1, area ) * 35 );
					Dungeon.level.drop( new Gold( value ), enemy.pos ).sprite.drop();
				}
			}
		} );
	}

	@Override
	public String abilityInfo() {
		return Messages.get( this, "ability_desc", (int)(goldMulti() * 100) );
	}
}
