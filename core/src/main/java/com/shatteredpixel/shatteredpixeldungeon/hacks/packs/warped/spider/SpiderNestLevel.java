// From Warped Pixel Dungeon by GabriWar (GPLv3), based on Remixed Dungeon by NYRDS.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.spider;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b.SpiderNest;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.CavesPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

//Spider Nest, reimplemented from Remixed PD. Remixed ran it as nodes 6s-10s off the
//depth-5 boss, and crucially the branch LOOPS: descending past the deepest floor puts
//you back at the top, so it is a repeatable farm rather than a dead end.
public class SpiderNestLevel extends RegularLevel {

	public static final int SPIDER_BRANCH = SpiderBranch.ID;
	public static final int FIRST_DEPTH   = 6;
	public static final int LAST_DEPTH    = 10;

	{
		color1 = 0x3b2f4a;
		color2 = 0x6e6480;

		viewDistance = Math.min(6, viewDistance);
	}

	@Override
	public void playLevelMusic() {
		//the queen's fight seals the floor
		if (locked) {
			Music.INSTANCE.play( Assets.Music.CAVES_BOSS, true );
			return;
		}
		Music.INSTANCE.playTracks(
				CavesLevel.CAVES_TRACK_LIST,
				CavesLevel.CAVES_TRACK_CHANCES,
				false);
	}

	@Override
	public void seal() {
		if (!locked) {
			super.seal();
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					Music.INSTANCE.play( Assets.Music.CAVES_BOSS, true );
				}
			});
		}
	}

	@Override
	public void unseal() {
		if (locked) {
			super.unseal();
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					Music.INSTANCE.fadeOut(5f, new Callback() {
						@Override
						public void call() {
							playLevelMusic();
						}
					});
				}
			});
		}
	}

	@Override
	public String tilesTex() {
		return WarpedSpider.DIR + "tiles_spidernest.png";
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CAVES;
	}

	@Override
	protected int standardRooms(boolean forceMax) {
		//the nest widens the deeper it goes, as it did in Remixed
		int bonus = Dungeon.depth - FIRST_DEPTH;
		if (forceMax) return 8 + bonus;
		return 7 + Random.chances(new float[]{2, 1}) + bonus;
	}

	@Override
	protected int specialRooms(boolean forceMax) {
		if (forceMax) return 2;
		return 1 + Random.chances(new float[]{3, 1});
	}

	@Override
	protected Painter painter() {
		return new CavesPainter()
				.setWater(feeling == Feeling.WATER ? 0.55f : 0.15f, 5)
				.setGrass(feeling == Feeling.GRASS ? 0.60f : 0.35f, 4)
				.setTraps(nTraps(), trapClasses(), trapChances());
	}

	//The loop, which is the whole point of the nest: descending from the deepest floor
	//drops you back at the top instead of into the main dungeon, so it can be farmed.
	//RegularLevel's exit defaults to depth+1, so the transition is rewritten after build.
	@Override
	protected void createMobs() {
		super.createMobs();

		if (Dungeon.depth == LAST_DEPTH) {
			//the queen holds the bottom of the nest
			int qCell;
			do {
				qCell = randomRespawnCell( null );
			} while (qCell == -1);
			SpiderQueen queen = new SpiderQueen();
			queen.guard = true;
			queen.pos = qCell;
			mobs.add( queen );
		} else {
			//a rooted egg sac on the way down, one per floor
			int nCell;
			do {
				nCell = randomRespawnCell( null );
			} while (nCell == -1);
			SpiderNest nest = new SpiderNest();
			nest.pos = nCell;
			mobs.add( nest );
		}
	}

	@Override
	protected boolean build() {
		if (!super.build()) return false;

		addSilkPillars();

		for (LevelTransition t : transitions) {
			//the loop: descending from the deepest floor returns to the top of the nest
			if (t.type == LevelTransition.Type.REGULAR_EXIT && Dungeon.depth >= LAST_DEPTH) {
				boolean loop = ModRules.on("spider_loop");
				t.destDepth = loop ? FIRST_DEPTH : SpiderBranch.PRISON_DEPTH;
				t.destBranch = loop ? SPIDER_BRANCH : 0;
				t.destType = loop ? LevelTransition.Type.REGULAR_ENTRANCE : LevelTransition.Type.BRANCH_EXIT;
			}
			//climbing out of the top floor puts you back in the prison
			if (t.type == LevelTransition.Type.REGULAR_ENTRANCE && Dungeon.depth <= FIRST_DEPTH) {
				t.destDepth  = SpiderBranch.PRISON_DEPTH;
				t.destBranch = 0;
				t.destType   = LevelTransition.Type.BRANCH_EXIT;
			}
		}

		return true;
	}

	@Override
	public void restoreFromBundle(com.watabou.utils.Bundle bundle) {
		super.restoreFromBundle(bundle);
		addSilkPillars();
	}

	private void addSilkPillars() {
		for (int cell = width(); cell < length(); cell++) {
			if (map[cell] == Terrain.REGION_DECO || map[cell] == Terrain.REGION_DECO_ALT) {
				// Same SOLID flags; use a custom visual instead of the inherited grave art.
				map[cell] = Terrain.CUSTOM_DECO;
				SilkPillar pillar = new SilkPillar();
				pillar.pos(cell - width(), this);
				customTiles.add(pillar);
			}
		}
	}

	public static class SilkPillar extends com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap {
		public SilkPillar() {
			texture = WarpedSpider.DIR + "spider_silk_pillar.png";
			tileW = 1;
			tileH = 2;
		}
		@Override public com.watabou.noosa.Tilemap create() {
			com.watabou.noosa.Tilemap v = super.create();
			v.map(new int[]{0,1}, 1);
			return v;
		}
		@Override public String name(int x, int y) {
			return Messages.get(SpiderNestLevel.class, "region_deco_name");
		}
		@Override public String desc(int x, int y) {
			return Messages.get(SpiderNestLevel.class, "region_deco_desc");
		}
	}

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.HIGH_GRASS:
				return Messages.get(SpiderNestLevel.class, "high_grass_name");
			case Terrain.GRASS:
				return Messages.get(SpiderNestLevel.class, "grass_name");
			default:
				return super.tileName( tile );
		}
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.HIGH_GRASS:
				return Messages.get(SpiderNestLevel.class, "high_grass_desc");
			case Terrain.EMPTY_DECO:
				return Messages.get(SpiderNestLevel.class, "empty_deco_desc");
			default:
				return super.tileDesc( tile );
		}
	}

	@Override
	public boolean activateTransition(Hero hero, LevelTransition t){
		if (t.destBranch == 0 && SpiderBranch.leave(this)) return true;
		return super.activateTransition(hero,t);
	}

	@Override
	public Actor addRespawner(){
		SpiderBranch.arrived();
		return super.addRespawner();
	}
}
