// From Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged and Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.labs;

import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;

public class ParalysisTrap extends Trap {

	{
		color = YELLOW;
		shape = GRILL;
	}

	@Override
	public void activate() {

		GameScene.add(Blob.seed(pos, 150 + 10 * (Dungeon.depth + 5), ParalyticGas.class));
		Sample.INSTANCE.play(Assets.Sounds.GAS);

	}
}
