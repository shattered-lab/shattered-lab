/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F levels/CatacombLevel.java, the dark parts of F levels/Level.create): the Catacomb, the book of the dead's
 * level (branch 20, depth 21; the fork's 31). Sewer tiles, always dark: the hero sees a third as far, and three
 * torches lie about. Blue wraiths and a few dwarf liches (1 to 0.1), no special rooms. The far pedestal holds
 * the SanChikarah of Death.
 * Port notes: the fork's chasm cells became floor here; 4.0.2's rooms can have chasms, which turn to floor as
 * well (a fall would land on the next book level).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a.BlueWraith;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a.DwarfLich;
import com.shatteredpixel.shatteredpixeldungeon.items.Torch;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.SewerLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.RegularPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.SewerPainter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;

public class CatacombLevel extends BookLevel {

	{
		color1 = 0x48763c;
		color2 = 0x59994a;

		feeling = Feeling.DARK;
		//the fork's Level.viewDistance / 3, rounded up
		viewDistance = (int) Math.ceil( viewDistance / 3f );
	}

	@Override
	public int forkDepth() {
		return 31;
	}

	@Override
	public SanChikarahPiece piece() {
		return new SanChikarahDeath();
	}

	@SuppressWarnings("unchecked")
	@Override
	protected Class<? extends Mob>[] mobClasses() {
		return new Class[]{ BlueWraith.class, DwarfLich.class };
	}

	@Override
	protected float[] mobChances() {
		return new float[]{ 1, 0.1f };
	}

	@Override
	protected RegularPainter regionPainter() {
		return new SewerPainter() {
			@Override
			public float hiddenDoorChance( Level l ) {
				return HIDDEN_DOORS;
			}
		}.setWater( feeling == Feeling.WATER ? 0.60f : 0.45f, 5 )
				.setGrass( feeling == Feeling.GRASS ? 0.60f : 0.40f, 4 );
	}

	@Override
	protected void decorateBook() {
		for (int i = 0; i < length(); i++) {
			if (map[i] == Terrain.CHASM) map[i] = Terrain.EMPTY;
		}
	}

	//the fork's three torches of a dark level
	@Override
	protected void levelItems() {
		for (int i = 0; i < 3; i++) addItemToSpawn( new Torch() );
	}

	//the dark level's view stays a third after loading (Level.restoreFromBundle shortens it as for 4.0.2's dark)
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		int view = viewDistance;
		super.restoreFromBundle( bundle );
		viewDistance = view;
	}

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.playTracks( SewerLevel.SEWER_TRACK_LIST, SewerLevel.SEWER_TRACK_CHANCES, false );
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_SEWERS;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_SEWERS;
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		SewerLevel.addSewerVisuals( this, visuals );
		return visuals;
	}

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.WATER:
				return Messages.get( SewerLevel.class, "water_name" );
			case Terrain.REGION_DECO:
			case Terrain.REGION_DECO_ALT:
				return Messages.get( SewerLevel.class, "region_deco_name" );
			default:
				return super.tileName( tile );
		}
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.EMPTY_DECO:
				return Messages.get( SewerLevel.class, "empty_deco_desc" );
			case Terrain.BOOKSHELF:
				return Messages.get( SewerLevel.class, "bookshelf_desc" );
			case Terrain.REGION_DECO:
			case Terrain.REGION_DECO_ALT:
				return Messages.get( SewerLevel.class, "region_deco_desc" );
			default:
				return super.tileDesc( tile );
		}
	}
}
