// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's WndTCPDBuy (tcpd/windows/WndTCPDBuy.kt) for the Blackjack shop: the item, its price in tokens, the
// tokens the hero has, and "Buy for N" (only with enough tokens).
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.blackjack;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TcSheet;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TcState;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoItem;

public class WndBlackjackBuy extends WndInfoItem {

	private static final float GAP = 2;
	private static final int BTN_HEIGHT = 18;

	public final RedButton btnBuy;

	public WndBlackjackBuy(final Heap heap){
		super(heap.peek());

		Item item = heap.peek();
		final int price = price(item);
		float pos = height;

		RenderedTextBlock have = PixelScene.renderTextBlock(Messages.get(TokenPurse.class, "desc", TcState.tokens), 6);
		have.maxWidth(width);
		have.setPos(0, pos + GAP);
		add(have);
		pos = have.bottom();

		btnBuy = new RedButton(Messages.get(this, "buy", price)){
			@Override
			protected void onClick(){
				hide();
				buy(heap);
			}
		};
		btnBuy.setRect(0, pos + GAP, width, BTN_HEIGHT);
		btnBuy.icon(new ItemSprite(TcSheet.BLACKJACK_TOKEN));
		btnBuy.enable(price <= TcState.tokens);
		add(btnBuy);
		pos = btnBuy.bottom();

		resize(width, (int) pos);
	}

	//the price in tokens: the item's gold value (a crystal box: its own price)
	public static int price(Item item){
		return item.value();
	}

	//buys the heap's item if the hero has the tokens for it; true if bought
	public static boolean buy(Heap heap){
		Item item = heap.peek();
		if (item == null) return false;
		int price = price(item);
		if (price > TcState.tokens) return false;
		item = heap.pickUp();
		TcState.tokens = Math.max(0, TcState.tokens - price);
		Catalog.countUses(BlackjackToken.class, price);
		if (!item.doPickUp(Dungeon.hero())){
			Heap h = Dungeon.level.drop(item, heap.pos);
			if (h.sprite != null) h.sprite.drop();
		}
		return true;
	}
}
