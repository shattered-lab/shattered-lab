/* Re-ARranged Pixel Dungeon by Hoto-Mocha, based on ARranged PD (GPLv3). */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.labs;

import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Torch;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.PlateArmor;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ShopRoom;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.BulletBelt;

public class LabsShopRoom extends ShopRoom {
	private void stock(){
		if (itemsToSpawn != null) return;
		itemsToSpawn = generateItems();
		boolean missiles = false, belts = Packs.enabled(Packs.byId("rearranged_guns"));
		for (int i = itemsToSpawn.size()-1; i >= 0; i--){
			Item item = itemsToSpawn.get(i);
			if (item instanceof PlateArmor){
				itemsToSpawn.set(i, new PlateArmor().upgrade(1).identify(false));
			} else if (item instanceof Torch){
				if (!missiles){
					itemsToSpawn.set(i, Generator.random(Generator.misTiers[4]).quantity(2).identify(false));
					missiles = true;
				} else if (belts){
					itemsToSpawn.set(i, new BulletBelt().quantity(5));
					belts = false;
				} else itemsToSpawn.remove(i);
			}
		}
	}

	@Override
	public int spacesNeeded(){
		stock();
		return super.spacesNeeded();
	}

	@Override
	protected void placeItems(Level level){
		stock();
		super.placeItems(level);
	}

	@Override
	protected void placeShopkeeper(Level level){
		LabsShopkeeper keeper = new LabsShopkeeper();
		keeper.pos = level.pointToCell(center());
		level.mobs.add(keeper);
	}
}
