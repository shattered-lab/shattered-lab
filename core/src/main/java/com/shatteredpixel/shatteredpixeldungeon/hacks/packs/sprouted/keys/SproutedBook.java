/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F items/BookOfDead, BookOfLife, BookOfTranscendence: three copies of one class): the books of the book
 * levels. READ on a floor of the main dungeon (or in the Library) takes the hero to the book's level, built
 * anew; READ there, standing on the far pedestal, brings the hero back to the same floor and cell, and the book
 * stays behind on that level. Elsewhere on that level, and on the other side levels, the book cannot be read;
 * on a boss floor a strong aura stops it. The turn is lost either way.
 * Port notes:
 * - the fork allowed every floor of its main dungeon but the boss floors; Lab allows the floors the ancient
 *   keys allow (SproutedKey.usableHere);
 * - the fork's depth-21 shop sold the books (225,000 gold each); here they are on the Library shelf only, and
 *   they have no price;
 * - a pet that does not follow no longer stops the book: pets always follow in Lab.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedPortal;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

public abstract class SproutedBook extends Item {

	public static final String AC_READ = "READ";
	public static final float TIME_TO_USE = 1;

	{
		stackable = false;
		unique = true;
	}

	//the depth of branch 20 the book opens
	public abstract int levelDepth();

	//the book's glow (the fork's Glowing)
	protected abstract int glowColor();

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_READ );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		if (!action.equals( AC_READ )) {
			super.execute( hero, action );
			return;
		}
		hero.spend( TIME_TO_USE );
		if (onOwnLevel()) {
			if (onPedestal( hero )) {
				hero.busy();
				leave( hero );
			} else {
				GLog.w( Messages.get( this, "preventing2" ) );
			}
		} else if (Dungeon.branch == SproutedBranch.ID) {
			GLog.w( Messages.get( this, "preventing2" ) );
		} else if (SproutedKey.usableHere()) {
			hero.busy();
			SproutedPortal.go( hero, SproutedBranch.ID, levelDepth(), true );
		} else {
			GLog.w( Messages.get( SproutedBook.class, "preventing" ) );
		}
	}

	public boolean onOwnLevel() {
		return Dungeon.branch == SproutedBranch.ID && Dungeon.depth == levelDepth();
	}

	//whether the hero stands on the level's far pedestal (the fork's exit)
	public static boolean onPedestal( Hero hero ) {
		return Dungeon.level instanceof BookLevel && ((BookLevel) Dungeon.level).pedestal() == hero.pos;
	}

	//back from the book's level: the book stays on it
	public void leave( Hero hero ) {
		Heap heap = Dungeon.level.drop( detachAll( hero.belongings.backpack ), hero.pos );
		if (heap.sprite != null) heap.sprite.drop( hero.pos );
		updateQuickslot();
		SproutedPortal.back( hero );
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return new ItemSprite.Glowing( glowColor() );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc" ) + "\n\n" + Messages.get( SproutedBook.class, "use" );
	}
}
