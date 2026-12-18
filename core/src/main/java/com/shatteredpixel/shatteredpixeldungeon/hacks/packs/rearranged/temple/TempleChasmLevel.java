package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.temple;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Rect;

public class TempleChasmLevel extends Level {

	{
		color1 = 0x64bb4c;
		color2 = 0x569545;
	}

	public void playLevelMusic(){
		Music.INSTANCE.play(Assets.Music.CAVES_TENSE, true);
	}

	public static final int WIDTH = 7;
	public static final int HEIGHT = 7;
	Rect rect = new Rect(0, 0, WIDTH, HEIGHT);

	private int entranceCell() {
		return (int)(WIDTH/2f)+WIDTH*(HEIGHT-4);
	}

	private int centerCell() {
		return (int)(WIDTH/2f)+WIDTH*(int)(WIDTH/2f);
	}

	@Override
	protected boolean build() {
		setSize(WIDTH, HEIGHT);

		transitions.add(new LevelTransition(this,
				entranceCell(),
				LevelTransition.Type.BRANCH_ENTRANCE,
				TempleBranch.TEMPLE,
				TempleBranch.ID,
				LevelTransition.Type.BRANCH_ENTRANCE));

		Painter.fill(this, rect, Terrain.WALL);
		Painter.fill(this, rect, 1, Terrain.EMPTY);
		Painter.set(this, centerCell(), Terrain.ENTRANCE);
		return true;
	}

	@Override
	public String tilesTex() {
		return RearrangedTemple.DIR+"tiles_temple.png";
	}

	@Override
	public String waterTex() {
		return RearrangedTemple.DIR+"water0_temple.png";
	}

	@Override
	protected void createMobs() {

	}

	@Override
	protected void createItems() {

	}
}
