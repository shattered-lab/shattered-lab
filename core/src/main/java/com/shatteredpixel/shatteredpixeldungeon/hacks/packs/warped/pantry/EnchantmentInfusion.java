/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * EnchantmentInfusion: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Spell: offers five random enchantments or glyphs for an identified weapon or armor, and applies the one you pick.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.noosa.audio.Sample;
import com.shatteredpixel.shatteredpixeldungeon.effects.Enchanting;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.InventorySpell;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;

public class EnchantmentInfusion extends InventorySpell {

	{
		image = PantrySheet.ENCHANT_INFUSION;
	}

	@Override
	protected boolean usableOnItem(Item item) {
		return ScrollOfEnchantment.enchantable(item) && item.isIdentified();
	}

	@Override
	protected void onItemSelected(final Item item) {
		if (item instanceof Weapon) {
			final Weapon.Enchantment[] enchants = new Weapon.Enchantment[5];
			Class<? extends Weapon.Enchantment> existing = ((Weapon) item).enchantment != null
					? ((Weapon) item).enchantment.getClass() : null;
			enchants[0] = Weapon.Enchantment.randomCommon(existing);
			enchants[1] = Weapon.Enchantment.randomUncommon(existing);
			enchants[2] = Weapon.Enchantment.random(existing, enchants[0].getClass(), enchants[1].getClass());
			enchants[3] = Weapon.Enchantment.random(existing, enchants[0].getClass(), enchants[1].getClass(),
					enchants[2].getClass());
			enchants[4] = Weapon.Enchantment.random(existing, enchants[0].getClass(), enchants[1].getClass(),
					enchants[2].getClass(), enchants[3].getClass());
			GameScene.show(new WndOptions(new ItemSprite(this),
					Messages.titleCase(name()),
					Messages.get(ScrollOfEnchantment.class, "weapon") + "\n\n" + Messages.get(this, "must_choose"),
					enchants[0].name(), enchants[1].name(), enchants[2].name(),
					enchants[3].name(), enchants[4].name()) {
				@Override
				protected void onSelect(int index) {
					((Weapon) item).enchant(enchants[index]);
					done(item);
				}

				@Override
				public void onBackPressed() {
					//the spell is spent, a choice has to be made
				}
			});
		} else if (item instanceof Armor) {
			final Armor.Glyph[] glyphs = new Armor.Glyph[5];
			Class<? extends Armor.Glyph> existing = ((Armor) item).glyph != null
					? ((Armor) item).glyph.getClass() : null;
			glyphs[0] = Armor.Glyph.randomCommon(existing);
			glyphs[1] = Armor.Glyph.randomUncommon(existing);
			glyphs[2] = Armor.Glyph.random(existing, glyphs[0].getClass(), glyphs[1].getClass());
			glyphs[3] = Armor.Glyph.random(existing, glyphs[0].getClass(), glyphs[1].getClass(),
					glyphs[2].getClass());
			glyphs[4] = Armor.Glyph.random(existing, glyphs[0].getClass(), glyphs[1].getClass(),
					glyphs[2].getClass(), glyphs[3].getClass());
			GameScene.show(new WndOptions(new ItemSprite(this),
					Messages.titleCase(name()),
					Messages.get(ScrollOfEnchantment.class, "armor") + "\n\n" + Messages.get(this, "must_choose"),
					glyphs[0].name(), glyphs[1].name(), glyphs[2].name(),
					glyphs[3].name(), glyphs[4].name()) {
				@Override
				protected void onSelect(int index) {
					((Armor) item).inscribe(glyphs[index]);
					done(item);
				}

				@Override
				public void onBackPressed() {
					//the spell is spent, a choice has to be made
				}
			});
		}
	}

	private void done(Item item) {
		GLog.p(Messages.get(StoneOfEnchantment.class, item instanceof Weapon ? "weapon" : "armor"));
		Sample.INSTANCE.play(Assets.Sounds.READ);
		Enchanting.show(curUser, item);
	}

	@Override
	public int value() {
		return 30 * quantity;
	}

	@Override
	public int energyVal() {
		return 6 * quantity;
	}
}
