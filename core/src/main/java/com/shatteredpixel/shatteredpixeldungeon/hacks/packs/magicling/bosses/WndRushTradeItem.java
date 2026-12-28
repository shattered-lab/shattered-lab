// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.LiquidMetal;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoItem;

//Fork: windows/WndRushTradeItem.java (selling items for rushgold coupons).
public class WndRushTradeItem extends WndInfoItem {

	private static final float GAP = 2;
	private static final int BTN_HEIGHT = 18;

	private final WndBag owner;

	public WndRushTradeItem(final Item item, WndBag owner) {
		super(item);
		this.owner = owner;

		float pos = height;
		int price = sellPrice(item);

		String label = item.quantity() == 1
				? Messages.get(this, "sell", price)
				: Messages.get(this, "sell_all", price);

		RedButton btnSell = new RedButton(label) {
			@Override
			protected void onClick() {
				sell(item);
				hide();
			}
		};
		btnSell.setRect(0, pos + GAP, width, BTN_HEIGHT);
		btnSell.icon(new ItemSprite(ItemSpriteSheet.GOLD));
		add(btnSell);

		pos = btnSell.bottom();
		resize(width, (int) pos);
	}

	public static int sellPrice(Item item) {
		if (item instanceof LiquidMetal) {
			return (item.quantity() >= 50 && !BossRush.liquidMetalSold) ? 10 : 0;
		}
		return item.quantity() / 5;
	}

	@Override
	public void hide() {
		super.hide();
		if (owner != null) {
			owner.hide();
		}
	}

	//Fork WndRushTradeItem.sell(): 5 stacked items = 1 coupon; LiquidMetal 50+ = 10 coupons once per run.
	public static boolean sell(Item item) {
		Hero hero = Dungeon.hero();
		if (hero == null || item == null) return false;

		if (item.isEquipped(hero) && !((EquipableItem) item).doUnequip(hero, false)) {
			return false;
		}

		if (item instanceof LiquidMetal) {
			if (item.quantity() >= 50 && !BossRush.liquidMetalSold) {
				item.detachAll(hero.belongings.backpack);
				hero.spend(-hero.cooldown());
				BossRush.liquidMetalSold = true;
				new KingGold(10).doPickUp(hero, hero.pos);
				return true;
			} else if (!BossRush.liquidMetalSold) {
				GLog.n(Messages.get(WndRushTradeItem.class, "max_nomore"));
				return false;
			} else {
				GLog.n(Messages.get(WndRushTradeItem.class, "max_ten"));
				return false;
			}
		} else {
			int coupons = item.quantity() / 5;
			item.detachAll(hero.belongings.backpack);
			hero.spend(-hero.cooldown());
			if (coupons > 0) {
				new KingGold(coupons).doPickUp(hero, hero.pos);
			}
			return true;
		}
	}
}
