/* Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), with Warped PD by GabriWar. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.alchemy;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;
import java.util.ArrayList;

public class RearrangedAlchemy extends ContentPack {
	@Override
	public String id(){
		return "rearranged_alchemy";
	}

	@Override
	public Image icon(){
		return new ItemSprite(AlchemySheet.BLUEPRINT);
	}

	private final ArrayList<Recipe> recipes = new ArrayList<>(AlchemyRecipes.ALL);

	@Override
	public ArrayList<Recipe> recipes(){
		return recipes;
	}

	@Override
	public boolean usableInRecipe(Item item){
		return item instanceof MeleeWeapon && !item.isEquipped(Dungeon.hero())
				&& item.isUpgradable() && item.cursedKnown && !item.cursed;
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		LibraryCatalog.Section plans = new LibraryCatalog.Section("sec_blueprints");
		ArrayList<LibraryCatalog.Maker> row = new ArrayList<>();
		for (AlchemyRecipes.BlueprintRecipe r : AlchemyRecipes.ALL){
			row.add(() -> LibraryCatalog.prepare(r.sampleOutput(null)));
			if (row.size() == 7){
				plans.row(row.toArray(new LibraryCatalog.Maker[0]));
				row.clear();
			}
		}
		if (!row.isEmpty()) plans.row(row.toArray(new LibraryCatalog.Maker[0]));
		out.add(plans);
		//the guns made from the blueprints stand in the guns room when that pack is on (RearrangedGuns)
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack guns = com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs.byId("rearranged_guns");
		if (guns == null || !com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs.enabled(guns)){
			out.add(new LibraryCatalog.Section("sec_t6")
					.rowOf(AR_T6.class, SR_T6.class, HG_T6.class, GL_T6.class, RL_T6.class));
			out.add(new LibraryCatalog.Section("sec_t7").rowOf(TacticalShield.class));
		}
		return out;
	}
}
