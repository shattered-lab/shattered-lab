// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's Item extension functions (tcpd/ext/ItemExt.kt) as static helpers, and its bomb tables and Bomb.igniteAt
// (tcpd/ext/BombExt.kt, items/bombs/Bomb.java), and the transmutation of an item the hero has
// (tcpd/ext/ScrollOfTransmutationExt.kt).
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.util;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.Transmuting;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.PackLoot;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.TippedDart;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.ArcaneBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Firebomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.FlashBangBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.FrostBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.HolyBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Noisemaker;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.RegrowthBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.SmokeBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.WoollyBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.lang.reflect.Method;
import java.util.LinkedHashMap;

public final class TcItems {

	private TcItems(){}

	//the fork's Item.curseIfAllowed: weapons and armor get a curse (and a cursed enchantment or glyph if they have
	//none), wands, rings and artifacts get a curse; known = the curse is shown at once
	public static void curseIfAllowed(Item item, boolean known){
		if (item instanceof Weapon){
			Weapon w = (Weapon) item;
			w.cursed = true;
			w.cursedKnown = w.cursedKnown || known;
			if (w.enchantment == null) w.enchant(Weapon.Enchantment.randomCurse());
		}
		if (item instanceof Armor){
			Armor a = (Armor) item;
			a.cursed = true;
			a.cursedKnown = a.cursedKnown || known;
			if (a.glyph == null) a.inscribe(Armor.Glyph.randomCurse());
		}
		if (item instanceof Wand || item instanceof Ring || item instanceof Artifact){
			item.cursed = true;
			item.cursedKnown = item.cursedKnown || known;
		}
	}

	// ------------------------------------------------------------------ bombs (batch 5)

	//the bombs a Bombermob monster drops when it dies (no shrapnel bombs). The fork kept these in a HashMap, whose
	//order changes between runs, so the same seed gave other bombs; here they keep the fork's order.
	public static final LinkedHashMap<Class<? extends Bomb>, Float> BOMBERMOB_BOMBS = new LinkedHashMap<>();
	//the bombs of a Constellation supernova: the elemental ones only
	public static final LinkedHashMap<Class<? extends Bomb>, Float> CONSTELLATION_BOMBS = new LinkedHashMap<>();
	static {
		BOMBERMOB_BOMBS.put(Bomb.class, 4f);
		BOMBERMOB_BOMBS.put(Bomb.DoubleBomb.class, 1f);
		BOMBERMOB_BOMBS.put(FrostBomb.class, 1f);
		BOMBERMOB_BOMBS.put(WoollyBomb.class, 1 / 10f);
		BOMBERMOB_BOMBS.put(Firebomb.class, 1 / 2f);
		BOMBERMOB_BOMBS.put(Noisemaker.class, 1 / 2f);
		BOMBERMOB_BOMBS.put(SmokeBomb.class, 1 / 3f);
		BOMBERMOB_BOMBS.put(FlashBangBomb.class, 1 / 3f);
		BOMBERMOB_BOMBS.put(RegrowthBomb.class, 1 / 100f);
		BOMBERMOB_BOMBS.put(HolyBomb.class, 1 / 4f);
		BOMBERMOB_BOMBS.put(ArcaneBomb.class, 1 / 7f);

		CONSTELLATION_BOMBS.put(FrostBomb.class, 1f);
		CONSTELLATION_BOMBS.put(Firebomb.class, 1 / 2f);
		CONSTELLATION_BOMBS.put(FlashBangBomb.class, 1 / 3f);
		CONSTELLATION_BOMBS.put(RegrowthBomb.class, 1 / 100f);
		CONSTELLATION_BOMBS.put(HolyBomb.class, 1 / 4f);
		CONSTELLATION_BOMBS.put(ArcaneBomb.class, 1 / 7f);
	}

	public static Bomb bombermobBomb(){
		return Reflection.newInstance(Random.chances(BOMBERMOB_BOMBS));
	}

	public static Bomb constellationsBomb(){
		return Reflection.newInstance(Random.chances(CONSTELLATION_BOMBS));
	}

	//the fork's Bomb.igniteAt: the bomb lies lit on the cell, as if the hero had thrown it there (it explodes 2 turns
	//later). Done as the game's Bomb.onThrow does it: the fuse first (a lit bomb doesn't stack with others), then the
	//drop; no bomb is lit over a pit.
	public static void igniteAt(Bomb bomb, int cell){
		Level level = Dungeon.level;
		if (!level.pit[cell]){
			Bomb.Fuse fuse = createFuse(bomb).ignite(bomb);
			bomb.fuse = fuse;
			Actor.addDelayed(fuse, 2);
		}
		Heap heap = level.drop(bomb, cell);
		if (!heap.isEmpty() && heap.sprite != null) heap.sprite.drop(cell);
	}

	private static Method createFuse;

	private static Bomb.Fuse createFuse(Bomb bomb){
		try {
			if (createFuse == null){
				createFuse = Bomb.class.getDeclaredMethod("createFuse");
				createFuse.setAccessible(true);
			}
			return (Bomb.Fuse) createFuse.invoke(bomb);
		} catch (Exception e){
			throw new RuntimeException(e);
		}
	}

	// ------------------------------------------------------------------ transmutation (batch 6)

	//the game's transmutation of an item (ScrollOfTransmutation.changeItem), within the game's own pools: with the
	//pack_loot rule on it could give pack items, which these modifiers leave out
	public static Item changeItem(Item item){
		PackLoot.suppressed++;
		try {
			return ScrollOfTransmutation.changeItem(item);
		} finally {
			PackLoot.suppressed--;
		}
	}

	//a random thrown weapon of the floor's tiers (Generator.randomMissile), from the game's own pool
	public static MissileWeapon randomMissile(){
		PackLoot.suppressed++;
		try {
			return Generator.randomMissile();
		} finally {
			PackLoot.suppressed--;
		}
	}

	//the fork's transmuteInventoryItem: the item the hero has is transmuted as the scroll does it (equipped items are
	//swapped in their slot, the quickslot follows the item). Null if the item can't be transmuted.
	public static Item transmuteInventoryItem(Item item, Hero hero){
		Item result = changeItem(item);
		if (result == null) return null;

		if (result != item){
			int slot = Dungeon.hero().quickslot.getSlot(item);
			if (item.isEquipped(hero)){
				item.cursed = false; //to allow it to be unequipped
				if (item instanceof Artifact && result instanceof Ring){
					//an equipped artifact that became a ring: the ring goes into the backpack
					((EquipableItem) item).doUnequip(hero, false);
					if (!result.collect()){
						Dungeon.level.drop(result, hero.pos).sprite.drop();
					}
				} else if (item instanceof KindOfWeapon && hero.belongings.secondWep() == item){
					((EquipableItem) item).doUnequip(hero, false);
					((KindOfWeapon) result).equipSecondary(hero);
				} else {
					((EquipableItem) item).doUnequip(hero, false);
					((EquipableItem) result).doEquip(hero);
				}
				hero.spend(-hero.cooldown()); //cancel equip/unequip time
			} else {
				//a stack of thrown weapons goes whole, as the scroll takes it (the fork took one and gave the stack)
				if (item instanceof MissileWeapon && !(item instanceof TippedDart)){
					item.detachAll(hero.belongings.backpack);
				} else {
					item.detach(hero.belongings.backpack);
				}
				if (!result.collect()){
					Dungeon.level.drop(result, hero.pos).sprite.drop();
				} else if (result.stackable && hero.belongings.getSimilar(result) != null){
					result = hero.belongings.getSimilar(result);
				}
			}
			if (slot != -1 && result.defaultAction() != null && !Dungeon.hero().quickslot.isNonePlaceholder(slot)
					&& hero.belongings.contains(result)){
				Dungeon.hero().quickslot.setSlot(slot, result);
			}
		}
		if (result.isIdentified()){
			Catalog.setSeen(result.getClass());
			Statistics.itemTypesDiscovered.add(result.getClass());
		}
		showItemTransmuted(hero, item, result);
		return result;
	}

	//the fork's showItemTransmuted: the scroll's effect and message
	public static void showItemTransmuted(Hero hero, Item item, Item result){
		Transmuting.show(hero, item, result);
		if (hero.sprite != null) hero.sprite.emitter().start(Speck.factory(Speck.CHANGE), 0.2f, 10);
		GLog.p(Messages.get(ScrollOfTransmutation.class, "morph"));
	}
}
