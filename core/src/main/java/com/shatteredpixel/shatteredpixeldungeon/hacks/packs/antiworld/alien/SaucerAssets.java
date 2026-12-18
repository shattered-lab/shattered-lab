// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.watabou.noosa.Image;
import com.watabou.utils.SparseArray;

public final class SaucerAssets {
	private SaucerAssets(){}
	public static final String EFFECTS="effects/packs/antiworld_alien/";
	private static final PackSheet SHEET=PackSheet.register(64,AntiworldAlien.SPRITES+"saucer_items.png",256,16);
	public static final int COSMO_SEED=SHEET.image(0,0), LIGHT_SEED=SHEET.image(1,0);

	public static String terrainFeatures(SparseArray<Plant> plants){
		ContentPack p=Packs.byId(AntiworldAlien.ID);
		if((p!=null&&Packs.enabled(p))||(plants!=null&&plants.valueList().stream().anyMatch(SaucerAssets::plantAssetRequired))){
			return AntiworldAlien.ENV+"saucer_features.png";
		}
		return Assets.Environment.TERRAIN_FEATURES;
	}
	private static boolean plantAssetRequired(Plant plant){return plant instanceof SaucerPlants.Cosmo||plant instanceof SaucerPlants.Light;}
	public static Image plantVisual(Plant plant){
		if(plant instanceof SaucerPlants.Cosmo)return new Image(AntiworldAlien.SPRITES+"alien_cosmoflower.png");
		if(plant instanceof SaucerPlants.Light)return new Image(AntiworldAlien.SPRITES+"alien_lightflower.png");
		return null;
	}
}
