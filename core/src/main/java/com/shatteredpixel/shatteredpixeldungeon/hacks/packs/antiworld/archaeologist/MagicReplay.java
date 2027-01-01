/*
 * Shattered Lab, content pack "Antiworld: archaeologist".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The fork's MagicReplayAPI and its replay adapters: applies the effect of a magic item at once, without
 * using an item up, without its animation or choice windows, and without taking time. A choice is random.
 * It knows nothing of the archaeologist: the tarot's Sun uses it too.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.archaeologist;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.coop.CoopRules;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.PotionOfMetamorphosis;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tarot.TarotCard;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClasses;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfDivineInspiration;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfDragonsBreath;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfMastery;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.InventoryScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfMetamorphosis;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfPassage;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfSirensSong;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.CurseInfusion;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.PhaseShift;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.InventoryStone;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.Runestone;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAugmentation;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfIntuition;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.CursedWand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

public final class MagicReplay {

	private MagicReplay(){}

	public interface Check {
		boolean fits(Item item);
	}

	//above 0 while an effect is replayed: the game's reading, casting and stone animations stand still (and
	//nothing is recorded). An effect is replayed in one go on one thread, so this is no state of a hero
	private static volatile int depth = 0;

	public static boolean running(){
		return depth > 0;
	}

	//Item.curUser and curItem are open to subclasses only
	private static final class Context extends Item {
		static void run(Hero hero, Item item, Runnable effect){
			Hero user = curUser;
			Item before = curItem;
			curUser = hero;
			curItem = item;
			depth++;
			try {
				effect.run();
			} finally {
				depth--;
				curUser = user;
				curItem = before;
			}
		}
	}

	private static boolean[] sight(Hero hero){
		boolean[] own = hero.fieldOfView;
		return own != null && own.length == Dungeon.level.length() ? own : Dungeon.level.heroFOV;
	}

	//half the time an enemy in sight, if there is one, otherwise a free cell in sight
	public static int target(Hero hero){
		Level level = Dungeon.level;
		boolean[] sight = sight(hero);
		ArrayList<Integer> enemies = new ArrayList<>();
		for (Mob mob : level.mobs.toArray(new Mob[0])){
			if (mob.isAlive() && mob.alignment == Char.Alignment.ENEMY && sight[mob.pos]) enemies.add(mob.pos);
		}
		if (!enemies.isEmpty() && Random.Int(2) == 0) return Random.element(enemies);
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell = 0; cell < level.length(); cell++){
			if (cell != hero.pos && sight[cell] && !level.solid[cell] && !level.pit[cell]) cells.add(cell);
		}
		return cells.isEmpty() ? hero.pos : Random.element(cells);
	}

	public static Item randomItem(Hero hero, Check check){
		ArrayList<Item> items = new ArrayList<>();
		for (Item i : hero.belongings) if (check.fits(i)) items.add(i);
		return items.isEmpty() ? null : Random.element(items);
	}

	//a scroll whose reading needs no window of its own pack: the game's scrolls and any that only pick an item
	public static boolean scrollSupported(Scroll scroll){
		return scroll instanceof InventoryScroll || ExoticScroll.exoToReg.containsKey(scroll.getClass())
				|| Arrays.asList(Generator.Category.SCROLL.classes).contains(scroll.getClass());
	}

	public static boolean supported(Item item){
		return item instanceof Scroll ? scrollSupported((Scroll) item)
				: item instanceof Potion || item instanceof Wand || item instanceof Runestone;
	}

	/** Replays a magic item without using it up; true when its effect takes the hero to another floor. */
	public static boolean replay(Hero hero, Item source, int cell){
		if (source == null || !supported(source) && !spellSupported(source) && !(source instanceof TarotCard)) return false;
		Item copy = (Item) Reflection.newInstance(source.getClass());
		if (copy == null) return false;
		copy.level(source.trueLevel());
		if (copy instanceof TarotCard) return ((TarotCard) copy).replay(hero, cell);
		if (copy instanceof Scroll) return scroll(hero, (Scroll) copy, cell);
		if (copy instanceof Potion) drink(hero, (Potion) copy, cell);
		else if (copy instanceof Runestone) stone(hero, (Runestone) copy, cell);
		else if (spellSupported(copy)) spell(hero, copy, cell);
		else if (source.cursed) return cursedWand(hero, copy, cell, null);
		else wand(hero, (Wand) copy, cell);
		return false;
	}

	public static boolean scroll(Hero hero, Scroll scroll, int cell){
		scroll.anonymize();
		boolean travel = scroll instanceof ScrollOfPassage && Dungeon.interfloorTeleportAllowed();
		Context.run(hero, scroll, () -> {
			if (scroll instanceof ScrollOfEnchantment){
				Item i = randomItem(hero, ScrollOfEnchantment::enchantable);
				if (i instanceof Weapon) ((Weapon) i).enchant();
				else if (i instanceof Armor) ((Armor) i).inscribe();
			} else if (scroll instanceof ScrollOfMetamorphosis){
				metamorph(hero);
			} else if (scroll instanceof ScrollOfSirensSong){
				((ScrollOfSirensSong) scroll).replayAt(cell);
			} else if (scroll instanceof InventoryScroll){
				InventoryScroll s = (InventoryScroll) scroll;
				Item i = randomItem(hero, s::replayUsable);
				if (i == null) return;
				if (s instanceof ScrollOfUpgrade) ((ScrollOfUpgrade) s).upgradeItem(i);
				else s.replaySelect(i);
			} else {
				scroll.doRead();
			}
		});
		return travel;
	}

	public static void drink(Hero hero, Potion potion, int cell){
		potion.anonymize();
		Context.run(hero, potion, () -> {
			if (potion instanceof PotionOfDivineInspiration) inspire(hero);
			else if (potion instanceof PotionOfDragonsBreath) breathe(hero, cell);
			else if (potion instanceof PotionOfMastery) master(hero);
			else if (potion instanceof PotionOfMetamorphosis) metamorph(hero);
			else potion.apply(hero);
		});
	}

	public static void shatter(Hero hero, Potion potion, int cell){
		potion.anonymize();
		Context.run(hero, potion, () -> potion.shatter(cell));
	}

	public static void wand(Hero hero, Wand wand, int cell){
		if (cell == hero.pos) return;
		Context.run(hero, wand, () -> {
			Ballistica bolt = new Ballistica(hero.pos, cell, wand.collisionProperties(cell));
			if (bolt.collisionPos == hero.pos) return;
			wand.replayPrepare(bolt);
			wand.onZap(bolt);
		});
	}

	//saved: the class of the effect that happened when the wand was used, null for a new random one
	public static boolean cursedWand(Hero hero, Item origin, int cell, Class<?> saved){
		boolean[] travel = {false};
		Context.run(hero, origin, () -> {
			Ballistica bolt = new Ballistica(hero.pos, cell, Ballistica.MAGIC_BOLT);
			CursedWand.CursedEffect effect = saved == null ? CursedWand.randomValidEffect(origin, hero, bolt, false)
					: (CursedWand.CursedEffect) Reflection.newInstance(saved);
			if (effect == null || !effect.valid(origin, hero, bolt, false)) return;
			travel[0] = effect instanceof CursedWand.InterFloorTeleport && Dungeon.depth > 1 && Dungeon.interfloorTeleportAllowed();
			effect.effect(origin, hero, bolt, false);
		});
		return travel[0];
	}

	public static void stone(Hero hero, Runestone stone, int cell){
		stone.anonymize();
		Context.run(hero, stone, () -> {
			if (!(stone instanceof InventoryStone)){
				stone.replayAt(cell);
				return;
			}
			InventoryStone s = (InventoryStone) stone;
			Item i = randomItem(hero, s::replayUsable);
			if (i == null) return;
			if (s instanceof StoneOfIntuition){
				i.identify();
			} else if (s instanceof StoneOfAugmentation){
				if (i instanceof Weapon) ((Weapon) i).augment = Random.element(Weapon.Augment.values());
				else if (i instanceof Armor) ((Armor) i).augment = Random.element(Armor.Augment.values());
				Item.updateQuickslot();
			} else {
				s.replaySelect(i);
			}
		});
	}

	//the spells the fork can replay
	public static boolean spellSupported(Item spell){
		return spell instanceof CurseInfusion || spell instanceof PhaseShift;
	}

	public static void spell(Hero hero, Item spell, int cell){
		Context.run(hero, spell, () -> {
			if (spell instanceof CurseInfusion){
				Item i = randomItem(hero, ((CurseInfusion) spell)::replayUsable);
				if (i != null) ((CurseInfusion) spell).replaySelect(i);
			} else if (spell instanceof PhaseShift){
				((PhaseShift) spell).replayAt(cell, hero);
			}
		});
	}

	//---------------- effects that ask the player something ----------------

	private static void inspire(Hero hero){
		PotionOfDivineInspiration.DivineInspirationTracker tracker = hero.buff(PotionOfDivineInspiration.DivineInspirationTracker.class);
		ArrayList<Integer> tiers = new ArrayList<>();
		for (int i = 1; i <= 3; i++) if (tracker == null || !tracker.isBoosted(i)) tiers.add(i);
		if (!tiers.isEmpty()) Buff.affect(hero, PotionOfDivineInspiration.DivineInspirationTracker.class).setBoosted(Random.element(tiers));
	}

	private static void breathe(Hero hero, int target){
		if (target == hero.pos) return;
		Level level = Dungeon.level;
		ConeAOE cone = new ConeAOE(new Ballistica(hero.pos, target, Ballistica.WONT_STOP), 6, 60,
				Ballistica.STOP_SOLID | Ballistica.STOP_TARGET | Ballistica.IGNORE_SOFT_SOLID);
		for (int cell : cone.cells){
			Char ch = Actor.findChar(cell);
			if (cell == hero.pos || CoopRules.spared(hero, ch)) continue;
			if (level.map[cell] == Terrain.DOOR){
				Level.set(cell, Terrain.OPEN_DOOR);
				GameScene.updateMap(cell);
			}
			if (!level.adjacent(hero.pos, cell) || level.flamable[cell]) GameScene.add(Blob.seed(cell, 5, Fire.class));
			if (ch != null){
				Buff.affect(ch, Burning.class).reignite(ch);
				Buff.prolong(ch, Cripple.class, 5f);
			}
		}
	}

	private static void master(Hero hero){
		Item i = randomItem(hero, item -> item instanceof Weapon && !(item instanceof SpiritBow) && !((Weapon) item).masteryPotionBonus
				|| item instanceof Armor && !((Armor) item).masteryPotionBonus);
		if (i instanceof Weapon) ((Weapon) i).masteryPotionBonus = true;
		else if (i instanceof Armor) ((Armor) i).masteryPotionBonus = true;
		Item.updateQuickslot();
	}

	//a talent of tier 1 or 2 becomes a random one of the same tier from the game's classes
	private static void metamorph(Hero hero){
		ArrayList<Integer> tiers = new ArrayList<>();
		for (int i = 0; i < 2; i++) if (!hero.talents.get(i).isEmpty()) tiers.add(i);
		if (tiers.isEmpty()) return;
		int index = Random.element(tiers);
		LinkedHashMap<Talent, Integer> tier = hero.talents.get(index);
		Talent old = Random.element(tier.keySet());
		ArrayList<Talent> options = new ArrayList<>();
		for (HeroClass cls : PackClasses.VANILLA){
			ArrayList<LinkedHashMap<Talent, Integer>> all = new ArrayList<>();
			Talent.initClassTalents(cls, all);
			for (Talent t : all.get(index).keySet()) if (!tier.containsKey(t)) options.add(t);
		}
		if (options.isEmpty()) return;
		Talent replacement = Random.element(options);
		int points = Math.min(hero.pointsInTalent(old), replacement.maxPoints());
		//the talent keeps its place, as with the scroll
		LinkedHashMap<Talent, Integer> changed = new LinkedHashMap<>();
		for (Map.Entry<Talent, Integer> e : tier.entrySet()){
			if (e.getKey() == old) changed.put(replacement, points);
			else changed.put(e.getKey(), e.getValue());
		}
		hero.talents.set(index, changed);
		Talent original = old;
		for (Map.Entry<Talent, Talent> e : hero.metamorphedTalents.entrySet()) if (e.getValue() == old) original = e.getKey();
		hero.metamorphedTalents.put(original, replacement);
		ScrollOfMetamorphosis.onMetamorph(old, replacement);
	}
}
