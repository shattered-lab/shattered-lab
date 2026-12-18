/*
 * Shattered Lab, content pack "Experienced: treasure & curiosities".
 * QualityBag: from Experienced Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Opens into a full kit of good, uncursed, identified equipment and one of each supply.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class QualityBag extends TreasureBag {

	{
		image = LootSheet.QUALITY_BAG;
	}

	@Override
	protected ArrayList<Item> items() {
		ArrayList<Item> items = new ArrayList<>();

		Weapon wep = Generator.randomWeapon(Dungeon.depth / 5 + 1);
		wep.cursed = false;
		if (wep.hasCurseEnchant()) wep.enchant();
		wep.identify();
		items.add(wep);

		Armor arm = Generator.randomArmor(Dungeon.depth / 5 + 1);
		arm.cursed = false;
		if (arm.hasCurseGlyph()) arm.inscribe();
		arm.identify();
		items.add(arm);

		Ring ring = (Ring) Generator.random(Generator.Category.RING);
		ring.cursed = false;
		ring.identify();
		items.add(ring);

		Artifact artifact = Generator.randomArtifact();
		if (artifact != null) {
			artifact.cursed = false;
			artifact.identify();
			items.add(artifact);
		}

		items.add(Generator.random(Generator.Category.SCROLL));
		items.add(exoticOf(Generator.random(Generator.Category.POTION)));
		items.add(Generator.random(Generator.Category.POTION));
		items.add(exoticOf(Generator.random(Generator.Category.SCROLL)));

		items.add(Generator.random(Generator.Category.FOOD));
		items.add(Generator.random(Generator.Category.STONE));
		Wand wand = (Wand) Generator.random(Generator.Category.WAND);
		wand.cursed = false;
		items.add(wand);

		items.add(Generator.random(Generator.Category.SEED));
		return items;
	}

	//the exotic form of a regular potion or scroll (the pairing tables are read only)
	private static Item exoticOf(Item regular) {
		Class<? extends Item> exotic = null;
		if (regular instanceof com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion) {
			exotic = ExoticPotion.regToExo.get(regular.getClass());
		} else if (regular instanceof com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll) {
			exotic = ExoticScroll.regToExo.get(regular.getClass());
		}
		return exotic != null ? Reflection.newInstance(exotic) : regular;
	}

	@Override
	public int value() {
		return 400 * quantity;
	}
}
