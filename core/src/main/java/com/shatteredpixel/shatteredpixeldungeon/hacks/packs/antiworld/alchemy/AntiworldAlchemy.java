/*
 * Shattered Lab, content pack "Antiworld: enemy alchemy".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The pack: a rule that makes enemies leave materials, the recipes for them, and a Library section with all of it.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alchemy;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import java.util.List;

public class AntiworldAlchemy extends ContentPack {

	public static final String ID = "antiworld_alchemy";

	@Override
	public String id(){
		return ID;
	}

	@Override
	public Image icon(){
		return new ItemSprite(AlchemySheet.QUINTESSENCE);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Maker> common = new ArrayList<>(), rare = new ArrayList<>(), extracts = new ArrayList<>(),
				quints = new ArrayList<>(), flasks = new ArrayList<>(), strong = new ArrayList<>();
		for (final EnemyFamily f : EnemyFamily.values()){
			common.add(() -> new EnemyResource(f, false));
			extracts.add(() -> new EnemyExtract(f, false));
			if (f.rareKey == null) continue;
			rare.add(() -> new EnemyResource(f, true));
			quints.add(() -> new EnemyExtract(f, true));
			flasks.add(() -> new EnemyCounterPotion(f, false));
			strong.add(() -> new EnemyCounterPotion(f, true));
		}
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add(section("sec_materials", common, rare));
		out.add(section("sec_potions", extracts, quints, flasks, strong));
		return out;
	}

	@SafeVarargs
	private static LibraryCatalog.Section section(String key, ArrayList<LibraryCatalog.Maker>... rows){
		LibraryCatalog.Section s = new LibraryCatalog.Section(key);
		for (ArrayList<LibraryCatalog.Maker> row : rows) s.row(row.toArray(new LibraryCatalog.Maker[0]));
		return s;
	}

	@Override
	public List<Recipe> recipes(){
		return EnemyAlchemy.recipes();
	}

	@Override
	public ArrayList<ModRule> rules(){
		ArrayList<ModRule> out = new ArrayList<>();
		out.add(new EnemyAlchemy.Materials());
		return out;
	}
}
