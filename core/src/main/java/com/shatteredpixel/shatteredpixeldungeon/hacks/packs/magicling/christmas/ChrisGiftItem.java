/*
 * Shattered Lab, content pack "Magic Ling: Christmas".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * ChrisGiftItem: Choco's present, caught. It can be unwrapped, but there's nothing in it.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.christmas;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

public class ChrisGiftItem extends Item {

	public static final String AC_UNWRAP = "UNWRAP";

	{
		image = MagicLingChristmas.GIFT;
		unique = true;
	}

	@Override
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_UNWRAP );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ){
		super.execute( hero, action );
		if (!AC_UNWRAP.equals( action )) return;
		detach( hero.belongings.backpack );
		GiftQuest q = GiftQuest.get();
		if (q != null) q.open();
		GLog.i( Messages.get( this, "empty" ) );
		hero.spendAndNext( 1f );
	}

	@Override public boolean isUpgradable(){ return false; }
	@Override public boolean isIdentified(){ return true; }
}
