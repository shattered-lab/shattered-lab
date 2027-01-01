/*
 * Shattered Lab, content pack "Antiworld: bonus floors".
 * AntiworldDoor: branch 14, the one Library gate of every Antiworld destination, so the Antiworld branches
 * share one gate cell. It has no floors of its own: stepping on it opens a menu of the destination branches
 * whose packs are on, and each of them leads back here (Branches.toLibrary(AntiworldDoor)). The gate is
 * there while at least one destination is.
 * Later Antiworld packs add their branch ids to DESTINATIONS (Rat City, the Mirror, JASG).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Game;

import java.util.ArrayList;

public class AntiworldDoor extends Branch {

	public static final int ID = 14;
	public static final int COLOR = 0xB070FF;

	//the destination branches, in menu order
	public static final int[] DESTINATIONS = { BonusBranch.Tanks.ID, BonusBranch.Pulsating.ID,
			com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity.RatCityBranch.ID,
			com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mirror.MirrorBranch.ID,
			com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.jasg.JasgBranch.ID, //SHD
			com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien.AlienBranch.ID,
			com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien.SaucerBranch.ID, //SHD
			com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien.reactor.ReactorBranch.ID, //SHD
			com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.archaeologist.MemoryBranch.ID }; //SHD

	@Override
	public int id(){
		return ID;
	}

	//the gate's own transition names the first destination's depth; the menu makes the real ones
	@Override
	public int entryDepth(){
		return BonusBranch.Tanks.DEPTH;
	}

	@Override
	public Level newLevel( int depth ){
		return null;
	}

	@Override
	public int signColor(){
		return COLOR;
	}

	@Override
	public boolean noTeleport(){
		return true;
	}

	//open while any destination is
	@Override
	public boolean open(){
		return !destinations().isEmpty();
	}

	//the destinations that exist and whose packs are on, in menu order
	public static ArrayList<Branch> destinations(){
		ArrayList<Branch> out = new ArrayList<>();
		for (int id : DESTINATIONS){
			Branch b = Branches.byId( id );
			if (b != null && b.open()) out.add( b );
		}
		return out;
	}

	@Override
	public void enterFromLibrary( Hero hero, final LevelTransition gate ){
		Game.runOnRenderThread( () -> GameScene.show( new Menu( this, gate.cell(), destinations() ) ) );
	}

	public static class Menu extends WndOptions {

		private final int cell;
		private final ArrayList<Branch> places;

		//the list while WndOptions builds its buttons: it asks hasInfo from its own constructor, before
		//this window's fields are set
		private static ArrayList<Branch> building;

		private static String[] names( ArrayList<Branch> places ){
			building = places;
			String[] out = new String[places.size() + 1];
			for (int i = 0; i < places.size(); i++) out[i] = Messages.titleCase( places.get( i ).title() );
			out[places.size()] = Messages.get( AntiworldDoor.class, "stay" );
			return out;
		}

		public Menu( AntiworldDoor door, int cell, ArrayList<Branch> places ){
			super( door.icon(), Messages.titleCase( door.title() ),
					places.isEmpty() ? Messages.get( AntiworldDoor.class, "empty" ) : door.desc(), names( places ) );
			this.cell = cell;
			this.places = places;
			building = null;
		}

		private ArrayList<Branch> list(){
			return places != null ? places : building;
		}

		public int count(){
			return places.size();
		}

		public Branch place( int i ){
			return places.get( i );
		}

		//as a tap on an option (the test stand uses it)
		public void choose( int i ){
			hide();
			onSelect( i );
		}

		@Override
		protected void onSelect( int i ){
			if (i < 0 || i >= places.size()) return;
			Branch b = places.get( i );
			com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.jasg.JasgBranch.markLibraryEntry(b,Dungeon.hero()); //SHD
			com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.archaeologist.ArchaeologyQuest.markLibraryEntry(b,Dungeon.hero(),cell); //SHD
			Branches.enter( b, new LevelTransition( Dungeon.level, cell, LevelTransition.Type.BRANCH_EXIT,
					b.entryDepth(), b.id(), LevelTransition.Type.REGULAR_ENTRANCE ) );
		}

		@Override
		protected boolean hasInfo( int index ){
			ArrayList<Branch> l = list();
			return l != null && index < l.size();
		}

		@Override
		protected void onInfo( int index ){
			Branch b = places.get( index );
			GameScene.show( new WndTitledMessage( b.icon(), Messages.titleCase( b.title() ), b.desc() ) );
		}
	}
}
