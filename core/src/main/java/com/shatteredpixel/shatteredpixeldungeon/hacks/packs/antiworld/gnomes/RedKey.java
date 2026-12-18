/*
 * Shattered Lab, content pack "Antiworld: Gnome Mines".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * RedKey: the keykeeper's drop, which opens the red door of the rocker's guitar room on floor 13 (used up).
 * The game's keys do not work off the main dungeon; three one-line hooks in Hero let this one: actUnlock asks
 * fits() (the hero walks up and turns the key), onOperateComplete asks open() (the key is used and the door
 * opens), and the message for a missing key is lockedText(). Each is false, or the game's text, on any other
 * floor, so they change nothing while the pack is off.
 * Changes from the fork: its text called it the key to the impossible chest (of the fork's Gehenna); here it
 * names the door it opens.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.gnomes;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class RedKey extends Item {

	{
		image = GnomeSheet.RED_KEY;
		unique = true;
		stackable = true;
	}

	@Override
	public boolean isIdentified(){
		return true;
	}

	@Override
	public boolean isUpgradable(){
		return false;
	}

	//Hero.actUnlock/onOperateComplete: the red door takes the red key, also where the game's keys work (Branches.keys)
	public static boolean redDoor( int cell ){
		return Dungeon.level instanceof GnomeRegularLevel && ((GnomeRegularLevel) Dungeon.level).redDoor( cell );
	}

	//Hero.actUnlock: the door is the red door and the hero has its key
	public static boolean fits( Hero hero, int cell ){
		return redDoor( cell ) && hero.belongings.getItem( RedKey.class ) != null;
	}

	//Hero.onOperateComplete: the key is used up and the red door opens
	public static boolean open( Hero hero, int cell ){
		if (!fits( hero, cell )) return false;
		hero.belongings.getItem( RedKey.class ).detach( hero.belongings.backpack );
		Level.set( cell, Terrain.DOOR );
		return true;
	}

	//Hero.actUnlock: what the hero is told at a door he can't open
	public static String lockedText( int cell, String text ){
		return redDoor( cell ) ? Messages.get( RedKey.class, "required" ) : text;
	}
}
