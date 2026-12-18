/*
 * Shattered Lab, content pack "Sprouted: pets".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c.
 *
 * Eggs that hatch into one of 11 pets depending on what they went through, the steel bee of the steel
 * honeypot, the whistle (call the pet, and the pet window: feed, call, stay) and the towel.
 * Eggs lie among the regular items of any floor; with the "pack loot" rule Tengu also drops one once its
 * mastery badge is unlocked, and Goo in October (SproutedHooks). The Library has every item, and an egg
 * for each pet already kept warm.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class SproutedPets extends ContentPack {

	public static final String ID = "sprouted_pets";

	@Override
	public String id() {
		return ID;
	}

	@Override
	public Image icon() {
		return new ItemSprite(PetSheet.EGG);
	}

	//an egg already kept warm for this pet
	static LibraryCatalog.Maker warm(final Class<? extends PET> pet){
		return new LibraryCatalog.Maker() {
			@Override
			public Item make() {
				return new Egg().lab(pet);
			}
		};
	}

	//an Easter egg or a shadow dragon egg carried long enough
	static LibraryCatalog.Maker carried(final Class<? extends Egg> egg){
		return new LibraryCatalog.Maker() {
			@Override
			public Item make() {
				Egg e = com.watabou.utils.Reflection.newInstance(egg);
				if (e != null) e.moves = 10;
				return e;
			}
		};
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections() {
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add(new LibraryCatalog.Section("sec_pets")
				.rowOf(Egg.class, EasterEgg.class, ShadowDragonEgg.class)
				.rowOf(SteelHoneypot.class, Whistle.class, Towel.class));
		out.add(new LibraryCatalog.Section("sec_ready")
				.row(warm(Spider.class), warm(Scorpion.class), warm(Velocirooster.class), carried(EasterEgg.class))
				.row(warm(RedDragon.class), warm(GreenDragon.class), warm(VioletDragon.class), warm(BlueDragon.class),
						carried(ShadowDragonEgg.class))
				.row(warm(Fairy.class), warm(SugarplumFairy.class)));
		return out;
	}

	@Override
	public ArrayList<Loot> loot() {
		ArrayList<Loot> out = new ArrayList<>();
		//the fork's potion slot: weight 10 of 175, about one potion kind's share
		out.add(Loot.anywhere(Egg.class, 1f));
		return out;
	}

	@Override
	public ArrayList<Item> kit() {
		ArrayList<Item> k = new ArrayList<>();
		k.add(new Egg());
		k.add(new EasterEgg());
		k.add(new ShadowDragonEgg());
		k.add(new SteelHoneypot());
		k.add(new Whistle());
		k.add(new Towel());
		return k;
	}
}
