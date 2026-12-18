/*
 * Shattered Lab, content pack "Antiworld: heretic".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 *
 * The doomed's piled-up curses and blessings. The fork gives every item a list of extra enchantments and glyphs
 * (Item.hereticEffects, saved with the item, with hooks in Item, Weapon, Armor, ClassArmor and the scroll of
 * remove curse). Here a weapon's enchantment (an armor's glyph) is a wrapper that holds the item's own one
 * and the added ones, so no game class changes:
 *  - its proc runs the item's own effect, then every added curse, and every added blessing of another kind
 *    than the item's own, as the fork's Weapon.proc and Armor.proc do;
 *  - it is a curse while any of them is, so the scroll of remove curse takes it all away;
 *  - the item keeps its own effect's name; the description lists the added effects, as the fork's
 *    HereticAPI.effectInfo does;
 *  - passive glyphs among the added ones work through HereticClass.glyphLevel (Hero.glyphLevel);
 *  - an upgrade by scroll that takes the item's own effect away keeps the added ones (HereticClass.afterUpgrade).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.heretic;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class HereticEffects {

	//the item's own enchantment or glyph (inside a wrapper or not), or null
	public static Bundlable own(Item i){
		Bundlable e = i instanceof Weapon ? ((Weapon) i).enchantment : i instanceof Armor ? ((Armor) i).glyph : null;
		if (e instanceof Enchantments) return ((Enchantments) e).own;
		if (e instanceof Glyphs) return ((Glyphs) e).own;
		return e;
	}

	//the added enchantments or glyphs (a copy), empty for any other item
	public static ArrayList<Bundlable> added(Item i){
		ArrayList<Bundlable> out = new ArrayList<>();
		if (i instanceof Weapon && ((Weapon) i).enchantment instanceof Enchantments) out.addAll(((Enchantments) ((Weapon) i).enchantment).added);
		if (i instanceof Armor && ((Armor) i).glyph instanceof Glyphs) out.addAll(((Glyphs) ((Armor) i).glyph).added);
		return out;
	}

	//gives the item these effects: its own one alone, or a wrapper when there are added ones
	public static void set(Item i, Bundlable own, ArrayList<Bundlable> added){
		if (i instanceof Weapon){
			Weapon w = (Weapon) i;
			if (added.isEmpty()) w.enchant((Weapon.Enchantment) own);
			else {
				Enchantments e = new Enchantments();
				e.own = (Weapon.Enchantment) own;
				for (Bundlable b : added) if (b instanceof Weapon.Enchantment) e.added.add((Weapon.Enchantment) b);
				w.enchant(e);
			}
		} else if (i instanceof Armor){
			Armor a = (Armor) i;
			if (added.isEmpty()) a.inscribe((Armor.Glyph) own);
			else {
				Glyphs g = new Glyphs();
				g.own = (Armor.Glyph) own;
				for (Bundlable b : added) if (b instanceof Armor.Glyph) g.added.add((Armor.Glyph) b);
				a.inscribe(g);
			}
		}
	}

	public static boolean curse(Bundlable e){
		return (e instanceof Weapon.Enchantment && ((Weapon.Enchantment) e).curse())
				|| (e instanceof Armor.Glyph && ((Armor.Glyph) e).curse());
	}

	public static String name(Bundlable e){
		if (e instanceof Weapon.Enchantment) return ((Weapon.Enchantment) e).name();
		if (e instanceof Armor.Glyph) return ((Armor.Glyph) e).name();
		return "";
	}

	//the fork's effectInfo: "Accumulated effects (n curses):" and a line per added effect
	static String info(Bundlable own, ArrayList<? extends Bundlable> added){
		StringBuilder s = new StringBuilder(Messages.get(HereticEffects.class, "effects", count(own, added)));
		for (Bundlable e : added) s.append("\n").append(name(e));
		return s.toString();
	}

	//curse effects among the item's own one and the added ones
	public static int count(Bundlable own, ArrayList<? extends Bundlable> added){
		int n = curse(own) ? 1 : 0;
		for (Bundlable e : added) if (curse(e)) n++;
		return n;
	}

	static boolean anyCurse(Bundlable own, ArrayList<? extends Bundlable> added){
		if (curse(own)) return true;
		for (Bundlable e : added) if (curse(e)) return true;
		return false;
	}

	//a weapon's own enchantment and the added ones
	public static class Enchantments extends Weapon.Enchantment {

		public Weapon.Enchantment own;
		public final ArrayList<Weapon.Enchantment> added = new ArrayList<>();

		@Override
		public int proc(Weapon weapon, Char attacker, Char defender, int damage){
			if (own != null) damage = own.proc(weapon, attacker, defender, damage);
			for (Weapon.Enchantment e : new ArrayList<>(added)){
				if ((e.curse() || own == null || e.getClass() != own.getClass()) && defender.isAlive()){
					damage = e.proc(weapon, attacker, defender, damage);
				}
			}
			return damage;
		}

		@Override
		public boolean curse(){
			return anyCurse(own, added);
		}

		@Override
		public String name(){
			if (own != null) return own.name();
			return Messages.get(HereticEffects.class, "name");
		}

		@Override
		public String name(String weaponName){
			return own != null ? own.name(weaponName) : weaponName;
		}

		@Override
		public String desc(){
			return (own != null ? own.desc() + "\n\n" : "") + info(own, added);
		}

		@Override
		public ItemSprite.Glowing glowing(){
			if (own != null) return own.glowing();
			return added.isEmpty() ? null : added.get(0).glowing();
		}

		@Override
		public void storeInBundle(Bundle bundle){
			super.storeInBundle(bundle);
			if (own != null) bundle.put("own", own);
			bundle.put("added", added);
		}

		@Override
		public void restoreFromBundle(Bundle bundle){
			super.restoreFromBundle(bundle);
			own = bundle.contains("own") ? (Weapon.Enchantment) bundle.get("own") : null;
			added.clear();
			for (Bundlable b : bundle.getCollection("added")) if (b instanceof Weapon.Enchantment) added.add((Weapon.Enchantment) b);
		}
	}

	//an armor's own glyph and the added ones
	public static class Glyphs extends Armor.Glyph {

		public Armor.Glyph own;
		public final ArrayList<Armor.Glyph> added = new ArrayList<>();

		@Override
		public int proc(Armor armor, Char attacker, Char defender, int damage){
			if (own != null) damage = own.proc(armor, attacker, defender, damage);
			for (Armor.Glyph g : new ArrayList<>(added)){
				if ((g.curse() || own == null || g.getClass() != own.getClass()) && defender.isAlive()){
					damage = g.proc(armor, attacker, defender, damage);
				}
			}
			return damage;
		}

		//a passive glyph of this kind among them (the item's own one is the armor's, as usual)
		public boolean hasAdded(Class<?> type){
			for (Armor.Glyph g : added) if (g.getClass() == type) return true;
			return false;
		}

		@Override
		public boolean curse(){
			return anyCurse(own, added);
		}

		@Override
		public String name(){
			if (own != null) return own.name();
			return Messages.get(HereticEffects.class, "name");
		}

		@Override
		public String name(String armorName){
			return own != null ? own.name(armorName) : armorName;
		}

		@Override
		public String desc(){
			return (own != null ? own.desc() + "\n\n" : "") + info(own, added);
		}

		@Override
		public ItemSprite.Glowing glowing(){
			if (own != null) return own.glowing();
			return added.isEmpty() ? null : added.get(0).glowing();
		}

		@Override
		public void storeInBundle(Bundle bundle){
			super.storeInBundle(bundle);
			if (own != null) bundle.put("own", own);
			bundle.put("added", added);
		}

		@Override
		public void restoreFromBundle(Bundle bundle){
			super.restoreFromBundle(bundle);
			own = bundle.contains("own") ? (Armor.Glyph) bundle.get("own") : null;
			added.clear();
			for (Bundlable b : bundle.getCollection("added")) if (b instanceof Armor.Glyph) added.add((Armor.Glyph) b);
		}
	}
}
