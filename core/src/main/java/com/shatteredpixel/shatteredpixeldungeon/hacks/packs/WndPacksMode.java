/*
 * Shattered Lab
 * Content packs: after "Play with mods" the player picks how to set them up. The simple mode has one switch per
 * source mod and turns the drops on by itself (WndPacksSimple); the advanced mode is the pack by pack list with
 * the drop rules and the mod rules (WndPacks). The packs button at hero select later opens the mode used last.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs;

import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;

public class WndPacksMode extends Window {

	private static final int WIDTH_P = 130;
	private static final int WIDTH_L = 220;
	private static final int BTN_H = 20;

	public WndPacksMode(){
		super();

		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		IconTitle title = new IconTitle(new ItemSprite(ItemSpriteSheet.CHEST), Messages.get(this, "title"));
		title.setRect(0, 0, width, 0);
		add(title);

		RedButton simple = new RedButton(Messages.get(this, "simple"), 8){
			@Override
			protected void onClick() {
				hide();
				ShatteredPixelDungeon.scene().addToFront(new WndPacksSimple());
			}
		};
		simple.textColor(TITLE_COLOR);
		simple.setRect(0, title.bottom() + 5, width, BTN_H);
		add(simple);

		RenderedTextBlock simpleText = PixelScene.renderTextBlock(
				Messages.get(this, "simple_text", WndPacksSimple.groups().size()), 6);
		simpleText.maxWidth(width);
		simpleText.setPos(0, simple.bottom() + 2);
		add(simpleText);

		RedButton advanced = new RedButton(Messages.get(this, "advanced"), 8){
			@Override
			protected void onClick() {
				hide();
				SPDSettings.put(WndPacksSimple.MODE, WndPacksSimple.ADVANCED);
				ShatteredPixelDungeon.scene().addToFront(new WndPacks());
			}
		};
		advanced.setRect(0, simpleText.bottom() + 6, width, BTN_H);
		add(advanced);

		RenderedTextBlock advancedText = PixelScene.renderTextBlock(
				Messages.get(this, "advanced_text", Packs.all().size()), 6);
		advancedText.maxWidth(width);
		advancedText.setPos(0, advanced.bottom() + 2);
		add(advancedText);

		RenderedTextBlock hint = PixelScene.renderTextBlock(Messages.get(this, "hint"), 6);
		hint.maxWidth(width);
		hint.hardlight(0xCCCCCC);
		hint.setPos(0, advancedText.bottom() + 5);
		add(hint);

		resize(width, (int) hint.bottom() + 1);
	}
}
