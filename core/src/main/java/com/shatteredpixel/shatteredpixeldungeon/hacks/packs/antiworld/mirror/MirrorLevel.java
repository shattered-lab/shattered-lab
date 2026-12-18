/*
 * Shattered Lab, content pack "Antiworld: Mirror".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * MirrorLevel: floors 21 to 24 of the Mirror. Reflections of every region over a chasm: the entrance, the
 * exit, 18 standard rooms of all the regions (every fourth a chasm bridge), 9 to 18 special rooms and 5 to 12
 * secret rooms, from the game's pools and Rat City's rat houses, built in loops and painted by Rat City's
 * painter (no merged rooms, no hidden doors, wooden floors). Every monster is amalgamic: the ones that rooms
 * place (statues, mimics, piranhas, rat guards) turn into amalgamic monsters too, and statues and mimics leave
 * their weapon and their loot behind. 30 to 36 of them start on a floor, 8 cells or further from the stairs
 * up, and come back twice as fast. Each floor has 15 to 30 extra items (upgrade scrolls, strength potions,
 * trinkets and artifacts among them), and one standard room in 8 holds 4 to 9 more.
 * Changes from the fork: the first floor's stairs up lead back to the Antiworld door (the fork: no way back);
 * the fork's Frozen rooms (the freezer and the frozen laboratory) belong to the fork's Frozen region, which is
 * not ported, and are left out of the pools; the fork's extra weight of rare items in the Mirror (its own item
 * system) is not ported. Room monsters are replaced in cell order, so a seed always gives the same floor.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mirror;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus.AntiworldDoor;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity.RatCityPainter;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity.RatRooms;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.LevelSize;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.Builder;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.LoopBuilder;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretArtilleryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretChestChasmRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretGardenRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretHoardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretHoneypotRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretLaboratoryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretLarderRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretLibraryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretMazeRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretRunestoneRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretSummoningRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretWellRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ArmoryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.CryptRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.CrystalChoiceRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.CrystalPathRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.CrystalVaultRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.GardenRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.LaboratoryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.LibraryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.MagicWellRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.MagicalFireRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.PoolRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.RunestoneRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SacrificeRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SentryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ShopRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.StatueRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.StorageRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ToxicGasRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.TrapsRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.TreasuryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.AquariumRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.BurnedRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.CaveRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.CavesFissureRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.CellBlockRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.ChasmBridgeRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.ChasmRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.CircleBasinRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.CirclePitRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.CircleWallRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.EmptyRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.FissureRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.GrassyGraveRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.HallwayRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.LibraryHallRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.LibraryRingRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.MinefieldRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.PillarsRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.PlantsRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.PlatformRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.RegionDecoBridgeRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.RegionDecoLineRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.RegionDecoPatchRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.RingRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.RitualRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.RuinsRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.SegmentedLibraryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.SegmentedRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.SewerPipeRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.SkullsRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StatueLineRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StatuesRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StripedRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StudyRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.SuspiciousChestRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.WaterBridgeRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.entrance.EntranceRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.exit.ExitRoom;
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
import java.util.Comparator;
import java.util.List;

public class MirrorLevel extends RegularLevel {

	{
		color1 = Mirror.COLOR1;
		color2 = Mirror.COLOR2;
		feeling = Feeling.CHASM;
	}

	//the room pools, in the fork's order
	public static final List<Class<? extends Room>> STANDARD = Arrays.asList( EmptyRoom.class, AquariumRoom.class,
			BurnedRoom.class, CaveRoom.class, CavesFissureRoom.class, CellBlockRoom.class, ChasmBridgeRoom.class,
			ChasmRoom.class, CircleBasinRoom.class, CirclePitRoom.class, CircleWallRoom.class, FissureRoom.class,
			GrassyGraveRoom.class, HallwayRoom.class, LibraryHallRoom.class, LibraryRingRoom.class, MinefieldRoom.class,
			PillarsRoom.class, PlantsRoom.class, PlatformRoom.class, RegionDecoBridgeRoom.class, RegionDecoLineRoom.class,
			RegionDecoPatchRoom.class, RingRoom.class, RitualRoom.class, RuinsRoom.class, SegmentedLibraryRoom.class,
			SegmentedRoom.class, SewerPipeRoom.class, SkullsRoom.class, StatueLineRoom.class, StatuesRoom.class,
			StripedRoom.class, StudyRoom.class, SuspiciousChestRoom.class, WaterBridgeRoom.class );
	public static final List<Class<? extends Room>> SPECIAL = Arrays.asList( ArmoryRoom.class, CryptRoom.class,
			CrystalChoiceRoom.class, CrystalPathRoom.class, CrystalVaultRoom.class, GardenRoom.class, LaboratoryRoom.class,
			LibraryRoom.class, MagicWellRoom.class, MagicalFireRoom.class, PoolRoom.class, RunestoneRoom.class,
			SacrificeRoom.class, SentryRoom.class, ShopRoom.class, StatueRoom.class, StorageRoom.class, ToxicGasRoom.class,
			TrapsRoom.class, TreasuryRoom.class, RatRooms.Warehouse.class, RatRooms.BridgeCache.class, RatRooms.Nest.class );
	public static final List<Class<? extends Room>> SECRET = Arrays.asList( SecretArtilleryRoom.class,
			SecretChestChasmRoom.class, SecretGardenRoom.class, SecretHoardRoom.class, SecretHoneypotRoom.class,
			SecretLaboratoryRoom.class, SecretLarderRoom.class, SecretLibraryRoom.class, SecretMazeRoom.class,
			SecretRunestoneRoom.class, SecretSummoningRoom.class, SecretWellRoom.class, RatRooms.Hideout.class,
			RatRooms.HiddenBridge.class, RatRooms.RoyalCache.class );

	//the fork's region intro, shown once, on the first arrival on the first floor
	private boolean introShown;

	@Override
	public String tilesTex(){
		return Mirror.TILES;
	}

	@Override
	public String waterTex(){
		return Mirror.WATER;
	}

	@Override
	public void playLevelMusic(){
		Mirror.playMusic( Mirror.MUSIC_ROOM );
	}

	private static Room sample( List<Class<? extends Room>> pool ){
		return Reflection.newInstance( pool.get( Random.Int( pool.size() ) ) );
	}

	@Override
	protected ArrayList<Room> initRooms(){
		ArrayList<Room> rooms = new ArrayList<>();
		rooms.add( roomEntrance = new EntranceRoom() );
		rooms.add( roomExit = new ExitRoom() );
		for (int i = 0; i < Mirror.STANDARD_ROOMS; i++) rooms.add( i % 4 == 0 ? new ChasmBridgeRoom() : sample( STANDARD ) );
		//one shop at most: the builder places only one, and the fork's floor with a second was thrown away
		//(the painter reported an unconnected room and the level was built again)
		boolean shop = false;
		for (int i = 0, n = Random.IntRange( Mirror.SPECIAL_MIN, Mirror.SPECIAL_MAX ); i < n; i++){
			Room r;
			do {
				r = sample( SPECIAL );
			} while (shop && r instanceof ShopRoom);
			shop |= r instanceof ShopRoom;
			rooms.add( r );
		}
		for (int i = 0, n = Random.IntRange( Mirror.SECRET_MIN, Mirror.SECRET_MAX ); i < n; i++) rooms.add( sample( SECRET ) );
		return rooms;
	}

	@Override
	protected Builder builder(){
		return new LoopBuilder().setLoopShape( 2, .45f, Random.Float( 0f, .4f ) );
	}

	@Override
	protected Painter painter(){
		return new RatCityPainter();
	}

	//RegularLevel.build, but the fork gives up after 80 tries of the builder: the level then starts over
	//with new rooms (Level.create calls build again)
	@SuppressWarnings("unchecked")
	@Override
	protected boolean build(){
		feeling = Feeling.CHASM;
		builder = builder();
		LevelSize.tune( builder );
		ArrayList<Room> initRooms = initRooms();
		Random.shuffle( initRooms );
		int attempts = 0;
		do {
			if (++attempts > Mirror.BUILD_ATTEMPTS) return false;
			for (Room r : initRooms){
				r.neigbours.clear();
				r.connected.clear();
			}
			rooms = builder.build( (ArrayList<Room>) initRooms.clone() );
		} while (rooms == null);
		return painter().paint( this, rooms );
	}

	@Override
	public Mob createMob(){
		return MirrorMobs.random();
	}

	@Override
	public int mobLimit(){
		return Mirror.mobLimit( Dungeon.depth );
	}

	@Override
	public float respawnCooldown(){
		return Mirror.respawnCooldown( super.respawnCooldown() );
	}

	//the rooms' monsters turn into amalgamic ones; then the floor's own start in the standard rooms other
	//than the entrance's, 8 cells or further from it
	//getTransition(cell) needs Dungeon.level, which is not set yet while the floor is made
	protected boolean onTransition( int cell ){
		Point p = cellToPoint( cell );
		for (LevelTransition t : transitions) if (t.inside( p )) return true;
		return false;
	}

	@Override
	protected void createMobs(){
		replaceRoomMonsters();
		ArrayList<Integer> cells = new ArrayList<>();
		for (Room room : rooms){
			if (!(room instanceof StandardRoom) || room == roomEntrance) continue;
			for (Point p : room.charPlaceablePoints( this )){
				int c = pointToCell( p );
				if (passable[c] && !solid[c] && !pit[c] && distance( c, entrance() ) >= Mirror.SPAWN_DISTANCE
						&& !onTransition( c ) && findMob( c ) == null && traps.get( c ) == null && !cells.contains( c )){
					cells.add( c );
				}
			}
		}
		Random.shuffle( cells );
		int n = mobLimit();
		for (int i = 0; i < n && !cells.isEmpty(); i++){
			Mob m = createMob();
			ChampionEnemy.rollForChampion( m );
			m.pos = cells.remove( cells.size() - 1 );
			mobs.add( m );
		}
	}

	//enemies placed by rooms become amalgamic monsters on their cells, statues and hidden mimics too (they
	//leave their weapon and loot behind); shopkeepers and other friendly creatures stay
	protected void replaceRoomMonsters(){
		ArrayList<Mob> list = new ArrayList<>( mobs );
		list.sort( Comparator.comparingInt( m -> m.pos ) );
		for (Mob m : list){
			if (MirrorMobs.isNative( m )) continue;
			if (m.alignment != Char.Alignment.ENEMY && !(m instanceof Mimic) && !(m instanceof Statue)) continue;
			if (m instanceof Mimic && ((Mimic) m).items != null){
				for (Item it : ((Mimic) m).items) drop( it, m.pos );
			}
			if (m instanceof Statue && ((Statue) m).weapon() != null) drop( ((Statue) m).weapon(), m.pos );
			Mob replacement = createMob();
			replacement.pos = m.pos;
			mobs.remove( m );
			mobs.add( replacement );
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
				if (passable[cell] && !pit[cell] && !solid[cell] && !onTransition( cell ) && heaps.get( cell ) == null
						&& findMob( cell ) == null && traps.get( cell ) == null) return cell;
			}
		}
		return entrance();
	}

	@Override
	protected void createItems(){
		super.createItems();
		for (int i = 0, n = Random.IntRange( Mirror.EXTRA_MIN, Mirror.EXTRA_MAX ); i < n; i++){
			Item it = Mirror.loot();
			if (it != null) drop( it, randomDropCell() );
		}
		for (Room room : rooms){
			if (!(room instanceof StandardRoom) || room == roomEntrance || Random.Int( Mirror.RICH_ROOM_CHANCE ) != 0) continue;
			ArrayList<Point> points = new ArrayList<>( room.itemPlaceablePoints( this ) );
			if (points.isEmpty()) continue;
			for (int i = 0, n = Random.IntRange( Mirror.RICH_ROOM_MIN, Mirror.RICH_ROOM_MAX ); i < n; i++){
				int cell = pointToCell( points.get( Random.Int( points.size() ) ) );
				if (passable[cell] && !pit[cell] && !solid[cell] && !onTransition( cell ) && traps.get( cell ) == null){
					drop( Mirror.loot(), cell );
				}
			}
		}
		//the mimics that the game's item placement made
		replaceRoomMonsters();
	}

	@Override
	public int fallCell( boolean fallIntoPit ){
		int cell = super.fallCell( false );
		return cell < 0 ? entrance() : cell;
	}

	//the first floor's stairs up lead back to the Antiworld door
	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ){
		if (transition.type == LevelTransition.Type.REGULAR_ENTRANCE && Dungeon.depth == MirrorBranch.FIRST
				&& Dungeon.branch == MirrorBranch.ID){
			if (locked) return false;
			Branches.toLibrary( Branches.byId( AntiworldDoor.ID ) );
			return true;
		}
		return super.activateTransition( hero, transition );
	}

	@Override
	public Group addVisuals(){
		super.addVisuals();
		if (!introShown && Dungeon.depth == MirrorBranch.FIRST && Dungeon.branch == MirrorBranch.ID && Dungeon.level == this){
			introShown = true;
			final String text = Messages.get( MirrorLevel.class, "intro" );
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
