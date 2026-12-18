/*
 * Shattered Lab, content pack "Antiworld: arms".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Twilight, from the twilight sword and Aurelia: for 5 turns the creature moves 30% slower (Char.speed,
 * a //SHD line) and its ordinary attacks deal 25% less damage (Char.attack, the Antiworld hook).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.arms;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

public class Twilight extends FlavourBuff {

	public static final float DURATION = 5f, SPEED = .7f, DAMAGE = .75f;

	{
		type = buffType.NEGATIVE;
		announced = true;
	}

	@Override
	public int icon(){
		return BuffIndicator.WEAKNESS;
	}

	@Override
	public void tintIcon( Image icon ){
		icon.hardlight( .55f, .35f, .85f );
	}

	@Override
	public float iconFadePercent(){
		return Math.max( 0, (DURATION - visualcooldown()) / DURATION );
	}

	@Override
	public String desc(){
		return Messages.get( this, "desc", dispTurns() );
	}

	//Char.speed
	public static float speedFactor( Char c ){
		if (c.buff( Twilight.class ) == null || !AntiworldArms.on()) return 1f;
		return SPEED;
	}
}
