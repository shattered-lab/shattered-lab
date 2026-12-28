/*
 * Shattered Lab, content pack "Re-ARranged: trinkets, spells & katanas".
 * Necklace: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * Trinket: a ring is set into it for good and works while the necklace is carried, at the necklace's
 * level. The fork kept the ring's buff in static fields and in new Hero fields; here a small buff on the
 * hero (Link) holds it, so no vanilla file changes.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.trinkets;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.ExtrasSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class Necklace extends Trinket {

	public static final String AC_INSERT = "INSERT";

	{
		image = ExtrasSheet.NECKLACE;
	}

	private Ring ring;
	private static final String RING = "ring";

	@Override
	protected int upgradeEnergyCost() {
		return 15+8*level();
	}

	@Override
	public String desc() {
		return Messages.get(this, ring != null ? "desc_ring" : "desc");
	}

	@Override
	public String statsDesc() {
		if (ring == null) {
			return Messages.get(this, "stats_desc");
		}
		buffedRing();
		return Messages.get(this, isIdentified() ? "stats_desc_ring" : "typical_stats_desc_ring",
				buffedLvl(), ring.trueName(), ringStats(ring));
	}

	//a ring's description of its effect; the method is protected in some rings, so it is called by reflection
	private static String ringStats( Ring r ){
		try {
			java.lang.reflect.Method m = Ring.class.getDeclaredMethod("statsInfo");
			m.setAccessible(true);
			Object s = m.invoke(r);
			return s == null ? "" : s.toString();
		} catch (Exception e) {
			return "";
		}
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_INSERT);
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (action.equals(AC_INSERT)) {
			if (ring != null) {
				com.shatteredpixel.shatteredpixeldungeon.utils.GLog.w(Messages.get(this, "full"));
			} else {
				GameScene.selectItem(itemSelector);
			}
		}
	}

	//the set ring takes the necklace's level
	private Ring buffedRing() {
		if (ring != null && ring.level() != buffedLvl()) ring.level(buffedLvl());
		return ring;
	}

	private void showRing() {
		image = ring == null ? ExtrasSheet.NECKLACE : ExtrasSheet.NECKLACE_GEMS[Math.max(0, Math.min(11, ring.image() - ItemSpriteSheet.RING_GARNET))];
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		if (ring != null) bundle.put(RING, ring);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		ring = bundle.contains(RING) ? (Ring) bundle.get(RING) : null;
		showRing();
	}

	@Override
	public boolean collect(Bag container) {
		if (super.collect(container)) {
			Hero owner = container.owner instanceof Hero ? (Hero) container.owner : null;
			if (ring != null && owner != null && owner.belongings != null && container == owner.belongings.backpack) {
				Buff.affect(owner, Link.class).relink();
			}
			return true;
		}
		return false;
	}

	@Override
	protected void onDetach() {
		super.onDetach();
		Link link = Dungeon.hero() == null ? null : Dungeon.hero().buff(Link.class);
		if (link != null) link.unlink();
	}

	protected WndBag.ItemSelector itemSelector = new WndBag.ItemSelector() {

		@Override
		public String textPrompt() {
			return Messages.get(Necklace.class, "inv_title");
		}

		@Override
		public Class<? extends Bag> preferredBag() {
			return com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag.class;
		}

		@Override
		public boolean itemSelectable(Item item) {
			return item instanceof Ring && item.isIdentified() && !item.cursed && !item.isEquipped(Dungeon.hero());
		}

		@Override
		public void onSelect( Item item ) {
			if (item != null) {
				GameScene.show(new WndInsert(Necklace.this, (Ring) item));
			}
		}
	};

	public static class WndInsert extends WndOptions {

		private final Necklace necklace;
		private final Ring ring;

		public WndInsert(Necklace necklace, Ring ring){
			super(new ItemSprite(necklace),
					Messages.titleCase(necklace.name()),
					Messages.get(Necklace.class, "insert_desc", ring.trueName()),
					Messages.get(Necklace.class, "insert_ok"),
					Messages.get(Necklace.class, "insert_cancel"));
			this.necklace = necklace;
			this.ring = ring;
		}

		@Override
		protected void onSelect(int index) {
			if (index == 0 && necklace.ring == null) {
				Hero hero = Dungeon.hero();
				ring.detach(hero.belongings.backpack);
				necklace.ring = ring;
				necklace.buffedRing();
				necklace.showRing();
				Buff.affect(hero, Link.class).relink();
				updateQuickslot();
				Sample.INSTANCE.play(Assets.Sounds.EVOKE);
				hero.spendAndNext(Actor.TICK);
				hero.sprite.operate(hero.pos);
			}
			hide();
		}
	}

	//keeps the set ring's buff on the hero while a necklace holding a ring is in the backpack; it is saved
	//with the hero and renews the ring buff after loading
	public static class Link extends Buff {

		{
			revivePersists = true;
		}

		private Ring.RingBuff ringBuff;
		private Ring linked;
		private int linkedLevel = -1;

		public void relink() {
			unlink();
			Necklace n = target instanceof Hero ? ((Hero) target).belongings.getItem(Necklace.class) : null;
			if (n == null || n.ring == null) return;
			n.buffedRing();
			ArrayList<Ring.RingBuff> before = new ArrayList<>(target.buffs(Ring.RingBuff.class));
			n.ring.activate(target);
			for (Ring.RingBuff b : target.buffs(Ring.RingBuff.class)) {
				if (!before.contains(b)) ringBuff = b;
			}
			linked = n.ring;
			linkedLevel = n.ring.level();
			((Hero) target).updateHT(false);
		}

		public void unlink() {
			if (ringBuff != null) {
				ringBuff.detach();
				ringBuff = null;
				linked = null;
				if (target instanceof Hero) ((Hero) target).updateHT(false);
			}
		}

		@Override
		public boolean act() {
			Necklace n = target instanceof Hero ? ((Hero) target).belongings.getItem(Necklace.class) : null;
			if (n == null || n.ring == null) {
				unlink();
				detach();
				return true;
			}
			n.buffedRing();
			if (ringBuff == null || ringBuff.target != target || linked != n.ring || linkedLevel != n.ring.level()) {
				relink();
			}
			spend(TICK);
			return true;
		}

		@Override
		public void detach() {
			unlink();
			super.detach();
		}
	}
}
