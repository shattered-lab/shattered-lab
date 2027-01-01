/*
 * Shattered Lab
 * Content packs: the one-time introduction at hero select. The game starts standard (every pack off); this
 * window tells a new player that mods from other Pixel Dungeon forks are built in and can be switched on one
 * by one. It closes only through its two buttons, so a stray tap or the back key cannot dismiss it unread.
 * Also makes the "Content packs" button of the hero select options.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs;

import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.HeroSelectScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.Scene;

public class WndPacksIntro extends Window {

	private static final String SEEN = "shd_packs_intro";

	private static final int WIDTH_P = 130;
	private static final int WIDTH_L = 220;
	private static final int BTN_H = 20;

	//shown once, the first time hero select opens; not on the stand, which starts with every pack on
	public static boolean due(){
		return !Packs.defaultOn && !Packs.all().isEmpty() && !SPDSettings.getBoolean(SEEN, false);
	}

	//hero select: the introduction once, later the question about drops (WndPacksDrops) once
	public static void showOnce(Scene scene){
		if (due()) scene.addToFront(new WndPacksIntro());
		else if (WndPacksNews.due()) scene.addToFront(new WndPacksNews());
		else if (WndPacksDrops.due()) scene.addToFront(new WndPacksDrops());
	}

	//hero select shows pack classes and the counts of packs and rules: build it again after a change
	public static void refreshHeroSelect(){
		if (Game.scene() instanceof HeroSelectScene) ShatteredPixelDungeon.switchNoFade(HeroSelectScene.class);
	}

	//hero select options: "Content packs (on/all)"
	public static StyledButton optionsButton(){
		StyledButton b = new StyledButton(Chrome.Type.BLANK,
				Messages.get(WndPacksIntro.class, "button", Packs.enabledCount(), Packs.all().size()), 6){
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.scene().addToFront(WndPacksSimple.open());
			}
		};
		b.leftJustify = true;
		b.icon(new ItemSprite(ItemSpriteSheet.CHEST));
		return b;
	}

	public WndPacksIntro(){
		super();

		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		IconTitle title = new IconTitle(new ItemSprite(ItemSpriteSheet.CHEST), Messages.get(this, "title"));
		title.setRect(0, 0, width, 0);
		add(title);

		RenderedTextBlock text = PixelScene.renderTextBlock(Messages.get(this, "text", Packs.all().size()), 6);
		text.maxWidth(width);
		text.setPos(0, title.bottom() + 4);
		add(text);

		RedButton choose = new RedButton(Messages.get(this, "choose"), 8){
			@Override
			protected void onClick() {
				close();
				ShatteredPixelDungeon.scene().addToFront(new WndPacksMode());
			}
		};
		choose.icon(new ItemSprite(ItemSpriteSheet.CHEST));
		choose.textColor(TITLE_COLOR);
		choose.setRect(0, text.bottom() + 6, width, BTN_H);
		add(choose);

		RedButton skip = new RedButton(Messages.get(this, "skip"), 7){
			@Override
			protected void onClick() {
				close();
			}
		};
		skip.setRect(0, choose.bottom() + 2, width, BTN_H - 4);
		add(skip);

		RenderedTextBlock hint = PixelScene.renderTextBlock(Messages.get(this, "hint"), 6);
		hint.maxWidth(width);
		hint.hardlight(0xCCCCCC);
		hint.setPos(0, skip.bottom() + 4);
		add(hint);

		resize(width, (int) hint.bottom() + 1);
	}

	private void close(){
		SPDSettings.put(SEEN, true);
		super.hide();
	}

	//only the two buttons close it: a tap outside the window or the back key does nothing
	@Override
	public void onBackPressed() {}
}
