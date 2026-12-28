// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** Unlike Ghost, the skeleton owns all active quest and reward state and saves it with the NPC. */
public class ChainedSkeleton extends NPC {
	private int stage, targetId = -1;
	private Item weapon, armor;
	{
		spriteClass = ColdSprites.Skeleton.class;
		properties.add(Property.IMMOVABLE);
	}

	static void spawn(FrozenSewerLevel l, Room room) {
		if (RegionRule.questSpawned || Dungeon.depth < 2 || Dungeon.depth > 4 || Random.Int(5 - Dungeon.depth) != 0) return;
		ArrayList<Integer> cells = new ArrayList<>();
		for (int y = room.top+1; y < room.bottom; y++) for (int x = room.left+1; x < room.right; x++) {
			int p = x+y*l.width();
			if (safe(l,p) && room.canPlaceCharacter(l.cellToPoint(p),l)) cells.add(p);
		}
		if (cells.isEmpty()) return;
		ChainedSkeleton npc = new ChainedSkeleton();
		npc.pos = Random.element(cells);
		int tier = Random.chances(new float[]{50, 30, 15, 5}) + 2;
		int upgrade = Random.chances(new float[]{50, 30, 15, 5});
		npc.weapon = Generator.random(Generator.Category.valueOf("WEP_T" + tier)).level(upgrade);
		npc.armor = Generator.randomArmor(tier-1).level(upgrade);
		l.mobs.add(npc);
		RegionRule.questSpawned = true;
	}

	private static boolean safe(Level l, int p) {
		return l.passable[p] && !l.solid[p] && !l.pit[p] && l.findMob(p) == null && l.traps.get(p) == null
				&& l.heaps.get(p) == null && p != l.entrance() && p != l.exit();
	}

	@Override public boolean isInvulnerable(Class effect) { return true; }

	@Override public boolean interact(Char ch) {
		if (!Party.isHero(ch)) return false;
		if (stage == 0) {
			ColdMobs.QuestEnemy target = Dungeon.depth == 2 ? new ColdMobs.FrozenRat()
					: Dungeon.depth == 3 ? new ColdMobs.PetrifiedTrickster() : new ColdMobs.SteelCrab();
			Level l = Dungeon.level;
			ArrayList<Integer> cells = new ArrayList<>();
			com.watabou.utils.PathFinder.buildDistanceMap(Dungeon.hero().pos, l.passable);
			for (int p = 0; p < l.length(); p++) if (p != Dungeon.hero().pos && safe(l,p)
					&& com.watabou.utils.PathFinder.distance[p] != Integer.MAX_VALUE && l.distance(pos, p) >= 3) cells.add(p);
			if (cells.isEmpty()) return true;
			target.pos = Random.element(cells);
			target.owner = id();
			targetId = target.id();
			stage = 1;
			GameScene.add(target);
			String prompt = Dungeon.depth == 2 ? "rat" : Dungeon.depth == 3 ? "trickster" : "crab";
			Game.runOnRenderThread(() -> GameScene.show(new WndMessage(Messages.get(this,"quest", Messages.get(this,prompt)))));
		} else if (stage == 1) {
			Game.runOnRenderThread(() -> GameScene.show(new WndMessage(Messages.get(this,"waiting"))));
		} else if (stage == 2) {
			Game.runOnRenderThread(() -> GameScene.show(new WndOptions(name(), Messages.get(this,"reward"),
					weapon.name(), armor.name(), Messages.get(this,"later")) {
				@Override protected void onSelect(int index) {
					if (index > 1 || stage != 2) return;
					Item item = (index == 0 ? weapon : armor).identify();
					if (!item.doPickUp(Dungeon.hero())) Dungeon.level.drop(item, Dungeon.hero().pos).sprite.drop();
					stage = 3;
					weapon = armor = null;
					die(this);
				}
			}));
		}
		return true;
	}

	void completed(int which) {
		if (stage != 1 || targetId != which) return;
		stage = 2;
		Statistics.questScores[0] += 1000;
	}

	@Override public void storeInBundle(Bundle b) {
		super.storeInBundle(b);
		b.put("cold_stage",stage); b.put("cold_target",targetId);
		if (weapon != null) b.put("cold_weapon",weapon);
		if (armor != null) b.put("cold_armor",armor);
	}
	@Override public void restoreFromBundle(Bundle b) {
		super.restoreFromBundle(b);
		stage=b.getInt("cold_stage"); targetId=b.getInt("cold_target");
		weapon=(Item)b.get("cold_weapon"); armor=(Item)b.get("cold_armor");
	}
}
