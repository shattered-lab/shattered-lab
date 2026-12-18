// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's Thoughtless modifier (tcpd/modifier/Thoughtless.kt): 20 consumables are destroyed when the hero leaves
// the floor, in the backpack and on the floor alike, and when they fall into a chasm. Taking the stairs asks first
// while such an item is in the backpack or in sight.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.thoughtless;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.Tc;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.util.TcLevels;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Stylus;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfMight;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfMastery;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfForesight;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfMysticalEnergy;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Alchemize;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.CurseInfusion;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.MagicalInfusion;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.ReclaimTrap;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Recycle;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAugmentation;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfClairvoyance;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfIntuition;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class Thoughtless {

	private Thoughtless(){}

	public static final List<Class<? extends Item>> AFFECTED_ITEMS = Collections.unmodifiableList(Arrays.asList(
			ScrollOfUpgrade.class,
			ScrollOfEnchantment.class,
			ScrollOfMagicMapping.class,
			ScrollOfRecharging.class,
			ScrollOfTransmutation.class,
			ScrollOfMysticalEnergy.class,
			ScrollOfForesight.class,
			Stylus.class,
			StoneOfAugmentation.class,
			StoneOfEnchantment.class,
			StoneOfIntuition.class,
			StoneOfClairvoyance.class,
			PotionOfStrength.class,
			PotionOfMastery.class,
			ElixirOfMight.class,
			MagicalInfusion.class,
			CurseInfusion.class,
			Alchemize.class,
			ReclaimTrap.class,
			Recycle.class
	));

	//set by the confirm window: the next stairs the hero takes need no question
	private static boolean confirmed = false;

	//the names of the items, one per line, for the rule's description
	public static String itemNames(){
		StringBuilder sb = new StringBuilder();
		for (Class<? extends Item> c : AFFECTED_ITEMS){
			if (sb.length() > 0) sb.append('\n');
			sb.append(Messages.titleCase(Reflection.newInstance(c).trueName()));
		}
		return sb.toString();
	}

	public static boolean affected(Item item){
		if (item == null) return false;
		for (Class<? extends Item> c : AFFECTED_ITEMS){
			if (c.isInstance(item)) return true;
		}
		return false;
	}

	//the backpack's affected items
	public static ArrayList<Item> inBackpack(Hero hero){
		ArrayList<Item> out = new ArrayList<>();
		for (Item i : hero.belongings) if (affected(i)) out.add(i);
		return out;
	}

	//the top items of the heaps the hero has seen (an item under another one is not asked about)
	public static ArrayList<Item> inSight(Level level){
		ArrayList<Item> out = new ArrayList<>();
		for (Heap heap : level.heaps.valueList()){
			if (heap.seen && affected(heap.peek())) out.add(heap.peek());
		}
		return out;
	}

	//Level.activateTransition: true to take the stairs now; false while the hero is asked first
	public static boolean confirm(Hero hero){
		if (confirmed){
			confirmed = false;
			return true;
		}

		ArrayList<Item> pack = inBackpack(hero);
		ArrayList<Item> heaps = inSight(Dungeon.level);
		if (pack.isEmpty() && heaps.isEmpty()){
			return true;
		}

		final int heroPos = hero.pos;
		final String text = Messages.get(Tc.class, pack.isEmpty() ? "thoughtless.ask_description_heaps"
						: heaps.isEmpty() ? "thoughtless.ask_description_inventory" : "thoughtless.ask_description_both",
				names(pack), names(heaps));
		Game.runOnRenderThread(() -> GameScene.show(new WndThoughtless(hero, heroPos, text)));
		return false;
	}

	//the window's yes: the hero goes on to the stairs it stands on
	static void confirmed(){
		confirmed = true;
	}

	//a run that ends or a new game never inherits the answer
	public static void reset(){
		confirmed = false;
	}

	private static String names(List<Item> items){
		StringBuilder sb = new StringBuilder();
		for (Item i : items){
			if (sb.length() > 0) sb.append(", ");
			sb.append('_').append(Messages.titleCase(i.title())).append('_');
		}
		return sb.toString();
	}

	//Level.beforeTransition: the affected items in the backpack and on the floor are gone
	public static void clear(Hero hero, Level level){
		boolean inventory = false;
		for (Item item : inBackpack(hero)){
			inventory = true;
			item.detachAll(hero.belongings.backpack);
		}

		final boolean[] heaps = {false};
		TcLevels.transformItems(level, i -> {
			if (affected(i)){
				heaps[0] = true;
				return null;
			}
			return i;
		});

		if (heaps[0] || inventory){
			BurstVisual b = Buff.affect(hero, BurstVisual.class);
			b.heaps = heaps[0];
			b.inventory = inventory;
		}
	}

	//Level.drop into a chasm: the item burns instead of falling. The heap stays empty, so the game's discard of it
	//still gives the callers a sprite (the fork removed the heap, and a drop over a chasm then had no sprite)
	public static boolean chasmDrop(Level level, Heap heap, Item item){
		if (!affected(item)) return false;
		if (Dungeon.level == level) Heap.burnFX(heap.pos);
		heap.items.clear();
		return true;
	}

	//tells what was destroyed once the hero is on the new floor
	public static class BurstVisual extends Buff {

		{
			actPriority = VFX_PRIO;
		}

		boolean heaps = false;
		boolean inventory = false;

		@Override
		public boolean attachTo(Char target){
			if (super.attachTo(target)){
				timeToNow();
				spend(-1f);
				return true;
			}
			return false;
		}

		@Override
		public boolean act(){
			if (heaps && !inventory){
				GLog.n(Messages.get(Tc.class, "thoughtless.destroyed_heaps"));
			} else if (inventory){
				GLog.n(Messages.get(Tc.class, "thoughtless.destroyed_inventory"));
				if (target.isAlive() && target.sprite != null){
					target.sprite.emitter().burst(ElmoParticle.FACTORY, 6);
					Sample.INSTANCE.play(Assets.Sounds.BURNING);
				}
			}
			detach();
			return true;
		}
	}
}
