// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's modifier window (tcpd/windows/WndModifiers.kt). Editable at hero select (Mod rules > Too Cruel
// Trials): the modifiers for the next run, with the fork's tag filter, sorts, share code, random set and its
// bundled trials as presets. Read only in a run (grimoire > Content packs > Rules): the modifiers of the run.
// The vanilla challenges are fork modifiers too and are switched here as well.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.ui;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ButtonPane;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.Tc;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TcChoice;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TcPresets;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TcRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TcState;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.OptionSlider;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndError;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class WndTooCruel extends Window {

	private static final int WIDTH_P = 130;
	private static final int WIDTH_L = 200;
	private static final int ROW_H = 16;
	private static final int BTN_H = 16;

	//the list view is kept while the game runs, as the fork keeps it while its window is open
	public static final int SORT_DEFAULT = 0;
	public static final int SORT_NAME = 1;
	public static final int SORT_NEW = 2;
	public static Tc.Tag filter = null;
	public static int sort = SORT_DEFAULT;
	public static boolean reverse = false;

	private final boolean editable;
	//called once when the player closes the window (not when it is rebuilt)
	private final Runnable onClose;

	private ButtonPane pane;
	private RenderedTextBlock status;
	private final ArrayList<Tc> shown = new ArrayList<>();
	private final ArrayList<CheckBox> boxes = new ArrayList<>();
	private int width;

	public WndTooCruel(boolean editable, Runnable onClose){
		super();
		this.editable = editable;
		this.onClose = onClose;

		width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		RenderedTextBlock title = PixelScene.renderTextBlock(Messages.get(this, "title"), 9);
		title.hardlight(TITLE_COLOR);
		title.maxWidth(width);
		title.setPos((width - title.width()) / 2f, 2);
		add(title);

		status = PixelScene.renderTextBlock(statusText(), 6);
		status.maxWidth(width);
		status.setPos(0, title.bottom() + 3);
		add(status);
		float top = status.bottom() + 3;

		if (editable){
			top = addControls(top);
		}

		pane = new ButtonPane();
		add(pane);
		Component content = pane.content();

		shown.addAll(list(editable));
		float pos = 0;
		for (final Tc t : shown){
			CheckBox cb = new CheckBox(t.title()){
				@Override
				protected void onClick() {
					super.onClick();
					//a rule of another mod that can't be on with it: say so and ask before turning that one off
					List<ModRule> blockers = TcChoice.chosen(t) ? new ArrayList<ModRule>() : blockers(t);
					if (!blockers.isEmpty()){
						checked(false);
						askBlocked(t, blockers);
						return;
					}
					TcChoice.toggle(t);
					refresh();
				}
			};
			cb.checked(!editable || TcChoice.chosen(t));
			cb.active = editable;
			cb.setRect(0, pos, width - ROW_H, ROW_H);
			content.add(cb);
			boxes.add(cb);

			IconButton info = new IconButton(Icons.get(Icons.INFO)){
				@Override
				protected void onClick() {
					super.onClick();
					ShatteredPixelDungeon.scene().addToFront(new WndTitledMessage(
							difficultyIcon(t), t.title(), info(t)));
				}
			};
			info.setRect(cb.right(), pos, ROW_H, ROW_H);
			content.add(info);

			pos = cb.bottom() + 1;
		}
		if (shown.isEmpty()){
			RenderedTextBlock none = PixelScene.renderTextBlock(Messages.get(this, "none"), 6);
			none.maxWidth(width);
			none.setPos(0, 0);
			content.add(none);
			pos = none.bottom() + 1;
		}
		content.setSize(width, pos);

		int maxH = (int) (PixelScene.uiCamera.height * 0.8f);
		int height = (int) Math.min(maxH, top + pos);
		resize(width, height);
		pane.setRect(0, top, width, height - top);
	}

	private float addControls(float top){
		float half = (width - 1) / 2f;

		//the fork's 32 trials: the first thing in the window, across its whole width
		RedButton presets = new RedButton(Messages.get(this, "presets", TcPresets.ALL.size()), 8){
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.scene().addToFront(new WndTcPresets(){
					@Override
					protected void onApplied() {
						rebuild();
					}
				});
			}
		};
		presets.icon(TcIcons.get(TcIcons.CHALLENGE_GOLD));
		presets.textColor(TITLE_COLOR);
		presets.setRect(0, top, width, BTN_H + 2);
		add(presets);
		top = presets.bottom() + 1;

		RedButton random = new RedButton(Messages.get(this, "random"), 7){
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.scene().addToFront(new WndRandom());
			}
		};
		random.setRect(0, top, half, BTN_H);
		add(random);

		RedButton code = new RedButton(Messages.get(this, "code"), 7){
			@Override
			protected void onClick() {
				editCode();
			}
		};
		code.setRect(random.right() + 1, top, half, BTN_H);
		add(code);
		top = random.bottom() + 1;

		RedButton clear = new RedButton(Messages.get(this, "clear"), 7){
			@Override
			protected void onClick() {
				TcChoice.clear();
				rebuild();
			}
		};
		clear.setRect(0, top, half, BTN_H);
		add(clear);

		RedButton sortBtn = new RedButton(Messages.get(this, "sort") + ": "
				+ Messages.get(this, "sort_" + new String[]{"default", "name", "new"}[sort])
				+ (reverse ? " -" : ""), 7){
			@Override
			protected void onClick() {
				sort = (sort + 1) % 3;
				if (sort == SORT_DEFAULT) reverse = !reverse;
				rebuild();
			}
		};
		sortBtn.setRect(clear.right() + 1, top, half, BTN_H);
		add(sortBtn);
		top = clear.bottom() + 1;

		String tagLabel = Messages.get(this, "tags") + ": "
				+ (filter == null ? Messages.get(this, "tag_all") : filter.title());
		RedButton tags = new RedButton(tagLabel, 7){
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.scene().addToFront(new WndTags());
			}
		};
		if (filter != null) tags.icon(TcIcons.tag(filter));
		tags.setRect(0, top, width, BTN_H);
		add(tags);
		return tags.bottom() + 3;
	}

	//the fork's order: the chosen modifiers first (not filtered), then the others with the filter
	public static List<Tc> list(boolean editable){
		ArrayList<Tc> chosen = new ArrayList<>();
		ArrayList<Tc> other = new ArrayList<>();
		if (!editable){
			for (Tc t : Tc.DEFAULT_ORDER) if (activeInRun(t)) chosen.add(t);
			return chosen;
		}
		for (Tc t : Tc.DEFAULT_ORDER){
			if (!t.available()) continue;
			if (TcChoice.chosen(t)) chosen.add(t);
			else if (filter == null || t.tags().contains(filter)) other.add(t);
		}
		sort(chosen);
		sort(other);
		chosen.addAll(other);
		return chosen;
	}

	private static void sort(ArrayList<Tc> mods){
		if (sort == SORT_NAME){
			Collections.sort(mods, new Comparator<Tc>() {
				@Override
				public int compare(Tc a, Tc b) {
					return a.title().compareToIgnoreCase(b.title());
				}
			});
		} else if (sort == SORT_NEW){
			Collections.sort(mods, new Comparator<Tc>() {
				@Override
				public int compare(Tc a, Tc b) {
					return b.forkId - a.forkId;
				}
			});
		}
		if (reverse) Collections.reverse(mods);
	}

	public static boolean activeInRun(Tc t){
		if (t.vanilla()) return (Dungeon.challenges & t.vanillaMask) != 0;
		return ModRules.on(t.ruleId());
	}

	private String statusText(){
		if (!editable){
			TcPresets.Preset p = TcState.trial();
			String s = Messages.get(this, "run_intro");
			if (p != null) s += "\n" + Messages.get(this, "trial", p.title());
			return s;
		}
		String s = Messages.get(this, "intro", TcChoice.count());
		TcPresets.Preset p = TcChoice.currentPreset();
		if (p != null) s += "\n" + Messages.get(this, "trial", p.title());
		return s;
	}

	public static Image difficultyIcon(Tc t){
		for (Tc.Tag tag : t.tags()) if (tag.difficulty()) return TcIcons.tag(tag);
		return TcIcons.tag(Tc.Tag.NORMAL);
	}

	//the fork's info text: description, tags, dependencies, conflicts; then where it comes from
	public static String info(Tc t){
		String desc = t.desc();
		ArrayList<String> names = new ArrayList<>();
		for (Tc.Tag tag : t.tags()) names.add(tag.title());
		desc = Messages.get(WndTooCruel.class, "modifier_tags", desc, String.join(", ", names));
		if (t.requires().length > 0){
			names.clear();
			for (Tc d : t.requires()) names.add(d.title());
			desc = Messages.get(WndTooCruel.class, "modifier_dependencies", desc, String.join(", ", names));
		}
		if (t.conflicts().length > 0){
			names.clear();
			for (Tc c : t.conflicts()) names.add(c.title());
			desc = Messages.get(WndTooCruel.class, "modifier_conflicts", desc, String.join(", ", names));
		}
		if (!t.vanilla() && !TcRule.otherConflicts(t).isEmpty()){
			names.clear();
			for (ModRule r : TcRule.otherConflicts(t)) names.add(TcRule.otherTitle(r));
			desc = Messages.get(WndTooCruel.class, "modifier_other_conflicts", desc, String.join(", ", names));
		}
		if (!t.vanilla()) desc += "\n\n" + Messages.get(Tc.class, "credits");
		return desc;
	}

	//rules of other mods, chosen for the next run, that turning t on (with what it needs) would turn off
	public static List<ModRule> blockers(Tc t){
		ArrayList<ModRule> out = new ArrayList<>();
		ArrayList<Tc> with = new ArrayList<>();
		collect(t, with);
		ArrayList<String> offered = new ArrayList<>();
		for (ModRule r : ModRules.offered()) offered.add(r.id());
		for (Tc x : with){
			if (x.vanilla() || !x.ported()) continue;
			for (ModRule r : TcRule.otherConflicts(x)){
				if (ModRules.chosen(r.id()) && offered.contains(r.id()) && !out.contains(r)) out.add(r);
			}
		}
		return out;
	}

	private static void collect(Tc t, List<Tc> into){
		if (into.contains(t)) return;
		into.add(t);
		for (Tc d : t.requires()) collect(d, into);
	}

	public static String blockedText(Tc t, List<ModRule> blockers){
		ArrayList<String> names = new ArrayList<>();
		for (ModRule r : blockers) names.add(TcRule.otherTitle(r));
		return Messages.get(WndTooCruel.class, "blocked", t.title(), String.join(", ", names));
	}

	private void askBlocked(final Tc t, List<ModRule> blockers){
		ShatteredPixelDungeon.scene().addToFront(new WndOptions(difficultyIcon(t), t.title(), blockedText(t, blockers),
				Messages.get(WndTooCruel.class, "blocked_yes"), Messages.get(WndTooCruel.class, "blocked_no")){
			@Override
			protected void onSelect(int index){
				if (index == 0){
					TcChoice.toggle(t);
					WndTooCruel.this.refresh();
				}
			}
		});
	}

	//requirements and conflicts may have changed other boxes
	private void refresh(){
		for (int i = 0; i < shown.size(); i++) boxes.get(i).checked(TcChoice.chosen(shown.get(i)));
		status.text(statusText());
	}

	//a new window in place of this one, for changes of the list itself
	private void rebuild(){
		if (parent == null) return;
		ShatteredPixelDungeon.scene().addToFront(new WndTooCruel(editable, onClose));
		hide();
	}

	private void editCode(){
		ShatteredPixelDungeon.scene().addToFront(new WndTextInput(
				Messages.get(this, "edit_title"), Messages.get(this, "edit_body"),
				TcChoice.code(), 256, false,
				Messages.get(this, "edit_set"), Messages.get(this, "edit_clear")){
			@Override
			public void onSelect(boolean positive, String text) {
				if (!positive){
					TcChoice.clear();
					rebuild();
					return;
				}
				List<Tc> skipped;
				try {
					skipped = TcChoice.applyCode(text);
				} catch (Exception e){
					ShatteredPixelDungeon.scene().addToFront(new WndError(Messages.get(WndTooCruel.class, "edit_error")));
					return;
				}
				rebuild();
				if (!skipped.isEmpty()) ShatteredPixelDungeon.scene().addToFront(new WndMessage(skippedText(skipped)));
			}
		}.code());
	}

	public static String skippedText(List<Tc> skipped){
		ArrayList<String> names = new ArrayList<>();
		for (Tc t : skipped) names.add(t.title());
		return Messages.get(WndTooCruel.class, "skipped", String.join(", ", names));
	}

	@Override
	public void onBackPressed() {
		super.onBackPressed();
		if (onClose != null) onClose.run();
	}

	//the list draws through its own camera, which has to follow the window
	@Override
	public void offset(int xOffset, int yOffset) {
		super.offset(xOffset, yOffset);
		if (pane != null) pane.setPos(pane.left(), pane.top());
	}

	// ------------------------------------------------------------------ tag filter

	private class WndTags extends Window {
		WndTags(){
			int w = WIDTH_P;
			RenderedTextBlock t = PixelScene.renderTextBlock(Messages.get(WndTooCruel.class, "select_tag"), 8);
			t.hardlight(TITLE_COLOR);
			t.maxWidth(w);
			t.setPos((w - t.width()) / 2f, 2);
			add(t);
			float pos = t.bottom() + 3;
			ButtonPane list = new ButtonPane();
			add(list);
			Component c = list.content();
			float y = 0;
			ArrayList<Tc.Tag> tags = new ArrayList<>();
			tags.add(null);
			for (Tc.Tag tag : Tc.Tag.values()) if (used(tag)) tags.add(tag);
			for (final Tc.Tag tag : tags){
				RedButton b = new RedButton(tag == null ? Messages.get(WndTooCruel.class, "tag_all") : tag.title(), 7){
					@Override
					protected void onClick() {
						filter = tag;
						hide();
						rebuild();
					}
				};
				if (tag != null) b.icon(TcIcons.tag(tag));
				if (tag == filter) b.textColor(TITLE_COLOR);
				b.setRect(0, y, w - ROW_H, BTN_H);
				c.add(b);
				if (tag != null){
					IconButton info = new IconButton(Icons.get(Icons.INFO)){
						@Override
						protected void onClick() {
							ShatteredPixelDungeon.scene().addToFront(new WndTitledMessage(TcIcons.tag(tag), tag.title(), tag.desc()));
						}
					};
					info.setRect(b.right(), y, ROW_H, BTN_H);
					c.add(info);
				}
				y = b.bottom() + 1;
			}
			c.setSize(w, y);
			int h = (int) Math.min(PixelScene.uiCamera.height * 0.8f, pos + y);
			resize(w, h);
			list.setRect(0, pos, w, h - pos);
			this.list = list;
		}

		private ButtonPane list;

		private boolean used(Tc.Tag tag){
			for (Tc t : Tc.values()) if (t.available() && t.tags().contains(tag)) return true;
			return false;
		}

		@Override
		public void offset(int xOffset, int yOffset) {
			super.offset(xOffset, yOffset);
			if (list != null) list.setPos(list.left(), list.top());
		}
	}

	// ------------------------------------------------------------------ random set

	private class WndRandom extends Window {
		WndRandom(){
			int w = WIDTH_P;
			RenderedTextBlock t = PixelScene.renderTextBlock(Messages.get(WndTooCruel.class, "random_title"), 8);
			t.hardlight(TITLE_COLOR);
			t.maxWidth(w);
			t.setPos((w - t.width()) / 2f, 2);
			add(t);
			final OptionSlider amount = new OptionSlider(Messages.get(WndTooCruel.class, "random_amount"),
					Integer.toString(TcChoice.RANDOM_MIN), Integer.toString(TcChoice.RANDOM_MAX),
					TcChoice.RANDOM_MIN, TcChoice.RANDOM_MAX){
				@Override
				protected void onChange() { }
			};
			amount.setSelectedValue(3);
			amount.setRect(0, t.bottom() + 3, w, 24);
			add(amount);
			RedButton roll = new RedButton(Messages.get(WndTooCruel.class, "random_roll"), 7){
				@Override
				protected void onClick() {
					TcChoice.write(TcChoice.random(amount.getSelectedValue()));
					WndRandom.this.hide();
					rebuild();
				}
			};
			roll.setRect(0, amount.bottom() + 2, w, BTN_H);
			add(roll);
			resize(w, (int) roll.bottom());
		}
	}
}
