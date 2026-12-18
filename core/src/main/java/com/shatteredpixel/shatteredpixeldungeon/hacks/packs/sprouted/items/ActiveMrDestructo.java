/*
 * Shattered Lab, content pack "Sprouted: loose items".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F items/ActiveMrDestructo.java): "It reads, MR DESTRUCTO." ACTIVATE & THROW sets up the turret Mr Destructo
 * where it lands (not over a chasm); a plain throw just drops it. In the fork Goo drops it half the time.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;

import java.util.ArrayList;

public class ActiveMrDestructo extends Item {

	public static final String AC_ACTIVATETHROW = "ACTIVATETHROW";

	{
		image = ItemSheet.ACTIVE_MR_DESTRUCTO;
		defaultAction = AC_ACTIVATETHROW;
		stackable = true;
	}

	//as the fork's static flag: the throw that follows ACTIVATE & THROW sets the turret up
	private static boolean activate = false;

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_ACTIVATETHROW );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		if (action.equals( AC_ACTIVATETHROW )) {
			activate = true;
			action = AC_THROW;
		} else {
			activate = false;
		}
		super.execute( hero, action );
	}

	protected void spawn( int cell ) {
		MrDestructo.spawnAt( cell );
	}

	@Override
	protected void onThrow( int cell ) {
		boolean on = activate;
		activate = false;
		int land = ThrownHelper.landing( cell );
		if (on && land != -1 && !Dungeon.level.pit[land]) {
			spawn( land );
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
}
