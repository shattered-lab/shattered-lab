/*
 * Shattered Lab, content pack "Magic Ling: items".
 * PotionOfNoWater: from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), a fork of Shattered Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;

//a stand-alone potion (the fork's was a plain item): always known, fixed look. It dries up water within two
//cells, and sets afire and blinds whoever stands in the splash
public class PotionOfNoWater extends Potion {

	static {
		mustThrowPots.add(PotionOfNoWater.class);
	}

	{
		image = MLItemSheet.POTION_NO_WATER;
	}

	@Override
	public void reset() {
		super.reset();
		image = MLItemSheet.POTION_NO_WATER;
	}

	@Override
	public boolean isKnown() {
		return true;
	}

	@Override
	public void shatter(int cell) {
		if (Dungeon.level.heroFOV[cell]){
			splash(cell);
			Sample.INSTANCE.play(Assets.Sounds.SHATTER);
			Sample.INSTANCE.play(Assets.Sounds.BURNING);
		}
		Fire fire = (Fire) Dungeon.level.blobs.get(Fire.class);
		if (fire != null) fire.clear(cell);
		scorch(cell);

		int w = Dungeon.level.width();
		int cx = cell % w, cy = cell / w;
		for (int dx = -2; dx <= 2; dx++){
			for (int dy = -2; dy <= 2; dy++){
				if (Math.abs(dx) + Math.abs(dy) > 2) continue;
				int x = cx + dx, y = cy + dy;
				if (x < 0 || y < 0 || x >= w || y >= Dungeon.level.height()) continue;
				int c = x + y * w;
				if (Dungeon.level.water[c] && Dungeon.level.map[c] != Terrain.WALL){
					Level.set(c, Terrain.EMPTY_SP);
					GameScene.updateMap(c);
					if (c != cell) scorch(c);
				}
			}
		}
		Dungeon.observe();
	}

	private void scorch(int cell){
		Char ch = Actor.findChar(cell);
		if (ch != null){
			Buff.affect(ch, Burning.class).reignite(ch, 8f);
			Buff.affect(ch, Blindness.class, 8f);
			Splash.at(ch.sprite.center(), splashColor(), 5);
		} else {
			Splash.at(cell, splashColor(), 5);
		}
	}

	@Override
	public int value() {
		return 40 * quantity;
	}

	@Override
	public int energyVal() {
		return 8 * quantity;
	}
}
