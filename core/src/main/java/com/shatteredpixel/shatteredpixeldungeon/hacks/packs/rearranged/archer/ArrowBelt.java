/*
 * Shattered Lab, content pack "Re-ARranged: Archer".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * ArrowBelt: the fork's bullet belt, the archer's start ammunition (he begins with three). Used, it turns
 * into 50 to 70 arrows in the backpack.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.archer;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class ArrowBelt extends Item {

	public static final String AC_USE = "USE";

	{
		image = ArcherSheet.ARROW_BELT;
		defaultAction = AC_USE;
		stackable = true;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_USE );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute( hero, action );
		if (action.equals( AC_USE )) {
			detach( hero.belongings.backpack );
			hero.sprite.operate( hero.pos );
			Sample.INSTANCE.play( Assets.Sounds.UNLOCK );

			int n = Random.IntRange( 50, 70 );
			ArrowItem.give( hero, n );
			GLog.i( Messages.get( this, "unpacked", n ) );

			hero.busy();
			hero.spendAndNext( Actor.TICK );
		}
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
		return 5 * quantity;
	}
}
