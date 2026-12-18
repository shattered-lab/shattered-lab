/*
 * Shattered Lab, content pack "Sprouted: loose items".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F items/SeekingBombItem.java): a bomb with magic machinery inside. LIGHT & THROW releases it where it lands
 * as a seeking bomb (SeekingBombNPC) that hunts monsters and blows up on them; a plain throw just drops it.
 * In the fork the rogue crafts it from a bomb past level 14.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;

import java.util.ArrayList;

public class SeekingBombItem extends Item {

	public static final String AC_LIGHTTHROW = "LIGHTTHROW";

	{
		image = ItemSheet.SEEKING_BOMB;
		defaultAction = AC_LIGHTTHROW;
		stackable = true;
	}

	//as the fork's static flag: the throw that follows LIGHT & THROW releases the bomb
	private static boolean seek = false;

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_LIGHTTHROW );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		if (action.equals( AC_LIGHTTHROW )) {
			seek = true;
			action = AC_THROW;
		} else {
			seek = false;
		}
		super.execute( hero, action );
	}

	protected void release( int cell ) {
		SeekingBombNPC.spawnAt( cell );
	}

	@Override
	protected void onThrow( int cell ) {
		boolean on = seek;
		seek = false;
		int land = ThrownHelper.landing( cell );
		if (on && land != -1 && !Dungeon.level.pit[land]) {
			release( land );
		} else if (land != -1 && land != cell) {
			Dungeon.level.drop( this, land ).sprite.drop( cell );
		} else {
			super.onThrow( cell );
		}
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
	public int value() {
		return 20 * quantity;
	}
}
