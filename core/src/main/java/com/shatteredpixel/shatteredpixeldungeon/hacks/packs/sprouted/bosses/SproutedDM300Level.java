/*
 * Shattered Lab. Adapted from Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later),
 * a fork of Shattered Pixel Dungeon 0.2.4c (levels/CavesBossLevel.java).
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Bones;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.lab.arenas.BossArenas;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.WornKey;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Patch;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ToxicTrap;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class SproutedDM300Level extends CavesLevel {

	public static final int ROOM = 13;
	private static final int SIZE = 48;
	private static final int MIN = SIZE/2 - 2, MAX = SIZE/2 + 2;
	private int arenaDoor;
	private boolean entered, finished;
	{ viewDistance = 6; }

	@Override
	protected boolean build(){
		rooms = new ArrayList<>(); //Fixed layout has no logical rooms to serialize.
		setSize(SIZE, SIZE);
		int topMost = SIZE, exit = -1;
		for (int i = 0; i < 8; i++){
			int left, right, top, bottom;
			if (Random.Int(2) == 0){
				left = Random.Int(1, MIN - 3);
				right = MAX + 3;
			} else {
				left = MIN - 3;
				right = Random.Int(MAX + 3, SIZE - 1);
			}
			if (Random.Int(2) == 0){
				top = Random.Int(2, MIN - 3);
				bottom = MAX + 3;
			} else {
				top = MIN - 3;
				bottom = Random.Int(MAX + 3, SIZE - 1);
			}
			Painter.fill(this, left, top, right - left + 1, bottom - top + 1, Terrain.EMPTY);
			if (top < topMost){
				topMost = top;
				exit = Random.Int(left, right) + (top - 1)*SIZE;
			}
		}
		if (Dungeon.branch == 0){
			map[exit] = Terrain.LOCKED_EXIT;
			transitions.add(new LevelTransition(this, exit, LevelTransition.Type.REGULAR_EXIT));
		}
		for (int i = 0; i < length(); i++){
			if (map[i] == Terrain.EMPTY && Random.Int(6) == 0) map[i] = Terrain.INACTIVE_TRAP;
		}
		Painter.fill(this, MIN - 1, MIN - 1, MAX - MIN + 3, MAX - MIN + 3, Terrain.WALL);
		Painter.fill(this, MIN, MIN + 1, MAX - MIN + 1, MAX - MIN, Terrain.EMPTY);
		for (int x = MIN; x <= MAX; x++){
			int cell = x + MIN*SIZE;
			map[cell] = Terrain.TRAP;
			setTrap(new ToxicTrap().reveal(), cell);
		}
		arenaDoor = Random.Int(MIN, MAX) + (MAX + 1)*SIZE;
		map[arenaDoor] = Terrain.DOOR;
		int entrance = Random.Int(MIN + 1, MAX - 1) + Random.Int(MIN + 1, MAX - 1)*SIZE;
		map[entrance] = Terrain.ENTRANCE;
		transitions.add(new LevelTransition(this, entrance, LevelTransition.Type.REGULAR_ENTRANCE));
		boolean[] water = Patch.generate(width(), height(), 0.45f, 6, false);
		for (int i = 0; i < length(); i++){
			if (map[i] == Terrain.EMPTY && water[i]) map[i] = Terrain.WATER;
		}
		for (int i = SIZE + 1; i < length() - SIZE; i++){
			if (map[i] != Terrain.EMPTY) continue;
			int walls = 0;
			for (int offset : new int[]{-1, 1, -SIZE, SIZE}){
				if (map[i + offset] == Terrain.WALL) walls++;
			}
			if (Random.Int(8) <= walls) map[i] = Terrain.EMPTY_DECO;
		}
		for (int i = 0; i < length(); i++){
			if (map[i] == Terrain.WALL && Random.Int(8) == 0) map[i] = Terrain.WALL_DECO;
		}
		return true;
	}

	@Override protected void createMobs(){}
	@Override public int mobLimit(){ return 0; }
	@Override public Actor addRespawner(){ return null; }
	@Override public int randomRespawnCell(Char ch){ return -1; }

	@Override
	public int randomDestination(Char ch){
		//A legacy fixed layout has no RegularLevel rooms to ask for a wander target.
		for (int attempt = 0; attempt < 120; attempt++){
			int cell = Random.Int(length());
			if (insideMap(cell) && passable[cell] && (!locked || Party.isHero(ch) || outside(cell))
					&& (!Char.hasProp(ch, Char.Property.LARGE) || openSpace[cell])){
				return cell;
			}
		}
		return -1;
	}

	@Override
	protected void createItems(){
		ArrayList<Item> remains = Bones.get();
		if (remains == null) return;
		int cell;
		do {
			cell = Random.IntRange(MIN, MAX) + Random.IntRange(MIN + 1, MAX)*SIZE;
		} while (cell == entrance());
		for (Item item : remains) drop(item, cell).setHauntedIfCursed().type = Heap.Type.REMAINS;
	}

	public boolean started(){ return entered; }
	public boolean finished(){ return finished; }
	public int arenaDoor(){ return arenaDoor; }

	private boolean outside(int cell){
		int x = cell % width(), y = cell / width();
		return x < MIN - 1 || x > MAX + 1 || y < MIN - 1 || y > MAX + 1;
	}

	@Override
	public void occupyCell(Char ch){
		super.occupyCell(ch);
		if (entered || !Party.isHero(ch) || !Party.allStanding(h -> outside(h.pos))) return;
		entered = true;
		seal();
		spawn(new SproutedDM300());
		spawn(new SproutedTower());
		spawn(new SproutedTower());
		changeDoor(Terrain.WALL);
		Camera.main.shake(3, 0.7f);
		Sample.INSTANCE.play(Assets.Sounds.ROCKS);
	}

	private void spawn(Mob mob){
		ArrayList<Integer> available = new ArrayList<>(), unseen = new ArrayList<>();
		for (int cell = 0; cell < length(); cell++){
			if (!insideMap(cell) || !outside(cell) || !passable[cell] || Actor.findChar(cell) != null) continue;
			available.add(cell);
			if (!heroFOV[cell]) unseen.add(cell);
		}
		mob.pos = Random.element(unseen.isEmpty() ? available : unseen);
		if (mob instanceof SproutedTower) ((SproutedTower) mob).place(Dungeon.branch == BossArenas.ID ? 15 : Dungeon.depth);
		GameScene.add(mob);
	}

	private void changeDoor(int terrain){
		Level.set(arenaDoor, terrain, this);
		GameScene.updateMap(arenaDoor);
		Dungeon.observe();
		CellEmitter.get(arenaDoor).start(Speck.factory(Speck.ROCK), 0.07f, 10);
	}

	@Override
	public boolean activateTransition(Hero hero, LevelTransition transition){
		if (Dungeon.branch == BossArenas.ID){
			if (locked) return false;
			Branches.toLibrary(Branches.byId(BossArenas.ID));
			return true;
		}
		if (transition.type == LevelTransition.Type.REGULAR_EXIT && !finished) return false;
		return super.activateTransition(hero, transition);
	}

	@Override
	public void playLevelMusic(){
		if (locked) Music.INSTANCE.play(Assets.Music.CAVES_BOSS, true);
		else super.playLevelMusic();
	}

	@Override
	public void seal(){
		if (locked) return;
		super.seal();
		Game.runOnRenderThread(() -> { if (Dungeon.level == this) playLevelMusic(); });
	}

	static void onMachineDeath(Mob dying){
		if (!(Dungeon.level instanceof SproutedDM300Level)) return;
		SproutedDM300Level level = (SproutedDM300Level) Dungeon.level;
		if (!level.entered || level.finished) return;
		for (Mob mob : level.mobs){
			if (mob != dying && (mob instanceof SproutedDM300 || mob instanceof SproutedTower)) return;
		}
		level.finished = true;
		level.unseal();
		level.changeDoor(Terrain.EMPTY_DECO);
		if (dying instanceof SproutedTower) level.drop(new Gold(Random.Int(3000, 6000)), dying.pos).sprite.drop();
		if (Dungeon.branch == 0){
			level.drop(new WornKey(Dungeon.depth), dying.pos).sprite.drop();
			Badges.validateBossSlain();
		}
		GameScene.bossSlain();
		Game.runOnRenderThread(() -> { if (Dungeon.level == level) level.playLevelMusic(); });
	}

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put("sprouted_dm_door", arenaDoor);
		bundle.put("sprouted_dm_entered", entered);
		bundle.put("sprouted_dm_finished", finished);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		arenaDoor = bundle.getInt("sprouted_dm_door");
		entered = bundle.getBoolean("sprouted_dm_entered");
		finished = bundle.getBoolean("sprouted_dm_finished");
	}
}
