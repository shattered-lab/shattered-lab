/*
 * The red prison Tengu atlas from Sprouted Pixel Dungeon (GPL-3.0-or-later),
 * based on Pixel Dungeon by Oleg Dolya. It uses the same frame cadence and
 * 256x16 atlas layout as the current Tengu sprite.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.sprites.TenguSprite;
import com.watabou.utils.RectF;

public class SproutedPrisonTenguSprite extends TenguSprite {

	public static final String TEXTURE = "sprites/packs/sprouted_bosses/prison_tengu.png";

	public SproutedPrisonTenguSprite() {
		super();
		RectF first = frame();
		texture(TEXTURE);
		frame(first);
	}
}
