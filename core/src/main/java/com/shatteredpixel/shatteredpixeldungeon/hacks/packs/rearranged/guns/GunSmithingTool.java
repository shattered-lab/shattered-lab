/*
 * Shattered Lab, content pack "Re-ARranged: firearms".
 * GunSmithingTool: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), with its two windows.
 * One use changes one modification slot of a gun and spends the tool. Differences from the fork:
 * - it works on guns only (the fork's tactical bow is not ported);
 * - the inscription slot (one more bullet per shot) is offered too: in the fork only an amulet set it;
 * - no alchemy recipe (stone of augmentation and liquid metal): it is found as loot or in the library.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public class GunSmithingTool extends Item {

	public static final String AC_USE = "USE";

	//the slots, in the order of the window; each is a text key and one of the gun's enums
	public static final String[] KINDS = {"barrel", "magazine", "bullet", "weight", "attach", "enchant", "inscribe"};

	{
		image = GunSheet.GUNSMITHING_TOOL;
		defaultAction = AC_USE;
		stackable = true;

		unique = true;
		bones = false;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_USE);
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);

		if (action.equals(AC_USE)) {
			curUser = hero;
			curItem = this;
			GameScene.selectItem(itemSelector);
		}
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public int value() {
		return 50 * quantity;
	}

	//the choices of a slot, the default (no modification) first
	public static Enum<?>[] values(String kind) {
		switch (kind) {
			case "barrel":   return Gun.BarrelMod.values();
			case "magazine": return Gun.MagazineMod.values();
			case "bullet":   return Gun.BulletMod.values();
			case "weight":   return Gun.WeightMod.values();
			case "attach":   return Gun.AttachMod.values();
			case "enchant":  return Gun.EnchantMod.values();
			default:         return Gun.InscribeMod.values();
		}
	}

	public static Enum<?> current(Gun gun, String kind) {
		switch (kind) {
			case "barrel":   return gun.barrelMod;
			case "magazine": return gun.magazineMod;
			case "bullet":   return gun.bulletMod;
			case "weight":   return gun.weightMod;
			case "attach":   return gun.attachMod;
			case "enchant":  return gun.enchantMod;
			default:         return gun.inscribeMod;
		}
	}

	//puts a modification in its slot
	public static void set(Gun gun, Enum<?> mod) {
		if (mod instanceof Gun.BarrelMod)        gun.barrelMod = (Gun.BarrelMod) mod;
		else if (mod instanceof Gun.MagazineMod) gun.magazineMod = (Gun.MagazineMod) mod;
		else if (mod instanceof Gun.BulletMod)   gun.bulletMod = (Gun.BulletMod) mod;
		else if (mod instanceof Gun.WeightMod)   gun.weightMod = (Gun.WeightMod) mod;
		else if (mod instanceof Gun.AttachMod)   gun.attachMod = (Gun.AttachMod) mod;
		else if (mod instanceof Gun.EnchantMod)  gun.enchantMod = (Gun.EnchantMod) mod;
		else if (mod instanceof Gun.InscribeMod) gun.inscribeMod = (Gun.InscribeMod) mod;
		updateQuickslot();
	}

	//what a button of the window does: the gun is modified, a tool is spent, and it takes a turn
	public static void modify(Hero hero, Gun gun, Enum<?> mod) {
		set(gun, mod);

		hero.spend(1f);
		hero.busy();
		hero.sprite.operate(hero.pos);
		Sample.INSTANCE.play(Assets.Sounds.EVOKE);
		CellEmitter.center(hero.pos).burst(Speck.factory(Speck.STAR), 7);
		Invisibility.dispel();

		GunSmithingTool tool = hero.belongings.getItem(GunSmithingTool.class);
		if (tool != null) {
			tool.detach(hero.belongings.backpack);
		}
		updateQuickslot();
		GLog.p(Messages.get(GunSmithingTool.class, "modded", gun.name()));
	}

	protected WndBag.ItemSelector itemSelector = new WndBag.ItemSelector() {

		@Override
		public String textPrompt() {
			return Messages.get(GunSmithingTool.class, "inv_title");
		}

		@Override
		public Class<? extends Bag> preferredBag() {
			return Belongings.Backpack.class;
		}

		@Override
		public boolean itemSelectable(Item item) {
			return item instanceof Gun;
		}

		@Override
		public void onSelect(Item item) {
			//the static curItem may have moved on to another item meanwhile
			if (!(curItem instanceof GunSmithingTool)) {
				return;
			}
			if (item instanceof Gun) {
				GameScene.show(new WndModSelect((Gun) item));
			}
		}
	};

	//which slot to change
	public static class WndModSelect extends WndOptions {

		private final Gun gun;

		public WndModSelect(Gun gun) {
			super(new ItemSprite(new GunSmithingTool()),
					Messages.titleCase(new GunSmithingTool().name()),
					Messages.get(GunSmithingTool.class, "mod_select"),
					options());
			this.gun = gun;
		}

		private static String[] options() {
			String[] out = new String[KINDS.length + 1];
			for (int i = 0; i < KINDS.length; i++) {
				out[i] = Messages.get(GunSmithingTool.class, KINDS[i]);
			}
			out[KINDS.length] = Messages.get(GunSmithingTool.class, "cancel");
			return out;
		}

		@Override
		protected void onSelect(int index) {
			if (index < KINDS.length) {
				GameScene.show(new WndMod(gun, KINDS[index]));
			}
		}

		@Override
		protected boolean hasInfo(int index) {
			return index < KINDS.length;
		}

		@Override
		protected void onInfo(int index) {
			GameScene.show(new WndTitledMessage(
					Icons.get(Icons.INFO),
					Messages.titleCase(Messages.get(GunSmithingTool.class, KINDS[index])),
					Messages.get(GunSmithingTool.class, KINDS[index] + "_desc")));
		}
	}

	//the choices of one slot, without the one the gun has
	public static class WndMod extends Window {

		private static final int WIDTH_P = 120;
		private static final int WIDTH_L = 144;

		private static final int MARGIN = 2;
		private static final int BUTTON_HEIGHT = 20;

		public WndMod(final Gun toMod, final String kind) {
			super();
			int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

			IconTitle titlebar = new IconTitle(toMod);
			titlebar.setRect(0, 0, width, 0);
			add(titlebar);

			RenderedTextBlock text = PixelScene.renderTextBlock(Messages.get(GunSmithingTool.class, kind + "_desc"), 6);
			text.maxWidth(width - MARGIN * 2);
			text.setPos(MARGIN, titlebar.bottom() + MARGIN);
			add(text);

			float pos = text.top() + text.height();

			for (final Enum<?> mod : values(kind)) {
				if (mod == current(toMod, kind)) continue;
				RedButton btnMod = new RedButton(Messages.titleCase(Messages.get(WndMod.class, mod.name()))) {
					@Override
					protected void onClick() {
						hide();
						modify(Dungeon.hero(), toMod, mod);
					}
				};
				btnMod.setRect(MARGIN, pos + MARGIN, width - MARGIN * 2, BUTTON_HEIGHT);
				add(btnMod);
				pos = btnMod.bottom();
			}

			RedButton btnCancel = new RedButton(Messages.get(GunSmithingTool.class, "cancel")) {
				@Override
				protected void onClick() {
					hide();
				}
			};
			btnCancel.setRect(MARGIN, pos + MARGIN, width - MARGIN * 2, BUTTON_HEIGHT);
			add(btnCancel);

			resize(width, (int) btnCancel.bottom() + MARGIN);
		}
	}
}
