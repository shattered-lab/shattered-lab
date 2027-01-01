/*
 * Shattered Lab, content pack "Antiworld: Archaeologist".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * LoreRoom: a strange room of floors 16 to 24 (one chance in ten on a floor while the pack is on, see
 * MemoryBranch.mainRoom): sand with two tablets in an ancient script and sometimes a pilgrim, a scroll and a
 * stone; a server room with a terminal; or a golden room with a statue and a note. Nothing else is placed in it.
 * Change from the fork: a fixture that would stand right in the doorway moves one cell aside.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.archaeologist;

import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundle;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

public class LoreRoom extends SpecialRoom {

	public static final int SAND = 0, SERVER = 1, GOLD = 2, KINDS = 3;

	private int kind;

	public LoreRoom(){}

	public LoreRoom(int kind){
		this.kind = kind;
	}

	public int kind(){
		return kind;
	}

	@Override public int minWidth(){ return 9; }
	@Override public int minHeight(){ return 8; }
	@Override public boolean canPlaceCharacter(Point p, Level l){ return false; }
	@Override public boolean canPlaceItem(Point p, Level l){ return false; }
	@Override public boolean canPlaceWater(Point p){ return false; }
	@Override public boolean canPlaceGrass(Point p){ return false; }
	@Override public boolean canPlaceTrap(Point p){ return false; }

	@Override
	public void paint(Level l){
		Painter.fill(l, this, Terrain.WALL);
		Painter.fill(l, this, 1, Terrain.EMPTY_SP);
		if (entrance() != null) entrance().set(Door.Type.REGULAR);

		FloorDecor decor = new FloorDecor();
		decor.kind = kind;
		decor.setRect(left + 1, top + 1, right - left - 1, bottom - top - 1);
		l.customTiles.add(decor);

		int w = l.width(), middle = (left + right) / 2 + (top + bottom) / 2 * w;
		if (kind == SAND){
			place(l, new LoreFixture(LoreFixture.TABLET, Random.Int(LoreFixture.TABLETS)), left + 2 + (top + 1) * w, 1);
			place(l, new LoreFixture(LoreFixture.TABLET, Random.Int(LoreFixture.TABLETS)), right - 2 + (bottom - 1) * w, -1);
			if (Random.Int(5) == 0) place(l, new LoreFixture(LoreFixture.PILGRIM, 0), middle, 0);
			if (Random.Int(3) == 0) l.drop(Generator.random(Generator.Category.SCROLL), left + 2 + (top + 3) * w);
			if (Random.Int(3) == 0) l.drop(Generator.random(Generator.Category.STONE), right - 2 + (bottom - 3) * w);
		} else if (kind == SERVER){
			place(l, new LoreFixture(LoreFixture.TERMINAL, Random.Int(4)), middle, 0);
			for (int x = left + 2; x < right - 1; x += 2){
				int c = x + (top + 1) * w;
				if (!atDoor(l, c)) place(l, new LoreFixture(LoreFixture.RACK, 0), c, 0);
			}
		} else {
			place(l, new LoreFixture(LoreFixture.GOLD_STATUE, 0), middle, 0);
			place(l, new LoreFixture(LoreFixture.NOTE, 0), right - 2 + (bottom - 1) * w, -1);
		}
	}

	private boolean atDoor(Level l, int cell){
		return entrance() != null && l.adjacent(cell, l.pointToCell(entrance()));
	}

	private void place(Level l, LoreFixture f, int pos, int aside){
		if (aside != 0 && entrance() != null && l.distance(pos, l.pointToCell(entrance())) == 1
				&& (pos % l.width() == entrance().x || pos / l.width() == entrance().y)) pos += aside;
		f.left = left;
		f.right = right;
		f.top = top;
		f.bottom = bottom;
		f.pos = pos;
		l.mobs.add(f);
	}

	@Override
	public void storeInBundle(Bundle b){
		super.storeInBundle(b);
		b.put("lore_kind", kind);
	}

	@Override
	public void restoreFromBundle(Bundle b){
		super.restoreFromBundle(b);
		kind = b.getInt("lore_kind");
	}

	public static class FloorDecor extends CustomTilemap {

		public int kind;

		{
			texture = ArchaeologistSheet.LORE_FLOOR;
		}

		@Override
		public Tilemap create(){
			Tilemap t = super.create();
			int[] data = new int[tileW * tileH];
			for (int i = 0; i < data.length; i++) data[i] = kind * 4 + Math.floorMod(i * 31 + i / tileW, 4);
			t.map(data, tileW);
			return t;
		}

		@Override
		public void storeInBundle(Bundle b){
			super.storeInBundle(b);
			b.put("kind", kind);
		}

		@Override
		public void restoreFromBundle(Bundle b){
			super.restoreFromBundle(b);
			kind = b.getInt("kind");
		}
	}
}
