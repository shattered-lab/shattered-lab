/*
 * Shattered Lab, content pack "Summoning: Abyss".
 * AbyssBranch: branch 10 (endless post-game floors starting at depth 27), ported from
 * Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), based on Shattered Pixel Dungeon
 * by Evan Debenham.
 *
 * Two entries: the Library gate, and the post-game Amulet action on floor 26 (branch 0).
 * Returning up the stairs from floor 27 goes back where the hero came from (WayIn).
 * Also holds the per-run AbyssDrops counters and the Chaosstone ranking hooks.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.abyss;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Rankings;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.WndBranchGate;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndStory;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;

public class AbyssBranch extends Branch {

	public static final int ID = 10;
	public static final int FIRST = 27;
	public static final String AC_ABYSS = "ABYSS";
	private static final String RANKING_STONES = "shd_abyss_chaosstones";

	@Override
	public int id() {
		return ID;
	}

	@Override
	public int entryDepth() {
		return FIRST;
	}

	@Override
	public int lastDepth() {
		return Integer.MAX_VALUE;
	}

	@Override
	public Level newLevel(int depth) {
		return depth >= FIRST ? new AbyssLevel() : null;
	}

	@Override
	public int signColor() {
		return 0x8F8F8F;
	}

	@Override
	public int lookRegion(int depth) {
		return 5;
	}

	@Override
	public boolean noTeleport() {
		return true;
	}

	public static boolean packOn() {
		ContentPack p = Packs.byId(SummoningAbyss.ID);
		return p != null && Packs.enabled(p);
	}

	//Normal mode: flat monster stats (fork difficult mode is not ported).
	public static int scale() {
		return 0;
	}

	public static boolean bossFloor(int depth) {
		return depth >= FIRST && depth % 5 == 0;
	}

	@Override
	public ArrayList<Class<? extends Mob>> mobRotation(int depth) {
		ArrayList<Class<? extends Mob>> mobs = new ArrayList<>(Arrays.asList(
				SpectreRat.class,
				DarkestElf.class,
				GhostChicken.class,
				Phantom.class,
				BlinkingMan.class,
				Trappet.class
		));
		Random.shuffle(mobs);
		for (int i = 0; i < mobs.size(); i++) {
			if (Random.Int(50) == 0) {
				Class<? extends Mob> cls = mobs.get(i);
				if (cls == GhostChicken.class || cls == DarkestElf.class) {
					mobs.set(i, AbyssalNightmare.class);
				} else if (cls == BlinkingMan.class || cls == Trappet.class) {
					mobs.set(i, Dragon.class);
				} else if (cls == Phantom.class || cls == SpectreRat.class) {
					mobs.set(i, LostSpirit.class);
				}
			}
		}
		return mobs;
	}

	// ===== vanilla hooks =====

	//Torch.execute: double light duration on Abyss floors
	public static void torch(Hero hero) {
		if (Dungeon.branch == ID && hero != null) {
			Buff.affect(hero, Light.class, Light.DURATION);
		}
	}

	//Char.java: GhostChicken's TimedShrink debuff and armor-ignoring attack
	public static boolean shrunk(Char ch) {
		return ch != null && ch.buff(TimedShrink.class) != null;
	}

	public static int armorDr(Char attacker, Char defender, int dr) {
		if (attacker instanceof GhostChicken) return 0;
		if (shrunk(defender)) return dr / 2;
		return dr;
	}

	//StatusPane: compass points to the exit on Abyss floors even with the Amulet
	public static int compassTarget(int defaultCell) {
		if (Dungeon.branch == ID && Dungeon.level != null) {
			return Dungeon.level.exit();
		}
		return defaultCell;
	}

	// ===== post-game Amulet entry =====

	public static boolean canDescendFromAmulet(Hero hero) {
		return packOn()
				&& Dungeon.depth == 26
				&& Dungeon.branch == 0
				&& (Dungeon.level == null || !Dungeon.level.locked)
				&& (hero == null || hero.buff(AscensionChallenge.class) == null);
	}

	public static void addAction(Hero hero, ArrayList<String> actions) {
		if (canDescendFromAmulet(hero)) {
			actions.add(AC_ABYSS);
		}
	}

	public static boolean execute(Hero hero, String action) {
		if (!AC_ABYSS.equals(action) || !canDescendFromAmulet(hero)) return false;
		Game.runOnRenderThread(() -> GameScene.show(new ConfirmWindow()));
		return true;
	}

	public static class ConfirmWindow extends WndOptions {
		public ConfirmWindow() {
			super(new ItemSprite(AbyssSheet.CHAOSSTONE),
					Messages.get(AbyssBranch.class, "amulet_title"),
					Messages.get(AbyssBranch.class, "amulet_confirm"),
					Messages.get(AbyssBranch.class, "amulet_yes"),
					Messages.get(AbyssBranch.class, "amulet_no"));
		}

		@Override
		protected void onSelect(int index) {
			if (index == 0) {
				startFromAmulet();
			}
		}

		public void choose(int index) {
			hide();
			onSelect(index);
		}
	}

	public static void startFromAmulet() {
		if (Party.keeper() == null || !Party.keeper().isAlive()) return;
		WayIn.set(false, true);
		Level.beforeTransition();
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnDepth = FIRST;
		InterlevelScene.returnBranch = ID;
		InterlevelScene.returnPos = -1;
		Game.switchScene(InterlevelScene.class);
	}

	// ===== Chaosstone rankings ending =====

	public static Class<?> winCause(Class<?> defaultCause) {
		if (packOn() && Party.anyHero(h -> h.belongings.getItem(Chaosstone.class) != null)) {
			return Chaosstone.class;
		}
		return defaultCause;
	}

	private static int countChaosstones(Iterable<Item> items) {
		if (items == null) return 0;
		int total = 0;
		for (Item item : items) {
			if (item instanceof Chaosstone) {
				total += item.quantity();
			} else if (item instanceof Bag) {
				total += countChaosstones(((Bag) item).items);
			}
		}
		return total;
	}

	public static void saveRanking(Rankings.Record rec, ArrayList<Item> allItems, Belongings belongings) {
		if (rec == null || rec.gameData == null || allItems == null) return;
		int count = countChaosstones(allItems);
		if (count > 0) {
			rec.gameData.put(RANKING_STONES, count);
			if (belongings != null && belongings.getItem(Chaosstone.class) == null) {
				Chaosstone stone = new Chaosstone();
				stone.quantity(count);
				belongings.backpack.items.add(stone);
			}
		}
	}

	public static int chaosScore() {
		if (!packOn()) return 0;
		int count = 0;
		for (Hero h : Party.heroes) count += countChaosstones(h.belongings);
		return count * 50_000;
	}

	public static String rankingDesc(Rankings.Record rec) {
		if (rec != null && rec.win && rec.cause == Chaosstone.class) {
			int count = rec.gameData != null ? rec.gameData.getInt(RANKING_STONES) : 0;
			return Messages.get(Chaosstone.class, "rankings_desc", count);
		}
		return null;
	}

	public static void rankingIcon(Rankings.Record rec, Image shield) {
		if (rec != null && rec.win && rec.cause == Chaosstone.class && shield != null) {
			shield.copy(new ItemSprite(AbyssSheet.CHAOSSTONE, null));
		}
	}

	// ===== Library gate & way in/out =====

	@Override
	public void enterFromLibrary(Hero hero, final LevelTransition gate) {
		final Branch branch = this;
		Game.runOnRenderThread(() -> GameScene.show(new WndBranchGate(branch, gate) {
			@Override
			protected void onSelect(int index) {
				if (index == 0) WayIn.set(true, true);
				super.onSelect(index);
			}
		}));
	}

	static void arrived() {
		if (Party.keeper() == null || Dungeon.depth != FIRST) return;
		if (InterlevelScene.mode == InterlevelScene.Mode.DESCEND
				|| InterlevelScene.mode == InterlevelScene.Mode.RETURN) {
			WayIn w = Party.keeper().buff(WayIn.class);
			if (w != null && w.pending) {
				w.pending = false;
			} else if (w == null) {
				WayIn.set(true, false);
			}
		}
	}

	static void showStoryIfNeeded() {
		if (Party.keeper() == null || Dungeon.depth != FIRST) return;
		AbyssDrops drops = drops();
		if (drops != null && !drops.storyShown) {
			drops.storyShown = true;
			Game.runOnRenderThread(() -> GameScene.show(
					new WndStory(Messages.get(AbyssBranch.class, "story"))));
		}
	}

	static boolean backToLibrary() {
		WayIn w = Party.keeper() == null ? null : Party.keeper().buff(WayIn.class);
		return w == null || w.library;
	}

	static boolean leave(Level level) {
		if (level.locked) return false;
		boolean library = backToLibrary();
		WayIn w = Party.keeper() == null ? null : Party.keeper().buff(WayIn.class);
		if (w != null) w.detach();
		if (library) {
			Branches.toLibrary(Branches.byId(ID));
		} else {
			Level.beforeTransition();
			InterlevelScene.mode = InterlevelScene.Mode.RETURN;
			InterlevelScene.returnDepth = 26;
			InterlevelScene.returnBranch = 0;
			InterlevelScene.returnPos = -1;
			Game.switchScene(InterlevelScene.class);
		}
		return true;
	}

	public static AbyssDrops drops() {
		if (Party.keeper() == null) return null;
		return Buff.affect(Party.keeper(), AbyssDrops.class);
	}

	public static class WayIn extends Buff {

		{
			revivePersists = true;
		}

		public boolean library;
		public boolean pending;

		static void set(boolean library, boolean pending) {
			if (Party.keeper() == null) return;
			WayIn w = Buff.affect(Party.keeper(), WayIn.class);
			w.library = library;
			w.pending = pending;
		}

		private static final String LIBRARY = "library";
		private static final String PENDING = "pending";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(LIBRARY, library);
			bundle.put(PENDING, pending);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			library = bundle.getBoolean(LIBRARY);
			pending = bundle.getBoolean(PENDING);
		}
	}

	public static class AbyssDrops extends Buff {

		{
			revivePersists = true;
		}

		public int posCount;
		public int souCount;
		public int asCount;
		public int spectreRatDrops;
		public int phantomEquipDrops;
		public boolean storyShown;

		public boolean posNeeded(int depth) {
			if (AbyssBranch.bossFloor(depth)) return false;
			int set = (depth - 25) / 5;
			int posLeftThisSet = 2 - (posCount - set * 2);
			if (posLeftThisSet <= 0) return false;

			int floorThisSet = depth % 5;
			int targetPOSLeft = 2 - floorThisSet / 2;
			if (floorThisSet % 2 == 1 && Random.Int(2) == 0) targetPOSLeft--;

			return targetPOSLeft < posLeftThisSet;
		}

		public boolean souNeeded(int depth) {
			if (AbyssBranch.bossFloor(depth)) return false;
			int set = (depth - 25) / 5;
			int souLeftThisSet = 3 - (souCount - set * 3);
			if (souLeftThisSet <= 0) return false;

			int floorThisSet = depth % 5;
			return Random.Int(5 - floorThisSet) < souLeftThisSet;
		}

		public boolean asNeeded(int depth) {
			if (AbyssBranch.bossFloor(depth)) return false;
			int set = (depth - 25) / 5;
			int asLeftThisSet = 1 - (asCount - set);
			if (asLeftThisSet <= 0) return false;

			int floorThisSet = depth % 5;
			return Random.Int(5 - floorThisSet) < asLeftThisSet;
		}

		private static final String POS = "pos";
		private static final String SOU = "sou";
		private static final String AS = "as";
		private static final String RAT = "spectre_rat";
		private static final String PHANTOM = "phantom_equip";
		private static final String STORY = "story_shown";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(POS, posCount);
			bundle.put(SOU, souCount);
			bundle.put(AS, asCount);
			bundle.put(RAT, spectreRatDrops);
			bundle.put(PHANTOM, phantomEquipDrops);
			bundle.put(STORY, storyShown);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			posCount = bundle.getInt(POS);
			souCount = bundle.getInt(SOU);
			asCount = bundle.getInt(AS);
			spectreRatDrops = bundle.getInt(RAT);
			phantomEquipDrops = bundle.getInt(PHANTOM);
			storyShown = bundle.getBoolean(STORY);
		}
	}
}
