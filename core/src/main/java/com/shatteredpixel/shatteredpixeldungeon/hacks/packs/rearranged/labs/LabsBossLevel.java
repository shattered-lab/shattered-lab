// From Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged and Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.labs;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Bones;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.spells.HandyBarricade;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Rect;

import java.util.ArrayList;

public class LabsBossLevel extends Level {

	{
		color1 = 0x48763c;
		color2 = 0x59994a;
	}

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.playTracks(
				new String[]{Assets.Music.HALLS_1, Assets.Music.HALLS_2, Assets.Music.HALLS_2},
				new float[]{1, 1, 0.5f},
				false);
	}

	private static int WIDTH = 33;
	private static int HEIGHT = 35;

	private static final Rect entry = new Rect(0, 27, 33, 6);
	private static final Rect arena = new Rect(0, 0, 33, 26);
	private static final Rect exitDoor = new Rect(16, 1, 16, 1);

	private static final int topDoor = 16 + 33;
	private static final int bottomDoor = 16 + (arena.bottom+1) * 33;
	private static final int bossPos = bottomDoor-11*33;

	protected boolean isCompleted = false;

	@Override
	public String tilesTex() {
		return RearrangedLabs.DIR + "tiles_labs.png";
	}

	@Override
	public String waterTex() {
		return RearrangedLabs.DIR + "water5.png";
	}

	@Override
	protected boolean build() {
		setSize(WIDTH, HEIGHT);

		transitions.add(new LevelTransition(this, pointToCell(new Point(16, 30)), LevelTransition.Type.REGULAR_ENTRANCE));

		transitions.add(new LevelTransition(this, topDoor, LevelTransition.Type.REGULAR_EXIT));
		buildLevel();

		return true;
	}

	private static final short n = -1; //used when a tile shouldn't be changed
	private static final short W = Terrain.WALL;
	private static final short e = Terrain.EMPTY;
	private static final short E = Terrain.ENTRANCE;
	private static final short p = Terrain.PEDESTAL;
	private static final short s = Terrain.EMPTY_SP;
	private static final short D = Terrain.DOOR;
	private static final short L = Terrain.LOCKED_EXIT;

	private static short[] level = {
			W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, L, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, s, s, s, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, s, p, s, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, s, s, s, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, s, s, s, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, s, s, s, s, s, s, s, s, s, s, s, s, s, s, s, s, s, s, s, s, s, W, W, W, W, W, W,
			W, W, W, W, W, W, s, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, s, W, W, W, W, W, W,
			W, W, W, W, W, W, s, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, s, W, W, W, W, W, W,
			W, W, W, W, W, W, s, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, s, W, W, W, W, W, W,
			W, W, W, W, W, W, s, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, s, W, W, W, W, W, W,
			W, W, W, W, W, W, s, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, s, W, W, W, W, W, W,
			W, W, W, W, W, W, s, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, s, W, W, W, W, W, W,
			W, W, W, W, W, W, s, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, s, W, W, W, W, W, W,
			W, W, W, W, W, W, s, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, s, W, W, W, W, W, W,
			W, W, s, s, s, s, s, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, s, s, s, s, s, W, W,
			W, W, s, p, s, s, s, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, s, s, s, p, s, W, W,
			W, W, s, s, s, s, s, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, s, s, s, s, s, W, W,
			W, W, W, W, W, W, s, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, s, W, W, W, W, W, W,
			W, W, W, W, W, W, s, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, s, W, W, W, W, W, W,
			W, W, W, W, W, W, s, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, s, W, W, W, W, W, W,
			W, W, W, W, W, W, s, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, s, W, W, W, W, W, W,
			W, W, W, W, W, W, s, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, s, W, W, W, W, W, W,
			W, W, W, W, W, W, s, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, s, W, W, W, W, W, W,
			W, W, W, W, W, W, s, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, s, W, W, W, W, W, W,
			W, W, W, W, W, W, s, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, s, W, W, W, W, W, W,
			W, W, W, W, W, W, s, s, s, s, s, s, s, s, s, s, s, s, s, s, s, s, s, s, s, s, s, W, W, W, W, W, W,
			W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, D, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, s, s, s, s, s, s, s, s, s, s, s, s, s, s, s, s, s, s, s, s, s, W, W, W, W, W, W,
			W, W, W, W, W, W, s, s, s, s, s, s, s, s, s, e, e, e, s, s, s, s, s, s, s, s, s, W, W, W, W, W, W,
			W, W, W, W, W, W, s, s, p, s, s, s, s, s, s, e, E, e, s, s, s, s, s, s, p, s, s, W, W, W, W, W, W,
			W, W, W, W, W, W, s, s, s, s, s, s, s, s, s, e, e, e, s, s, s, s, s, s, s, s, s, W, W, W, W, W, W,
			W, W, W, W, W, W, s, s, s, s, s, s, s, s, s, s, s, s, s, s, s, s, s, s, s, s, s, W, W, W, W, W, W,
			W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W
	};

	private void buildLevel(){
		int pos = 0 + 0*width();

		short[] levelTiles = level;
		for (int i = 0; i < levelTiles.length; i++){
			if (levelTiles[i] != n) map[pos] = levelTiles[i];
			pos++;
		}
	}

	@Override
	public void occupyCell(Char ch) {

		super.occupyCell(ch);

		if (Party.isHero(ch) && !locked && !isCompleted && Party.allStanding(h -> h.pos < bottomDoor)) seal();
	}

	public Actor addRespawner(){ return null; }

	@Override
	protected void createMobs() {
	}

	@Override
	protected void createItems() {
		drop( new HandyBarricade().quantity(5), pointToCell(new Point(8, 30)) );
		drop( new HandyBarricade().quantity(5), pointToCell(new Point(24, 30)) );

		Random.pushGenerator(Random.Long());
		ArrayList<Item> bonesItems = Bones.get();
		if (bonesItems != null) {
			int pos;
			do {
				pos = randomRespawnCell(null);
			} while (pos == entrance());
			for (Item i : bonesItems) {
				drop(i, pos).setHauntedIfCursed().type = Heap.Type.REMAINS;
			}
		}
		Random.popGenerator();
	}

	public int randomCellPos() {
		return pointToCell(new Point(Random.Int(19)+7, Random.Int(19)+7));
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		int cell;
		do {
			cell = entrance() + PathFinder.NEIGHBOURS8[Random.Int(8)];
		} while (!passable[cell]
				|| (ch != null && Char.hasProp(ch, Char.Property.LARGE) && !openSpace[cell])
				|| Actor.findChar(cell) != null);
		return cell;
	}

	@Override
	public void seal() {
		if (locked || isCompleted) return;
		super.seal();

		Rebel boss = new Rebel();
		boss.guard = true;
		boss.state = boss.WANDERING;
		boss.pos = bossPos;
		GameScene.add( boss );
		boss.beckon(Party.nearestOrFirst(boss.pos).pos);

		if (heroFOV[boss.pos]) {
			boss.notice();
			boss.sprite.alpha( 0 );
			boss.sprite.parent.add( new AlphaTweener( boss.sprite, 1, 0.1f ) );
		}
		int doorPos = bottomDoor;
		Mob.holdAllies(this, doorPos);
		Mob.restoreAllies(this, Party.leader().pos, doorPos);

		set(bottomDoor, Terrain.LOCKED_DOOR);
		GameScene.updateMap(bottomDoor);
		Dungeon.observe();
	}

	@Override
	public void unseal() {
		super.unseal();

		set(topDoor, Terrain.UNLOCKED_EXIT);
		set(bottomDoor, Terrain.DOOR);
		GameScene.updateMap(topDoor);
		CellEmitter.get(topDoor).burst( Speck.factory( Speck.WOOL ), 8 );
		GameScene.updateMap(bottomDoor);
		isCompleted = true;

		Dungeon.observe();
	}

	private static final String ISCOMPLETED = "iscompleted";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(ISCOMPLETED, isCompleted);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		isCompleted = bundle.getBoolean( ISCOMPLETED );
	}

	@Override
	public boolean activateTransition(Hero hero, LevelTransition transition) {
		if (transition.type == LevelTransition.Type.REGULAR_EXIT){
			return isCompleted && LabsBranch.leave(this);
		}
		return super.activateTransition(hero, transition);
	}

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.WATER:
				return Messages.get(LabsLevel.class, "water_name");
			case Terrain.WALL_DECO:
				return Messages.get(LabsLevel.class, "wall_deco_name");
			case Terrain.STATUE:
				return Messages.get(LabsLevel.class, "statue_name");
			case Terrain.LOCKED_EXIT:
				return Messages.get(LabsLevel.class, "locked_exit_name");
			case Terrain.UNLOCKED_EXIT:
				return Messages.get(LabsLevel.class, "unlocked_exit_name");
			case Terrain.EMPTY_SP:
				return Messages.get(LabsLevel.class, "empty_sp_name");
			default:
				return super.tileName( tile );
		}
	}

	@Override
	public String tileDesc(int tile) {
		switch (tile) {
			case Terrain.ENTRANCE:
				return Messages.get(LabsLevel.class, "entrance_desc");
			case Terrain.EXIT:
				return Messages.get(LabsLevel.class, "exit_desc");
			case Terrain.EMPTY_DECO:
				return Messages.get(LabsLevel.class, "empty_deco_desc");
			case Terrain.EMPTY_SP:
				return Messages.get(LabsLevel.class, "empty_sp_desc");
			case Terrain.WALL_DECO:
				return Messages.get(LabsLevel.class, "wall_deco_desc");
			case Terrain.BOOKSHELF:
				return Messages.get(LabsLevel.class, "bookshelf_desc");
			case Terrain.STATUE:
				return Messages.get(LabsLevel.class, "statue_desc");
			case Terrain.LOCKED_EXIT:
				return Messages.get(LabsLevel.class, "locked_exit_desc");
			case Terrain.UNLOCKED_EXIT:
				return Messages.get(LabsLevel.class, "unlocked_exit_desc");
			default:
				return super.tileDesc( tile );
		}
	}
}
