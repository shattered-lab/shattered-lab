/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F levels/FortressLevel.java): the Fortress, the book of the living's level (branch 20, depth 22; the fork's
 * 32). City tiles, always a flooded level; onis only. Its dead ends are gardens (BookGardenRoom): 10 of them,
 * about as many as the fork's level had dead ends. The tinkerer of the dew vial stands somewhere with a
 * toadstool to trade lying about (both from the dew pack, sprouted_dew, and only while it is on), and a bag of
 * rice lies by the arrival pedestal (from the loose items pack, sprouted_items). The far pedestal holds the
 * SanChikarah of Life.
 * Port notes: the fork's chasm cells (none on this level) and 4.0.2's room chasms become floor; the region
 * painter's wall decoration of floors 21 to 24 would cover every wall, so the fork's 1 in 8 is kept.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedState;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew.SproutedDew;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew.Tinkerer3;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew.Toadstool;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b.Oni;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.CityLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.CityPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.RegularPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class FortressLevel extends BookLevel {

	public static final int GARDENS = 10;

	{
		color1 = 0x4b6636;
		color2 = 0xf2f2f2;

		feeling = Feeling.WATER;
	}

	@Override
	public int forkDepth() {
		return 32;
	}

	@Override
	public SanChikarahPiece piece() {
		return new SanChikarahLife();
	}

	@SuppressWarnings("unchecked")
	@Override
	protected Class<? extends Mob>[] mobClasses() {
		return new Class[]{ Oni.class };
	}

	@Override
	protected float[] mobChances() {
		return new float[]{ 1 };
	}

	@Override
	protected int specials() {
		return GARDENS;
	}

	@Override
	protected SpecialRoom specialRoom() {
		return new BookGardenRoom();
	}

	@Override
	protected RegularPainter regionPainter() {
		return new CityPainter() {
			@Override
			public float hiddenDoorChance( Level l ) {
				return HIDDEN_DOORS;
			}

			//the fork's CityLevel.decorate
			@Override
			protected void decorate( Level level, ArrayList<Room> rooms ) {
				int[] map = level.map;
				int w = level.width();
				for (int i = 0; i < level.length() - w; i++) {
					if (map[i] == Terrain.EMPTY && Random.Int( 10 ) == 0) {
						map[i] = Terrain.EMPTY_DECO;
					} else if (map[i] == Terrain.WALL
							&& !DungeonTileSheet.wallStitcheable( map[i + w] )
							&& Random.Int( 8 ) == 0) {
						map[i] = Terrain.WALL_DECO;
					}
				}
			}
		}.setWater( feeling == Feeling.WATER ? 0.65f : 0.45f, 4 )
				.setGrass( feeling == Feeling.GRASS ? 0.60f : 0.40f, 3 );
	}

	@Override
	protected boolean build() {
		if (!super.build()) return false;
		//the run's ankh chain went to one of these gardens
		if (Dungeon.hero() != null && BookGardenRoom.hasChain( this )) {
			SproutedState.get().drop( BookGardenRoom.ANKH_CHAIN );
		}
		return true;
	}

	@Override
	protected void decorateBook() {
		for (int i = 0; i < length(); i++) {
			if (map[i] == Terrain.CHASM) map[i] = Terrain.EMPTY;
		}
	}

	//the dew pack's tinkerer and a toadstool for it (the fork's Mushroom)
	@Override
	protected void levelItems() {
		if (!SproutedDew.on()) return;

		addItemToSpawn( new Toadstool() );

		Tinkerer3 npc = new Tinkerer3();
		for (int tries = 0; tries < 100; tries++) {
			int cell = randomRespawnCell( npc );
			if (cell != -1 && heaps.get( cell ) == null && findMob( cell ) == null) {
				npc.pos = cell;
				mobs.add( npc );
				break;
			}
		}
	}

	//a bag of rice in the arrival room (the loose items pack's Rice)
	@Override
	protected void afterItems() {
		Item rice = later( "items.Rice" );
		if (rice == null) return;
		int cell = freeCell( roomEntrance );
		if (cell != -1) drop( rice, cell );
	}

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.playTracks( CityLevel.CITY_TRACK_LIST, CityLevel.CITY_TRACK_CHANCES, false );
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_CITY;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CITY;
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		CityLevel.addCityVisuals( this, visuals );
		return visuals;
	}

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.WATER:
				return Messages.get( CityLevel.class, "water_name" );
			case Terrain.HIGH_GRASS:
				return Messages.get( CityLevel.class, "high_grass_name" );
			case Terrain.REGION_DECO:
			case Terrain.REGION_DECO_ALT:
				return Messages.get( CityLevel.class, "region_deco_name" );
			default:
				return super.tileName( tile );
		}
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.WALL_DECO:
			case Terrain.EMPTY_DECO:
				return Messages.get( CityLevel.class, "deco_desc" );
			case Terrain.EMPTY_SP:
				return Messages.get( FortressLevel.class, "carpet_desc" );
			case Terrain.STATUE:
			case Terrain.STATUE_SP:
				return Messages.get( CityLevel.class, "statue_desc" );
			case Terrain.BOOKSHELF:
				return Messages.get( CityLevel.class, "bookshelf_desc" );
			case Terrain.REGION_DECO:
			case Terrain.REGION_DECO_ALT:
				return Messages.get( CityLevel.class, "region_deco_desc" );
			default:
				return super.tileDesc( tile );
		}
	}
}
