/*
 * Shattered Lab
 * Content packs: the rules "Pack loot" and "Pack monsters" take their items and monsters from the packs that are
 * on. Choosing one while no pack is on would add nothing, so the rules window warns and offers to turn packs on.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.PackLoot;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.PackMobs;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;

public class WndPacksNone extends Window {

	private static final int WIDTH_P = 130;
	private static final int WIDTH_L = 220;
	private static final int BTN_H = 18;

	//the rule needs packs and none is on
	public static boolean due(String ruleId){
		return (PackLoot.ID.equals(ruleId) || PackMobs.ID.equals(ruleId)) && Packs.enabledCount() == 0;
	}

	public WndPacksNone(String ruleTitle){
		super();

		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		IconTitle title = new IconTitle(new ItemSprite(ItemSpriteSheet.CHEST), Messages.get(this, "title"));
		title.setRect(0, 0, width, 0);
		add(title);

		RenderedTextBlock text = PixelScene.renderTextBlock(Messages.get(this, "text", ruleTitle), 6);
		text.maxWidth(width);
		text.setPos(0, title.bottom() + 4);
		add(text);

		RedButton all = new RedButton(Messages.get(this, "all"), 8){
			@Override
			protected void onClick() {
				for (ContentPack p : Packs.all()) Packs.enabled(p, true);
				WndPacksNone.super.hide();
				WndPacksIntro.refreshHeroSelect();
			}
		};
		all.textColor(TITLE_COLOR);
		all.setRect(0, text.bottom() + 6, width, BTN_H + 2);
		add(all);

		RedButton choose = new RedButton(Messages.get(this, "choose"), 7){
			@Override
			protected void onClick() {
				WndPacksNone.super.hide();
				ShatteredPixelDungeon.scene().addToFront(new WndPacks());
			}
		};
		choose.setRect(0, all.bottom() + 2, width, BTN_H);
		add(choose);

		RedButton keep = new RedButton(Messages.get(this, "keep"), 7){
			@Override
			protected void onClick() {
				WndPacksNone.super.hide();
			}
		};
		keep.setRect(0, choose.bottom() + 2, width, BTN_H);
		add(keep);

		resize(width, (int) keep.bottom());
	}

	//only the buttons close it
	@Override
	public void onBackPressed() {}
}
