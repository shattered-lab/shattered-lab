/*
 * Shattered Lab, content pack "Warped: wands, rings, artifacts & bombs".
 * MagicQuiver: from Warped Pixel Dungeon (GabriWar, GPLv3), its ArrowBag, which grew out of the quiver of
 * Re-ARranged Pixel Dungeon (Hoto-Mocha). An artifact that holds up to four potions, seeds or holy waters and
 * puts one of them on every ranged hit of its wearer: arrows, bullets, thrown weapons and wands.
 * Differences from the fork:
 * - what most potions do is the code the archer's arrow bag already has (ArrowPotions); haste, dragon's breath
 *   and magical sight follow this fork;
 * - elixir of might and the other potions of permanent strength feed the quiver, as the potion of strength does
 *   (in the fork every infused hit gave a point of strength for good);
 * - it is found as an artifact, not sold in shops.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.arcana;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Foresight;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSight;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.archer.ArrowPotions;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.missiles.HolyWater;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.PotionOfMight;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfMight;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfDragonsBreath;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfMagicalSight;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfMastery;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.DamageWand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Blindweed;
import com.shatteredpixel.shatteredpixeldungeon.plants.Earthroot;
import com.shatteredpixel.shatteredpixeldungeon.plants.Fadeleaf;
import com.shatteredpixel.shatteredpixeldungeon.plants.Firebloom;
import com.shatteredpixel.shatteredpixeldungeon.plants.Icecap;
import com.shatteredpixel.shatteredpixeldungeon.plants.Mageroyal;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.plants.Rotberry;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sorrowmoss;
import com.shatteredpixel.shatteredpixeldungeon.plants.Starflower;
import com.shatteredpixel.shatteredpixeldungeon.plants.Stormvine;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sungrass;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

public class MagicQuiver extends Artifact {

	{
		image = ArcanaSheet.MAGIC_QUIVER;
		levelKnown = true;
		unique = true;
		bones = false;
		levelCap = 10;
		defaultAction = AC_INJECT;
	}

	private static final String AC_INJECT = "INJECT", AC_EFFECTS = "EFFECTS", AC_MODE = "MODE";
	public static final int MAX_EFFECTS = 4;

	private ArrayList<Effect> effects = new ArrayList<>();
	private boolean randomMode;
	private int cycleIndex;
	private transient boolean processingInfusion;

	//one stored ingredient and how many hits it is good for
	public static class Effect implements Bundlable {
		public Item ingredient;
		public int charges;

		public Effect() {}

		Effect(Item ingredient, int charges) {
			this.ingredient = ingredient;
			this.charges = charges;
		}

		public String name() {
			return Messages.get(ingredient.getClass(), "name");
		}

		public String description() {
			String key = "holy_effect";
			if (ingredient instanceof Potion) {
				key = bespoke((Potion) ingredient) ? "i_" + ingredient.getClass().getSimpleName().toLowerCase(java.util.Locale.ENGLISH)
						: bursts((Potion) ingredient) ? "i_shatter" : "i_drink";
			} else if (ingredient instanceof Plant.Seed) {
				Class<?> plant = ingredient.getClass().getEnclosingClass();
				key = PLANTS.contains(plant) ? "s_" + plant.getSimpleName().toLowerCase(java.util.Locale.ENGLISH) : "s_plant";
			}
			return Messages.get(MagicQuiver.class, key);
		}

		public int color() {
			if (ingredient instanceof Potion) {
				ItemSprite.Glowing glow = ArrowPotions.glow((Potion) ingredient);
				return glow == null ? 0xB77CFF : glow.color;
			}
			if (ingredient instanceof Plant.Seed) return seedColor(ingredient.getClass().getEnclosingClass());
			return 0xFFF2AD;
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			bundle.put("ingredient", ingredient);
			bundle.put("charges", charges);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			ingredient = (Item) bundle.get("ingredient");
			charges = bundle.getInt("charges");
		}
	}

	private static final HashSet<Class<?>> PLANTS = new HashSet<>(java.util.Arrays.<Class<?>>asList(
			Blindweed.class, Earthroot.class, Fadeleaf.class, Firebloom.class, Icecap.class, Mageroyal.class,
			Rotberry.class, Sorrowmoss.class, Starflower.class, Stormvine.class, Sungrass.class, Swiftthistle.class));

	private static int seedColor(Class<?> plant) {
		if (plant == Blindweed.class) return 0xFFFFFF;
		if (plant == Earthroot.class) return 0x5C1C00;
		if (plant == Fadeleaf.class) return 0xBABABA;
		if (plant == Firebloom.class) return 0xFF0000;
		if (plant == Icecap.class) return 0x76F5FF;
		if (plant == Rotberry.class) return 0xC71B1B;
		if (plant == Sorrowmoss.class) return 0xA15BC1;
		if (plant == Starflower.class) return 0xF0FF00;
		if (plant == Stormvine.class) return 0x4681D2;
		if (plant == Sungrass.class) return 0x0CD20F;
		if (plant == Swiftthistle.class) return 0x1C221C;
		return 0xFFF2AD;
	}

	public List<Effect> effects() {
		return Collections.unmodifiableList(effects);
	}

	public int usesPerInfusion() {
		return 15 + 3 * level();
	}

	public boolean infused() {
		return !effects.isEmpty();
	}

	public boolean randomMode() {
		return randomMode;
	}

	public void randomMode(boolean enabled) {
		randomMode = enabled;
		updateQuickslot();
	}

	public int conservationChance() {
		return Math.max(0, Math.min(100, level() * 10));
	}

	private static boolean isIngredient(Item item) {
		return item instanceof Potion || item instanceof Plant.Seed || item instanceof HolyWater;
	}

	//drunk up by the quiver itself, a level each
	private static boolean feeds(Item item) {
		return item instanceof PotionOfStrength || item instanceof PotionOfMastery
				|| item instanceof ElixirOfMight || item instanceof PotionOfMight;
	}

	private Effect matching(Item ingredient) {
		for (Effect effect : effects) if (effect.ingredient.getClass() == ingredient.getClass()) return effect;
		return null;
	}

	public boolean canInfuse(Item item) {
		if (!isIngredient(item)) return false;
		if (feeds(item)) return level() < levelCap;
		return matching(item) != null || effects.size() < MAX_EFFECTS;
	}

	//takes one already detached ingredient; a refill of a stored one keeps its slot
	public boolean addEffect(Item item) {
		if (!canInfuse(item)) return false;
		if (feeds(item)) {
			upgrade();
			return true;
		}
		//potion doses are fixed; the quiver's level saves charges instead
		int charges = item instanceof Potion ? (item instanceof ExoticPotion ? 5 : 15) : usesPerInfusion();
		Effect match = matching(item);
		if (match != null) match.charges = (int) Math.min(Integer.MAX_VALUE, (long) match.charges + charges);
		else effects.add(new Effect(item, charges));
		updateQuickslot();
		return true;
	}

	public void removeEffect(int index) {
		if (index < 0 || index >= effects.size()) return;
		effects.remove(index);
		if (index < cycleIndex) cycleIndex--;
		if (cycleIndex >= effects.size()) cycleIndex = 0;
		updateQuickslot();
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_INJECT);
		actions.add(AC_EFFECTS);
		actions.add(AC_MODE);
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (action.equals(AC_INJECT)) {
			GameScene.selectItem(itemSelector);
		} else if (action.equals(AC_EFFECTS)) {
			manageEffects();
		} else if (action.equals(AC_MODE)) {
			GameScene.show(new WndOptions(new ItemSprite(this), name(),
					Messages.get(this, "mode_desc"), Messages.get(this, "cycle"), Messages.get(this, "random")) {
				@Override
				protected void onSelect(int index) {
					if (index == 0 || index == 1) randomMode(index == 1);
				}
			});
		}
	}

	private void manageEffects() {
		if (effects.isEmpty()) {
			GameScene.show(new WndTitledMessage(new ItemSprite(this), name(), Messages.get(this, "empty")));
			return;
		}
		final ArrayList<Effect> snapshot = new ArrayList<>(effects);
		String[] labels = new String[snapshot.size()];
		for (int i = 0; i < labels.length; i++) labels[i] = snapshot.get(i).name() + " (" + snapshot.get(i).charges + ")";
		GameScene.show(new WndOptions(new ItemSprite(this), name(), Messages.get(this, "manage_desc"), labels) {
			@Override
			protected boolean hasInfo(int index) {
				return index >= 0 && index < snapshot.size();
			}

			@Override
			protected void onInfo(int index) {
				Effect effect = snapshot.get(index);
				GameScene.show(new WndTitledMessage(new ItemSprite(effect.ingredient), effect.name(), effect.description()));
			}

			@Override
			protected void onSelect(int index) {
				if (index < 0 || index >= snapshot.size()) return;
				Effect effect = snapshot.get(index);
				GameScene.show(new WndOptions(new ItemSprite(effect.ingredient), effect.name(),
						Messages.get(MagicQuiver.class, "remove_desc", effect.charges),
						Messages.get(MagicQuiver.class, "remove"), Messages.get(MagicQuiver.class, "cancel")) {
					@Override
					protected void onSelect(int choice) {
						if (choice == 0) removeEffect(effects.indexOf(effect));
					}
				});
			}
		});
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("effects", effects);
		bundle.put("random_mode", randomMode);
		bundle.put("cycle_index", cycleIndex);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		effects = new ArrayList<>();
		for (Bundlable saved : bundle.getCollection("effects")) {
			if (!(saved instanceof Effect)) continue;
			Effect effect = (Effect) saved;
			if (isIngredient(effect.ingredient) && effect.charges > 0 && effects.size() < MAX_EFFECTS) effects.add(effect);
		}
		randomMode = bundle.getBoolean("random_mode");
		cycleIndex = effects.isEmpty() ? 0 : Math.floorMod(bundle.getInt("cycle_index"), effects.size());
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return infused() ? new ItemSprite.Glowing(effects.get(Math.min(cycleIndex, effects.size() - 1)).color(), .8f) : null;
	}

	// ---------------------------------------------------------------- the hits

	private static MagicQuiver worn(Char ch) {
		if (!(ch instanceof Hero)) return null;
		Hero h = (Hero) ch;
		if (h.belongings.artifact() instanceof MagicQuiver) return (MagicQuiver) h.belongings.artifact();
		if (h.belongings.misc() instanceof MagicQuiver) return (MagicQuiver) h.belongings.misc();
		return null;
	}

	//MissileWeapon.proc and the spirit bow's arrows: what is thrown or shot carries the infusion
	public static int hit(Char attacker, Char defender, int damage) {
		MagicQuiver quiver = worn(attacker);
		return quiver == null ? damage : quiver.proc((Hero) attacker, defender, damage);
	}

	//Wand.wandProc: once for every enemy a cast hits
	private transient Wand lastWand;
	private transient float lastCast;
	private transient HashSet<Integer> struck;

	public static void wandHit(Wand wand, Char target) {
		if (target == null || target.alignment != Char.Alignment.ENEMY || !Party.inRun()) return;
		Hero caster = Party.acting();
		MagicQuiver quiver = worn(caster);
		if (quiver == null || !quiver.infused()) return;
		if (quiver.struck == null || quiver.lastWand != wand || quiver.lastCast != Actor.now()) {
			quiver.struck = new HashSet<>();
			quiver.lastWand = wand;
			quiver.lastCast = Actor.now();
		}
		if (!quiver.struck.add(target.id())) return;
		int base = wand instanceof DamageWand ? (((DamageWand) wand).min() + ((DamageWand) wand).max()) / 2
				: Math.max(1, 3 + 2 * wand.buffedLvl());
		int infused = quiver.proc(caster, target, base);
		if (infused > base && target.isAlive()) target.damage(infused - base, quiver);
	}

	public int proc(Hero hero, Char enemy, int damage) {
		if (processingInfusion || enemy == null || !infused() || cursed || !isEquipped(hero)) return damage;
		processingInfusion = true;
		int index = randomMode ? Random.Int(effects.size()) : cycleIndex;
		Effect effect = effects.get(index);
		try {
			if (Random.Int(100) >= conservationChance()) effect.charges--;
			if (Dungeon.level.heroFOV[enemy.pos] && enemy.sprite != null) {
				enemy.sprite.burst(0xFF000000 | effect.color(), 12);
			}
			Item ingredient = effect.ingredient;
			if (ingredient instanceof Potion) potion((Potion) ingredient, hero, enemy, damage);
			else if (ingredient instanceof Plant.Seed) seed((Plant.Seed) ingredient, hero, enemy, damage);
			else HolyWater.bless(hero, enemy, damage);
			float multiplier = 1.1f + .02f * level();
			if (level() < levelCap && ++exp >= 10 + 5 * level()) {
				exp = 0;
				upgrade();
				GLog.p(Messages.get(this, "levelup"));
			}
			return Math.round(damage * multiplier);
		} finally {
			if (effect.charges <= 0) {
				effects.remove(index);
				cycleIndex = effects.isEmpty() ? 0 : index % effects.size();
			} else {
				cycleIndex = (index + 1) % effects.size();
			}
			processingInfusion = false;
			updateQuickslot();
		}
	}

	//a potion with a coating of its own
	private static boolean bespoke(Potion p) {
		return ArrowPotions.glow(p) != null;
	}

	//whether a potion breaks where it lands; the others are for whoever drinks them
	private static boolean bursts(Potion p) {
		try {
			return p.getClass().getMethod("shatter", int.class).getDeclaringClass() != Potion.class;
		} catch (NoSuchMethodException e) {
			return false;
		}
	}

	private static void potion(Potion p, Hero hero, Char enemy, int damage) {
		if (p instanceof PotionOfMagicalSight) {
			Buff.prolong(hero, Foresight.class, 20f);
		} else if (p instanceof PotionOfDragonsBreath) {
			for (int offset : PathFinder.NEIGHBOURS9) {
				int cell = enemy.pos + offset;
				if (!Dungeon.level.insideMap(cell) || Dungeon.level.solid[cell]) continue;
				GameScene.add(Blob.seed(cell, 3, Fire.class));
				CellEmitter.get(cell).burst(FlameParticle.FACTORY, 8);
				Char ch = Actor.findChar(cell);
				if (ch != null && ch.alignment == Char.Alignment.ENEMY && !ch.isImmune(Fire.class)) {
					ch.damage(Math.max(1, Math.round(damage * 0.35f)), Fire.class);
					if (ch.isAlive()) Buff.affect(ch, Burning.class).reignite(ch);
				}
			}
			SpatialSound.play(Assets.Sounds.BURNING, enemy);
		} else if (bespoke(p)) {
			if (p instanceof PotionOfHaste) Buff.prolong(hero, Haste.class, 3f);
			ArrowPotions.proc(p, hero, enemy, damage);
		} else if (bursts(p)) {
			//the others release a full dose: at the impact, or into the wearer
			p.shatter(enemy.pos);
		} else {
			p.apply(hero);
		}
	}

	private void seed(Plant.Seed seed, Hero hero, Char enemy, int damage) {
		Class<?> type = seed.getClass().getEnclosingClass();
		if (type == null || !Plant.class.isAssignableFrom(type) || enemy.isImmune(type)) return;
		if (type == Earthroot.class) {
			Barkskin.conditionallyAppend(hero, 2, 4);
		} else if (type == Mageroyal.class) {
			Buff.affect(hero, MagicalSight.class, 4f);
		} else if (type == Rotberry.class || type == Starflower.class) {
			enemy.damage(damage, this);
		} else if (type == Sungrass.class) {
			Buff.affect(enemy, Sprouting.class).renew();
		} else if (type == Swiftthistle.class) {
			Buff.prolong(enemy, Stunned.class, Stunned.DURATION);
		} else if (type == Fadeleaf.class && Dungeon.bossLevel()) {
			return;
		} else {
			//what stepping on the plant does
			Plant plant = (Plant) Reflection.newInstance(type);
			if (plant == null) return;
			plant.pos = enemy.pos;
			plant.activate(enemy);
		}
	}

	@Override
	public String desc() {
		String desc = super.desc() + "\n\n" + Messages.get(this, "settings", effects.size(), MAX_EFFECTS,
				Messages.get(this, randomMode ? "random" : "cycle"), conservationChance());
		for (int i = 0; i < effects.size(); i++) {
			Effect effect = effects.get(i);
			desc += "\n\n" + (i + 1) + ". " + effect.name() + " (" + effect.charges + ")";
			if (!randomMode && i == cycleIndex) desc += " " + Messages.get(this, "next");
			desc += "\n" + effect.description();
		}
		return desc;
	}

	private final WndBag.ItemSelector itemSelector = new WndBag.ItemSelector() {
		@Override
		public String textPrompt() {
			return Messages.get(MagicQuiver.class, "select_title");
		}

		@Override
		public Class<? extends Bag> preferredBag() {
			return PotionBandolier.class;
		}

		@Override
		public boolean itemSelectable(Item item) {
			return canInfuse(item);
		}

		@Override
		public void onSelect(Item item) {
			Hero hero = Dungeon.hero();
			if (item == null || !canInfuse(item) || !hero.belongings.contains(MagicQuiver.this)) return;
			item = item.detach(hero.belongings.backpack);
			if (item == null) return;
			addEffect(item);
			hero.sprite.operate(hero.pos);
			SpatialSound.play(Assets.Sounds.DRINK, hero);
			updateQuickslot();
		}
	};

	@Override
	protected ArtifactBuff passiveBuff() {
		return new Worn();
	}

	public class Worn extends ArtifactBuff {
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public int value() {
		return 50;
	}

	@Override
	public String status() {
		long charges = 0;
		for (Effect effect : effects) charges += effect.charges;
		return Long.toString(charges);
	}
}
