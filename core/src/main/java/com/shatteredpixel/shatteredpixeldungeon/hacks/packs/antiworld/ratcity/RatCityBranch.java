/*
 * Shattered Lab, content pack "Antiworld: Rat City".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * RatCityBranch: branch 17, the fork's rat route (its branch 2). Part 1 is Rat City, depths 6 to 10: four town
 * floors and the Multirat's arena. The later parts (the Gnome Mines 11-15, the Forge of Wishes 16-20, the Barber
 * Catacombs 21-25) go on in the same branch: each adds its floors with chapter(), from its pack's constructor,
 * and the arena's north door then leads down to depth 11. A chapter's floors are there while its pack is on.
 * Rat City has no gate of its own: the Antiworld door of the Library leads to its first floor, and its first
 * floor's stairs up and the arena's way out lead back to that door. The game's floor-to-floor teleports would
 * land in the main dungeon, so they are off here; the Lab's own travel works.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity;

import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus.AntiworldDoor;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.connection.BridgeRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.connection.ConnectionRoom;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import java.util.function.IntFunction;

public class RatCityBranch extends Branch {

	public static final int ID = 17;
	public static final int FIRST = 6, ARENA = 10;

	//a run of floors of the branch, owned by a pack
	public static final class Chapter {
		public final int first, last;
		public final String pack;
		private final IntFunction<Level> level;
		//true: every corridor of the chapter's regular floors is a bridge (Rat City's painter rule)
		public final boolean bridges;

		Chapter( int first, int last, String pack, boolean bridges, IntFunction<Level> level ){
			this.first = first;
			this.last = last;
			this.pack = pack;
			this.bridges = bridges;
			this.level = level;
		}

		public boolean open(){
			ContentPack p = Packs.byId( pack );
			return p != null && Packs.enabled( p );
		}
	}

	private static final ArrayList<Chapter> CHAPTERS = new ArrayList<>();

	static {
		chapter( FIRST, ARENA, AntiworldRatCity.ID, true, d -> d == ARENA ? new RatCityBossLevel() : new RatCityTownLevel() );
	}

	//adds floors first..last to the branch (a later part of the route); level(depth) makes a new level
	public static void chapter( int first, int last, String pack, boolean bridges, IntFunction<Level> level ){
		for (Chapter c : CHAPTERS){
			if (first <= c.last && last >= c.first) throw new IllegalArgumentException( "Rat route depths " + first + "-" + last + " overlap " + c.first + "-" + c.last );
		}
		CHAPTERS.add( new Chapter( first, last, pack, bridges, level ) );
	}

	public static Chapter chapterAt( int depth ){
		for (Chapter c : CHAPTERS) if (depth >= c.first && depth <= c.last) return c;
		return null;
	}

	//the arena's north door leads on: a chapter starts right below it and its pack is on
	public static boolean continues(){
		Chapter c = chapterAt( ARENA + 1 );
		return c != null && c.open();
	}

	@Override
	public int id(){
		return ID;
	}

	@Override
	public int entryDepth(){
		return FIRST;
	}

	@Override
	public int lastDepth(){
		int last = FIRST;
		for (Chapter c : CHAPTERS) last = Math.max( last, c.last );
		return last;
	}

	//a floor whose chapter's pack is off is a dead end, as a missing floor is
	@Override
	public Level newLevel( int depth ){
		Chapter c = chapterAt( depth );
		return c == null || !c.open() ? null : c.level.apply( depth );
	}

	//on the door's menu while the pack is on
	@Override
	public boolean open(){
		Chapter c = chapterAt( FIRST );
		return c != null && c.open();
	}

	@Override
	public boolean libraryGate(){
		return false;
	}

	@Override
	public boolean noTeleport(){
		return true;
	}

	@Override
	public int signColor(){
		return AntiworldDoor.COLOR;
	}

	//Rat City has no lore pages of its own, and the prison's do not belong here
	@Override
	public Document loreDoc( Document regionDoc ){
		return null;
	}

	@Override
	public ConnectionRoom connectionRoom( int depth ){
		Chapter c = chapterAt( depth );
		return c != null && c.bridges ? new BridgeRoom() : null;
	}

	@Override
	public Image icon(){
		return new Image( RatCitySprites.DIR + "multirat.png", 0, 0, 16, 16 );
	}
}
