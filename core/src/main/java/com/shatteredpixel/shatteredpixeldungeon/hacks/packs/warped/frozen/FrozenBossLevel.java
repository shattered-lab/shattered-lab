/*
 * Shattered Lab, content pack "Warped: Frozen Caves".
 * FrozenBossLevel: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon by Evan
 * Debenham). The branch's last floor, depth 25: a round hall of ice with the demon lord on a dais at its
 * heart, six ice pillars for cover from his breath, icy pools, a short hall in from the south and the
 * locked way out to the north. Stepping into the hall wakes him and seals the floor; his death unseals
 * it and opens the way out, which leads where the hero came in (the Library or Halls floor 22).
 *
 * Changes from the fork: frozen water (a Warped-only terrain) is icy water; no badge flags; the exit opens
 * when the demon lord dies instead of taking a worn key (the game's worn key is a main dungeon key).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.frozen;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Patch;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;

public class FrozenBossLevel extends Level {

	{
		color1 = 0x484876;
		color2 = 0x4b5999;
		viewDistance = 8;
	}

	public static final int WIDTH = 33;
	public static final int HEIGHT = 33;

	public static final int CX = 16;
	public static final int CY = 15;
	public static final int RADIUS = 8;

	@Override
	public String tilesTex() {
		return FrozenSprites.DIR + "tiles_frozen.png";
	}

	@Override
	public String waterTex() {
		return FrozenSprites.DIR + "water_frozen.png";
	}

	private int cell(int x, int y) {
		return x + y * width();
	}

	public int bossCell() {
		return cell(CX, CY);
	}

	public int exitCell() {
		return cell(CX, CY - RADIUS - 3);
	}

	public boolean insideArena(int pos) {
		int dx = pos % width() - CX, dy = pos / width() - CY;
		return dx * dx + dy * dy <= RADIUS * RADIUS + RADIUS;
	}

	@Override
	protected boolean build() {

		setSize(WIDTH, HEIGHT);
		Painter.fill(this, 0, 0, WIDTH, HEIGHT, Terrain.WALL);

		boolean[] pools = Patch.generate(WIDTH, HEIGHT, 0.35f, 4, true);
		for (int y = 0; y < HEIGHT; y++) {
			for (int x = 0; x < WIDTH; x++) {
				int dx = x - CX, dy = y - CY, d2 = dx * dx + dy * dy;
				if (d2 > RADIUS * RADIUS + RADIUS) continue;
				if (d2 <= 5) {
					map[cell(x, y)] = Terrain.EMPTY_SP;
				} else if (d2 >= 16 && pools[cell(x, y)]) {
					map[cell(x, y)] = Terrain.WATER;
				} else {
					map[cell(x, y)] = Terrain.EMPTY;
				}
			}
		}

		//six ice pillars in a ring around the dais
		for (int i = 0; i < 6; i++) {
			double a = Math.toRadians(30 + 60 * i);
			int px = CX + (int) Math.round(5 * Math.cos(a));
			int py = CY + (int) Math.round(5 * Math.sin(a));
			map[cell(px, py)] = Terrain.WALL_DECO;
		}

		//frozen braziers just inside the wall, east and west
		map[cell(CX - RADIUS + 1, CY)] = Terrain.STATUE_SP;
		map[cell(CX + RADIUS - 1, CY)] = Terrain.STATUE_SP;

		//south: a short hall and the chamber holding the way back up
		for (int y = CY + RADIUS; y <= CY + RADIUS + 2; y++) {
			map[cell(CX, y)] = Terrain.EMPTY;
		}
		Painter.fill(this, CX - 2, CY + RADIUS + 3, 5, 4, Terrain.EMPTY);
		int entrancePos = cell(CX, CY + RADIUS + 5);
		map[entrancePos] = Terrain.ENTRANCE;
		transitions.add(new LevelTransition(this, entrancePos, LevelTransition.Type.REGULAR_ENTRANCE));

		//north: the locked way out, at the end of a short passage behind the dais. It leads to the opening
		//on Halls floor 22, or back to the Library (activateTransition)
		for (int y = CY - RADIUS - 2; y <= CY - RADIUS; y++) {
			map[cell(CX, y)] = Terrain.EMPTY;
		}
		map[exitCell()] = Terrain.LOCKED_EXIT;
		transitions.add(new LevelTransition(this, exitCell(), LevelTransition.Type.REGULAR_EXIT,
				FrozenBranch.HALLS_DEPTH, 0, LevelTransition.Type.BRANCH_EXIT));

		return true;
	}

	@Override
	protected void createMobs() {
		DemonLord boss = new DemonLord();
		boss.pos = bossCell();
		mobs.add(boss);
	}

	@Override
	protected void createItems() {
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

	@Override
	public int randomRespawnCell(Char ch) {
		return -1;
	}

	//the demon lord is dead: the way out opens
	public void openExit() {
		if (map[exitCell()] == Terrain.LOCKED_EXIT) {
			Level.set(exitCell(), Terrain.UNLOCKED_EXIT);
			GameScene.updateMap(exitCell());
		}
	}

	@Override
	public boolean activateTransition(Hero hero, LevelTransition transition) {
		if (transition.type == LevelTransition.Type.REGULAR_EXIT) {
			if (map[exitCell()] == Terrain.LOCKED_EXIT) return false;
			if (FrozenBranch.leave(this)) return true;
		}
		return super.activateTransition(hero, transition);
	}

	@Override
	public void occupyCell(Char ch) {
		super.occupyCell(ch);

		if (Party.isHero(ch) && !locked && insideArena(ch.pos)) {
			for (Mob mob : mobs.toArray(new Mob[0])) {
				if (mob instanceof DemonLord && mob.isAlive() && mob.state != mob.HUNTING) {
					mob.state = mob.HUNTING;
					mob.notice();
					break;
				}
			}
		}
	}

	private boolean bossAlive() {
		for (Mob mob : mobs) {
			if (mob instanceof DemonLord && mob.isAlive()) return true;
		}
		return false;
	}

	@Override
	public void playLevelMusic() {
		if (locked) {
			Music.INSTANCE.play(Assets.Music.HALLS_BOSS, true);
		} else if (bossAlive()) {
			Music.INSTANCE.end();
		} else {
			Music.INSTANCE.playTracks(CavesLevel.CAVES_TRACK_LIST, CavesLevel.CAVES_TRACK_CHANCES, false);
		}
	}

	@Override
	public void seal() {
		if (locked) return;
		super.seal();
		Game.runOnRenderThread(() -> Music.INSTANCE.play(Assets.Music.HALLS_BOSS, true));
	}

	@Override
	public void unseal() {
		if (!locked) return;
		super.unseal();
		Game.runOnRenderThread(() -> Music.INSTANCE.fadeOut(5f, () -> Music.INSTANCE.end()));
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		FrozenLevel.addFrozenVisuals(this, visuals);
		return visuals;
	}

	@Override
	public String tileName(int tile) {
		switch (tile) {
			case Terrain.STATUE:
			case Terrain.STATUE_SP:
				return Messages.get(FrozenLevel.class, "statue_name");
			case Terrain.WATER:
				return Messages.get(FrozenLevel.class, "water_name");
			default:
				return super.tileName(tile);
		}
	}

	@Override
	public String tileDesc(int tile) {
		switch (tile) {
			case Terrain.STATUE:
			case Terrain.STATUE_SP:
				return Messages.get(FrozenLevel.class, "statue_desc");
			case Terrain.WATER:
				return Messages.get(FrozenLevel.class, "water_desc");
			case Terrain.WALL_DECO:
				return Messages.get(FrozenBossLevel.class, "pillar_desc");
			case Terrain.LOCKED_EXIT:
				return Messages.get(FrozenBossLevel.class, "locked_exit_desc");
			default:
				return super.tileDesc(tile);
		}
	}
}
