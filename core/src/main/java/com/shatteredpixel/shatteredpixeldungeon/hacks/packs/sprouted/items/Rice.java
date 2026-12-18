/*
 * Shattered Lab, content pack "Sprouted: loose items".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F items/Rice.java): a grain of magic rice, found in the Fortress (the book of the living's level). MAKE
 * DUMPLINGS gives a rice ball (warped_missiles RiceBall) in 1 turn; MAKE DUMPLING BOMB gives a dumpling bomb
 * (warped_arcana DumplingBomb) in 4 turns and counts as 5 dumplings. Past 150 dumplings the rice looks dull,
 * past 175 it cracks, past 200 it crumbles. Picking it up in the Fortress wakes the level's onis.
 * Port notes: the fork counts the dumplings of the whole run (Statistics.ballsCooked); here each grain keeps
 * its own count. The fork's cooking also spent a pick-up turn for the dish; here it takes the fork's 1 and 4
 * turns. The Fortress is told by its level class (the fork's depth 32).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys.FortressLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.arcana.DumplingBomb;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.missiles.RiceBall;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class Rice extends Item {

	public static final String AC_COOK = "COOK";
	public static final String AC_COOKBOMB = "COOKBOMB";

	public static final float TIME_TO_COOK = 1;
	public static final float TIME_TO_COOK_BOMB = 4;

	public static final int BOMB_COST = 5;
	public static final int MAX_COOKED = 200;

	{
		image = ItemSheet.RICE;
		stackable = false;
		defaultAction = AC_COOK;
	}

	//dumplings made with this grain
	public int cooked = 0;

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_COOK );
		actions.add( AC_COOKBOMB );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		if (action.equals( AC_COOK )) {
			cook( hero, rice(), 1, TIME_TO_COOK );
		} else if (action.equals( AC_COOKBOMB )) {
			cook( hero, new DumplingBomb(), BOMB_COST, TIME_TO_COOK_BOMB );
		} else {
			super.execute( hero, action );
		}
	}

	//one rice ball; all cooked balls are one set, so they stack
	public static RiceBall rice() {
		RiceBall ball = new RiceBall();
		ball.quantity( 1 );
		ball.setID = RiceBall.class.getSimpleName().hashCode();
		return ball;
	}

	private void cook( Hero hero, Item dish, int cost, float time ) {
		hero.spend( time );
		hero.busy();
		hero.sprite.operate( hero.pos );

		if (dish.collect()) {
			GLog.i( Messages.get( Hero.class, "you_now_have", dish.name() ) );
		} else {
			Dungeon.level.drop( dish, hero.pos ).sprite.drop();
		}
		cooked += cost;

		if (cooked > MAX_COOKED) {
			detach( hero.belongings.backpack );
			GLog.n( Messages.get( this, "crumbles" ) );
		} else if (cooked > 175) {
			GLog.n( Messages.get( this, "cracking" ) );
		} else if (cooked > 150) {
			GLog.n( Messages.get( this, "dull" ) );
		}
		updateQuickslot();
	}

	@Override
	public boolean doPickUp( Hero hero, int pos ) {
		if (!super.doPickUp( hero, pos )) return false;
		if (Dungeon.level instanceof FortressLevel) {
			for (Mob mob : Dungeon.level.mobs) {
				mob.beckon( hero.pos );
			}
			GLog.w( Messages.get( this, "oni" ) );
			CellEmitter.center( hero.pos ).start( Speck.factory( Speck.SCREAM ), 0.3f, 3 );
			Sample.INSTANCE.play( Assets.Sounds.CHALLENGE );
		}
		return true;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public int value() {
		return 10 * quantity;
	}

	private static final String COOKED = "cooked";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( COOKED, cooked );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		cooked = bundle.getInt( COOKED );
	}
}
