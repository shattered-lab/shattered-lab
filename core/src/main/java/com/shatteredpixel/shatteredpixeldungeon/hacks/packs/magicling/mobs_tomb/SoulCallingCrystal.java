/*
 * Shattered Lab, content pack "Magic Ling: tomb monsters".
 * SoulCallingCrystal: from Magic Ling Pixel Dungeon by LingASDJ (GPLv3). Brings back one piece of a stolen soul
 * (StolenSoul): a piece that is gone for good first, then one a thief still carries.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_tomb;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public class SoulCallingCrystal extends Item {

	public static final String AC_USE = "USE";

	{
		image = TombSheet.SOUL_CRYSTAL;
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
		if (!StolenSoul.call( hero )){
			GLog.w( Messages.get( this, "no_lost_soul" ) );
			return;
		}
		detach( hero.belongings.backpack );
		hero.sprite.operate( hero.pos );
		hero.sprite.emitter().start( Speck.factory( Speck.LIGHT ), 0.2f, 3 );
		Sample.INSTANCE.play( Assets.Sounds.READ );
		StolenSoul left = hero.buff( StolenSoul.class );
		GLog.p( Messages.get( this, "used", left == null ? 0 : left.count() ) );
		hero.spendAndNext( 1f );
	}

	@Override
	public boolean isUpgradable(){ return false; }

	@Override
	public boolean isIdentified(){ return true; }

	@Override
	public int value(){ return 50 * quantity; }

	public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe.SimpleRecipe {
		{
			inputs = new Class[]{ SoulEssence.class };
			inQuantity = new int[]{ 1 };
			cost = 1;
			output = SoulCallingCrystal.class;
			outQuantity = 1;
		}
	}
}
