/*
 * Shattered Lab
 * Mod rules window. Editable (hero select): choose the rules for the next runs, like challenges.
 * Read only (Lab grimoire > Content packs): the rules of the current run.
 * Too Cruel Trials rules are not listed here: the last row opens their own window.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs;

import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.Tc;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TcChoice;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TcRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruelTrials;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.ui.TcIcons;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.ui.WndTooCruel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.HashSet;

public class WndModRules extends Window {

	private static final int WIDTH_P = 130;
	private static final int WIDTH_L = 200;
	private static final int ROW_H = 16;

	private ButtonPane pane;

	private final ArrayList<ModRule> rules = new ArrayList<>();
	private final ArrayList<CheckBox> boxes = new ArrayList<>();

	public WndModRules(final boolean editable){
		super();

		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		RenderedTextBlock title = PixelScene.renderTextBlock(Messages.get(this, "title"), 9);
		title.hardlight(TITLE_COLOR);
		title.maxWidth(width);
		title.setPos((width - title.width()) / 2f, 2);
		add(title);

		//Too Cruel modifiers have their own window, behind one row at the end
		if (editable){
			for (ModRule r : ModRules.offered()) if (!(r instanceof TcRule)) rules.add(r);
		} else {
			for (String id : ModRules.active()){
				ModRule r = ModRules.byId(id);
				if (r != null && !(r instanceof TcRule)) rules.add(r);
			}
		}
		boolean tcRow = editable || tooCruelInRun();

		String introText = editable ? Messages.get(this, "intro")
				: Messages.get(this, rules.isEmpty() && !tcRow ? "run_none" : "run_intro");
		RenderedTextBlock intro = PixelScene.renderTextBlock(introText, 6);
		intro.maxWidth(width);
		intro.setPos(0, title.bottom() + 3);
		add(intro);
		float top = intro.bottom() + 3;

		pane = new ButtonPane();
		add(pane);
		Component content = pane.content();

		HashSet<String> chosen = ModRules.chosen();
		float pos = 0;
		for (final ModRule r : rules){
			String label = r.title();
			if (r instanceof com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush){
				int diff = editable
						? com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush.chosenDifficulty()
						: com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush.difficulty();
				label = r.title() + " (" + com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush.difficultyName(diff) + ")";
			}
			CheckBox cb = new CheckBox(label){
				@Override
				protected void onClick() {
					super.onClick();
					ModRules.choose(r.id(), checked());
					refresh();
					if (checked() && r instanceof com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush){
						com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush.showDifficultyPicker(() -> refresh());
					}
					//a drop rule with no pack on would add nothing
					if (checked() && WndPacksNone.due(r.id())){
						ShatteredPixelDungeon.scene().addToFront(new WndPacksNone(r.title()));
					}
				}
			};
			cb.checked(!editable || chosen.contains(r.id()));
			cb.active = editable;
			cb.setRect(0, pos, width - ROW_H, ROW_H);
			content.add(cb);
			boxes.add(cb);

			IconButton info = new IconButton(Icons.get(Icons.INFO)){
				@Override
				protected void onClick() {
					super.onClick();
					ShatteredPixelDungeon.scene().addToFront(new WndTitledMessage(
							Icons.get(Icons.INFO), r.title(), r.desc() + "\n\n" + r.credits()));
				}
			};
			info.setRect(cb.right(), pos, ROW_H, ROW_H);
			content.add(info);

			pos = cb.bottom() + 1;
		}
		if (tcRow){
			tooCruel = new RedButton(tooCruelLabel(editable), 7){
				@Override
				protected void onClick() {
					openTooCruel(editable);
				}
			};
			tooCruel.icon(TcIcons.get(TcIcons.CHALLENGE_GOLD_OOZE));
			tooCruel.setRect(0, pos, width, ROW_H);
			content.add(tooCruel);
			pos = tooCruel.bottom() + 1;
		}
		content.setSize(width, pos);

		int maxH = (int) (PixelScene.uiCamera.height * 0.8f);
		int height = (int) Math.min(maxH, top + pos);
		resize(width, height);
		pane.setRect(0, top, width, height - top);
	}

	private RedButton tooCruel;

	public static boolean tooCruelInRun(){
		for (String id : ModRules.active()) if (Tc.byRuleId(id) != null) return true;
		return false;
	}

	public static String tooCruelLabel(boolean editable){
		if (!editable) return Messages.get(WndModRules.class, "toocruel", WndTooCruel.list(false).size());
		if (!TooCruelTrials.enabled()) return Messages.get(WndModRules.class, "toocruel_off");
		return Messages.get(WndModRules.class, "toocruel", TcChoice.count());
	}

	//the Too Cruel window; at hero select a switched off pack is turned on first
	private void openTooCruel(final boolean editable){
		openTooCruelWindow(editable, new Runnable() {
			@Override
			public void run() {
				refresh();
			}
		});
	}

	//shared by the row here and the button in the hero select options; onChange updates the caller's label
	public static void openTooCruelWindow(final boolean editable, final Runnable onChange){
		final boolean packWasOff = editable && !TooCruelTrials.enabled();
		if (packWasOff){
			Packs.enabled(TooCruelTrials.pack(), true);
			if (onChange != null) onChange.run();
		}
		final int challenges = SPDSettings.challenges();
		final HeroClass cls = GamesInProgress.selectedClass;
		ShatteredPixelDungeon.scene().addToFront(new WndTooCruel(editable, new Runnable() {
			@Override
			public void run() {
				if (!editable) return;
				if (onChange != null) onChange.run();
				//hero select shows the pack count, the challenges and the hero: rebuild it if they changed
				if (packWasOff || challenges != SPDSettings.challenges() || cls != GamesInProgress.selectedClass){
					WndPacksIntro.refreshHeroSelect();
				}
			}
		}));
		if (packWasOff){
			ShatteredPixelDungeon.scene().addToFront(new WndMessage(Messages.get(WndModRules.class, "toocruel_pack_on")));
		}
	}

	//the button in the hero select options (the gear), third after the packs and the normal game
	public static com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton tooCruelButton(){
		final com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton b = new com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton(
				com.shatteredpixel.shatteredpixeldungeon.Chrome.Type.BLANK, tooCruelLabel(true), 6){
			private String shown = tooCruelLabel(true);

			@Override
			protected void onClick() {
				openTooCruelWindow(true, null);
			}

			//the choice can change in the rules window or the trials window: keep the label in step
			@Override
			public void update() {
				super.update();
				String now = tooCruelLabel(true);
				if (!now.equals(shown)){
					shown = now;
					text(now);
				}
			}
		};
		b.leftJustify = true;
		b.icon(TcIcons.get(TcIcons.CHALLENGE_GOLD_OOZE));
		return b;
	}

	//conflicting rules may have been turned off
	private void refresh(){
		if (tooCruel != null) tooCruel.text(tooCruelLabel(true));
		HashSet<String> chosen = ModRules.chosen();
		for (int i = 0; i < rules.size(); i++){
			ModRule r = rules.get(i);
			boxes.get(i).checked(chosen.contains(r.id()));
			if (r instanceof com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush){
				int diff = com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush.chosenDifficulty();
				boxes.get(i).text(r.title() + " (" + com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush.difficultyName(diff) + ")");
			}
		}
	}

	//the list draws through its own camera, which has to follow the window
	@Override
	public void offset(int xOffset, int yOffset) {
		super.offset(xOffset, yOffset);
		if (pane != null) pane.setPos(pane.left(), pane.top());
	}
}
