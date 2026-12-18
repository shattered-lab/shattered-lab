/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F levels/TenguDenLevel.java, F levels/painters/RatKingPainter2.java): the Tengu den, boss arenas room 11. A
 * copy of the old sewer boss level on the caves tiles: the arrival room, where the hero stands on a pedestal
 * under a decorated wall with a row of water below it, and four rooms in a loop with one tunnel between each two,
 * so that Tengu can be led around it. Tengu (TenguDen) sleeps in one of the four rooms. Next to the loop a hidden
 * door leads to the rat king's treasure room: chests all along its walls (an egg, a phase pitcher seed, a
 * berry, a starflower seed, a Mr Destructo, a seeking cluster bomb or a few coins), one of them a mimic, and
 * the old rat king asleep in the middle. Murky water and grass, no traps, no monsters come back.
 * Leaving: the pedestal (or the hideout key) takes the hero back where the key was used, once Tengu is dead,
 * and the key is used up. From the boss arenas door the pedestal leads back to the Library.
 * Port notes:
 * - 4.0.2 builds levels from rooms placed by a builder: the arrival room, four plain rooms on a loop with one
 *   tunnel between each two, the treasure room as a hidden branch (it never touches the arrival room), as the
 *   fork's own room search did on its grid; every connection is a plain tunnel, as in the fork (4.0.2's
 *   walkways over a chasm would drop the hero out of the arena);
 * - each visit counts in SproutedState.lairVisits and the den is built from its own seed, so every visit
 *   differs, as in the fork;
 * - the fork's "Tengu den is dead" was one flag for the run (a second visit found no Tengu); here each den has
 *   its Tengu and keeps its own flag, as the other lairs;
 * - the fork's chest prizes from packs that are off (eggs: Sprouted: pets, the seed: Sprouted: dew, the
 *   turret and the bomb: Sprouted: loose items) become coins, the fork's other prize;
 * - the mimic is 4.0.2's, at the den's depth; it gets no extra prize;
 * - the fight starts the caves boss music (the fork kept its one track).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Bones;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.lab.arenas.BossArenas;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedPortal;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedState;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys.KeyHooks;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.Blackberry;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.Blueberry;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.Cloudberry;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.SewerLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.Builder;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.LoopBuilder;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.RegularPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.connection.ConnectionRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.connection.TunnelRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.EmptyRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.entrance.EntranceRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Starflower;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Map;

public class TenguDenLevel extends RegularLevel {

	//the boss arenas room of the den
	public static final int ROOM = 11;

	//the fork's four rooms on the loop
	public static final int LOOP_ROOMS = 4;

	//the fork's hidden doors at its depth 36: one in six
	public static final float HIDDEN_DOORS = 1 / 6f;

	private boolean seeded = false;
	private boolean fight = false;
	private boolean tenguKilled = false;

	{
		color1 = 0x48763c;
		color2 = 0x59994a;
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_CAVES;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CAVES;
	}

	// ===== building =====

	@Override
	protected boolean build() {
		//every visit builds its own den: popped at the end of createItems()
		if (!seeded) {
			seeded = true;
			SproutedState s = SproutedState.get();
			s.lairVisits++;
			Random.pushGenerator( Dungeon.seedCurDepth() + 0x9E3779B97F4A7C15L * s.lairVisits );
		}
		return super.build();
	}

	@Override
	protected ArrayList<Room> initRooms() {
		ArrayList<Room> rooms = new ArrayList<>();
		rooms.add( roomEntrance = new Arrival() );
		for (int i = 0; i < LOOP_ROOMS; i++) {
			EmptyRoom r = new EmptyRoom();
			r.setSizeCat( 0, 0 );
			rooms.add( r );
		}
		rooms.add( new KingRoom() );
		return rooms;
	}

	//one loop through the four rooms, one tunnel between each two; the treasure room hangs right on it
	@Override
	protected Builder builder() {
		return new LoopBuilder()
				.setLoopShape( 2, Random.Float( 0f, 0.65f ), Random.Float( 0f, 0.50f ) )
				.setPathLength( 1f, new float[]{1} )
				.setTunnelLength( new float[]{0, 1}, new float[]{1} )
				.setExtraConnectionChance( 0f );
	}

	//the fork's water and grass; its decoration is the arrival room's (Arrival)
	@Override
	protected Painter painter() {
		return new RegularPainter() {
			@Override
			public boolean paint( Level level, ArrayList<Room> rooms ) {
				tunnels( rooms );
				return super.paint( level, rooms );
			}

			@Override
			protected void decorate( Level level, ArrayList<Room> rooms ) {
				// Room painting is shuffled; a neighbor may repaint the shared north wall.
				((Arrival) roomEntrance).decorateNorthWall( level );
			}

			@Override
			public float hiddenDoorChance( Level l ) {
				return HIDDEN_DOORS;
			}
		}.setWater( 0.50f, 5 ).setGrass( 0.40f, 4 );
	}

	//the fork's connections are plain tunnels: the builder's other kinds (walkways and bridges over a chasm, ring
	//tunnels) become tunnels in the same place, so nobody falls out of the arena
	public static void tunnels( ArrayList<Room> rooms ) {
		for (int i = 0; i < rooms.size(); i++) {
			Room r = rooms.get( i );
			if (!(r instanceof ConnectionRoom) || r.getClass() == TunnelRoom.class) continue;
			TunnelRoom t = new TunnelRoom();
			t.set( r );
			for (Room n : r.neigbours) {
				n.neigbours.remove( r );
				n.neigbours.add( t );
				t.neigbours.add( n );
			}
			for (Map.Entry<Room, Room.Door> e : r.connected.entrySet()) {
				Room n = e.getKey();
				n.connected.remove( r );
				n.connected.put( t, e.getValue() );
				t.connected.put( n, e.getValue() );
			}
			rooms.set( i, t );
		}
	}

	@Override
	protected int standardRooms( boolean forceMax ) {
		return LOOP_ROOMS;
	}

	@Override
	protected int specialRooms( boolean forceMax ) {
		return 0;
	}

	//Tengu, asleep in one of the four rooms
	@Override
	protected void createMobs() {
		ArrayList<Room> loop = new ArrayList<>();
		for (Room r : rooms) if (r instanceof EmptyRoom) loop.add( r );
		if (loop.isEmpty()) return;
		Room room = Random.element( loop );
		TenguDen tengu = new TenguDen();
		for (int tries = 0; tries < 100; tries++) {
			int cell = pointToCell( room.random() );
			if (passable[cell] && findMob( cell ) == null) {
				tengu.pos = cell;
				mobs.add( tengu );
				return;
			}
		}
	}

	//the remains of a hero who died here, in the arrival room (the fork's createItems)
	@Override
	protected void createItems() {
		Random.pushGenerator( Random.Long() );
		ArrayList<Item> bones = Bones.get();
		if (bones != null) {
			int pos;
			int tries = 0;
			do {
				pos = pointToCell( roomEntrance.random() );
			} while ((pos == entrance() || solid[pos] || map[pos] == Terrain.PEDESTAL) && tries++ < 100);
			for (Item item : bones) {
				drop( item, pos ).setHauntedIfCursed().type = Heap.Type.REMAINS;
			}
		}
		Random.popGenerator();

		Random.popGenerator();
	}

	@Override
	public int mobLimit() {
		return 0;
	}

	//no monsters come back
	@Override
	public Actor addRespawner() {
		return null;
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		return -1;
	}

	// ===== the fight =====

	public boolean tenguKilled() {
		return tenguKilled;
	}

	public boolean fight() {
		return fight;
	}

	//Tengu saw the hero: the caves boss music
	public static void tenguNoticed() {
		if (!(Dungeon.level instanceof TenguDenLevel)) return;
		TenguDenLevel den = (TenguDenLevel) Dungeon.level;
		if (den.fight || den.tenguKilled) return;
		den.fight = true;
		Game.runOnRenderThread( new com.watabou.utils.Callback() {
			@Override
			public void call() {
				Music.INSTANCE.play( Assets.Music.CAVES_BOSS, true );
			}
		} );
	}

	//Tengu died: on his den the way out opens for a hero who came by key, and the music changes
	public static void tenguSlain() {
		if (!(Dungeon.level instanceof TenguDenLevel)) return;
		final TenguDenLevel den = (TenguDenLevel) Dungeon.level;
		den.tenguKilled = true;
		Game.runOnRenderThread( new com.watabou.utils.Callback() {
			@Override
			public void call() {
				Music.INSTANCE.fadeOut( 5f, new com.watabou.utils.Callback() {
					@Override
					public void call() {
						if (Dungeon.level == den) den.playLevelMusic();
					}
				} );
			}
		} );
	}

	@Override
	public void playLevelMusic() {
		if (fight && !tenguKilled) {
			Music.INSTANCE.play( Assets.Music.CAVES_BOSS, true );
		} else {
			Music.INSTANCE.playTracks( CavesLevel.CAVES_TRACK_LIST, CavesLevel.CAVES_TRACK_CHANCES, false );
		}
	}

	// ===== leaving =====

	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		if (transition.type == LevelTransition.Type.REGULAR_ENTRANCE) {
			return leave( hero );
		}
		return super.activateTransition( hero, transition );
	}

	//the way out: back where the key was used, or to the Library when the hero came by the arenas door
	public boolean leave( Hero hero ) {
		if (SproutedPortal.away( hero )) {
			if (!tenguKilled) {
				GLog.w( Messages.get( TenguKey.class, "preventing2" ) );
				return false;
			}
			TenguKey k = hero.belongings.getItem( TenguKey.class );
			if (k != null) {
				k.detachAll( hero.belongings.backpack );
				Item.updateQuickslot();
			}
			hero.busy();
			SproutedPortal.back( hero );
			return true;
		}
		if (locked) return false;
		hero.busy();
		Branches.toLibrary( Branches.byId( BossArenas.ID ) );
		return true;
	}

	// ===== looks =====

	@Override
	public Group addVisuals() {
		super.addVisuals();
		//the fork's den drips like the sewers
		SewerLevel.addSewerVisuals( this, visuals );
		return visuals;
	}

	@Override
	public String tileName( int tile ) {
		if (tile == Terrain.WATER) return Messages.get( SewerLevel.class, "water_name" );
		return super.tileName( tile );
	}

	@Override
	public String tileDesc( int tile ) {
		if (tile == Terrain.EMPTY_DECO) return Messages.get( SewerLevel.class, "empty_deco_desc" );
		return super.tileDesc( tile );
	}

	// ===== saving =====

	private static final String FIGHT = "fight";
	private static final String TENGU_KILLED = "tengu_killed";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( FIGHT, fight );
		bundle.put( TENGU_KILLED, tenguKilled );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		fight = bundle.getBoolean( FIGHT );
		tenguKilled = bundle.getBoolean( TENGU_KILLED );
	}

	// ===== rooms =====

	//where the hero arrives: a pedestal under the fork's walled-up exit, a decorated wall with water below it
	public static class Arrival extends EntranceRoom {

		//nothing comes in through the decorated wall
		@Override
		public boolean canConnect( Point p ) {
			return p.y != top && super.canConnect( p );
		}

		@Override
		public boolean canMerge( Level l, Room other, Point p, int mergeTerrain ) {
			return false;
		}

		@Override
		public void paint( Level level ) {
			Painter.fill( level, this, Terrain.WALL );
			Painter.fill( level, this, 1, Terrain.EMPTY );
			for (Room.Door door : connected.values()) {
				door.set( Room.Door.Type.REGULAR );
			}

			decorateNorthWall( level );

			int cell = level.pointToCell( random( 2 ) );
			Painter.set( level, cell, Terrain.PEDESTAL );
			level.transitions.add( new LevelTransition( level, cell, LevelTransition.Type.REGULAR_ENTRANCE ) );
		}

		private void decorateNorthWall( Level level ) {
			//the fork's decorate(): the top wall decorated and water below it, but under the walled-up exit
			int exit = (left + right) / 2;
			for (int x = left + 1; x < right; x++) {
				if (x == exit) {
					Painter.set( level, x, top, Terrain.WALL );
					continue;
				}
				Painter.set( level, x, top, Terrain.WALL_DECO );
				Painter.set( level, x, top + 1, Terrain.WATER );
			}

		}
	}

	//the rat king's treasure room behind a hidden door (the fork's RatKingPainter2)
	public static class KingRoom extends SecretRoom {

		@Override
		public boolean canConnect( Room r ) {
			return !(r instanceof Arrival) && super.canConnect( r );
		}

		@Override
		public boolean canPlaceWater( Point p ) {
			return false;
		}

		@Override
		public boolean canPlaceGrass( Point p ) {
			return false;
		}

		@Override
		public boolean canPlaceTrap( Point p ) {
			return false;
		}

		@Override
		public int minWidth() { return 7; }
		public int maxWidth() { return 7; }
		public int minHeight() { return 7; }
		public int maxHeight() { return 7; }

		@Override
		public void paint( Level level ) {
			Painter.fill( level, this, Terrain.WALL );
			Painter.fill( level, this, 1, Terrain.EMPTY_SP );

			Room.Door entrance = entrance();
			entrance.set( Room.Door.Type.HIDDEN );
			int door = level.pointToCell( entrance );
			int w = level.width();

			ArrayList<Integer> chests = new ArrayList<>();
			for (int x = left + 1; x < right; x++) {
				chest( level, (top + 1) * w + x, door, chests );
				chest( level, (bottom - 1) * w + x, door, chests );
			}
			for (int y = top + 2; y < bottom - 1; y++) {
				chest( level, y * w + left + 1, door, chests );
				chest( level, y * w + right - 1, door, chests );
			}

			//one of the chests is a mimic, holding what the chest held
			if (!chests.isEmpty()) {
				int cell = Random.element( chests );
				Heap heap = level.heaps.get( cell );
				level.heaps.remove( cell );
				Mimic mimic = new Mimic();
				mimic.items = new ArrayList<>( heap.items );
				mimic.setLevel( Dungeon.scalingDepth() );
				mimic.pos = cell;
				level.mobs.add( mimic );
			}

			DenRatKing king = new DenRatKing();
			king.pos = level.pointToCell( random( 2 ) );
			level.mobs.add( king );
		}

		//a chest with the fork's prize, but not next to the door
		private static void chest( Level level, int pos, int door, ArrayList<Integer> chests ) {
			int w = level.width();
			if (pos == door - 1 || pos == door + 1 || pos == door - w || pos == door + w) return;
			level.drop( prize(), pos ).type = Heap.Type.CHEST;
			chests.add( pos );
		}

		public static Item prize() {
			Item prize = null;
			switch (Random.Int( 10 )) {
				case 0: prize = KeyHooks.later( "pets.Egg" ); break;
				case 1: prize = KeyHooks.later( "dew.PhaseshiftPlant$Seed" ); break;
				case 2: prize = berry(); break;
				case 3: prize = new Starflower.Seed(); break;
				case 5: prize = KeyHooks.later( "items.ActiveMrDestructo" ); break;
				case 6: prize = KeyHooks.later( "items.SeekingClusterBombItem" ); break;
			}
			if (prize == null) prize = new Gold( Random.IntRange( 1, 5 ) );
			return prize;
		}

		//the fork's BERRY category: 8 blackberry, 2 blueberry, 2 cloudberry, 1 moonberry (Sprouted: loose items)
		private static Item berry() {
			switch (Random.chances( new float[]{8, 2, 2, 1} )) {
				case 0: default: return new Blackberry();
				case 1: return new Blueberry();
				case 2: return new Cloudberry();
				case 3: return KeyHooks.later( "items.Moonberry" );
			}
		}
	}
}
