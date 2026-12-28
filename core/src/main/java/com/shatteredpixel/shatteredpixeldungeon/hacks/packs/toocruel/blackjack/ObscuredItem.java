// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's ObscuredItem (tcpd/items/ObscuredItem.kt), the crystal box of Gamblecore: a shop item of which only the
// kind shows, at a price of two thirds to six fifths of its worth. "Unpack" gives the item.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.blackjack;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Spell;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class ObscuredItem extends Item {

	public static final String AC_UNPACK = "UNPACK";

	{
		image = ItemSpriteSheet.CRYSTAL_CHEST;
	}

	private Item item = new Gold();
	private int price = 0;

	public ObscuredItem(){
	}

	public ObscuredItem(Item item){
		this.item = item;
		this.price = item.value();
	}

	public Item item(){
		return item;
	}

	//a new price: two thirds to six fifths of the item's worth, at least 1
	public void rollPrice(){
		price = Math.max(1, (int) Random.NormalFloat(item.value() * 0.66f, item.value() * 1.2f));
	}

	@Override
	public boolean isUpgradable(){
		return false;
	}

	@Override
	public boolean isIdentified(){
		return true;
	}

	@Override
	public String name(){
		return Messages.get(this, "name", kind());
	}

	@Override
	public String desc(){
		return Messages.get(this, "desc", Messages.titleCase(kind()));
	}

	//what the box shows of its item
	public String kind(){
		String k;
		if (item instanceof MeleeWeapon) k = "item_melee";
		else if (item instanceof MissileWeapon) k = "item_missile";
		else if (item instanceof Armor) k = "item_armor";
		else if (item instanceof Bag) k = "item_bag";
		else if (item instanceof Food) k = "item_food";
		else if (item instanceof Ring) k = "item_ring";
		else if (item instanceof Artifact) k = "item_artifact";
		else if (item instanceof Wand) k = "item_wand";
		else if (item instanceof ExoticPotion) k = "item_exotic_potion";
		else if (item instanceof Potion) k = "item_potion";
		else if (item instanceof ExoticScroll) k = "item_exotic_scroll";
		else if (item instanceof Scroll) k = "item_scroll";
		else if (item instanceof Spell) k = "item_spell";
		else if (item instanceof Bomb) k = "item_bomb";
		else if (item instanceof Key) k = "item_key";
		else if (item instanceof Trinket) k = "item_trinket";
		//the fork tested the box itself here, so this never matched
		else if (BlackjackToken.isCurrency(item)) k = "item_currency";
		else k = "item_misc";
		return Messages.get(this, k, item.name());
	}

	@Override
	public ArrayList<String> actions(Hero hero){
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_UNPACK);
		return actions;
	}

	@Override
	public void execute(Hero hero, String action){
		if (action.equals(AC_UNPACK)){
			if (hero.belongings.backpack.contains(this)){
				GLog.i(Messages.get(this, "unpacked", Messages.titleCase(item.name())));
				detach(hero.belongings.backpack);
				if (!item.doPickUp(Dungeon.hero())){
					Dungeon.level.drop(item, hero.pos).sprite.drop();
				}
			}
			return;
		}
		super.execute(hero, action);
	}

	@Override
	public int value(){
		return price;
	}

	private static final String ITEM = "item";
	private static final String PRICE = "price";

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(ITEM, item);
		bundle.put(PRICE, price);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		Item i = (Item) bundle.get(ITEM);
		if (i != null) item = i;
		price = bundle.getInt(PRICE);
	}
}
