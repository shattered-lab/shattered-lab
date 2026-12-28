/*
 * Shattered Lab, content pack "Re-ARranged: Archer".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * ArrowBag: the archer's quiver with a potion injector. A known potion injected into it makes the next
 * arrows that hit act as if the potion was thrown at the enemy (see ArrowPotions) and deal 10% more
 * damage. Potions of strength and mastery upgrade the bag instead, which adds arrows to every injection.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.archer;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfInvisibility;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLevitation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfMindVision;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfPurity;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.AquaBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.BlizzardBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.Brew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.CausticBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.InfernalBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.ShockingBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.UnstableBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.Elixir;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfDivineInspiration;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfDragonsBreath;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfEarthenArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfMagicalSight;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfMastery;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfShielding;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfShroudingFog;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfSnapFreeze;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfStamina;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfStormClouds;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.LinkedHashMap;

public class ArrowBag extends Item {

	{
		image = ArcherSheet.ARROW_BAG;
		levelKnown = true;
		unique = true;
		bones = false;

		defaultAction = AC_INJECT;
	}

	private static final String AC_INJECT = "INJECT";

	public Potion potion;
	public int uses;

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_INJECT);
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);

		if (action.equals(AC_INJECT)) {
			GameScene.selectItem(itemSelector);
		}
	}

	private static final String POTION = "potion";
	private static final String USES = "uses";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(POTION, potion);
		bundle.put(USES, uses);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		potion = (Potion) bundle.get(POTION);
		uses = bundle.getInt(USES);
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return potion != null ? ArrowPotions.glow(potion) : null;
	}

	//an arrow of the hero hit: the injected potion acts, and the damage grows by 10%
	public int proc(Hero hero, Char enemy, int damage) {
		float dmg = damage;
		if (potion != null) {
			ArrowPotions.proc(potion, hero, enemy, dmg);
			uses--;
			dmg *= 1.1f;
		}

		if (uses <= 0) {
			potion = null;
			updateQuickslot();
		}

		return Math.round(dmg);
	}

	//the text key of what each injectable potion does
	private static final LinkedHashMap<Class<? extends Potion>, String> EFFECTS = new LinkedHashMap<>();
	static {
		EFFECTS.put(PotionOfShielding.class, "shielding");
		EFFECTS.put(PotionOfMagicalSight.class, "magicalsight");
		EFFECTS.put(PotionOfSnapFreeze.class, "snapfreeze");
		EFFECTS.put(PotionOfDragonsBreath.class, "dragonsbreath");
		EFFECTS.put(PotionOfCorrosiveGas.class, "corrosivegas");
		EFFECTS.put(PotionOfStamina.class, "stamina");
		EFFECTS.put(PotionOfShroudingFog.class, "shroudingfog");
		EFFECTS.put(PotionOfStormClouds.class, "stormclouds");
		EFFECTS.put(PotionOfEarthenArmor.class, "earthenarmor");
		EFFECTS.put(PotionOfCleansing.class, "cleansing");
		EFFECTS.put(PotionOfDivineInspiration.class, "divineinspiration");
		EFFECTS.put(AquaBrew.class, "aqua");
		EFFECTS.put(BlizzardBrew.class, "blizzard");
		EFFECTS.put(CausticBrew.class, "caustic");
		EFFECTS.put(InfernalBrew.class, "infernal");
		EFFECTS.put(ShockingBrew.class, "shocking");
		EFFECTS.put(UnstableBrew.class, "unstable");
		EFFECTS.put(PotionOfHealing.class, "healing");
		EFFECTS.put(PotionOfMindVision.class, "mindvision");
		EFFECTS.put(PotionOfFrost.class, "frost");
		EFFECTS.put(PotionOfLiquidFlame.class, "liquidflame");
		EFFECTS.put(PotionOfToxicGas.class, "toxicgas");
		EFFECTS.put(PotionOfHaste.class, "haste");
		EFFECTS.put(PotionOfInvisibility.class, "invisibility");
		EFFECTS.put(PotionOfLevitation.class, "levitation");
		EFFECTS.put(PotionOfParalyticGas.class, "paralyticgas");
		EFFECTS.put(PotionOfPurity.class, "purity");
		EFFECTS.put(PotionOfExperience.class, "experience");
	}

	//whether the potion can be injected; exotic potions and brews only by a bowmaster
	public static boolean injectable(Potion p) {
		return EFFECTS.containsKey(p.getClass());
	}

	@Override
	public String desc() {
		String desc = super.desc();

		if (potion != null) {
			desc += "\n\n" + Messages.get(this, "potion_desc", potion.name(), uses);
			String key = EFFECTS.get(potion.getClass());
			if (key != null) {
				desc += "\n" + Messages.get(this, "desc_" + key);
			}
		}
		return desc;
	}

	//how much the game counts a potion for talents: experience and divine inspiration twice
	private static float factor(Potion p) {
		return p instanceof PotionOfExperience || p instanceof PotionOfDivineInspiration ? 2f : 1f;
	}

	protected WndBag.ItemSelector itemSelector = new WndBag.ItemSelector() {

		@Override
		public String textPrompt() {
			return Messages.get(ArrowBag.class, "select_title");
		}

		@Override
		public Class<? extends Bag> preferredBag() {
			return PotionBandolier.class;
		}

		@Override
		public boolean itemSelectable(Item item) {
			return item.isIdentified()
					&& item instanceof Potion
					&& !(item instanceof Elixir)
					&& (item instanceof PotionOfStrength || item instanceof PotionOfMastery || injectable((Potion) item))
					&& !((item instanceof ExoticPotion || item instanceof Brew)
						&& !(item instanceof PotionOfMastery)
						&& Dungeon.hero().subClass != HeroSubClass.BOWMASTER);
		}

		@Override
		public void onSelect(Item item) {
			if (item == null) return;

			item.detach(Dungeon.hero().belongings.backpack);
			if (item instanceof PotionOfStrength || item instanceof PotionOfMastery) {
				upgrade();
			} else {
				potion = (Potion) item;
				uses = Math.max(1, Math.round(factor((Potion) item)
						* (15 + 3 * (level() + Dungeon.hero().pointsInTalent(Talent.BOTTLE_EXPANSION)))));
			}

			Dungeon.hero().sprite.operate(Dungeon.hero().pos);
			Sample.INSTANCE.play(Assets.Sounds.DRINK);

			updateQuickslot();
		}
	};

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
		return -1;
	}

	@Override
	public String status() {
		return Integer.toString(uses);
	}
}
