/*
 * Shattered Lab
 * Content packs that came with an update. Every pack has a switch of its own, off at first, so a player who had
 * all mods on used to get the new packs switched off and had to turn everything off and on again. Now a new pack
 * follows its mod: it goes on if every older pack of the mod is on. A new mod goes on only if all the older packs
 * are on. What the player chose by hand is never changed. This window says once what was added.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs;

import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.Net;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;

public class WndPacksNews extends Window {

	private static final String KNOWN = "shd_packs_known"; //settings: ids of the packs this device has seen

	//versions before 3.2 kept no list. Those of 3.0 had the first 70 packs; what 3.1 added has a switch in the
	//settings if the player ever touched it
	private static final int BEFORE_LIST = 70;

	private static final String RULES = "shd_rules_known"; //the same for mod rules: they change a run, so they are only named
	private static final HashSet<String> RULES_32 = new HashSet<>(Arrays.asList(
			"warped_rituals", "antiworld_enemy_alchemy", "antiworld_robot_parts", "magicling_winter_huntress"));

	private static final int WIDTH_P = 130;
	private static final int WIDTH_L = 200;
	private static final int BTN_H = 18;

	//switched on by the update and not shown yet
	private static final ArrayList<ContentPack> added = new ArrayList<>();
	private static final ArrayList<ModRule> rules = new ArrayList<>();

	//before hero select is built: its heroes and counts depend on the packs
	public static void look(){
		if (Packs.defaultOn || Net.isClient()) return;

		HashSet<String> known = new HashSet<>(Arrays.asList(SPDSettings.getString(KNOWN, "").split(",")));
		known.remove("");
		if (known.isEmpty()) for (int i = 0; i < Math.min(BEFORE_LIST, Packs.all().size()); i++) known.add(Packs.all().get(i).id());

		ArrayList<ContentPack> on = new ArrayList<>();
		boolean all = true;
		for (ContentPack p : Packs.all()) if (old(p, known) && !Packs.chosen(p)) all = false;
		for (ArrayList<ContentPack> mod : WndPacksSimple.groups().values()){
			ArrayList<ContentPack> fresh = new ArrayList<>();
			boolean older = false, full = true;
			for (ContentPack p : mod){
				if (!old(p, known)) fresh.add(p);
				else {
					older = true;
					if (!Packs.chosen(p)) full = false;
				}
			}
			if (older ? full : all) on.addAll(fresh);
		}
		for (ContentPack p : on) Packs.enabled(p, true);
		added.addAll(on);

		HashSet<String> seen = new HashSet<>(Arrays.asList(SPDSettings.getString(RULES, "").split(",")));
		seen.remove("");
		for (ModRule r : ModRules.offered()){
			if (seen.isEmpty() ? RULES_32.contains(r.id()) : !seen.contains(r.id())) rules.add(r);
		}
		ArrayList<String> ruleIds = new ArrayList<>();
		for (ModRule r : ModRules.all()) ruleIds.add(r.id());
		SPDSettings.put(RULES, String.join(",", ruleIds));

		ArrayList<String> ids = new ArrayList<>();
		for (ContentPack p : Packs.all()) ids.add(p.id());
		SPDSettings.put(KNOWN, String.join(",", ids));
	}

	private static boolean old(ContentPack p, HashSet<String> known){
		return known.contains(p.id()) || Packs.touched(p);
	}

	//a list in portrait, one line after another in landscape, where the screen of a phone is low
	private static void line(StringBuilder list, String title){
		if (PixelScene.landscape()) list.append(list.length() == 0 ? " " : ", ").append(title);
		else list.append("\n- ").append(title);
	}

	public static boolean due(){
		return !added.isEmpty();
	}

	public WndPacksNews(){
		super();

		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		IconTitle title = new IconTitle(new ItemSprite(ItemSpriteSheet.CHEST), Messages.get(this, "title"));
		title.setRect(0, 0, width, 0);
		add(title);

		StringBuilder list = new StringBuilder();
		for (ContentPack p : added) line(list, p.title());
		added.clear();
		String says = Messages.get(this, "text", list.toString());
		if (!rules.isEmpty()){
			StringBuilder names = new StringBuilder();
			for (ModRule r : rules) line(names, r.title());
			says += "\n\n" + Messages.get(this, "rules", names.toString());
			rules.clear();
		}
		RenderedTextBlock text = PixelScene.renderTextBlock(says + "\n\n" + Messages.get(this, "later"), 6);
		text.maxWidth(width);
		text.setPos(0, title.bottom() + 4);
		add(text);

		RedButton play = new RedButton(Messages.get(this, "play"), 8){
			@Override
			protected void onClick() {
				hide();
			}
		};
		play.textColor(TITLE_COLOR);
		play.setRect(0, text.bottom() + 6, width, BTN_H + 2);
		add(play);

		RedButton choose = new RedButton(Messages.get(this, "choose"), 7){
			@Override
			protected void onClick() {
				hide();
				ShatteredPixelDungeon.scene().addToFront(WndPacksSimple.open());
			}
		};
		choose.setRect(0, play.bottom() + 2, width, BTN_H);
		add(choose);

		resize(width, (int) choose.bottom());
	}
}
