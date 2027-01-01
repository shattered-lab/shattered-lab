/*
 * Shattered Lab, content pack "Magic Ling: the spell swordswoman".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * SwordWill: what the arcane sword saint gathers while she doesn't strike. The fork kept it as a whole number in saves, here it's exact.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.spellsword;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class SwordWill extends Buff {

	public static final int BASE_MAX = 10;
	public static final int TURNS = 9;

	{
		type = buffType.POSITIVE;
		revivePersists = true;
	}

	private float will;
	/** What the attack that runs now used up. */
	transient float usedNow;

	public float will(){ return will; }

	public int max(){
		return BASE_MAX + (target instanceof Hero ? MagicPower.momentum( (Hero) target ) : 0);
	}

	private boolean locked(){
		return target.buff( SwordMoves.Ultimate.class ) != null;
	}

	public void add( float value ){
		if (value <= 0) return;
		will = Math.min( will + value, max() );
		shown();
	}

	/** Takes all of it and returns how much that was: nothing during the ultimate, when it stays full. */
	public float spendAll(){
		float spent = locked() ? 0 : will;
		will = locked() ? max() : 0;
		shown();
		return spent;
	}

	private void shown(){
		MagicPower magic = MagicPower.of( target );
		if (magic != null) magic.refreshAction();
		BuffIndicator.refreshHero();
	}

	/** More damage of a melee hit: 1 to 2 for each point, up to 5 with a talent. */
	public int damageBonus(){
		if (will <= 0) return 0;
		int per = 2 + ((Hero) target).pointsInTalent( Talent.SWORD_WILL_ASCENSION );
		return Random.NormalIntRange( (int) will, (int) (will * per) );
	}

	/** Every point of mana she gets is a point of will, every three she spends too. */
	static void gain( Hero hero, float value ){
		if (hero.subClass == HeroSubClass.ARCANE_SWORD_SAINT) Buff.affect( hero, SwordWill.class ).add( value );
	}

	@Override
	public boolean act(){
		if (!target.isAlive()){
			diactivate();
			return true;
		}
		//the lab can change her subclass
		if (((Hero) target).subClass != HeroSubClass.ARCANE_SWORD_SAINT){
			detach();
			return true;
		}
		if (locked()){
			will = max();
		} else if (will < max()){
			add( 1 );
			if (target.sprite != null) target.sprite.showStatus( 0xA0E8FF, Messages.get( this, "gain", 1 ) );
		}
		spend( TURNS );
		return true;
	}

	@Override
	public int icon(){ return SpellSheet.BUFF_WILL; }

	@Override
	public String iconTextDisplay(){ return Integer.toString( (int) will ); }

	@Override
	public String desc(){ return Messages.get( this, "desc", dispTurns( will ), max() ); }

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( "will", will );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		will = bundle.getFloat( "will" );
	}
}
