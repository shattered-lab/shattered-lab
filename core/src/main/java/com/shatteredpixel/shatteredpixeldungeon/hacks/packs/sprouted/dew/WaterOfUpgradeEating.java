/*
 * Shattered Lab, content pack "Sprouted: dew".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the water of upgrade eating (F actors/blobs/WaterOfUpgradeEating). An item thrown in is eaten:
 * - an upgradable item at +10 or more gives violet goo, +5 to +9 red goo, +3 or +4 yellow goo, anything less
 *   a seed of the fork's "rich" seed table;
 * - a scroll, potion or stylus gives yellow goo one time in 10, otherwise a seed;
 * - anything else is thrown back out.
 * The fork compares Random.Float() with integer divisions (ups/10, ups/5, ups/3), so for upgradable items the
 * outcome depends on the level only; its draws are kept as they are. In the fork this water only lies under an
 * upgrade eater plant (Flytrap); here the Library garden also has a well of it.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew;

import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WellWater;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Stylus;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.BlandfruitBush;
import com.shatteredpixel.shatteredpixeldungeon.plants.Blindweed;
import com.shatteredpixel.shatteredpixeldungeon.plants.Earthroot;
import com.shatteredpixel.shatteredpixeldungeon.plants.Fadeleaf;
import com.shatteredpixel.shatteredpixeldungeon.plants.Firebloom;
import com.shatteredpixel.shatteredpixeldungeon.plants.Icecap;
import com.shatteredpixel.shatteredpixeldungeon.plants.Mageroyal;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sorrowmoss;
import com.shatteredpixel.shatteredpixeldungeon.plants.Starflower;
import com.shatteredpixel.shatteredpixeldungeon.plants.Stormvine;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sungrass;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

public class WaterOfUpgradeEating extends WellWater {

	@Override
	protected boolean affectHero( Hero hero ) {
		return false;
	}

	@Override
	protected Item affectItem( Item item, int pos ) {
		if (item.isUpgradable()) {
			return eatUpgradable( item );
		} else if (item instanceof Scroll || item instanceof Potion || item instanceof Stylus) {
			return eatStandard( item );
		} else {
			return null;
		}
	}

	public static Item eatUpgradable( Item w ) {
		int ups = w.trueLevel();
		if (Random.Float() < (ups / 10)) {
			return new UpgradeBlobViolet();
		} else if (Random.Float() < (ups / 5)) {
			return new UpgradeBlobRed();
		} else if (Random.Float() < (ups / 3)) {
			return new UpgradeBlobYellow();
		} else {
			return richSeed();
		}
	}

	public static Item eatStandard( Item w ) {
		if (Random.Float() < 0.1f) {
			return new UpgradeBlobYellow();
		} else {
			return richSeed();
		}
	}

	//the fork's SEEDRICH table (F Generator.java:293-301) in our classes; its dreamfoil is our mageroyal, its
	//rotberry has weight 0
	private static final Class<?>[] RICH_SEEDS = {
			Firebloom.Seed.class, Icecap.Seed.class, Sorrowmoss.Seed.class, Blindweed.Seed.class,
			Sungrass.Seed.class, Earthroot.Seed.class, Fadeleaf.Seed.class, BlandfruitBush.Seed.class,
			Mageroyal.Seed.class, Stormvine.Seed.class, Starflower.Seed.class, PhaseshiftPlant.Seed.class,
			Flytrap.Seed.class, DewcatcherPlant.Seed.class};
	private static final float[] RICH_WEIGHTS = {1, 1, 1, 1, 2, 1, 1, 4, 1, 1, 4, 4, 8, 6};

	public static Plant.Seed richSeed() {
		return (Plant.Seed) Reflection.newInstance( RICH_SEEDS[Random.chances( RICH_WEIGHTS )] );
	}

	//the water an upgrade eater grows on: it eats the item just dropped on the plant's cell (F WellWater
	//.affectCellPlant). True when it ate one, and the water is used up.
	public boolean eat( int cell ) {
		return volume > 0 && cur != null && cur[cell] > 0 && affect( cell );
	}

	@Override
	public void use( BlobEmitter emitter ) {
		super.use( emitter );
		emitter.start( Speck.factory( Speck.CHANGE ), 0.2f, 0 );
	}

	@Override
	public String tileDesc() {
		return Messages.get( this, "desc" );
	}
}
