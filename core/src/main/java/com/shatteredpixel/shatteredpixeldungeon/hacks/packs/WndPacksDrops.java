/*
 * Shattered Lab
 * Content packs: a pack that is on shows in item search, the bestiary and hero select, but its items and
 * monsters reach the dungeon only through the run rules "Pack loot" and "Pack monsters". When packs are on and
 * neither rule is chosen, hero select asks once which of the two to turn on. Like the introduction, only its
 * buttons close it.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs;

import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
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

public class WndPacksDrops extends Window {

	private static final String ASKED = "shd_packs_drops_asked";

	private static final int WIDTH_P = 130;
	private static final int WIDTH_L = 220;
	private static final int BTN_H = 18;

	//packs are on, neither drop rule is chosen for the next run, and the player has not answered yet;
	//never on the stand, which starts with every pack on
	public static boolean due(){
		return !Packs.defaultOn && Packs.enabledCount() > 0 && !SPDSettings.getBoolean(ASKED, false)
				&& !ModRules.chosen(PackLoot.ID) && !ModRules.chosen(PackMobs.ID);
	}

	//the simple mode turns both rules on itself: no question then
	public static void markAsked(){
		SPDSettings.put(ASKED, true);
	}

	public WndPacksDrops(){
		super();

		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		IconTitle title = new IconTitle(new ItemSprite(ItemSpriteSheet.CHEST), Messages.get(this, "title"));
		title.setRect(0, 0, width, 0);
		add(title);

		RenderedTextBlock text = PixelScene.renderTextBlock(Messages.get(this, "text"), 6);
		text.maxWidth(width);
		text.setPos(0, title.bottom() + 4);
		add(text);

		float pos = text.bottom() + 6;
		pos = button("both", true, true, true, width, pos);
		pos = button("loot", false, true, false, width, pos);
		pos = button("mobs", false, false, true, width, pos);
		pos = button("none", false, false, false, width, pos);

		RenderedTextBlock hint = PixelScene.renderTextBlock(Messages.get(this, "hint"), 6);
		hint.maxWidth(width);
		hint.hardlight(0xCCCCCC);
		hint.setPos(0, pos + 2);
		add(hint);

		resize(width, (int) hint.bottom() + 1);
	}

	private float button(String key, boolean main, final boolean loot, final boolean mobs, int width, float pos){
		RedButton b = new RedButton(Messages.get(this, key), main ? 8 : 7){
			@Override
			protected void onClick() {
				ModRules.choose(PackLoot.ID, loot);
				ModRules.choose(PackMobs.ID, mobs);
				SPDSettings.put(ASKED, true);
				WndPacksDrops.super.hide();
				WndPacksIntro.refreshHeroSelect();
			}
		};
		if (main) b.textColor(TITLE_COLOR);
		b.setRect(0, pos, width, main ? BTN_H + 2 : BTN_H);
		add(b);
		return b.bottom() + 2;
	}

	//only the buttons close it
	@Override
	public void onBackPressed() {}
}
