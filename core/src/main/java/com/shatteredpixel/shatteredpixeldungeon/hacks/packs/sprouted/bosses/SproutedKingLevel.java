/*
 * Shattered Lab. Adapted from Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later),
 * a fork of Shattered Pixel Dungeon 0.2.4c (levels/CityBossLevel.java).
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Bones;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.lab.arenas.BossArenas;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.CityLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class SproutedKingLevel extends CityLevel {

	public static final int ROOM = 28;
	private static final int SIZE = 48;
	private static final int TOP = 2, HALL_WIDTH = 7, HALL_HEIGHT = 15, CHAMBER_HEIGHT = 3;
	private static final int LEFT = (SIZE - HALL_WIDTH)/2, CENTER = LEFT + HALL_WIDTH/2;
	private boolean entered, finished;

	public int arenaDoor(){ return (TOP + HALL_HEIGHT)*width() + CENTER; }
	public int tombCell(){ return (TOP + 1)*width() + CENTER; }

	public int pedestal(boolean left){
		return (TOP + HALL_HEIGHT/2)*width() + CENTER + (left ? -2 : 2);
	}

	public boolean started(){ return entered; }
	public boolean finished(){ return finished; }

	@Override
	protected boolean build(){
		rooms = new ArrayList<>(); //Fixed layout has no logical rooms to serialize.
		setSize(SIZE, SIZE);
		Painter.fill(this, LEFT, TOP, HALL_WIDTH, HALL_HEIGHT, Terrain.EMPTY);
		Painter.fill(this, CENTER, TOP, 1, HALL_HEIGHT, Terrain.EMPTY_SP);
		for (int y = TOP + 1; y < TOP + HALL_HEIGHT; y += 2){
			map[y*width() + CENTER - 2] = Terrain.STATUE_SP;
			map[y*width() + CENTER + 2] = Terrain.STATUE_SP;
		}
		int left = pedestal(true), right = pedestal(false);
		map[left] = map[right] = Terrain.PEDESTAL;
		for (int i = left + 1; i < right; i++) map[i] = Terrain.EMPTY_SP;
		map[arenaDoor()] = Terrain.DOOR;
		Painter.fill(this, LEFT, TOP + HALL_HEIGHT + 1, HALL_WIDTH, CHAMBER_HEIGHT, Terrain.EMPTY);
		Painter.fill(this, LEFT, TOP + HALL_HEIGHT + 1, 1, CHAMBER_HEIGHT, Terrain.BOOKSHELF);
		Painter.fill(this, LEFT + HALL_WIDTH - 1, TOP + HALL_HEIGHT + 1, 1, CHAMBER_HEIGHT, Terrain.BOOKSHELF);
		int entrance = (TOP + HALL_HEIGHT + 2 + Random.Int(CHAMBER_HEIGHT - 1))*width()
				+ LEFT + 1 + Random.Int(HALL_WIDTH - 2);
		map[entrance] = Terrain.ENTRANCE;
		transitions.add(new LevelTransition(this, entrance, LevelTransition.Type.REGULAR_ENTRANCE));
		for (int i = 0; i < length(); i++){
			if (map[i] == Terrain.EMPTY && Random.Int(10) == 0) map[i] = Terrain.EMPTY_DECO;
			else if (map[i] == Terrain.WALL && Random.Int(8) == 0) map[i] = Terrain.WALL_DECO;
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
		int limit = locked && !Party.isHero(ch) ? arenaDoor()/width()*width() : length();
		for (int attempt = 0; attempt < 120; attempt++){
			int cell = Random.Int(limit);
			if (insideMap(cell) && passable[cell] && (!Char.hasProp(ch, Char.Property.LARGE) || openSpace[cell])){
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
			cell = Random.IntRange(LEFT + 1, LEFT + HALL_WIDTH - 2)
					+ Random.IntRange(TOP + HALL_HEIGHT + 1, TOP + HALL_HEIGHT + CHAMBER_HEIGHT)*width();
		} while (cell == entrance());
		for (Item item : remains) drop(item, cell).setHauntedIfCursed().type = Heap.Type.REMAINS;
	}

	@Override
	public void occupyCell(Char ch){
		super.occupyCell(ch);
		if (entered || !Party.isHero(ch) || !Party.allStanding(h -> h.pos / width() < arenaDoor() / width())) return;
		entered = true;
		seal();
		ArrayList<Integer> available = new ArrayList<>(), unseen = new ArrayList<>();
		for (int i = TOP*width(); i < arenaDoor()/width()*width(); i++){
			if (i == tombCell() || !passable[i] || Actor.findChar(i) != null) continue;
			available.add(i);
			if (!heroFOV[i]) unseen.add(i);
		}
		SproutedKing king = new SproutedKing();
		king.pos = Random.element(unseen.isEmpty() ? available : unseen);
		GameScene.add(king);
		DwarfKingTomb tomb = new DwarfKingTomb();
		tomb.pos = tombCell();
		GameScene.add(tomb);
		if (heroFOV[king.pos]){
			king.notice();
			king.sprite.alpha(0f);
			king.sprite.parent.add(new AlphaTweener(king.sprite, 1f, 0.1f));
		}
		changeDoor(Terrain.LOCKED_DOOR);
	}

	private void changeDoor(int terrain){
		Level.set(arenaDoor(), terrain, this);
		GameScene.updateMap(arenaDoor());
		Dungeon.observe();
	}

	@Override
	public boolean activateTransition(Hero hero, LevelTransition transition){
		if (locked) return false;
		Branches.toLibrary(Branches.byId(BossArenas.ID));
		return true;
	}

	@Override
	public void playLevelMusic(){
		if (locked) Music.INSTANCE.play(Assets.Music.CITY_BOSS, true);
		else super.playLevelMusic();
	}

	@Override
	public void seal(){
		if (locked) return;
		super.seal();
		Game.runOnRenderThread(() -> { if (Dungeon.level == this) playLevelMusic(); });
	}

	void complete(){
		if (finished) return;
		finished = true;
		unseal();
		changeDoor(Terrain.DOOR);
		GameScene.bossSlain();
		Game.runOnRenderThread(() -> { if (Dungeon.level == this) playLevelMusic(); });
	}

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put("sprouted_king_entered", entered);
		bundle.put("sprouted_king_finished", finished);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		entered = bundle.getBoolean("sprouted_king_entered");
		finished = bundle.getBoolean("sprouted_king_finished");
	}
}
