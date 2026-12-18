/*
 * Shattered Lab, content pack "Re-ARranged: Adventurer".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * Draws the Engineer's wires (WireBlob) over the floor: one custom tile layer over the whole level,
 * added to it with the first wire. The wire picture is the fork's floor-with-wire tile of each region,
 * with the floor cut away. Examining a wire shows its name and description.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.engineer;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.AdventurerSheet;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.GameMath;

public class WireTiles extends CustomTilemap {

	{
		texture = AdventurerSheet.WIRE;
	}

	public static WireTiles of(Level level){
		for (CustomTilemap t : level.customTiles){
			if (t instanceof WireTiles) return (WireTiles) t;
		}
		return null;
	}

	//the level's wire layer, made on the first wire
	public static WireTiles ensure(Level level){
		WireTiles t = of(level);
		if (t == null){
			t = new WireTiles();
			t.setRect(0, 0, level.width(), level.height());
			level.customTiles.add(t);
			GameScene.add(t, false);
		}
		return t;
	}

	//one wire picture per region: sewers, prison, caves, city, halls
	private static int variant(){
		return (int) GameMath.gate(0, (Dungeon.depth-1)/5, 4);
	}

	private int dataAt(int x, int y){
		int cell = (x + tileX) + (y + tileY) * Dungeon.level.width();
		return WireBlob.at(cell) ? variant() : -1;
	}

	@Override
	public Tilemap create() {
		Tilemap v = super.create();
		int[] data = new int[tileW*tileH];
		updateAll(data);
		v.map(data, tileW);
		return v;
	}

	@Override
	protected boolean updateCell(int cell, int[] data) {
		int x = cell % Dungeon.level.width() - tileX;
		int y = cell / Dungeon.level.width() - tileY;
		int i = x + y*tileW;
		int n = dataAt(x, y);
		if (data[i] != n){
			data[i] = n;
			return true;
		}
		return false;
	}

	@Override
	protected void updateAll(int[] data) {
		for (int i = 0; i < data.length; i++){
			data[i] = dataAt(i % tileW, i / tileW);
		}
	}

	@Override
	public Image image(int tileX, int tileY) {
		int n = dataAt(tileX, tileY);
		if (n < 0) return null;
		Image img = new Image(texture);
		img.frame(new TextureFilm(img.texture, SIZE, SIZE).get(n));
		return img;
	}

	@Override
	public String name(int tileX, int tileY) {
		return Messages.get(WireTiles.class, "name");
	}

	@Override
	public String desc(int tileX, int tileY) {
		return Messages.get(WireTiles.class, "desc");
	}
}
