/* Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), with Warped PD by GabriWar. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import java.util.ArrayList;

public class PackRecipes {
	public static ArrayList<Recipe> find(ArrayList<Item> ingredients){
		ArrayList<Recipe> result = com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tmage.TaintedMageRecipes.find(ingredients); //SHD
		for (ContentPack pack : Packs.active()){
			for (Recipe recipe : pack.recipes()){
				if (recipe.testIngredients(ingredients)) result.add(recipe);
			}
		}
		return result;
	}

	public static boolean usable(Item item){
		if (com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tmage.MageHooks.recipeItem(item)) return true; //SHD
		for (ContentPack pack : Packs.active()){
			if (pack.usableInRecipe(item)) return true;
		}
		return false;
	}
}
