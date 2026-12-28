/*
 * Shattered Lab, content pack "Sprouted: dew".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the tinkerer of floor 2 (F actors/mobs/npcs/Tinkerer1), J Mertens, placed with the rule "Dew Draw"
 * (DewDraw.postCreate). For a toadstool he upgrades the dew vial one of two ways (WndTinkerer): WATER
 * (SproutedState.dewWater), or Dew Draw (SproutedState.dewDraw), for which he also gives a head start of 500 moves
 * and 100 turns of dew charge.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedState;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class Tinkerer1 extends Tinkerer {

	public static final int WATER = 1, DRAW = 2;

	@Override
	protected void offer( Toadstool toadstool ) {
		GameScene.show( new WndTinkerer( this, toadstool ) );
	}

	//F WndTinkerer.selectUpgrade
	public void choose( int type ) {
		SproutedState s = SproutedState.get();
		if (type == DRAW) {
			s.dewDraw = true;
			finish( Messages.get( this, "farewell_draw", heroName() ) );
			s.drawSpare = DewDraw.HEAD_START;
			Buff.prolong( Dungeon.hero(), Dewcharge.class, Dewcharge.DURATION + 50 );
			GLog.p( Messages.get( DewDraw.class, "charged" ) );
		} else {
			s.dewWater = true;
			finish( Messages.get( this, "farewell", heroName() ) );
		}
	}
}
