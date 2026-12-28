/*
 * Shattered Lab, content pack "Summoning: items".
 * EnchantParchment: from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Spell: used on an enchanted weapon or armor it lifts the enchantment or glyph off; used again on another item it puts it there. Fixed from the fork: a weapon enchantment given back was not cleared from the spell.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.InventorySpell;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

public class EnchantParchment extends InventorySpell {

	{
		image = SummonSheet.ENCHANT_PARCHMENT;
	}

	protected Armor.Glyph glyph;
	protected Weapon.Enchantment enchantment;

	private boolean empty() {
		return glyph == null && enchantment == null;
	}

	@Override
	protected boolean usableOnItem(Item item) {
		if (empty()) {
			return (item instanceof Armor && ((Armor) item).glyph != null)
					|| (item instanceof Weapon && ((Weapon) item).enchantment != null);
		} else if (glyph != null) {
			return item instanceof Armor;
		} else {
			return ScrollOfEnchantment.enchantable(item) && item instanceof Weapon;
		}
	}

	@Override
	public boolean isSimilar(Item item) {
		return super.isSimilar(item) && empty() && ((EnchantParchment) item).empty();
	}

	@Override
	public ItemSprite.Glowing glowing() {
		if (glyph != null) return glyph.glowing();
		if (enchantment != null) return enchantment.glowing();
		return super.glowing();
	}

	@Override
	protected void onItemSelected(Item item) {
		if (item instanceof Armor) {
			Armor armor = (Armor) item;
			if (glyph == null) {
				glyph = armor.glyph;
				armor.inscribe(null);
				GLog.w(Messages.get(this, "glyph_obtained", glyph.name()));
				collect();
			} else {
				armor.inscribe(glyph);
				GLog.p(Messages.get(this, "glyph_used", glyph.name()));
				glyph = null;
			}
		} else if (item instanceof Weapon) {
			Weapon weapon = (Weapon) item;
			if (enchantment == null) {
				enchantment = weapon.enchantment;
				weapon.enchant(null);
				GLog.w(Messages.get(this, "ench_obtained", enchantment.name()));
				collect();
			} else {
				weapon.enchant(enchantment);
				GLog.p(Messages.get(this, "ench_used", enchantment.name()));
				enchantment = null;
			}
		}
		Sample.INSTANCE.play(Assets.Sounds.BURNING);
		Dungeon.hero().sprite.emitter().burst(ElmoParticle.FACTORY, 10);
	}

	@Override
	public String name() {
		if (glyph != null) return super.name() + " (" + glyph.name().toUpperCase() + ")";
		if (enchantment != null) return super.name() + " (" + enchantment.name().toUpperCase() + ")";
		return super.name();
	}

	private static final String GLYPH = "glyph";
	private static final String ENCHANTMENT = "ench";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(GLYPH, glyph);
		bundle.put(ENCHANTMENT, enchantment);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		glyph = (Armor.Glyph) bundle.get(GLYPH);
		enchantment = (Weapon.Enchantment) bundle.get(ENCHANTMENT);
	}

	@Override
	public int value() {
		return 50 * quantity;
	}

	@Override
	public int energyVal() {
		return 7 * quantity;
	}
}
