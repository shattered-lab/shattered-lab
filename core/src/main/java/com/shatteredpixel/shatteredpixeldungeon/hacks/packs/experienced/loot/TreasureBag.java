/*
 * Shattered Lab, content pack "Experienced: treasure & curiosities".
 * TreasureBag: from Experienced Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Base of the treasure bags: open one to get its loot. In the fork bosses drop them.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

public abstract class TreasureBag extends Item {

	private static final String AC_OPEN = "OPEN";

	{
		defaultAction = AC_OPEN;
		stackable = true;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_OPEN);
		return actions;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public int value() {
		return quantity * 3000;
	}

	protected abstract ArrayList<Item> items();

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (action.equals(AC_OPEN)) {
			detach(hero.belongings.backpack);
			for (Item item : com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.ExpPerks.moreBag(items())) { //SHD
				if (item == null) continue;
				if (item instanceof Plutonium) ((Plutonium) item).irradiate(hero);
				if (item.collect(hero.belongings.backpack)) {
					GameScene.pickUp(item, hero.pos);
					GLog.i(Messages.get(Hero.class, "you_now_have", item.name()));
				} else {
					Dungeon.level.drop(item, hero.pos).sprite.drop();
				}
			}
			Catalog.countUse(getClass());
			hero.spendAndNext(Actor.TICK);
		}
	}

	//a gold amount scaled by depth, as the fork's boss bags do
	protected static int goldAmount(int base, int perDepth, int extra, int extraPerDepth) {
		return com.watabou.utils.Random.IntRange(base + Dungeon.scalingDepth() * perDepth,
				extra + Dungeon.scalingDepth() * extraPerDepth);
	}
}
