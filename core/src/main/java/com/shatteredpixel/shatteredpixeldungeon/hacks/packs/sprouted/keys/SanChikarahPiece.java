/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F items/SanChikarahDeath, SanChikarahLife, SanChikarahTranscend: three copies of one class): the pieces of
 * the SanChikarah, one on the far pedestal of each book level. Once the hero has picked up a level's piece
 * there, no new one waits on its later visits (the fork's Dungeon.sanchikarahdeath, ...life, ...transcend, kept
 * in SproutedState.dropped). The three forge into the SanChikarah (an alchemy recipe of the pack).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedState;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public abstract class SanChikarahPiece extends Item {

	{
		image = KeySheet.SANCHIKARAH;
		stackable = false;
		unique = true;
	}

	//the depth of branch 20 whose far pedestal holds the piece
	public abstract int levelDepth();

	//its mark in SproutedState.dropped once picked up there
	public String flag() {
		return "sanchikarah_" + levelDepth();
	}

	public boolean onOwnLevel() {
		return Dungeon.branch == SproutedBranch.ID && Dungeon.depth == levelDepth();
	}

	@Override
	public boolean doPickUp( Hero hero, int pos ) {
		if (super.doPickUp( hero, pos )) {
			if (Dungeon.level != null && onOwnLevel()) {
				SproutedState.get().drop( flag() );
			}
			return true;
		}
		return false;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	//the fork's price
	@Override
	public int value() {
		return 10 * quantity;
	}

	@Override
	public String desc() {
		return Messages.get( SanChikarahPiece.class, "desc" );
	}

	//the fork's Bop forged the three for free; here an alchemy pot does
	public static class Forge extends Recipe.SimpleRecipe {
		{
			inputs = new Class[]{ SanChikarahDeath.class, SanChikarahLife.class, SanChikarahTranscend.class };
			inQuantity = new int[]{ 1, 1, 1 };
			cost = 0;
			output = SanChikarah.class;
			outQuantity = 1;
		}
	}
}
