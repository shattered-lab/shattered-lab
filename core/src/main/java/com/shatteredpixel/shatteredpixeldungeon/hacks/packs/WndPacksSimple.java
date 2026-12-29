/*
 * Shattered Lab
 * Content packs, simple mode: one switch per source mod (Warped, Re-ARranged, Magic Ling...) instead of the
 * long list of packs. A switch turns every pack of that mod on or off, and the run then gets the packs' items
 * and monsters too (the rules "Pack loot" and "Pack monsters"), so a player ticks a mod and plays. The pack by
 * pack list with the drop rules is the advanced mode (WndPacks), one tap away at the bottom.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs;

import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.PackLoot;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.PackMobs;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;

public class WndPacksSimple extends Window {

	//which window the packs button opens: the one the player used last ("simple" or "advanced"), or the choice
	public static final String MODE = "shd_packs_mode";
	public static final String SIMPLE = "simple";
	public static final String ADVANCED = "advanced";

	private static final String PREFIX = "com.shatteredpixel.shatteredpixeldungeon.hacks.packs.";

	//source mods in menu order: package folder, name, author
	private static final String[][] MODS = {
			{"warped", "Warped Pixel Dungeon", "GabriWar"},
			{"rearranged", "Re-ARranged Pixel Dungeon", "Hoto-Mocha"},
			{"magicling", "Magic Ling Pixel Dungeon", "LingASDJ"},
			{"summoning", "Summoning Pixel Dungeon", "TrashboxBobylev"},
			{"experienced", "Experienced Pixel Dungeon", "TrashboxBobylev"},
			{"rkpd2", "Rat King Pixel Dungeon", "Zrp200"},
			{"sandbox", "Sandbox Pixel Dungeon", "AlphaDraxonis"},
			{"toocruel", "Too Cruel Pixel Dungeon", "juh9870"},
			{"antiworld", "Antiworld Pixel Dungeon", "artstrnv-code"},
			{"sprouted", "Sprouted Pixel Dungeon", "dachhack"},
			{"cram", "Cram Dungeon", "Svyyyaaat"},
			{"lab", "Shattered Lab", "Shattered Lab"},
	};

	private static final int WIDTH_P = 130;
	private static final int WIDTH_L = 200;
	private static final int ROW_H = 18;

	private ButtonPane pane;
	boolean changed;
	private final ArrayList<CheckBox> boxes = new ArrayList<>();
	private final ArrayList<ArrayList<ContentPack>> rows = new ArrayList<>();
	private final ArrayList<String> mods = new ArrayList<>();

	//the folder under hacks/packs/ a pack lives in names the mod it comes from
	public static String mod(ContentPack p){
		String m = mod(p.getClass());
		return m == null ? "lab" : m;
	}

	//the same for anything a pack brings, or null for what is not from a pack folder
	public static String mod(Class<?> c){
		String n = c.getName();
		if (!n.startsWith(PREFIX)) return null;
		n = n.substring(PREFIX.length());
		int dot = n.indexOf('.');
		if (dot < 0) return null;
		n = n.substring(0, dot);
		for (String[] m : MODS) if (m[0].equals(n)) return n;
		return null;
	}

	//every pack, grouped by its mod, in the order of MODS (a mod missing there comes last)
	public static LinkedHashMap<String, ArrayList<ContentPack>> groups(){
		LinkedHashMap<String, ArrayList<ContentPack>> g = new LinkedHashMap<>();
		for (String[] m : MODS) g.put(m[0], new ArrayList<>());
		for (ContentPack p : Packs.all()){
			String m = mod(p);
			if (!g.containsKey(m)) g.put(m, new ArrayList<>());
			g.get(m).add(p);
		}
		for (String m : new ArrayList<>(g.keySet())) if (g.get(m).isEmpty()) g.remove(m);
		return g;
	}

	public static String name(String mod){
		for (String[] m : MODS) if (m[0].equals(mod)) return m[1];
		return mod;
	}

	public static String author(String mod){
		for (String[] m : MODS) if (m[0].equals(mod)) return m[2];
		return mod;
	}

	public static int onCount(ArrayList<ContentPack> packs){
		int n = 0;
		for (ContentPack p : packs) if (Packs.enabled(p)) n++;
		return n;
	}

	//the run gets the items and monsters of the packs that are on, and the drops question is not asked
	public static void applyRules(){
		if (Packs.enabledCount() == 0) return;
		ModRules.choose(PackLoot.ID, true);
		ModRules.choose(PackMobs.ID, true);
		WndPacksDrops.markAsked();
	}

	//the packs button at hero select: the mode used last, or the choice the first time
	public static Window open(){
		String mode = SPDSettings.getString(MODE, "");
		if (SIMPLE.equals(mode)) return new WndPacksSimple();
		if (ADVANCED.equals(mode)) return new WndPacks();
		return new WndPacksMode();
	}

	public WndPacksSimple(){
		super();
		SPDSettings.put(MODE, SIMPLE);

		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		RenderedTextBlock title = PixelScene.renderTextBlock(Messages.get(this, "title"), 9);
		title.hardlight(TITLE_COLOR);
		title.maxWidth(width);
		title.setPos((width - title.width()) / 2f, 2);
		add(title);

		RenderedTextBlock intro = PixelScene.renderTextBlock(Messages.get(this, "intro"), 6);
		intro.maxWidth(width);
		intro.setPos(0, title.bottom() + 3);
		add(intro);
		float top = intro.bottom() + 4;

		pane = new ButtonPane();
		add(pane);
		Component content = pane.content();

		//the letters which fit the longest row
		int size = 9;
		for (java.util.Map.Entry<String, ArrayList<ContentPack>> e : groups().entrySet()){
			int n = e.getValue().size();
			String longest = n > 1 ? Messages.get(this, "row_part", name(e.getKey()), n - 1, n) : name(e.getKey());
			while (size > 6 && PixelScene.renderTextBlock(longest, size).width() > width - 2*ROW_H - 5) size--;
		}

		float pos = 0;
		for (final java.util.Map.Entry<String, ArrayList<ContentPack>> e : groups().entrySet()){
			final String mod = e.getKey();
			final ArrayList<ContentPack> packs = e.getValue();
			CheckBox cb = new CheckBox(label(mod, packs), size){
				@Override
				protected void onClick() {
					super.onClick();
					for (ContentPack p : packs) Packs.enabled(p, checked());
					text(label(mod, packs));
					changed = true;
				}
			};
			cb.checked(onCount(packs) == packs.size());
			cb.setRect(0, pos, width - ROW_H, ROW_H);
			content.add(cb);
			boxes.add(cb);
			rows.add(packs);
			mods.add(mod);

			IconButton info = new IconButton(Icons.get(Icons.INFO)){
				@Override
				protected void onClick() {
					super.onClick();
					StringBuilder list = new StringBuilder();
					for (ContentPack p : packs) list.append("\n- ").append(p.title());
					ShatteredPixelDungeon.scene().addToFront(new WndTitledMessage(packs.get(0).icon(), name(mod),
							Messages.get(WndPacksSimple.class, "info", author(mod), packs.size(), list.toString())));
				}
			};
			info.setRect(cb.right(), pos, ROW_H, ROW_H);
			content.add(info);
			pos = cb.bottom() + 1;
		}
		content.setSize(width, pos);

		RedButton allOn = new RedButton(Messages.get(WndPacks.class, "all_on"), 7){
			@Override
			protected void onClick() {
				setAll(true);
			}
		};
		RedButton allOff = new RedButton(Messages.get(WndPacks.class, "all_off"), 7){
			@Override
			protected void onClick() {
				setAll(false);
			}
		};
		RedButton play = new RedButton(Messages.get(this, "play"), 8){
			@Override
			protected void onClick() {
				hide();
			}
		};
		play.textColor(TITLE_COLOR);
		RedButton advanced = new RedButton(Messages.get(this, "advanced"), 7){
			@Override
			protected void onClick() {
				//the advanced window rebuilds hero select when it closes, so a rebuild now would lose it
				boolean was = changed;
				changed = false;
				hide();
				if (was) applyRules();
				SPDSettings.put(MODE, ADVANCED);
				WndPacks w = new WndPacks();
				w.changed = was;
				ShatteredPixelDungeon.scene().addToFront(w);
			}
		};

		float bottomH = ROW_H + 2 + (ROW_H + 4) + 2 + (ROW_H - 2);
		int maxH = (int) (PixelScene.uiCamera.height * 0.85f);
		int height = (int) Math.min(maxH, top + pos + 3 + bottomH);
		resize(width, height);
		pane.setRect(0, top, width, height - top - bottomH - 3);

		float y = height - bottomH;
		float half = (width - 2) / 2f;
		allOn.setRect(0, y, half, ROW_H);
		allOff.setRect(half + 2, y, half, ROW_H);
		add(allOn);
		add(allOff);
		play.setRect(0, allOn.bottom() + 2, width, ROW_H + 4);
		add(play);
		advanced.setRect(0, play.bottom() + 2, width, ROW_H - 2);
		add(advanced);
	}

	private String label(String mod, ArrayList<ContentPack> packs){
		int on = onCount(packs);
		if (on > 0 && on < packs.size()) return Messages.get(this, "row_part", name(mod), on, packs.size());
		return name(mod);
	}

	private void setAll(boolean on){
		for (int i = 0; i < boxes.size(); i++){
			for (ContentPack p : rows.get(i)) Packs.enabled(p, on);
			boxes.get(i).checked(on);
			boxes.get(i).text(label(mods.get(i), rows.get(i)));
		}
		changed = true;
	}

	public int rowCount(){
		return boxes.size();
	}

	//for the stand: a tap on the switch of row i
	public void tap(int i){
		boxes.get(i).checked(!boxes.get(i).checked());
		for (ContentPack p : rows.get(i)) Packs.enabled(p, boxes.get(i).checked());
		boxes.get(i).text(label(mods.get(i), rows.get(i)));
		changed = true;
	}

	@Override
	public void hide() {
		super.hide();
		if (changed){
			applyRules();
			WndPacksIntro.refreshHeroSelect();
		}
	}

	//the list draws through its own camera, which has to follow the window
	@Override
	public void offset(int xOffset, int yOffset) {
		super.offset(xOffset, yOffset);
		if (pane != null) pane.setPos(pane.left(), pane.top());
	}
}
