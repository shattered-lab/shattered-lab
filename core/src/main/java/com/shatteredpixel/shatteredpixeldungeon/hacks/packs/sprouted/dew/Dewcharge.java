/*
 * Shattered Lab, content pack "Sprouted: dew".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * dew charge (F actors/buffs/Dewcharge), with the fork's own icons. While it lasts, every enemy killed bursts
 * into dew. Dew Draw grants this effect on new floors.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Image;

public class Dewcharge extends FlavourBuff {

	public static final float DURATION = 50f;

	{
		type = buffType.POSITIVE;
	}

	@Override
	public int icon() {
		return BuffIndicator.UPGRADE;
	}

	//the fork's icon in place of the game's: 7x7 in the small slot, 16x16 in the large one
	@Override
	public void tintIcon( Image icon ) {
		boolean large = icon.texture == TextureCache.get( Assets.Interfaces.BUFFS_LARGE )
				|| icon.texture == TextureCache.get( DewSheet.DEWCHARGE_ICON_LARGE );
		icon.texture( large ? DewSheet.DEWCHARGE_ICON_LARGE : DewSheet.DEWCHARGE_ICON );
		int size = large ? BuffIndicator.SIZE_LARGE : BuffIndicator.SIZE_SMALL;
		icon.frame( 0, 0, size, size );
	}

	@Override
	public float iconFadePercent() {
		return Math.max( 0, (DURATION - visualcooldown()) / DURATION );
	}
}
