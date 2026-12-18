/*
 * Shattered Lab, content pack "Summoning: items".
 * AlchemicalCatalyst: from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Potion: drunk or thrown it acts as a random potion of the game's regular set. A stand-alone potion: always known, fixed look, in no identification list.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.*;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.HashMap;

public class AlchemicalCatalyst extends Potion {

	{
		image = SummonSheet.POTION_CATALYST;
	}

	private static final HashMap<Class<? extends Potion>, Float> POTION_CHANCES = new HashMap<>();
	static {
		POTION_CHANCES.put(PotionOfHealing.class, 3f);
		POTION_CHANCES.put(PotionOfMindVision.class, 2f);
		POTION_CHANCES.put(PotionOfFrost.class, 2f);
		POTION_CHANCES.put(PotionOfLiquidFlame.class, 2f);
		POTION_CHANCES.put(PotionOfToxicGas.class, 2f);
		POTION_CHANCES.put(PotionOfHaste.class, 2f);
		POTION_CHANCES.put(PotionOfInvisibility.class, 2f);
		POTION_CHANCES.put(PotionOfLevitation.class, 2f);
		POTION_CHANCES.put(PotionOfParalyticGas.class, 2f);
		POTION_CHANCES.put(PotionOfPurity.class, 2f);
		POTION_CHANCES.put(PotionOfExperience.class, 1f);
	}

	@Override
	public void reset() {
		super.reset();
		image = SummonSheet.POTION_CATALYST;
	}

	@Override
	public boolean isKnown() {
		return true;
	}

	private static Potion roll() {
		Potion p = Reflection.newInstance(Random.chances(POTION_CHANCES));
		p.anonymize();
		return p;
	}

	@Override
	public void apply(Hero hero) {
		roll().apply(hero);
	}

	@Override
	public void shatter(int cell) {
		Potion p = roll();
		curItem = p;
		p.shatter(cell);
	}

	@Override
	public int value() {
		return 40 * quantity;
	}

	@Override
	public int energyVal() {
		return 8 * quantity;
	}
}
