/*
 * Shattered Lab, content pack "Magic Ling: the spell swordswoman".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * ZeroDefense: armor blocks nothing. CramHooks.armor asks for it, which counts for every attack.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.spellsword;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

public class ZeroDefense extends FlavourBuff {
	{
		type = buffType.NEGATIVE;
		announced = true;
	}

	@Override
	public int icon(){ return BuffIndicator.VULNERABLE; }

	@Override
	public void tintIcon( Image icon ){ icon.hardlight( .3f, .2f, .5f ); }
}
