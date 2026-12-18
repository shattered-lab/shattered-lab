/*
 * Shattered Lab, content pack "Re-ARranged: firearms".
 * BulletBelt: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), also in Warped Pixel Dungeon
 * (GabriWar). Used, it turns into 50 to 70 bullets in the backpack, and up to 20 more for the Gunner
 * (pack rearranged_gunner).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class BulletBelt extends Item {

	public static final String AC_USE = "USE";

	{
		image = GunSheet.BULLET_BELT;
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
			n += GunTalents.beltBonus( hero ); //the Gunner gets up to 20 more
			BulletItem bullets = new BulletItem( n );
			if (!bullets.collect()) {
				Dungeon.level.drop( bullets, hero.pos ).sprite.drop();
			}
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
