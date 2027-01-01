/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * FeatherFall: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Spell: a fall into a chasm in the next 30 turns does no harm. It gives the game's own feather fall effect.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLevitation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfFeatherFall;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.MetalShard;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class FeatherFall extends PantrySpell {

	public static final float DURATION = 30f;

	{
		image = PantrySheet.FEATHER_FALL;
		talentChance = 1 / (float) Recipe.OUT_QUANTITY;
	}

	@Override
	protected void onCast(Hero hero) {
		Buff.append(hero, ElixirOfFeatherFall.FeatherBuff.class, DURATION);
		hero.sprite.operate(hero.pos);
		SpatialSound.play(Assets.Sounds.READ, hero);
		hero.sprite.emitter().burst(Speck.factory(Speck.JET), 20);
		GLog.p(Messages.get(this, "light"));
		used();
	}

	@Override
	public int value() {
		return Math.round(quantity * ((30 + 40) / 2f));
	}

	public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe.SimpleRecipe {

		static final int OUT_QUANTITY = 2;

		{
			inputs = new Class[]{PotionOfLevitation.class, MetalShard.class};
			inQuantity = new int[]{1, 1};
			cost = 6;
			output = FeatherFall.class;
			outQuantity = OUT_QUANTITY;
		}
	}
}
