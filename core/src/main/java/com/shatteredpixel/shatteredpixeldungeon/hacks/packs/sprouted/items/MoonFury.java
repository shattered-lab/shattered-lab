/*
 * Shattered Lab, content pack "Sprouted: loose items".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * Moon Fury (F actors/buffs/Strength), from a moon berry. The hero's next hit deals four times its damage
 * (F Hero.damageRoll), then the fury is gone; while a full moon fury (FullMoonFury) lasts, a hit uses up one
 * of its hits instead, so the fury outlasts it by one hit.
 * Port note: the fork also quadruples the next zap of a few wands; only weapon hits are kept, through
 * PackClasses.damageRoll (Hero.damageRoll), which unarmed hits do not reach.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Image;

public class MoonFury extends Buff {

	{
		type = buffType.POSITIVE;
	}

	//PackClasses.damageRoll, for every weapon hit of the hero: x4 and the fury is spent. No random numbers.
	public static int apply( Hero hero, int dmg ) {
		MoonFury fury = hero.buff( MoonFury.class );
		if (fury == null) return dmg;
		fury.useHit();
		return dmg * 4;
	}

	//F Strength.detach: a full moon fury loses a hit, otherwise the fury ends
	public void useHit() {
		FullMoonFury full = target.buff( FullMoonFury.class );
		if (full != null) {
			full.hit();
		} else {
			detach();
		}
	}

	@Override
	public int icon() {
		return BuffIndicator.FURY;
	}

	//the fork's icon in place of the game's: 7x7 in the small slot, 16x16 in the large one
	@Override
	public void tintIcon( Image icon ) {
		boolean large = icon.texture == TextureCache.get( Assets.Interfaces.BUFFS_LARGE )
				|| icon.texture == TextureCache.get( ItemSheet.MOON_FURY_ICON_LARGE );
		icon.texture( large ? ItemSheet.MOON_FURY_ICON_LARGE : ItemSheet.MOON_FURY_ICON );
		int size = large ? BuffIndicator.SIZE_LARGE : BuffIndicator.SIZE_SMALL;
		icon.frame( 0, 0, size, size );
	}

	@Override
	public String iconTextDisplay() {
		FullMoonFury full = target == null ? null : target.buff( FullMoonFury.class );
		return full == null ? "" : Integer.toString( full.hits() + 1 );
	}

	@Override
	public String desc() {
		FullMoonFury full = target == null ? null : target.buff( FullMoonFury.class );
		if (full == null) return Messages.get( this, "desc" );
		return Messages.get( this, "desc" ) + "\n\n" + Messages.get( this, "desc_full", full.hits() + 1 );
	}
}
