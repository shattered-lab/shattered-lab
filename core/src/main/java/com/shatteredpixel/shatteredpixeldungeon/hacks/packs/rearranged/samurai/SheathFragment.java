/*
 * Shattered Lab, content pack "Re-ARranged: Samurai".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * What remains of a fallen samurai in a later run: using it makes the next hit a certain critical one.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.samurai;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.RemainsItem;
import com.watabou.noosa.audio.Sample;

public class SheathFragment extends RemainsItem {

	{
		image = SamuraiSheet.SHEATH_FRAGMENT;
	}

	@Override
	protected void doEffect(Hero hero){
		Buff.affect(hero, Sheath.CertainCrit.class).set(1);
		Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
	}
}
