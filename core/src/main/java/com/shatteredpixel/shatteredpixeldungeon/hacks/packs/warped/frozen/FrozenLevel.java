/*
 * Shattered Lab, content pack "Warped: Frozen Caves".
 * FrozenLevel: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon by Evan
 * Debenham), which rebuilt it from Unleashed Pixel Dungeon (FthrNature). The ice cave floors 21 to 24:
 * cave rooms, wetter than the caves, the ice tiles, snowfall and dripping meltwater. Floor 21 holds the
 * caged kobold, floor 23 the ice guardian core ringed by its guardians.
 *
 * Changes from the fork: no ambience or climate (Warped-only systems), a frost-heavy trap list instead of
 * the default worn dart traps, and the first floor's stairs up lead back where the hero came in.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.frozen;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.CavesPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ChillingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FrostTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GatewayTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GrippingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GuardianTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.RockfallTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.StormTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.SummoningTrap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.ColorMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

public class FrozenLevel extends RegularLevel {

	{
		color1 = 0x484876;
		color2 = 0x4b5999;
	}

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.playTracks(CavesLevel.CAVES_TRACK_LIST, CavesLevel.CAVES_TRACK_CHANCES, false);
	}

	@Override
	public String tilesTex() {
		return FrozenSprites.DIR + "tiles_frozen.png";
	}

	@Override
	public String waterTex() {
		return FrozenSprites.DIR + "water_frozen.png";
	}

	@Override
	protected int standardRooms(boolean forceMax) {
		if (forceMax) return 9;
		//8 to 9, average 8.33
		return 8 + Random.chances(new float[]{2, 1});
	}

	@Override
	protected int specialRooms(boolean forceMax) {
		if (forceMax) return 3;
		//2 to 3, average 2.2
		return 2 + Random.chances(new float[]{4, 1});
	}

	//markedly wetter than the caves (meltwater), sparsely grassed
	@Override
	protected Painter painter() {
		return new CavesPainter()
				.setWater(feeling == Feeling.WATER ? 0.90f : 0.45f, 6)
				.setGrass(feeling == Feeling.GRASS ? 0.55f : 0.10f, 3)
				.setTraps(nTraps(), trapClasses(), trapChances());
	}

	@Override
	protected Class<?>[] trapClasses() {
		return new Class[]{
				FrostTrap.class, ChillingTrap.class, StormTrap.class, RockfallTrap.class,
				GrippingTrap.class, GuardianTrap.class, SummoningTrap.class, GatewayTrap.class};
	}

	@Override
	protected float[] trapChances() {
		return new float[]{
				4, 4, 2, 2,
				1, 1, 1, 1};
	}

	@Override
	protected boolean build() {
		if (!super.build()) return false;

		//the first floor's stairs up lead out of the branch: to the opening on Halls floor 22 (activateTransition
		//sends a hero who came through the Library gate back there instead)
		if (Dungeon.depth == FrozenBranch.FIRST) {
			for (LevelTransition t : transitions) {
				if (t.type == LevelTransition.Type.REGULAR_ENTRANCE) {
					t.destDepth = FrozenBranch.HALLS_DEPTH;
					t.destBranch = 0;
					t.destType = LevelTransition.Type.BRANCH_EXIT;
				}
			}
		}
		return true;
	}

	@Override
	public boolean activateTransition(Hero hero, LevelTransition transition) {
		if (Dungeon.depth == FrozenBranch.FIRST && transition.type == LevelTransition.Type.REGULAR_ENTRANCE
				&& FrozenBranch.leave(this)) {
			return true;
		}
		return super.activateTransition(hero, transition);
	}

	//called on every arrival (Dungeon.switchLevel): notes the way in
	@Override
	public Actor addRespawner() {
		FrozenBranch.arrived();
		return super.addRespawner();
	}

	@Override
	protected void createMobs() {
		super.createMobs();

		//the guardian core sits mid-branch, ringed by four guardians
		if (Dungeon.depth == FrozenBranch.GUARDIAN) {
			int coreCell = openCell(8);
			if (coreCell != -1) {
				IceGuardianCore core = new IceGuardianCore();
				core.pos = coreCell;
				mobs.add(core);

				int placed = 0;
				for (int i : PathFinder.NEIGHBOURS8) {
					if (placed >= IceGuardianCore.MAX_GUARDIANS) break;
					int c = coreCell + i;
					if (c >= 0 && c < length() && passable[c] && !solid[c] && findMob(c) == null && !onTransition(c)) {
						IceGuardian g = new IceGuardian();
						g.pos = c;
						mobs.add(g);
						placed++;
					}
				}
			}
		}

		//the caged kobold, on the branch's first floor (made once per run, as the floor is)
		if (Dungeon.depth == FrozenBranch.FIRST) {
			int cell = openCell(3);
			if (cell != -1) {
				CagedKobold npc = new CagedKobold();
				npc.pos = cell;
				mobs.add(npc);
			}
		}
	}

	//a free floor cell in open space away from the arrival room, so a cage or the core never plugs a
	//corridor or the stairs. Changed from the fork: it also wants this many free cells around it, so the
	//core gets its whole ring of guardians and room to reform them (the fork's pick could leave it one)
	private int openCell(int room) {
		int best = -1, bestFree = -1;
		for (int tries = 0; tries < 300; tries++) {
			int cell = randomRespawnCell(null);
			if (cell == -1 || findMob(cell) != null || onTransition(cell)) continue;
			int free = freeAround(cell);
			if (openSpace[cell] && free >= room) return cell;
			if (free > bestFree) {
				best = cell;
				bestFree = free;
			}
		}
		return best;
	}

	private int freeAround(int cell) {
		int n = 0;
		for (int i : PathFinder.NEIGHBOURS8) {
			int c = cell + i;
			if (c >= 0 && c < length() && passable[c] && !solid[c] && findMob(c) == null && !onTransition(c)) n++;
		}
		return n;
	}

	//getTransition(cell) reads Dungeon.level, which is still null while this floor is being made
	private boolean onTransition(int cell) {
		Point p = cellToPoint(cell);
		for (LevelTransition t : transitions) {
			if (t.inside(p)) return true;
		}
		return false;
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		addFrozenVisuals(this, visuals);
		return visuals;
	}

	//snowfall over the floor, and meltwater dripping from the ice seams in the walls
	public static void addFrozenVisuals(Level level, Group group) {
		group.add(new Snowfall(level));
		for (int i = 0; i < level.length(); i++) {
			if (level.map[i] == Terrain.WALL_DECO) group.add(new Melt(i));
		}
	}

	private static class Snowfall extends Emitter {

		Snowfall(Level level) {
			super();
			pos(0, 0, level.width() * DungeonTilemap.SIZE, level.height() * DungeonTilemap.SIZE);
			pour(Snowflake.FACTORY, 0.15f);
		}
	}

	//a flake drifting down with a little sideways wobble (the fork's flakes follow its weather system)
	public static class Snowflake extends PixelParticle {

		public static final Emitter.Factory FACTORY = new Emitter.Factory() {
			@Override
			public void emit(Emitter emitter, int index, float x, float y) {
				((Snowflake) emitter.recycle(Snowflake.class)).reset(x, y);
			}
		};

		private float phase;

		public Snowflake() {
			super();
		}

		public void reset(float x, float y) {
			revive();
			this.x = x;
			this.y = y;
			left = lifespan = Random.Float(3f, 6f);
			color(Random.Float() < 0.8f ? 0xFFFFFF : 0xE4EEFF);
			size(Random.Float() < 0.75f ? 1 : 2);
			speed.set(Random.Float(-2, 2), Random.Float(6, 14));
			phase = Random.Float(6.28f);
		}

		@Override
		public void update() {
			super.update();
			phase += 0.05f;
			x += (float) Math.sin(phase) * 0.15f;
			float p = left / lifespan;
			am = (p > 0.8f ? (1 - p) * 5 : p < 0.3f ? p / 0.3f : 1f) * 0.8f;
		}
	}

	private static class Melt extends Emitter {

		private final int pos;

		Melt(int pos) {
			super();
			this.pos = pos;
			PointF p = DungeonTilemap.tileCenterToWorld(pos);
			pos(p.x - 2, p.y + 1, 4, 0);
			pour(FrostDrip.FACTORY, 0.06f);
		}

		@Override
		public void update() {
			//its wall broken (a pick, a bomb): the melt stops
			if (Dungeon.level == null || pos >= Dungeon.level.length() || Dungeon.level.map[pos] != Terrain.WALL_DECO) {
				killAndErase();
				destroy();
				return;
			}
			if (visible = (pos < Dungeon.level.heroFOV.length && Dungeon.level.heroFOV[pos])) {
				super.update();
			}
		}
	}

	public static final class FrostDrip extends PixelParticle {

		public static final Emitter.Factory FACTORY = new Emitter.Factory() {
			@Override
			public void emit(Emitter emitter, int index, float x, float y) {
				((FrostDrip) emitter.recycle(FrostDrip.class)).reset(x, y);
			}
		};

		public FrostDrip() {
			super();
			acc.y = 50;
			am = 0.5f;
			color(ColorMath.random(0xc8e5f2, 0x4e78a0));
			size(2);
		}

		public void reset(float x, float y) {
			revive();
			this.x = x;
			this.y = y;
			speed.set(Random.Float(-2, +2), 0);
			left = lifespan = 0.5f;
		}
	}

	@Override
	public String tileName(int tile) {
		switch (tile) {
			case Terrain.REGION_DECO:
			case Terrain.REGION_DECO_ALT:
				return Messages.get(FrozenLevel.class, "region_deco_name");
			case Terrain.STATUE:
			case Terrain.STATUE_SP:
				return Messages.get(FrozenLevel.class, "statue_name");
			case Terrain.WATER:
				return Messages.get(FrozenLevel.class, "water_name");
			case Terrain.GRASS:
				return Messages.get(FrozenLevel.class, "grass_name");
			case Terrain.HIGH_GRASS:
				return Messages.get(FrozenLevel.class, "high_grass_name");
			default:
				return super.tileName(tile);
		}
	}

	@Override
	public String tileDesc(int tile) {
		switch (tile) {
			case Terrain.REGION_DECO:
			case Terrain.REGION_DECO_ALT:
				return Messages.get(FrozenLevel.class, "region_deco_desc");
			case Terrain.STATUE:
			case Terrain.STATUE_SP:
				return Messages.get(FrozenLevel.class, "statue_desc");
			case Terrain.WATER:
				return Messages.get(FrozenLevel.class, "water_desc");
			case Terrain.EMPTY_DECO:
				return Messages.get(FrozenLevel.class, "empty_deco_desc");
			case Terrain.WALL_DECO:
				return Messages.get(FrozenLevel.class, "wall_deco_desc");
			default:
				return super.tileDesc(tile);
		}
	}
}
