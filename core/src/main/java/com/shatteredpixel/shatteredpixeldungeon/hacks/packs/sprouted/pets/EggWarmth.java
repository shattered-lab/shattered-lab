/*
 * Shattered Lab, content pack "Sprouted: pets".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the egg counters the fork kept in Hero.act (moves) and in Heap.burn and Heap.freeze (burns, freezes).
 *
 * A hero buff with no icon, on while there is an egg in the pack or on the floor. Every turn the first egg
 * of each kind in the pack (an egg, an Easter egg, a shadow dragon egg) counts a move, unless the hero is
 * paralysed; every egg lying in fire counts a burn, and every egg that frost reaches counts a freeze (once
 * per cold spell: the fork's frost was one blast, 4.0.2's lingers for turns). The Library's display copies
 * are not counted. It goes away while the pack is off. The trap counters (lits,
 * poisons, summons) are counted by the egg itself when it lands on a trap (Egg.onThrow, Egg.doDrop).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedHooks;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;

public class EggWarmth extends Buff {

	{
		type = buffType.NEUTRAL;
		actPriority = BUFF_PRIO - 1;
	}

	//the kinds of egg, each warmed on its own (the fork's three getItem calls)
	@SuppressWarnings("unchecked")
	public static final Class<? extends Egg>[] KINDS = new Class[]{ Egg.class, EasterEgg.class, ShadowDragonEgg.class };

	//put the buff on the hero if there is an egg to watch
	public static void watch(){
		Hero hero = Dungeon.hero();
		if (hero == null || !hero.isAlive() || hero.buff(EggWarmth.class) != null) return;
		if (!SproutedHooks.on(SproutedPets.ID)) return;
		if (anyEgg(hero)) Buff.affect(hero, EggWarmth.class);
	}

	//the first egg of exactly this kind in the hero's belongings
	public static Egg first(Hero hero, Class<? extends Egg> kind){
		for (Item i : hero.belongings){
			if (i.getClass() == kind) return (Egg) i;
		}
		return null;
	}

	static boolean anyEgg(Hero hero){
		for (Item i : hero.belongings){
			if (i instanceof Egg) return true;
		}
		if (Dungeon.level == null) return false;
		for (Heap heap : Dungeon.level.heaps.valueList()){
			for (Item i : heap.items){
				if (i instanceof Egg && !onShelf(heap, i)) return true;
			}
		}
		return false;
	}

	//the Library's display copies are not eggs of the run
	static boolean onShelf(Heap heap, Item i){
		return Dungeon.level instanceof LibraryLevel && ((LibraryLevel) Dungeon.level).isShelfItem(heap.pos, i);
	}

	@Override
	public boolean act() {
		Hero hero = (Hero) target;
		if (!SproutedHooks.on(SproutedPets.ID)){
			detach();
			return true;
		}
		boolean any = false;

		for (Class<? extends Egg> kind : KINDS){
			Egg egg = first(hero, kind);
			if (egg == null) continue;
			any = true;
			if (hero.paralysed <= 0) egg.moves++;
		}
		if (!any){
			for (Item i : hero.belongings){
				if (i instanceof Egg) { any = true; break; }
			}
		}

		if (Dungeon.level != null){
			for (Heap heap : Dungeon.level.heaps.valueList()){
				if (heap.type != Heap.Type.HEAP) continue;
				boolean fire = Blob.volumeAt(heap.pos, Fire.class) > 0;
				boolean cold = Blob.volumeAt(heap.pos, Freezing.class) > 0;
				for (Item i : heap.items){
					if (!(i instanceof Egg) || onShelf(heap, i)) continue;
					any = true;
					Egg egg = (Egg) i;
					if (fire) egg.burns++;
					if (cold && !egg.chilled) egg.freezes++;
					egg.chilled = cold;
				}
			}
		}

		if (any) spend(TICK);
		else detach();
		return true;
	}
}
