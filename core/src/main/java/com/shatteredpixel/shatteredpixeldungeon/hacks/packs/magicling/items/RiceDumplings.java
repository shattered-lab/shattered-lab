/*
 * Shattered Lab, content pack "Magic Ling: items".
 * RiceDumplings: from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), a fork of Shattered Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

//the common part of the four festival dumplings: food that also clears most bad effects. Not an item itself
//(the fork's plain dumpling had the red one's picture). The fifth fork dumpling, which gave permanent
//strength and the fork's blue fire, is not ported
public abstract class RiceDumplings extends Food {

	{
		energy = 150f;
	}

	public static void cure(Char ch, boolean message){
		Buff.detach(ch, Poison.class);
		Buff.detach(ch, Cripple.class);
		Buff.detach(ch, Weakness.class);
		Buff.detach(ch, Vulnerable.class);
		Buff.detach(ch, Bleeding.class);
		Buff.detach(ch, Blindness.class);
		Buff.detach(ch, Drowsy.class);
		Buff.detach(ch, Slow.class);
		Buff.detach(ch, Vertigo.class);
		Buff.detach(ch, Doom.class);
		Buff.detach(ch, Burning.class);
		Buff.detach(ch, Hex.class);
		if (message) GLog.p(Messages.get(RiceDumplings.class, "eat_msg_good"));
	}

	@Override
	protected void satisfy(Hero hero) {
		super.satisfy(hero);
		cure(hero, true);
	}

	@Override
	public int value() {
		return 40 * quantity;
	}
}
