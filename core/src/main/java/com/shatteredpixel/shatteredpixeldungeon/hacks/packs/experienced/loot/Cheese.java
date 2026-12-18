/*
 * Shattered Lab, content pack "Experienced: treasure & curiosities".
 * Cheese: from Experienced Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Food: fills the stomach, gives many good effects and pulls in every loose pile of items on the level. The fork's badge and Wandmaker trade are not ported.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;

public class Cheese extends Food {

	{
		image = LootSheet.CHEESE;
		energy = Hunger.STARVING * 10f;
	}

	@Override
	protected void satisfy(Hero hero) {
		super.satisfy(hero);
		Buff.affect(hero, WellFed.class).reset();
		Buff.affect(hero, Invisibility.class, Invisibility.DURATION * 0.66f);
		Buff.affect(hero, Haste.class, Haste.DURATION * 0.66f);
		Buff.affect(hero, FireImbue.class).set(FireImbue.DURATION * 0.66f);
		Buff.affect(hero, FrostImbue.class, FrostImbue.DURATION * 0.66f);
		Buff.affect(hero, MindVision.class, MindVision.DURATION * 0.66f);
		Buff.affect(hero, Bless.class, Bless.DURATION * 0.66f);
		Buff.affect(hero, AdrenalineSurge.class).reset(2, 666);
		Buff.affect(hero, Adrenaline.class, Adrenaline.DURATION * 0.66f);
		Buff.affect(hero, BlobImmunity.class, BlobImmunity.DURATION * 0.66f);
		Buff.affect(hero, Recharging.class, Recharging.DURATION * 0.66f);
		Buff.affect(hero, ToxicImbue.class).set(ToxicImbue.DURATION * 0.66f);
		CheeseChunk.grabLoot(hero, this);
	}

	@Override
	public int value() {
		return 40 * quantity;
	}
}
