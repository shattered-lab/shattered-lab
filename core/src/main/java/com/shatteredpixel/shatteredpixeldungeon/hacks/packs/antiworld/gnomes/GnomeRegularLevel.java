/*
 * Shattered Lab, content pack "Antiworld: Gnome Mines".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * GnomeRegularLevel: floors 11 to 14 of the rat route, the Gnome Mines. Caves of the game's kind (6 or 7
 * standard rooms, 2 or 3 special rooms and the game's secret rooms, the caves' painter, water, grass and traps)
 * in the mines' blue-grey tiles, with crystals in place of the caves' decorations (every rock, half of the other
 * kind), a mine room on three floors in five, and on floor 13 the gnome rocker and his guitar room behind the
 * red door. The monsters are spinners, bats and the gnomes; every gnome tamer comes with a bat. The first floor's
 * stairs up lead to the north door of the Multirat's arena, where the mines begin.
 * Changes from the fork: there the mines took the place of the caves; here they are a side trip, so their special
 * and secret rooms are drawn as the game's caves draw them but do not use up the main dungeon's choice of rooms,
 * and the floors do not take the main dungeon's food, strength potions and upgrade scrolls (as in Rat City). The
 * red door is the game's locked door (the fork's red door looks the same), opened only by the red key.
 * The game's champion monsters and the mutated creatures rule apply to the mines' monsters too.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.gnomes;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.CavesPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ShopRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.BurningTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ConfusionTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.CorrosionTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FrostTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GatewayTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GeyserTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GrippingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GuardianTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.PitfallTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.PoisonDartTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.RockfallTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.StormTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.SummoningTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.WarpingTrap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndStory;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.utils.Bundle;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class GnomeRegularLevel extends RegularLevel {

	{
		color1 = GnomeMines.COLOR1;
		color2 = GnomeMines.COLOR2;
	}

	//the fork's region intro, shown once, on the first arrival on the first floor
	private boolean introShown;
	//floor 13: the cell of the red door, or -1
	private int redDoor = -1;

	@Override
	public String tilesTex(){
		return GnomeSprites.DIR + "tiles_gnome_mines.png";
	}

	@Override
	public String waterTex(){
		return GnomeSprites.DIR + "water_gnome_mines.png";
	}

	@Override
	public void playLevelMusic(){
		GnomeMines.playMusic( false );
	}

	@Override
	protected int standardRooms( boolean forceMax ){
		return forceMax ? 7 : 6 + Random.chances( new float[]{ 2, 1 } );
	}

	@Override
	protected int specialRooms( boolean forceMax ){
		return forceMax ? 3 : 2 + Random.chances( new float[]{ 4, 1 } );
	}

	@Override
	protected Painter painter(){
		return new CavesPainter()
				.setWater( feeling == Feeling.WATER ? .85f : .30f, 6 )
				.setGrass( feeling == Feeling.GRASS ? .65f : .15f, 3 )
				.setTraps( nTraps(), trapClasses(), trapChances() );
	}

	@Override
	protected ArrayList<Room> initRooms(){
		//the game's rooms, drawn from the run's pools, which are then put back as they were
		Bundle pools = new Bundle();
		SpecialRoom.storeRoomsInBundle( pools );
		SecretRoom.storeRoomsInBundle( pools );
		int labs = Dungeon.LimitedDrops.LAB_ROOM.count;
		ArrayList<Room> rooms = super.initRooms();
		SpecialRoom.restoreRoomsFromBundle( pools );
		SecretRoom.restoreRoomsFromBundle( pools );
		Dungeon.LimitedDrops.LAB_ROOM.count = labs;

		//no shop in the mines
		for (Room r : rooms.toArray( new Room[0] )) if (r instanceof ShopRoom) rooms.remove( r );
		GnomeRooms.addNative( rooms );
		if (Dungeon.depth == GnomeMines.ROCKER_DEPTH) rooms.add( new GnomeRooms.GuitarRoom() );
		return rooms;
	}

	@Override
	protected boolean build(){
		if (!super.build()) return false;
		//the first floor's stairs up lead to the north door of the Multirat's arena
		if (Dungeon.depth == GnomeMines.FIRST){
			for (LevelTransition t : transitions){
				if (t.type == LevelTransition.Type.REGULAR_ENTRANCE) t.destType = LevelTransition.Type.BRANCH_EXIT;
			}
		}
		//the caves' solid decorations grow into crystals
		for (int i = 0; i < length(); i++){
			if (map[i] == Terrain.REGION_DECO || map[i] == Terrain.REGION_DECO_ALT && Random.Int( 2 ) == 0) map[i] = Terrain.MINE_CRYSTAL;
		}
		return true;
	}

	@Override
	public Mob createMob(){
		return GnomeMines.createMob();
	}

	@Override
	protected void createMobs(){
		super.createMobs();
		for (Mob m : new ArrayList<>( mobs )){
			if (m instanceof GnomeMobs.Tamer){
				Bat b = new Bat();
				if (GnomeMobs.Gnome.spawnNear( this, m.pos, b, false ) >= 0) ((GnomeMobs.Tamer) m).pair( b );
			}
		}
		if (Dungeon.depth == GnomeMines.ROCKER_DEPTH){
			GnomeRocker r = new GnomeRocker();
			int p = randomRespawnCell( r );
			//the fork's fallback: the first free cell, here first in a standard room (a secret or locked room could
			//hide him), and without Level.getTransition(cell), which needs Dungeon.level and broke the floor's build
			for (int pass = 0; pass < 2 && (p < 0 || findMob( p ) != null); pass++){
				p = -1;
				for (int i = 0; i < length(); i++){
					if (insideMap( i ) && passable[i] && !pit[i] && findMob( i ) == null && !GnomeOptics.transitionAt( this, i )
							&& !(room( i ) instanceof GnomeRooms.GuitarRoom) && (pass == 1 || room( i ) instanceof StandardRoom)){
						p = i;
						break;
					}
				}
			}
			if (p >= 0){
				r.pos = p;
				mobs.add( r );
			}
		}
	}

	@Override
	protected void createItems(){
		super.createItems();
		for (Room r : rooms){
			if (r instanceof GnomeRooms.GuitarRoom && ((GnomeRooms.GuitarRoom) r).entrance() != null){
				redDoor = pointToCell( ((GnomeRooms.GuitarRoom) r).entrance() );
				set( redDoor, Terrain.LOCKED_DOOR, this );
			}
		}
	}

	//the red door of floor 13, while it is shut
	public boolean redDoor( int cell ){
		return cell >= 0 && cell == redDoor && map[cell] == Terrain.LOCKED_DOOR;
	}

	public int redDoorCell(){
		return redDoor;
	}

	@Override
	protected Class<?>[] trapClasses(){
		return new Class[]{
				BurningTrap.class, PoisonDartTrap.class, FrostTrap.class, StormTrap.class, CorrosionTrap.class,
				GrippingTrap.class, RockfallTrap.class, GuardianTrap.class,
				ConfusionTrap.class, SummoningTrap.class, WarpingTrap.class, PitfallTrap.class, GatewayTrap.class, GeyserTrap.class };
	}

	@Override
	protected float[] trapChances(){
		return new float[]{
				4, 4, 4, 4, 4,
				2, 2, 2,
				1, 1, 1, 1, 1, 1 };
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

	@Override
	public Group addVisuals(){
		super.addVisuals();
		if (!introShown && Dungeon.depth == GnomeMines.FIRST && Dungeon.level == this){
			introShown = true;
			final String text = Messages.get( GnomeRegularLevel.class, "intro" );
			Game.runOnRenderThread( () -> GameScene.show( new WndStory( text ) ) );
		}
		return visuals;
	}

	private static final String INTRO = "intro_shown";
	private static final String RED_DOOR = "red_door";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( INTRO, introShown );
		bundle.put( RED_DOOR, redDoor );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		introShown = bundle.getBoolean( INTRO );
		redDoor = bundle.contains( RED_DOOR ) ? bundle.getInt( RED_DOOR ) : -1;
	}
}
