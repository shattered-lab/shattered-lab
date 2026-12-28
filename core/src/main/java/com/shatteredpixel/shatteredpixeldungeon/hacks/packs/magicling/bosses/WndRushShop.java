// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemSlot;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoItem;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;

//Fork: windows/WndRushShop.java (24-slot coupon shop + 1-coupon reload + sell).
public class WndRushShop extends Window {

	private static final int WIDTH    = 120;
	private static final int COLS     = 6;
	private static final int BTN_SIZE = 16;
	private static final int BTN_GAP  = 3;
	private static final int GAP      = 3;

	private final RushMerchant merchant;

	public WndRushShop(final RushMerchant merchant) {
		this.merchant = merchant;
		merchant.ensureStock();

		IconTitle titlebar = new IconTitle();
		titlebar.setRect(0, 0, WIDTH - 42, 0);
		titlebar.icon(new RushMerchant.MerchantSprite());
		titlebar.label(Messages.get(this, "title_bar"));
		add(titlebar);

		StyledButton btnReload = new StyledButton(Chrome.Type.GREY_BUTTON_TR, Messages.get(this, "reloadshop"), 6) {
			@Override
			protected void onClick() {
				super.onClick();
				if (reload()) {
					hide();
					GameScene.show(new WndRushShop(merchant));
				}
			}
		};
		btnReload.textColor(Window.TITLE_COLOR);
		btnReload.icon(Icons.get(Icons.CHANGES));
		btnReload.setRect(WIDTH - 42, 0, 42, 18);
		add(btnReload);

		RenderedTextBlock message = PixelScene.renderTextBlock(
				Messages.get(this, "run", BossRush.rushGold), 6);
		message.maxWidth(WIDTH);
		message.setPos(0, Math.max(titlebar.bottom(), btnReload.bottom()) + GAP);
		add(message);

		float gridWidth = COLS * BTN_SIZE + (COLS - 1) * BTN_GAP;
		float startX = (WIDTH - gridWidth) / 2f;
		float startY = message.bottom() + BTN_GAP;
		float bottom = startY;

		for (int i = 0; i < RushMerchant.SLOTS; i++) {
			int col = i % COLS;
			int row = i / COLS;
			final int slotIdx = i;
			RewardButton btn = new RewardButton(merchant.stock[i], slotIdx);
			btn.setRect(startX + col * (BTN_SIZE + BTN_GAP), startY + row * (BTN_SIZE + 2), BTN_SIZE, BTN_SIZE);
			add(btn);
			bottom = btn.bottom();
		}

		StyledButton btnSell = new StyledButton(Chrome.Type.GREY_BUTTON_TR, Messages.get(this, "sellmod"), 6) {
			@Override
			protected void onClick() {
				super.onClick();
				hide();
				sell();
			}
		};
		btnSell.textColor(Window.TITLE_COLOR);
		btnSell.icon(Icons.get(Icons.BACKPACK));
		btnSell.setRect(startX, bottom + 4, gridWidth, BTN_SIZE);
		add(btnSell);

		resize(WIDTH, (int) btnSell.bottom() + 2);
	}

	public boolean buy(int slotIndex) {
		if (slotIndex < 0 || slotIndex >= RushMerchant.SLOTS) return false;
		Item item = merchant.stock[slotIndex];
		if (item == null) return false;
		int price = BossRush.rushValue(item);
		if (BossRush.rushGold < price) {
			GLog.n(Messages.get(this, "nomoney"));
			return false;
		}
		BossRush.rushGold -= price;
		item.identify();
		if (item.doPickUp(Dungeon.hero())) {
			GLog.i(Messages.get(Dungeon.hero(), "you_now_have", item.name()));
		} else {
			Dungeon.level.drop(item, Dungeon.hero().pos).sprite.drop();
		}
		merchant.reloadShop();
		return true;
	}

	public boolean reload() {
		if (BossRush.rushGold < 1) {
			GLog.n(Messages.get(this, "x_gold"));
			return false;
		}
		BossRush.rushGold -= 1;
		merchant.reloadCount++;
		merchant.reloadShop();
		return true;
	}

	public static WndBag sell() {
		return GameScene.selectItem(itemSelector);
	}

	private static final WndBag.ItemSelector itemSelector = new WndBag.ItemSelector() {
		@Override
		public String textPrompt() {
			return Messages.get(Shopkeeper.class, "sell");
		}

		@Override
		public boolean itemSelectable(Item item) {
			return Shopkeeper.canSell(item);
		}

		@Override
		public void onSelect(Item item) {
			if (item != null) {
				WndBag parentWnd = sell();
				GameScene.show(new WndRushTradeItem(item, parentWnd));
			}
		}
	};

	private class RewardWindow extends WndInfoItem {

		public RewardWindow(final Item item, final int slotIdx) {
			super(item);
			int sellPrice = BossRush.rushValue(item);
			RedButton btnConfirm = new RedButton(Messages.get(WndRushShop.class, "buy", sellPrice)) {
				@Override
				protected void onClick() {
					if (buy(slotIdx)) {
						RewardWindow.this.hide();
						WndRushShop.this.hide();
					} else {
						RewardWindow.this.hide();
					}
				}
			};
			btnConfirm.enable(BossRush.rushGold >= sellPrice);
			btnConfirm.setRect(0, height + 2, width, 16);
			add(btnConfirm);

			resize(width, (int) btnConfirm.bottom());
		}
	}

	private class RewardButton extends Component {

		protected NinePatch bg;
		protected ItemSlot slot;

		public RewardButton(final Item item, final int slotIdx) {
			bg = Chrome.get(Chrome.Type.RED_BUTTON);
			add(bg);

			slot = new ItemSlot(item) {
				@Override
				protected void onPointerDown() {
					bg.brightness(1.2f);
					Sample.INSTANCE.play(Assets.Sounds.CLICK);
				}

				@Override
				protected void onPointerUp() {
					bg.resetColor();
				}

				@Override
				protected void onClick() {
					if (item != null) {
						ShatteredPixelDungeon.scene().addToFront(new RewardWindow(item, slotIdx));
					}
				}
			};
			add(slot);
		}

		@Override
		protected void layout() {
			super.layout();
			bg.x = x;
			bg.y = y;
			bg.size(width, height);
			slot.setRect(x + 2, y + 2, width - 4, height - 4);
		}
	}
}
