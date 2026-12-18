/*
 * Shattered Lab, content pack "Antiworld: Rat City".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The pack: Rat City, part 1 of the fork's rat route (branch 17, depths 6 to 10), behind the Antiworld door of
 * the Library: four floors of a rat town over a chasm, with the rat archer, the rat mage, the rat merchant's
 * shop and the rat houses, and the Multirat's arena on floor 10. Its items are the rat flute and the rat potion
 * (sold in the shop) and the Rat Dream (the Multirat's drop). The rat cheese of the shop is antiworld_items'.
 * In the fork Rat City opens on sewers floor 5, by the Rat King, once Goo or the ice golem is beaten, and takes
 * the place of the prison; here it is a side trip from the Antiworld door.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import java.util.Arrays;

public class AntiworldRatCity extends ContentPack {

	public static final String ID = "antiworld_ratcity";

	static {
		//registers item sheet slot 54 with the pack
		int ignored = RatCitySheet.RAT_DREAM;
	}

	@Override
	public String id(){
		return ID;
	}

	@Override
	public Image icon(){
		return new Image( RatCitySprites.DIR + "multirat.png", 0, 0, 16, 16 );
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		//the rat shop's spell and brew stand among the other brews and spells while the items pack is on (AntiworldItems)
		if (LibraryCatalog.packOn( "antiworld_items" )) out.add( new LibraryCatalog.Section( "sec_loot" ).rowOf( RatDream.class ) );
		else out.add( new LibraryCatalog.Section( "sec_items" ).rowOf( RatFlute.class, RatPotion.class, RatDream.class ) );
		return out;
	}

	//the bestiary: the city's own monsters and its boss (the rats and albinos are the game's)
	@Override
	public ArrayList<Class<? extends Mob>> mobs(){
		return new ArrayList<>( Arrays.asList(
				RatArcher.class,
				RatMage.class,
				Multirat.class
		) );
	}

	@Override
	public ArrayList<Branch> branches(){
		ArrayList<Branch> out = new ArrayList<>();
		out.add( new RatCityBranch() );
		return out;
	}
}
