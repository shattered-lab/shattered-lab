/*
 * Shattered Lab, content pack "Antiworld: Rat City".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Rat flute: a spell sold by the rat merchant. It calls up to three friendly rats onto the free cells
 * around the hero.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Spell;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class RatFlute extends Spell {

	public static final int RATS = 3;

	{
		image = RatCitySheet.RAT_FLUTE;
	}

	@Override
	protected void onCast( Hero hero ){
		ArrayList<Integer> cells = new ArrayList<>();
		for (int d : PathFinder.NEIGHBOURS8){
			int p = hero.pos + d;
			if (Dungeon.level.insideMap( p ) && Dungeon.level.passable[p] && !Dungeon.level.pit[p] && Actor.findChar( p ) == null) cells.add( p );
		}
		if (cells.isEmpty()){
			GLog.w( Messages.get( this, "no_space" ) );
			return;
		}
		Random.shuffle( cells );
		for (int i = 0; i < Math.min( RATS, cells.size() ); i++){
			Rat r = new Rat();
			r.pos = cells.get( i );
			r.alignment = Char.Alignment.ALLY;
			r.state = r.HUNTING;
			r.EXP = 0;
			Buff.affect( r, AscensionChallenge.AscensionBuffBlocker.class );
			GameScene.add( r );
			ScrollOfTeleportation.appearVFX( r );
		}
		detach( hero.belongings.backpack );
		updateQuickslot();
		Invisibility.dispel( hero );
		hero.sprite.operate( hero.pos );
		hero.spendAndNext( Actor.TICK );
	}

	@Override
	public int value(){
		return 15 * quantity;
	}
}
