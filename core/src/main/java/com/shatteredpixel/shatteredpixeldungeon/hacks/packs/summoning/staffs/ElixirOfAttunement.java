/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (items/potions/elixirs/ElixirOfAttunement.java). The fork brewed it from a scroll of attunement and an
 * alchemical catalyst; packs can't add alchemy recipes, so here it only lies in the dungeon (rarely, deep).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.Elixir;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

//one more point of attunement for good
public class ElixirOfAttunement extends Elixir {

	{
		image = StaffSheet.ELIXIR_ATTUNEMENT;
	}

	@Override
	public void reset(){
		super.reset();
		image = StaffSheet.ELIXIR_ATTUNEMENT;
	}

	@Override
	public void apply(Hero hero){
		Attunement.affect(hero).bonus += 1f;
		hero.sprite.showStatus(CharSprite.POSITIVE, Messages.get(this, "msg_1"));
		GLog.p(Messages.get(this, "msg_2"));
		BuffIndicator.refreshHero();
	}
}
