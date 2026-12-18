/*
 * Shattered Lab
 * Content pack "Warped: enchantments & glyphs": weapon enchantments and armor glyphs from Warped
 * Pixel Dungeon by GabriWar (GPLv3), which gathers them from Unleashed PD, SPS-PD and other mods.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.magic;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.magic.enchants.*;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.magic.glyphs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.Image;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class WarpedMagic extends ContentPack {

	private static final Class<?>[] ENCHANTS = {
			Holy.class, Luck.class, Midas.class, Hunting.class, Paralysis.class, Surging.class,
			Ancient.class, Parasitic.class, Vicious.class
	};

	private static final Class<?>[] GLYPHS = {
			Mirrorimage.class, Bounce.class, Phasing.class, Adaptation.class, Crystal.class,
			Purity.class, Siphoning.class, Satisfying.class
	};

	@Override
	public String id(){
		return "warped_magic";
	}

	@Override
	public Image icon(){
		return new ItemSprite(ItemSpriteSheet.SWORD, new ItemSprite.Glowing(0xFFFF66));
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		LibraryCatalog.Section e = new LibraryCatalog.Section("sec_enchants");
		ArrayList<LibraryCatalog.Maker> row = new ArrayList<>();
		ArrayList<Class<?>> enchants = new ArrayList<>(java.util.Arrays.asList(ENCHANTS));
		//the armory pack's Warped enchantments stand here too while that pack is on (WarpedArmory)
		if (LibraryCatalog.packOn("warped_armory")) enchants.addAll(java.util.Arrays.asList(
				com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.armory.enchants.Horror.class,
				com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.armory.enchants.Slashing.class,
				com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.armory.enchants.Nomnom.class));
		for (Class<?> c : enchants){
			row.add(LibraryCatalog.enchanted(c, false));
			if (row.size() == 8){
				e.row(row.toArray(new LibraryCatalog.Maker[0]));
				row.clear();
			}
		}
		if (!row.isEmpty()) e.row(row.toArray(new LibraryCatalog.Maker[0]));
		out.add(e);

		LibraryCatalog.Section g = new LibraryCatalog.Section("sec_glyphs");
		row.clear();
		for (Class<?> c : GLYPHS){
			row.add(LibraryCatalog.inscribed(c, false));
		}
		g.row(row.toArray(new LibraryCatalog.Maker[0]));
		out.add(g);
		return out;
	}

	@Override
	public ArrayList<Magic> magic(){
		ArrayList<Magic> out = new ArrayList<>();
		//pools follow Warped's own
		for (Class<?> c : new Class<?>[]{Holy.class, Luck.class, Midas.class, Hunting.class, Paralysis.class, Surging.class}){
			out.add(new Magic(c, Magic.UNCOMMON));
		}
		for (Class<?> c : new Class<?>[]{Ancient.class, Parasitic.class, Vicious.class}){
			out.add(new Magic(c, Magic.RARE));
		}
		out.add(new Magic(Mirrorimage.class, Magic.COMMON));
		for (Class<?> c : new Class<?>[]{Bounce.class, Phasing.class, Adaptation.class, Crystal.class}){
			out.add(new Magic(c, Magic.UNCOMMON));
		}
		for (Class<?> c : new Class<?>[]{Purity.class, Siphoning.class, Satisfying.class}){
			out.add(new Magic(c, Magic.RARE));
		}
		return out;
	}
}
