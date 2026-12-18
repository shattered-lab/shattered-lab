/*
 * Shattered Lab, content pack "Sprouted: dew".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the yellow, red and violet dewdrops (F items/YellowDewdrop, RedDewdrop, VioletDewdrop, three copies of
 * Dewdrop in the fork).
 *
 * A dew vial with room takes a coloured drop at its worth (2, 5, 50; F DewVial.collectDew). Without a vial,
 * or with a full one, the fork heals n + (depth-1)/5 HP where a plain drop heals 1 + (depth-1)/5: n is 2 for
 * yellow, 5 for red and 2 again for violet (a slip in the fork, kept: it only makes the violet drop modest
 * outside the vial). Here such a drop works as n plain dewdrops: n drops of waterskin, or n drops of healing.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Dewdrop;
import com.shatteredpixel.shatteredpixeldungeon.items.Waterskin;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;

public abstract class ColouredDewdrop extends Dewdrop {

	//drops in a dew vial
	public abstract int vialUnits();

	//plain dewdrops it stands for without a vial
	public abstract int dropUnits();

	@Override
	public boolean doPickUp( Hero hero, int pos ) {

		Catalog.setSeen( getClass() );
		Statistics.itemTypesDiscovered.add( getClass() );

		if (SproutedDew.pickUp( this, hero, pos )) return true;

		int n = dropUnits() * quantity;
		Waterskin flask = hero.belongings.getItem( Waterskin.class );

		if (flask != null && !flask.isFull()) {

			//the waterskin adds the drop's quantity: for this one pick-up it is the plain drops it stands for
			int q = quantity;
			quantity = n;
			flask.collectDew( this );
			quantity = q;
			GameScene.pickUp( this, pos );

		} else {

			int terr = Dungeon.level.map[pos];
			if (!consumeDew( n, hero, terr == Terrain.ENTRANCE || terr == Terrain.ENTRANCE_SP
					|| terr == Terrain.EXIT || terr == Terrain.UNLOCKED_EXIT )) {
				return false;
			} else {
				Catalog.countUse( getClass() );
			}

		}

		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.archer.ArcherClass.dewdrop( hero ); //as the game's own dewdrop
		Sample.INSTANCE.play( Assets.Sounds.DEWDROP );
		hero.spendAndNext( pickupDelay() );

		return true;
	}
}
