/*
 * Shattered Lab, content pack "Sprouted: dew".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the tinkerer of the Fortress (F actors/mobs/npcs/Tinkerer3). For a toadstool he gives the dew vial room for
 * 300 drops and wings (SPLASH also makes the hero float), and teaches it WATER (WndTinkerer3).
 * He appears in the Fortress book level.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedState;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;

public class Tinkerer3 extends Tinkerer {

	@Override
	protected void offer( Toadstool toadstool ) {
		GameScene.show( new WndTinkerer3( this, toadstool ) );
	}

	//F WndTinkerer3.selectUpgrade
	public void upgrade() {
		SproutedState s = SproutedState.get();
		s.dewWater = true;
		s.wings = true;
		finish( Messages.get( this, "farewell", heroName() ) );
	}
}
