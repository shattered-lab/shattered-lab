/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F actors/mobs/npcs/RatKingDen.java): the rat king of the Tengu den, asleep in his hidden treasure room. The
 * old rat king of Shattered 0.2.4: nothing hurts him, he wakes when the hero talks to him, then wanders and
 * grumbles. He keeps the vanilla rat king's texts and sprite.
 * Port note: the vanilla 4.0.2 rat king walks off to the stairs away from the sewers and offers the crown;
 * this one stays, as in the fork.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.RatKing;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RatKingSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.Holiday;

public class DenRatKing extends NPC {

	{
		spriteClass = RatKingSprite.class;
		state = SLEEPING;
	}

	@Override
	public int defenseSkill( Char enemy ) {
		return INFINITE_EVASION;
	}

	@Override
	public float speed() {
		return 2f;
	}

	@Override
	protected Char chooseEnemy() {
		return null;
	}

	@Override
	public void damage( int dmg, Object src ) {
	}

	@Override
	public boolean add( Buff buff ) {
		return false;
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	public boolean interact( Char c ) {
		sprite.turnTo( pos, c.pos );
		if (!Party.isHero(c)) {
			return super.interact( c );
		}
		if (state == SLEEPING) {
			notice();
			yell( Messages.get( RatKing.class, "not_sleeping" ) );
			state = WANDERING;
		} else {
			yell( Messages.get( RatKing.class, "what_is_it" ) );
		}
		return true;
	}

	@Override
	public String name() {
		return Messages.get( RatKing.class, "name" );
	}

	//the fork's festive hat in December (the vanilla sprite wears it in the winter holidays)
	@Override
	public String description() {
		if (Holiday.getCurrentHoliday() == Holiday.WINTER_HOLIDAYS) {
			return Messages.get( RatKing.class, "desc_winter" );
		}
		return Messages.get( RatKing.class, "desc" );
	}
}
