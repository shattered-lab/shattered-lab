// From Warped Pixel Dungeon by GabriWar (GPLv3), based on Remixed Dungeon by NYRDS.
// Adapted for Magic Ling Boss Rush in Shattered Lab.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.spider.SpiderNestLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.spider.SpiderQueen;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.spider.WarpedSpider;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.CavesPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

//Boss Rush arena for SpiderQueen on branch 0 (default REGULAR_ENTRANCE/REGULAR_EXIT transitions).
public class RushQueenLevel extends RegularLevel {

	{
		color1 = 0x3b2f4a;
		color2 = 0x6e6480;
		viewDistance = Math.min(6, viewDistance);
	}

	@Override
	public void playLevelMusic() {
		if (locked) {
			Music.INSTANCE.play(Assets.Music.CAVES_BOSS, true);
			return;
		}
		Music.INSTANCE.playTracks(CavesLevel.CAVES_TRACK_LIST, CavesLevel.CAVES_TRACK_CHANCES, false);
	}

	@Override
	public void seal() {
		if (!locked) {
			super.seal();
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					Music.INSTANCE.play(Assets.Music.CAVES_BOSS, true);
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
		return 6;
	}

	@Override
	protected int specialRooms(boolean forceMax) {
		return 1;
	}

	@Override
	public int mobLimit() {
		return 0;
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

	@Override
	protected Painter painter() {
		return new CavesPainter()
				.setWater(feeling == Feeling.WATER ? 0.55f : 0.15f, 5)
				.setGrass(feeling == Feeling.GRASS ? 0.60f : 0.35f, 4)
				.setTraps(nTraps(), trapClasses(), trapChances());
	}

	@Override
	protected void createMobs() {
		int qCell = -1;
		for (int i = 0; i < 60; i++) {
			int c = randomRespawnCell(null);
			if (c != -1 && c != entrance()) {
				qCell = c;
				break;
			}
		}
		if (qCell == -1) {
			qCell = exit();
		}
		SpiderQueen queen = new SpiderQueen();
		queen.guard = true;
		queen.pos = qCell;
		mobs.add(queen);
	}

	@Override
	protected void createItems() {
	}

	@Override
	protected boolean build() {
		if (!super.build()) return false;
		addSilkPillars();
		return true;
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		addSilkPillars();
	}

	private void addSilkPillars() {
		for (int cell = width(); cell < length(); cell++) {
			if (map[cell] == Terrain.REGION_DECO || map[cell] == Terrain.REGION_DECO_ALT) {
				map[cell] = Terrain.CUSTOM_DECO;
				SpiderNestLevel.SilkPillar pillar = new SpiderNestLevel.SilkPillar();
				pillar.pos(cell - width(), this);
				customTiles.add(pillar);
			}
		}
	}

	@Override
	public boolean activateTransition(Hero hero, LevelTransition transition) {
		return RushArenas.activate(this, transition);
	}

	@Override
	public String tileName(int tile) {
		switch (tile) {
			case Terrain.HIGH_GRASS:
				return Messages.get(SpiderNestLevel.class, "high_grass_name");
			case Terrain.GRASS:
				return Messages.get(SpiderNestLevel.class, "grass_name");
			default:
				return super.tileName(tile);
		}
	}

	@Override
	public String tileDesc(int tile) {
		switch (tile) {
			case Terrain.HIGH_GRASS:
				return Messages.get(SpiderNestLevel.class, "high_grass_desc");
			case Terrain.EMPTY_DECO:
				return Messages.get(SpiderNestLevel.class, "empty_deco_desc");
			default:
				return super.tileDesc(tile);
		}
	}
}
