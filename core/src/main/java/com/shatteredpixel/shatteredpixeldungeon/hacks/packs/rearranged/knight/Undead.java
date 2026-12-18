/*
 * Shattered Lab, content pack "Re-ARranged: Knight".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The Death Knight's undead talent: at 0 health he lives on for a few turns (Hero.isAlive through
 * KnightClass), then dies. His health is held at 0 while it lasts.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.knight;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

public class Undead extends FlavourBuff {

	public static final float DURATION = 3f;

	{
		type = buffType.POSITIVE;
		announced = true;
	}

	@Override
	public void detach(){
		super.detach();
		target.die(this);
	}

	@Override
	public void fx(boolean on){
		if (on) target.sprite.add(CharSprite.State.DARKENED);
		else if (target.invisible == 0) target.sprite.remove(CharSprite.State.DARKENED);
	}

	@Override
	public int icon(){
		return BuffIndicator.CORRUPT;
	}

	@Override
	public float iconFadePercent(){
		return Math.max(0, (DURATION - visualcooldown()) / DURATION);
	}
}
