/*
 * Shattered Lab, content pack "Experienced: treasure & curiosities".
 * OsmiridiumPlate: from Experienced Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * A spell from an ideal bag: blocks damage for 9 turns, healing for half of it.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Spell;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.watabou.noosa.audio.Sample;

public class OsmiridiumPlate extends Spell {

	{
		image = LootSheet.OSMIRIDIUM;
	}

	@Override
	protected void onCast(Hero hero) {
		Invisibility.dispel();
		curUser.spend(1f);
		curUser.busy();
		((HeroSprite) curUser.sprite).read();
		Buff.affect(curUser, OsmiridiumShield.class).extendDuration();
		Sample.INSTANCE.play(Assets.Sounds.READ);
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
		Catalog.countUse(getClass());
		detach(curUser.belongings.backpack);
	}

	@Override
	public int value() {
		return 40 * quantity;
	}
}
