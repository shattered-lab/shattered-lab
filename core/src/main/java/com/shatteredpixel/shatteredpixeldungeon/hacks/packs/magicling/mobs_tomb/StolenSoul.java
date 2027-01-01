/*
 * Shattered Lab, content pack "Magic Ling: tomb monsters".
 * StolenSoul: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), its LostSoul and LostCount buffs in one.
 * Each soul a soul thief tore from the hero costs 10 maximum health. Killing that thief gives the soul back;
 * if the thief got away, the soul is gone for good.
 * The fork lowers the maximum in Hero.updateHT. To leave that vanilla method alone, this buff recomputes the
 * hero's maximum each turn (updateHT, then the loss), and restores it when it ends.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_tomb;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class StolenSoul extends Buff {

	{
		//as in the fork: positive (cleansing does not bring the souls back), and gone on a revive
		type = buffType.POSITIVE;
		announced = true;
	}

	public static final int HP_LOSS = 10;
	//a soul taken away by a thief that escaped
	public static final int GONE = -1;

	//the ids of the thieves holding the souls
	private final ArrayList<Integer> thieves = new ArrayList<>();

	public int count(){
		return thieves.size();
	}

	public int loss(){
		return HP_LOSS * count();
	}

	public static void steal( Char hero, int thief ){
		StolenSoul b = Buff.affect( hero, StolenSoul.class );
		if (b.target == null) return;
		b.thieves.add( thief );
		b.refresh();
	}

	//the thief died: the soul comes back
	public static boolean recover( Char hero, int thief ){
		StolenSoul b = hero == null ? null : hero.buff( StolenSoul.class );
		if (b == null || !b.thieves.remove( (Integer)thief )) return false;
		if (b.thieves.isEmpty()) b.detach();
		else b.refresh();
		return true;
	}

	//the soul calling crystal: one piece comes back, one that is gone for good if there is any
	public static boolean call( Hero hero ){
		StolenSoul b = hero.buff( StolenSoul.class );
		if (b == null || b.thieves.isEmpty()) return false;
		if (!b.thieves.remove( (Integer)GONE )) b.thieves.remove( b.thieves.size() - 1 );
		if (b.thieves.isEmpty()) b.detach();
		else b.refresh();
		return true;
	}

	//the thief got away with it
	public static void gone( Char hero, int thief ){
		StolenSoul b = hero == null ? null : hero.buff( StolenSoul.class );
		if (b == null) return;
		for (int i = 0; i < b.thieves.size(); i++) if (b.thieves.get( i ) == thief) b.thieves.set( i, GONE );
	}

	//recomputes the maximum: also after a level up, which resets it until this buff next acts
	public void refresh(){
		if (!(target instanceof Hero)) return;
		Hero h = (Hero)target;
		h.updateHT( false );
		h.HT = Math.max( 1, h.HT - loss() );
		h.HP = Math.min( h.HP, h.HT );
	}

	@Override
	public boolean act() {
		refresh();
		spend( TICK );
		return true;
	}

	@Override
	public void detach() {
		super.detach();
		if (target instanceof Hero) ((Hero)target).updateHT( false );
	}

	@Override
	public int icon() {
		return BuffIndicator.HEART;
	}

	@Override
	public void tintIcon( Image icon ) {
		icon.hardlight( 0.45f, 0.45f, 0.6f );
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString( count() );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", count(), loss() );
	}

	private static final String THIEVES = "thieves";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		int[] ids = new int[thieves.size()];
		for (int i = 0; i < ids.length; i++) ids[i] = thieves.get( i );
		bundle.put( THIEVES, ids );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		thieves.clear();
		if (bundle.contains( THIEVES )) for (int id : bundle.getIntArray( THIEVES )) thieves.add( id );
	}
}
