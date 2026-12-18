/*
 * Shattered Lab
 * Item sprite sheets of content packs.
 *
 * The game passes item pictures around as one int (Item.image) into one sheet (items.png). Each pack
 * gets its own sheet and a range of image numbers starting at BASE + slot * SPAN, so any code that
 * hands an image number to ItemSprite draws a pack item right: ItemSprite.frame() asks of() which
 * sheet a number belongs to. Cells are 16x16, numbered row by row from the top left.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs;

import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.TextureFilm;

import java.util.HashMap;

public class PackSheet {

	public static final int BASE = 100_000;
	public static final int SPAN = 10_000;
	public static final int SIZE = 16;

	private static final HashMap<Integer, PackSheet> BY_SLOT = new HashMap<>();

	public final int slot, base, width, height, cols;
	public final String asset;
	private TextureFilm film;

	private PackSheet(int slot, String asset, int width, int height){
		this.slot = slot;
		this.asset = asset;
		this.width = width;
		this.height = height;
		this.base = BASE + slot * SPAN;
		this.cols = width / SIZE;
	}

	//a pack's sheet: slot is the pack's fixed number (unique, never reused), asset its png path, and
	//width/height the png's size in pixels
	public static synchronized PackSheet register(int slot, String asset, int width, int height){
		PackSheet s = BY_SLOT.get(slot);
		if (s != null) return s;
		s = new PackSheet(slot, asset, width, height);
		BY_SLOT.put(slot, s);
		//sizes in the main film too: some code asks ItemSpriteSheet.film for an item's width or height
		int rows = height / SIZE;
		for (int i = 0; i < rows * s.cols; i++){
			int x = (i % s.cols) * SIZE, y = (i / s.cols) * SIZE;
			ItemSpriteSheet.film.add(s.base + i, x, y, x + SIZE, y + SIZE);
		}
		return s;
	}

	//an item that doesn't fill its whole cell: its picture is w x h pixels from the cell's top left
	//corner (as ItemSpriteSheet.assignItemRect does for the game's own items)
	public void size(int image, int w, int h){
		int i = image - base;
		int x = (i % cols) * SIZE, y = (i / cols) * SIZE;
		ItemSpriteSheet.film.add(image, x, y, x + w, y + h);
		film().add(image, x, y, x + w, y + h);
	}

	//the image number of the cell in column col and row row (0-based)
	public int image(int col, int row){
		return base + row * cols + col;
	}

	//the sheet an image number belongs to, null for the game's own items.png
	public static PackSheet of(int image){
		if (image < BASE) return null;
		return BY_SLOT.get((image - BASE) / SPAN);
	}

	public synchronized TextureFilm film(){
		if (film == null){
			film = new TextureFilm(width, height, SIZE, SIZE);
			int n = cols * (height / SIZE);
			for (int i = 0; i < n; i++) film.add(base + i, film.get(i));
		}
		return film;
	}

	//colour of a pixel of an image (for splash particles, like ItemSprite.pick)
	public int pixel(int image, int x, int y){
		int i = image - base;
		return com.watabou.gltextures.TextureCache.get(asset).getPixel((i % cols) * SIZE + x, (i / cols) * SIZE + y);
	}
}
