/*
 * Shattered Lab, content pack "Magic Ling: the nimble thief".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * MagicLingThief: the pack. One thief a run waits on floor 8 or 9 and goes for the most valuable thing in the bag.
 * Beaten, he begs for his life and offers the way to his pawn shop (PawnShopBranch).
 * In the fork he led to its tombs, a plot with floors of its own that isn't here.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.thief;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.watabou.noosa.Image;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class MagicLingThief extends ContentPack {

	public static final String ID = "magicling_thief", DIR = "sprites/packs/magicling_thief/";

	@Override
	public String id(){ return ID; }

	@Override
	public Image icon(){ return new Image( DIR + "nimble_thief_npc.png", 0, 0, 14, 16 ); }

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){ return new ArrayList<>(); }

	@Override
	public ArrayList<Class<? extends Mob>> mobs(){
		ArrayList<Class<? extends Mob>> out = new ArrayList<>();
		out.add( NimbleThief.class );
		return out;
	}

	@Override
	public ArrayList<Branch> branches(){
		ArrayList<Branch> out = new ArrayList<>();
		out.add( new PawnShopBranch() );
		return out;
	}

	/** The floor of this run's thief, 8 or 9. */
	public static int floor(){
		return 8 + (int) ((Dungeon.seed ^ (Dungeon.seed >>> 17)) & 1);
	}

	/** AntiworldMobs.afterGeneration, a hook of Level.create: puts him on his floor, with random numbers of his own. */
	public static void afterGeneration( Level l ){
		if (Dungeon.branch != 0 || Dungeon.depth != floor() || !Packs.enabled( Packs.byId( ID ) )) return;
		Random.pushGenerator( Dungeon.seedCurDepth() + 28 );
		try {
			int start = l.entrance();
			if (start < 0) return;
			PathFinder.buildDistanceMap( start, BArray.or( l.passable, l.avoid, null ) );
			ArrayList<Integer> cells = new ArrayList<>();
			for (int c = 0; c < l.length(); c++){
				if (PathFinder.distance[c] >= 12 && PathFinder.distance[c] != Integer.MAX_VALUE && l.passable[c] && !l.avoid[c] && !l.solid[c]
						&& l.findMob( c ) == null && l.traps.get( c ) == null && l.plants.get( c ) == null && c != l.exit()) cells.add( c );
			}
			if (cells.isEmpty()) return;
			NimbleThief t = new NimbleThief();
			t.pos = Random.element( cells );
			l.mobs.add( t );
		} finally {
			Random.popGenerator();
		}
	}
}
