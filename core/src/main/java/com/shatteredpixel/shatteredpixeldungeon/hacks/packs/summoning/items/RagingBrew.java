/*
 * Shattered Lab, content pack "Summoning: items".
 * RagingBrew: from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Brew: shatters into a quickly fading cloud of adrenaline. The fork's version grew with a talent this game lacks.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.Brew;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;

public class RagingBrew extends Brew {

	{
		image = SummonSheet.BREW_RAGING;
	}

	@Override
	public void reset() {
		super.reset();
		image = SummonSheet.BREW_RAGING;
	}

	@Override
	public void shatter(int cell) {
		if (Dungeon.level.heroFOV[cell]) {
			splash(cell);
			Sample.INSTANCE.play(Assets.Sounds.SHATTER);
		}
		GameScene.add(Blob.seed(cell, 400, AdrenalineGas.class));
	}

	@Override
	public int value() {
		return quantity * 50;
	}

	@Override
	public int energyVal() {
		return quantity * 10;
	}
}
