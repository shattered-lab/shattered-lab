/*
 * Shattered Lab, content pack "Magic Ling: BZMDR".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * DarkEyes: the hero sees nothing at all for some turns (the fork's AbsoluteBlindness). PackClasses.eyesClosed
 * asks for it.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bzmdr;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

public class DarkEyes extends FlavourBuff {

	{
		type = buffType.NEGATIVE;
		announced = true;
	}

	@Override
	public boolean attachTo( Char target ){
		if (!super.attachTo( target )) return false;
		look();
		return true;
	}

	@Override
	public void detach(){
		super.detach();
		look();
	}

	private static void look(){
		if (Dungeon.level == null) return;
		Dungeon.observe();
		GameScene.updateFog();
	}

	@Override
	public int icon(){ return BuffIndicator.BLINDNESS; }

	@Override
	public void tintIcon( Image icon ){ icon.hardlight( 0x3366D4 ); }

	@Override
	public float iconFadePercent(){ return Math.max( 0, (BZMDR.BLIND_TURNS - visualcooldown()) / BZMDR.BLIND_TURNS ); }
}
