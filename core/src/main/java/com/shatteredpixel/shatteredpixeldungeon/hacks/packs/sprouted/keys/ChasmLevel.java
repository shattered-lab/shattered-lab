/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F levels/ChasmLevel.java): the Chasm, the book of the heavens' level (branch 20, depth 23; the fork's 33).
 * Prison tiles over an endless chasm: the rooms stand in it, joined by bridges, and a quarter of the bridge
 * floor (and of the rooms' special floor) has fallen in. A twentieth of what is left holds an animated statue
 * (Sentinel), 1 in 50 cells of bare floor a phaseshift seed (from the dew pack, sprouted_dew), and a potion of
 * levitation lies by the way in. Flying protectors only. Its dead ends are magic wells (BookWellRoom): 10 of
 * them. The far pedestal holds the SanChikarah of Transcendence; a fall lands on the Chasm's bottom (depth
 * 24), where that piece is lost.
 * Port notes: the fork's tiles were the prison's, its decoration, texts and drips the sewers'; here the texts
 * and the torches are the prison's, which its tiles show.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLevitation;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.PrisonLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.RegularPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.SewerPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Random;

public class ChasmLevel extends BookLevel {

	public static final int WELLS = 10;

	{
		color1 = 0x48763c;
		color2 = 0x59994a;

		feeling = Feeling.CHASM;
	}

	@Override
	public int forkDepth() {
		return 33;
	}

	@Override
	public SanChikarahPiece piece() {
		return new SanChikarahTranscend();
	}

	@SuppressWarnings("unchecked")
	@Override
	protected Class<? extends Mob>[] mobClasses() {
		return new Class[]{ FlyingProtector.class };
	}

	@Override
	protected float[] mobChances() {
		return new float[]{ 1 };
	}

	@Override
	protected int specials() {
		return WELLS;
	}

	@Override
	protected SpecialRoom specialRoom() {
		return new BookWellRoom();
	}

	@Override
	protected int entranceTerrain() {
		return Terrain.EMPTY;
	}

	//the fork's decoration is the sewers' (its ChasmLevel copies SewerLevel)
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

	//the fork's loop over the cells: fallen bridges, statues, seeds
	@Override
	protected void decorateBook() {
		for (int i = 0; i < length(); i++) {
			if (map[i] == Terrain.EMPTY_SP && heaps.get( i ) == null && Random.Float() < .25f) {
				map[i] = Terrain.CHASM;
			}
			if (map[i] == Terrain.EMPTY_SP && heaps.get( i ) == null && Random.Float() < .05f) {
				Sentinel sentinel = new Sentinel();
				sentinel.createWeapon();
				sentinel.pos = i;
				mobs.add( sentinel );
			}
			if (map[i] == Terrain.EMPTY && heaps.get( i ) == null && Random.Float() < .02f) {
				Item seed = later( "dew.PhaseshiftPlant$Seed" );
				if (seed != null && i != entrance()) drop( seed, i );
			}
		}
	}

	//a potion of levitation by the way in
	@Override
	protected void afterItems() {
		int cell = freeCell( roomEntrance );
		if (cell != -1) drop( new PotionOfLevitation(), cell );
	}

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.playTracks( PrisonLevel.PRISON_TRACK_LIST, PrisonLevel.PRISON_TRACK_CHANCES, false );
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_PRISON;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_PRISON;
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		PrisonLevel.addPrisonVisuals( this, visuals );
		return visuals;
	}

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.WATER:
				return Messages.get( PrisonLevel.class, "water_name" );
			case Terrain.REGION_DECO:
				return Messages.get( PrisonLevel.class, "region_deco_name" );
			case Terrain.REGION_DECO_ALT:
				return Messages.get( PrisonLevel.class, "region_deco_alt_name" );
			default:
				return super.tileName( tile );
		}
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.EMPTY_DECO:
				return Messages.get( PrisonLevel.class, "empty_deco_desc" );
			case Terrain.BOOKSHELF:
				return Messages.get( PrisonLevel.class, "bookshelf_desc" );
			case Terrain.REGION_DECO:
				return Messages.get( PrisonLevel.class, "region_deco_desc" );
			case Terrain.REGION_DECO_ALT:
				return Messages.get( PrisonLevel.class, "region_deco_alt_desc" );
			default:
				return super.tileDesc( tile );
		}
	}
}
