/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * SPD Koop
 * Copyright (C) 2026 ceddie
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */
package com.shatteredpixel.shatteredpixeldungeon.coop;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Waterskin;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

/**
 * Item handling between the heroes of a coop party.
 */
public class CoopItems {

	//the partners an item can be handed to right now
	public static ArrayList<Hero> givingTargets( Hero hero ){
		ArrayList<Hero> result = new ArrayList<>();
		if (!Party.isCoop() || hero == null || Dungeon.level == null) return result;
		for (Hero h : Party.heroes){
			if (h != hero && h.isAlive() && Dungeon.level.adjacent(hero.pos, h.pos)) result.add(h);
		}
		return result;
	}

	/** Does something with the partner beside the hero, the player chooses if there are several. */
	public static void withTarget( Hero hero, Item item, Party.HeroAction action ){
		final ArrayList<Hero> targets = givingTargets(hero);
		if (targets.size() < 2){
			action.accept(targets.isEmpty() ? null : targets.get(0));
			return;
		}
		String[] names = new String[targets.size()];
		for (int i = 0; i < names.length; i++) names[i] = CoopUI.name(targets.get(i));
		GameScene.show(new WndOptions(new ItemSprite(item), Messages.titleCase(item.name()), Messages.get(CoopItems.class, "whom"), names){
			@Override
			protected void onSelect( int index ) {
				action.accept(targets.get(index));
			}
		});
	}

	//items can be handed over if a partner stands next to the hero, equipped items must be unequipped first (E32, E41)
	public static boolean canGive( Hero hero, Item item ){
		return !givingTargets(hero).isEmpty()
				//of the waterskin only the dew can be handed over (giveDew)
				&& !(item instanceof Waterskin)
				&& hero.belongings.backpack.contains(item)
				&& !item.isEquipped(hero);
	}

	//how many dew drops the hero can pour into a partner's waterskin right now
	public static int dewToGive( Hero hero, Waterskin skin ){
		int most = 0;
		for (Hero h : givingTargets(hero)) most = Math.max(most, dewToGive(hero, h, skin));
		return most;
	}

	public static int dewToGive( Hero hero, Hero partner, Waterskin skin ){
		if (partner == null || !hero.belongings.backpack.contains(skin)) return 0;
		Waterskin other = partner.belongings.getItem(Waterskin.class);
		return other == null ? 0 : Math.min(skin.volume(), other.space());
	}

	public static void giveDew( Hero hero, Hero partner, Waterskin skin, int amount ){
		amount = Math.min(amount, dewToGive(hero, partner, skin));
		if (!givingTargets(hero).contains(partner) || amount <= 0){
			GLog.w( Messages.get(CoopItems.class, "no_partner") );
			return;
		}
		skin.addDew( -amount );
		partner.belongings.getItem(Waterskin.class).addDew( amount );
		GLog.i( CoopUI.twoSides( Messages.get(CoopItems.class, "dew_given", amount, CoopUI.logName(partner)),
				Messages.get(CoopItems.class, "dew_given_seen", amount, CoopUI.logName(partner), CoopUI.logName(hero)) ) );
		Sample.INSTANCE.play( Assets.Sounds.DEWDROP );
		if (hero.sprite != null) hero.sprite.turnTo( hero.pos, partner.pos );
		hero.spendAndNext( BalanceParam.GIVE_TIME.get() );
	}

	public static void give( Hero hero, Hero partner, Item item ){
		give( hero, partner, item, item.quantity() );
	}

	//only a part of a stack if amount is smaller than its quantity
	public static void give( Hero hero, Hero partner, Item item, int amount ){
		if (!givingTargets(hero).contains(partner) || !canGive(hero, item)){
			GLog.w( Messages.get(CoopItems.class, "no_partner") );
			return;
		}

		Item given = amount < item.quantity() ? item.split( amount ) : null;
		if (given == null) given = item.detachAll( hero.belongings.backpack );
		if (given.collect( partner.belongings.backpack )){
			GLog.i( CoopUI.twoSides( Messages.get(CoopItems.class, "given", given.title(), CoopUI.logName(partner)),
					Messages.get(CoopItems.class, "given_seen", given.title(), CoopUI.logName(partner), CoopUI.logName(hero)) ) );
			Sample.INSTANCE.play( Assets.Sounds.ITEM );
			if (hero.sprite != null) hero.sprite.turnTo( hero.pos, partner.pos );
			hero.spendAndNext( BalanceParam.GIVE_TIME.get() );
		} else {
			//the partner's backpack is full, the item goes back
			given.collect( hero.belongings.backpack );
			GLog.w( Messages.get(CoopItems.class, "full", CoopUI.logName(partner)) );
		}
		Item.updateQuickslot();
	}
}
