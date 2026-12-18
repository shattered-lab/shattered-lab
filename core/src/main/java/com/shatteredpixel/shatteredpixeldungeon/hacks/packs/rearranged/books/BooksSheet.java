/*
 * Shattered Lab
 * Item sprites of the "Re-ARranged: spellbooks & pills" pack: sprites/packs/rearranged_books.png.
 * Keep cell indices in sync with the sprite sheet.
 * Update the dimensions in register() when the sheet size changes.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class BooksSheet {

	public static final PackSheet SHEET = PackSheet.register(4, "sprites/packs/rearranged_books.png", 256, 32);

	//an image on this sheet: cell number from the manifest, and the sprite's size in it
	private static int cell(int cell, int w, int h){
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int BOOK_OF_MAGIC           = cell(0, 12, 16);
	public static final int BOOK_OF_FIRE            = cell(1, 12, 16);
	public static final int BOOK_OF_FROST           = cell(2, 12, 16);
	public static final int BOOK_OF_THUNDERBOLT     = cell(3, 12, 16);
	public static final int BOOK_OF_DISINTEGRATION  = cell(4, 12, 16);
	public static final int BOOK_OF_LIGHT           = cell(5, 12, 16);
	public static final int BOOK_OF_CORROSION       = cell(6, 12, 16);
	public static final int BOOK_OF_EARTH           = cell(7, 12, 16);
	public static final int BOOK_OF_BLAST           = cell(8, 12, 16);
	public static final int BOOK_OF_CORRUPTION      = cell(9, 12, 16);
	public static final int BOOK_OF_WARDING         = cell(10, 12, 16);
	public static final int BOOK_OF_REGROWTH        = cell(11, 12, 16);
	public static final int BOOK_OF_TRANSFUSION     = cell(12, 12, 16);

	public static final int PILL_AWAKENING          = cell(13, 11, 11);
	public static final int PILL_HEALING            = cell(14, 11, 11);
	public static final int PILL_MIND_FOCUS         = cell(15, 11, 11);
	public static final int PILL_FROST              = cell(16, 11, 11);
	public static final int PILL_FLAME              = cell(17, 11, 11);
	public static final int PILL_TOXIN              = cell(18, 11, 11);
	public static final int PILL_ACCELERATION       = cell(19, 11, 11);
	public static final int PILL_INVISIBILITY       = cell(20, 11, 11);
	public static final int PILL_LEVITATION         = cell(21, 11, 11);
	public static final int PILL_PARALYSIS          = cell(22, 11, 11);
	public static final int PILL_ANTIBIOTICS        = cell(23, 11, 11);
	public static final int PILL_VITAMIN            = cell(24, 11, 11);
}
