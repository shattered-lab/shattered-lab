/*
 * Shattered Lab
 * Content packs window (Lab grimoire > Content packs, or hero select > options > Content packs): switch
 * packs on and off, all at once or one by one, read who made them, browse and take their items, and see
 * the mod rules of the current or the next run.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.PackLoot;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.PackMobs;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Game;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

public class WndPacks extends Window {

	private static final int WIDTH_P = 130;
	private static final int WIDTH_L = 200;
	private static final int ROW_H = 16;

	private ButtonPane pane;

	//outside a run (hero select) item browsing needs a hero, so it is hidden, the rules are those of the
	//next run, and closing the window rebuilds hero select so pack classes come and go at once
	private final boolean inGame;
	boolean changed;

	private final ArrayList<CheckBox> boxes = new ArrayList<>();

	public WndPacks(){
		super();

		inGame = Dungeon.hero() != null && Game.scene() instanceof GameScene;
		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		RenderedTextBlock title = PixelScene.renderTextBlock(Messages.get(this, "title"), 9);
		title.hardlight(TITLE_COLOR);
		title.maxWidth(width);
		title.setPos((width - title.width()) / 2f, 2);
		add(title);

		RenderedTextBlock intro = PixelScene.renderTextBlock(
				Messages.get(this, Packs.all().isEmpty() ? "none" : "intro"), 6);
		intro.maxWidth(width);
		intro.setPos(0, title.bottom() + 3);
		add(intro);
		float top = intro.bottom() + 3;

		//all on / all off
		RedButton allOn = new RedButton(Messages.get(this, "all_on"), 7){
			@Override
			protected void onClick() {
				setAll(true);
			}
		};
		RedButton allOff = new RedButton(Messages.get(this, "all_off"), 7){
			@Override
			protected void onClick() {
				setAll(false);
			}
		};
		float half = (width - 2) / 2f;
		allOn.setRect(0, top, half, ROW_H);
		allOff.setRect(half + 2, top, half, ROW_H);
		add(allOn);
		add(allOff);
		top = allOn.bottom() + 3;

		//at hero select: back to the simple mode, one switch per mod
		if (!inGame){
			RedButton simple = new RedButton(Messages.get(this, "simple"), 7){
				@Override
				protected void onClick() {
					boolean was = changed;
					changed = false;
					hide();
					com.shatteredpixel.shatteredpixeldungeon.SPDSettings.put(WndPacksSimple.MODE, WndPacksSimple.SIMPLE);
					WndPacksSimple w = new WndPacksSimple();
					w.changed = was;
					ShatteredPixelDungeon.scene().addToFront(w);
				}
			};
			simple.setRect(0, top, width, ROW_H);
			add(simple);
			top = simple.bottom() + 3;
		}

		pane = new ButtonPane();
		add(pane);
		Component content = pane.content();

		int icons = inGame ? 2 : 1;
		float pos = 0;
		for (final ContentPack p : Packs.all()){
			CheckBox cb = new CheckBox(Messages.get(this, "row", p.title(), p.itemCount())){
				@Override
				protected void onClick() {
					super.onClick();
					Packs.enabled(p, checked());
					changed = true;
				}
			};
			cb.checked(Packs.enabled(p));
			cb.setRect(0, pos, width - icons * ROW_H, ROW_H);
			content.add(cb);
			boxes.add(cb);
			float right = cb.right();

			if (inGame){
				IconButton browse = new IconButton(Icons.get(Icons.MAGNIFY)){
					@Override
					protected void onClick() {
						super.onClick();
						GameScene.show(new WndPackItems(p));
					}
				};
				browse.setRect(right, pos, ROW_H, ROW_H);
				content.add(browse);
				right = browse.right();
			}

			IconButton info = new IconButton(Icons.get(Icons.INFO)){
				@Override
				protected void onClick() {
					super.onClick();
					ShatteredPixelDungeon.scene().addToFront(new WndTitledMessage(
							p.icon(), p.title(), p.desc() + "\n\n" + p.credits()));
				}
			};
			info.setRect(right, pos, ROW_H, ROW_H);
			content.add(info);

			pos = cb.bottom() + 1;
		}
		content.setSize(width, pos);

		RedButton rules = new RedButton(inGame ? Messages.get(this, "rules", ModRules.active().size())
				: Messages.get(WndModRules.class, "button", ModRules.chosenCount())){
			@Override
			protected void onClick() {
				if (inGame) GameScene.show(new WndModRules(false));
				else {
					//hero select shows the number of chosen rules: rebuilt on close
					changed = true;
					ShatteredPixelDungeon.scene().addToFront(new WndModRules(true));
				}
			}
		};
		rules.icon(Icons.get(Icons.CHALLENGE_COLOR));

		//in a run without the drop rules the packs stay out of the dungeon until a new run: say so
		RenderedTextBlock note = null;
		float noteH = 0;
		if (inGame && !ModRules.on(PackLoot.ID) && !ModRules.on(PackMobs.ID)){
			note = PixelScene.renderTextBlock(Messages.get(this, "run_nodrops"), 6);
			note.maxWidth(width);
			note.hardlight(TITLE_COLOR);
			add(note);
			noteH = note.height() + 3;
		}

		int maxH = (int) (PixelScene.uiCamera.height * 0.8f);
		int height = (int) Math.min(maxH, top + pos + 2 + noteH + ROW_H + 2);
		resize(width, height);
		pane.setRect(0, top, width, height - top - noteH - ROW_H - 4);
		if (note != null) note.setPos(0, height - ROW_H - 2 - noteH + 1);
		rules.setRect(0, height - ROW_H - 2, width, ROW_H + 2);
		add(rules);
	}

	private void setAll(boolean on){
		for (int i = 0; i < boxes.size(); i++){
			Packs.enabled(Packs.all().get(i), on);
			boxes.get(i).checked(on);
		}
		changed = true;
	}

	@Override
	public void hide() {
		super.hide();
		if (changed && !inGame) WndPacksIntro.refreshHeroSelect();
		if (changed && inGame && Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryLevel){
			((com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryLevel) Dungeon.level).refreshPacks();
		}
	}

	//the list draws through its own camera, which has to follow the window
	@Override
	public void offset(int xOffset, int yOffset) {
		super.offset(xOffset, yOffset);
		if (pane != null) pane.setPos(pane.left(), pane.top());
	}
}
