/*
 * Shattered Lab, content pack "Antiworld: Archaeologist".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * ArchaeologyQuest: the Archaeologist's quest. A hero who takes bleeding damage inside a strange room (LoreRoom)
 * is thrown into a memory (MemoryBranch). Touching its three golden statues shows where the Amulet came from
 * (ArchaeologyCutscene) and brings the hero back to the room, where red spikes have grown. Touching a spike leaves
 * the hero with 1 health, and he may start a new run as the Archaeologist.
 * The progress is a buff on the hero who started it, saved with him; in co-op any hero may touch the statues and
 * the spikes.
 * Changes from the fork: there the quest unlocks the Archaeologist, deletes the run and starts a new one as him.
 * Here he can be picked at hero select, so the new run is an offer (solo games with a free save slot), takes a free
 * slot, and the old run is kept. Coming from the Library the memory leads back to the Library. A hero who left the
 * memory another way (the Lab's lift) can enter it again. Over the network the scene is left out.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.archaeologist;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.Net;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClasses;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.io.IOException;
import java.util.ArrayList;

public final class ArchaeologyQuest {

	private ArchaeologyQuest(){}

	//stages: 1 in the memory, 2 back with the spikes, 3 done
	public static final int MEMORY = 1, SPIKES = 2, DONE = 3;

	public static class State extends Buff {

		{
			revivePersists = true;
		}

		public int stage, touched, depth, branch, pos, left, top, right, bottom;
		public boolean grown;

		public boolean here(){
			return Dungeon.depth == depth && Dungeon.branch == branch;
		}

		@Override
		public boolean act(){
			if (stage == SPIKES && !grown && here()) grow(this);
			spend(TICK);
			return true;
		}

		@Override
		public void storeInBundle(Bundle b){
			super.storeInBundle(b);
			b.put("stage", stage);
			b.put("touched", touched);
			b.put("origin", new int[]{depth, branch, pos});
			b.put("bounds", new int[]{left, top, right, bottom});
			b.put("grown", grown);
		}

		@Override
		public void restoreFromBundle(Bundle b){
			super.restoreFromBundle(b);
			stage = b.getInt("stage");
			touched = b.getInt("touched");
			int[] o = b.getIntArray("origin"), a = b.getIntArray("bounds");
			if (o != null && o.length == 3){
				depth = o[0];
				branch = o[1];
				pos = o[2];
			}
			if (a != null && a.length == 4){
				left = a[0];
				top = a[1];
				right = a[2];
				bottom = a[3];
			}
			grown = b.getBoolean("grown");
		}
	}

	//the party's quest at a stage, or null
	static State at(int stage){
		for (Hero h : Party.heroes) for (State s : h.buffs(State.class)) if (s.stage == stage) return s;
		return null;
	}

	//Hero.damage, any hero: blood inside a strange room
	static void damaged(final Hero h, int damage, Object source){
		if (h == null || damage <= 0 || !(source instanceof Bleeding) || !h.isAlive() || h.heroClass == HeroClass.ARCHAEOLOGIST
				|| Dungeon.daily || Dungeon.dailyReplay || Dungeon.branch == MemoryBranch.ID) return;
		State old = h.buff(State.class);
		if (old != null && old.stage != MEMORY) return;
		for (Mob m : Dungeon.level.mobs){
			if (!(m instanceof LoreFixture) || !((LoreFixture) m).insideRoom(Dungeon.level, h.pos)) continue;
			LoreFixture f = (LoreFixture) m;
			final State s = begin(h, h.pos, f.left, f.top, f.right, f.bottom);
			h.interrupt();
			Game.runOnRenderThread(() -> {
				if (h.isAlive() && s.stage == MEMORY && s.here() && !Game.switchingScene()) travel(MemoryBranch.DEPTH, MemoryBranch.ID, -1);
			});
			return;
		}
	}

	private static State begin(Hero h, int pos, int left, int top, int right, int bottom){
		State s = Buff.affect(h, State.class);
		s.stage = MEMORY;
		s.grown = false;
		s.depth = Dungeon.depth;
		s.branch = Dungeon.branch;
		s.pos = pos;
		s.left = left;
		s.top = top;
		s.right = right;
		s.bottom = bottom;
		return s;
	}

	//the Antiworld gate of the Library: the spikes will grow around it
	public static void markLibraryEntry(Branch b, Hero h, int cell){
		if (!(b instanceof MemoryBranch) || h == null || !h.isAlive()) return;
		int w = Dungeon.level.width(), x = cell % w, y = cell / w;
		State s = begin(h, cell, x - 4, y - 4, x + 4, y + 4);
		s.touched = 0;
	}

	private static void travel(int depth, int branch, int pos){
		Level.beforeTransition();
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnDepth = depth;
		InterlevelScene.returnBranch = branch;
		InterlevelScene.returnPos = pos;
		Game.switchScene(InterlevelScene.class);
	}

	static void touch(Hero h, LoreFixture f){
		if (h == null || !h.isAlive() || !f.canInteract(h)) return;
		if (f.kind == LoreFixture.MEMORY_STATUE && Dungeon.branch == MemoryBranch.ID){
			State s = at(MEMORY);
			if (s == null || f.number < 0 || f.number > 2) return;
			s.touched |= 1 << f.number;
			f.activated = true;
			f.refreshSprite();
			if ((s.touched & 7) == 7) remember();
		} else if (f.kind == LoreFixture.RED_SPIKE){
			State s = at(SPIKES);
			if (s == null || !s.here()) return;
			//a scripted near-death, not a hit: nothing dies or is revived
			s.stage = DONE;
			h.HP = 1;
			GameScene.flash(0x99FF1111);
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
				if (m instanceof LoreFixture && ((LoreFixture) m).kind == LoreFixture.RED_SPIKE) ((LoreFixture) m).vanish();
			}
			GameScene.show(new WndAnotherLife(h));
		}
	}

	private static void remember(){
		if (Net.isOnline()){
			finishCutscene();
			return;
		}
		//a game closed during the scene goes on in the memory, where any statue shows it again
		try {
			Dungeon.saveAll();
		} catch (IOException e){
			ShatteredPixelDungeon.reportException(e);
			return;
		}
		Game.switchScene(ArchaeologyCutscene.class);
	}

	static void finishCutscene(){
		State s = at(MEMORY);
		if (s == null) return;
		s.stage = SPIKES;
		travel(s.depth, s.branch, s.pos);
	}

	private static void grow(State s){
		s.grown = true;
		Level l = Dungeon.level;
		ArrayList<Integer> cells = new ArrayList<>();
		for (int y = Math.max(1, s.top + 1); y < Math.min(l.height() - 1, s.bottom); y++) for (int x = Math.max(1, s.left + 1); x < Math.min(l.width() - 1, s.right); x++){
			int c = x + y * l.width();
			if (l.passable[c] && !l.solid[c] && !l.pit[c] && Actor.findChar(c) == null && l.heaps.get(c) == null && l.getTransition(c) == null) cells.add(c);
		}
		Random.shuffle(cells);
		for (int i = 0; i < 3 && i < cells.size(); i++){
			LoreFixture f = new LoreFixture(LoreFixture.RED_SPIKE, i);
			f.pos = cells.get(i);
			GameScene.add(f);
		}
	}

	//a new run as the Archaeologist can be offered: solo, his pack on, and a save slot free
	static boolean canStartAnew(){
		return !Net.isOnline() && !Party.isCoop() && PackClasses.available(HeroClass.ARCHAEOLOGIST) && GamesInProgress.firstEmpty() > 0;
	}

	static class WndAnotherLife extends WndOptions {

		private final boolean offer;

		private static String[] options(){
			String stay = Messages.get(ArchaeologyQuest.class, "stay");
			return canStartAnew() ? new String[]{Messages.get(ArchaeologyQuest.class, "anew"), stay} : new String[]{stay};
		}

		WndAnotherLife(Hero h){
			super(new Image(ArchaeologistSheet.EMBLEM), Messages.get(ArchaeologyQuest.class, "title"),
					Messages.get(ArchaeologyQuest.class, canStartAnew() ? "offer" : "seen"), options());
			offer = canStartAnew();
		}

		@Override
		protected void onSelect(int index){
			if (offer && index == 0) startAnew();
		}
	}

	//the old run stays in its slot
	static void startAnew(){
		if (!canStartAnew()) return;
		try {
			Dungeon.saveAll();
		} catch (IOException e){
			ShatteredPixelDungeon.reportException(e);
			return;
		}
		final int challenges = Dungeon.challenges;
		Game.switchScene(InterlevelScene.class, new Game.SceneChangeCallback(){
			@Override
			public void beforeCreate(){
				GamesInProgress.selectedClass = HeroClass.ARCHAEOLOGIST;
				GamesInProgress.randomizedClass = false;
				GamesInProgress.curSlot = GamesInProgress.firstEmpty();
				GamesInProgress.partners.clear();
				SPDSettings.challenges(challenges);
				Party.reset();
				Dungeon.daily = Dungeon.dailyReplay = false;
				Dungeon.initSeed();
				ActionIndicator.resetAll();
				InterlevelScene.curTransition = null;
				InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
			}

			@Override
			public void afterCreate(){}
		});
	}
}
