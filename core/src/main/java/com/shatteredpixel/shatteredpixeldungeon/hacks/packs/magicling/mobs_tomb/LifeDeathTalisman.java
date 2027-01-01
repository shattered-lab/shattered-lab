/*
 * Shattered Lab, content pack "Magic Ling: tomb monsters".
 * LifeDeathTalisman: from Magic Ling Pixel Dungeon by LingASDJ (GPLv3). Turns the hero's death damage around: 30%
 * become 70%, 0% become 100%.
 * Change from the fork: its towers of the dead dropped it; here one waits in BZMDR's hall, where death damage is.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_tomb;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bzmdr.DeathDamage;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public class LifeDeathTalisman extends Item {

	public static final String AC_USE = "USE";

	{
		image = TombSheet.TALISMAN;
		stackable = true;
		defaultAction = AC_USE;
	}

	@Override
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_USE );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ){
		super.execute( hero, action );
		if (!AC_USE.equals( action )) return;
		detach( hero.belongings.backpack );
		hero.sprite.operate( hero.pos );
		Sample.INSTANCE.play( Assets.Sounds.READ );
		GLog.i( Messages.get( this, "used", DeathDamage.reverse( hero ) ) );
		hero.spendAndNext( 1f );
	}

	@Override
	public boolean isUpgradable(){ return false; }

	@Override
	public boolean isIdentified(){ return true; }

	@Override
	public int value(){ return 40 * quantity; }
}
