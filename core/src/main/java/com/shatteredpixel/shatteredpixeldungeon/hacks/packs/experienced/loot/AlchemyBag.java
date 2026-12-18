/*
 * Shattered Lab, content pack "Experienced: treasure & curiosities".
 * AlchemyBag: from Experienced Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Opens into 1-3 of a random alchemy consumable: brew, elixir, spell or bomb.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.*;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.*;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AlchemyBag extends TreasureBag {

	{
		image = LootSheet.ALCHEMY_BAG;
	}

	private static final List<Class<? extends Item>> POSSIBLE = Arrays.asList(
			BlizzardBrew.class, InfernalBrew.class, ShockingBrew.class, AquaBrew.class,
			ElixirOfDragonsBlood.class, ElixirOfHoneyedHealing.class, ElixirOfIcyTouch.class,
			ElixirOfToxicEssence.class, ElixirOfFeatherFall.class,
			Alchemize.class, BeaconOfReturning.class, CurseInfusion.class, PhaseShift.class,
			Recycle.class, SummonElemental.class, TelekineticGrab.class, WildEnergy.class,
			Vampirism.class, IdentificationBomb.class,
			Firebomb.class, FlashBangBomb.class, FrostBomb.class, HolyBomb.class, Noisemaker.class,
			RegrowthBomb.class, ShockBomb.class, WoollyBomb.class, ArcaneBomb.class, ShrapnelBomb.class);

	@Override
	protected ArrayList<Item> items() {
		ArrayList<Item> items = new ArrayList<>();
		items.add(Reflection.newInstance(Random.element(POSSIBLE)).quantity(Random.Int(1, 4)));
		return items;
	}

	@Override
	public int value() {
		return 55 * quantity;
	}
}
