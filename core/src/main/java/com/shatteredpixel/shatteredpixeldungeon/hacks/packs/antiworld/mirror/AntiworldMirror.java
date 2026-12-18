/*
 * Shattered Lab, content pack "Antiworld: Mirror".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The pack: the Mirror, the fork's endgame region (branch 18, depths 21 to 25), behind the Antiworld door of
 * the Library: four huge floors of reflected rooms over a chasm, crowded with amalgamic monsters and strewn
 * with extra loot, and on floor 25 an empty maze where You waits, the hero's own reflection. The pack has no
 * items. In the fork the Mirror opens from a room on floor 1 once the Amulet is taken, and beating You ends
 * the run; here it is a side trip from the Antiworld door.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mirror;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import java.util.Arrays;

public class AntiworldMirror extends ContentPack {

	public static final String ID = "antiworld_mirror";

	@Override
	public String id(){
		return ID;
	}

	public static Image youIcon(){
		return new Image( MirrorSprites.DIR + "you_warrior.png", 0, 0, 16, 16 );
	}

	@Override
	public Image icon(){
		return youIcon();
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		return new ArrayList<>();
	}

	//the bestiary: the Mirror's monsters, You's summons and You
	@Override
	public ArrayList<Class<? extends Mob>> mobs(){
		return new ArrayList<>( Arrays.asList(
				MirrorMobs.Serpent.class,
				MirrorMobs.Robber.class,
				MirrorMobs.Sorcerer.class,
				MirrorMobs.Revenant.class,
				MirrorMobs.Gaze.class,
				MirrorMobs.Ghost.class,
				MirrorMobs.Bee.class,
				YouBoss.class
		) );
	}

	@Override
	public ArrayList<Branch> branches(){
		ArrayList<Branch> out = new ArrayList<>();
		out.add( new MirrorBranch() );
		return out;
	}
}
