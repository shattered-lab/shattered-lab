/*
 * Shattered Lab, content pack "Antiworld: Rat City".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * RatCityTownLevel: floors 6 to 9 of Rat City. Houses and bridges over a chasm: 12 standard rooms (chasm
 * bridges, pillars, cell blocks and empty rooms in turn), the rat shop on floor 6, one special room of the game
 * (a laboratory on floor 8), one rat house, one secret room of the game and one secret rat house; every corridor
 * is a bridge. The city's monsters are rats, albinos, rat archers and rat mages, 12 to 18 of them, and they come
 * back 2.5 times as fast as elsewhere.
 * Changes from the fork: the first floor's stairs up lead to the Antiworld door of the Library (the fork: the
 * Rat King's room on sewers 5); the fork's laboratory floor also raises the run's laboratory count, which is not
 * done here, so Rat City does not change the main dungeon's alchemy rooms; and as a side trip Rat City does not
 * take the main dungeon's food, strength potions and upgrade scrolls (in the fork it replaces the prison).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus.AntiworldDoor;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.Builder;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.LoopBuilder;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretHoardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretLaboratoryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretLarderRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretLibraryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretMazeRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ArmoryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.CrystalChoiceRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.LaboratoryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.LibraryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.StorageRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.TrapsRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.TreasuryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.CellBlockRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.ChasmBridgeRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.EmptyRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.PillarsRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.entrance.EntranceRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.exit.ExitRoom;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ShadowCaster;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndStory;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.utils.Bundle;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RatCityTownLevel extends RegularLevel {

	{
		color1 = RatCity.COLOR1;
		color2 = RatCity.COLOR2;
		feeling = Feeling.CHASM;
	}

	public static final int STANDARD_ROOMS = 12;

	//the room pools, one room of each per floor
	public static final List<Class<? extends Room>> SPECIALS = Arrays.asList( ArmoryRoom.class, TreasuryRoom.class,
			StorageRoom.class, TrapsRoom.class, LibraryRoom.class, CrystalChoiceRoom.class );
	public static final List<Class<? extends Room>> RAT_SPECIALS = Arrays.asList( RatRooms.Warehouse.class,
			RatRooms.Armory.class, RatRooms.Lab.class, RatRooms.BridgeCache.class, RatRooms.Treasury.class, RatRooms.Nest.class );
	public static final List<Class<? extends Room>> SECRETS = Arrays.asList( SecretLibraryRoom.class,
			SecretLarderRoom.class, SecretLaboratoryRoom.class, SecretHoardRoom.class, SecretMazeRoom.class );
	public static final List<Class<? extends Room>> RAT_SECRETS = Arrays.asList( RatRooms.Hideout.class,
			RatRooms.Home.class, RatRooms.HiddenLab.class, RatRooms.HiddenBridge.class, RatRooms.RoyalCache.class );

	//the floor with the laboratory in place of a special room of the game
	public static final int LAB_DEPTH = 8;

	//the fork's region intro, shown once, on the first arrival on the first floor
	private boolean introShown;

	@Override
	public String tilesTex(){
		return Assets.Environment.TILES_SEWERS;
	}

	@Override
	public String waterTex(){
		return Assets.Environment.WATER_SEWERS;
	}

	@Override
	public void playLevelMusic(){
		RatCity.playMusic( false );
	}

	private static void pick( ArrayList<Room> rooms, List<Class<? extends Room>> pool ){
		rooms.add( Reflection.newInstance( pool.get( Random.Int( pool.size() ) ) ) );
	}

	@Override
	protected ArrayList<Room> initRooms(){
		ArrayList<Room> rooms = new ArrayList<>();
		rooms.add( roomEntrance = new EntranceRoom() );
		rooms.add( roomExit = new ExitRoom() );
		for (int i = 0; i < STANDARD_ROOMS; i++){
			switch (i % 4){
				case 0: rooms.add( new ChasmBridgeRoom() ); break;
				case 1: rooms.add( new PillarsRoom() ); break;
				case 2: rooms.add( new CellBlockRoom() ); break;
				default: rooms.add( new EmptyRoom() );
			}
		}
		if (Dungeon.shopOnLevel()) rooms.add( new RatRooms.Shop() );
		if (Dungeon.depth == LAB_DEPTH) rooms.add( new LaboratoryRoom() );
		else pick( rooms, SPECIALS );
		pick( rooms, RAT_SPECIALS );
		pick( rooms, SECRETS );
		pick( rooms, RAT_SECRETS );
		return rooms;
	}

	@Override
	protected Builder builder(){
		return new LoopBuilder().setLoopShape( 2, 0.4f, Random.Float( 0f, 0.5f ) );
	}

	@Override
	protected Painter painter(){
		return new RatCityPainter();
	}

	@Override
	protected boolean build(){
		feeling = Feeling.CHASM;
		return super.build();
	}

	@Override
	public Mob createMob(){
		return RatCity.createMob();
	}

	@Override
	public int mobLimit(){
		return RatCity.mobLimit( Dungeon.depth );
	}

	@Override
	public float respawnCooldown(){
		return RatCity.respawnCooldown( super.respawnCooldown() );
	}

	//monsters start in the standard rooms other than the entrance's, out of its sight and 5 or more cells from it
	@Override
	protected void createMobs(){
		ArrayList<Integer> cells = new ArrayList<>();
		boolean[] fov = new boolean[length()];
		Point e = cellToPoint( entrance() );
		ShadowCaster.castShadow( e.x, e.y, width(), fov, losBlocking, 8 );
		for (Room room : rooms){
			if (!(room instanceof StandardRoom) || room == roomEntrance) continue;
			for (Point p : room.charPlaceablePoints( this )){
				int c = pointToCell( p );
				if (passable[c] && !solid[c] && !pit[c] && !fov[c] && distance( c, entrance() ) >= 5 && c != exit()
						&& findMob( c ) == null && traps.get( c ) == null && !cells.contains( c )) cells.add( c );
			}
		}
		Random.shuffle( cells );
		int remaining = mobLimit();
		for (Mob m : mobs) if (m.alignment == Char.Alignment.ENEMY) remaining--;
		for (int i = 0; i < remaining && !cells.isEmpty(); i++){
			Mob m = createMob();
			ChampionEnemy.rollForChampion( m );
			int n = cells.size() - 1;
			if (Char.hasProp( m, Char.Property.LARGE )) while (n >= 0 && !openSpace[cells.get( n )]) n--;
			if (n >= 0){
				m.pos = cells.remove( n );
				mobs.add( m );
			}
		}
	}

	//the game's placement can run out of tries; an item it must place still goes somewhere reachable
	@Override
	protected int randomDropCell(){
		int c = super.randomDropCell();
		if (c >= 0) return c;
		for (Room room : rooms){
			if (!(room instanceof StandardRoom) || room == roomEntrance) continue;
			for (Point p : room.itemPlaceablePoints( this )){
				int cell = pointToCell( p );
				if (passable[cell] && !solid[cell] && !pit[cell] && cell != exit() && traps.get( cell ) == null
						&& findMob( cell ) == null && heaps.get( cell ) == null) return cell;
			}
		}
		return entrance();
	}

	@Override
	public int fallCell( boolean fallIntoPit ){
		int cell = super.fallCell( fallIntoPit );
		return cell < 0 ? entrance() : cell;
	}

	//the first floor's stairs up lead back to the Antiworld door
	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ){
		if (transition.type == LevelTransition.Type.REGULAR_ENTRANCE && Dungeon.depth == RatCityBranch.FIRST){
			if (locked) return false;
			Branches.toLibrary( Branches.byId( AntiworldDoor.ID ) );
			return true;
		}
		return super.activateTransition( hero, transition );
	}

	@Override
	public Group addVisuals(){
		super.addVisuals();
		if (!introShown && Dungeon.depth == RatCityBranch.FIRST && Dungeon.level == this){
			introShown = true;
			final String text = Messages.get( RatCityTownLevel.class, "intro" );
			Game.runOnRenderThread( () -> GameScene.show( new WndStory( text ) ) );
		}
		return visuals;
	}

	private static final String INTRO = "intro_shown";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( INTRO, introShown );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		introShown = bundle.getBoolean( INTRO );
	}
}
