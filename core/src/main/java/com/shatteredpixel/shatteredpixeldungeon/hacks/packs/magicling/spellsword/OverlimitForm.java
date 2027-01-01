/*
 * Shattered Lab, content pack "Magic Ling: the spell swordswoman".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * OverlimitForm: the body of magic of the overlimit warrior.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.spellsword;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon.HalomethaneBurning;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import java.util.Collections;
import java.util.HashSet;

public class OverlimitForm extends Buff {

	private static final int FOCUS_TURNS = 10;

	{
		type = buffType.POSITIVE;
		immunities.add( Burning.class );
		immunities.add( Bleeding.class );
		immunities.add( Poison.class );
		immunities.add( Weakness.class );
	}

	private float owed, total;
	private int turns, focus;

	public static boolean on( Char ch ){
		return ch != null && ch.buff( OverlimitForm.class ) != null;
	}

	static int points( Hero hero, Talent talent ){
		return on( hero ) ? hero.pointsInTalent( talent ) : 0;
	}

	public static void toggle( Hero hero ){
		OverlimitForm form = hero.buff( OverlimitForm.class );
		if (form != null){
			form.detach();
			GLog.i( Messages.get( MagicPower.class, "overlimit_off" ) );
			return;
		}
		MagicPower magic = MagicPower.of( hero );
		if (magic == null || magic.magic() < 1){
			GLog.w( Messages.get( MagicPower.class, "no_magic" ) );
			return;
		}
		Buff.affect( hero, OverlimitForm.class );
		GLog.p( Messages.get( MagicPower.class, "overlimit_on" ) );
		hero.sprite.operate( hero.pos );
		SpellFx.burst( hero.pos, SpellFx.CHILL, 72f, .55f );
		Sample.INSTANCE.play( Assets.Sounds.CHARGEUP );
		hero.spendAndNext( Actor.TICK );
	}

	@Override
	public HashSet<Class> immunities(){
		HashSet<Class> out = super.immunities();
		if (target instanceof Hero){
			Hero hero = (Hero) target;
			if (hero.hasTalent( Talent.SPIRIT_TOUCH )) out.add( Blindness.class );
			if (hero.pointsInTalent( Talent.ENCHANTED_BODY ) >= 2) Collections.addAll( out, BODY );
		}
		return out;
	}

	private static final Class[] BODY = { Cripple.class, HalomethaneBurning.class, Hex.class, Vulnerable.class };

	@Override
	public boolean attachTo( Char target ){
		if (!super.attachTo( target )) return false;
		for (Buff b : target.buffs().toArray( new Buff[0] )){
			//what it can't have any more goes away, as far as the talents say so
			if (b instanceof Blindness && ((Hero) target).hasTalent( Talent.SPIRIT_TOUCH )) b.detach();
			else if (((Hero) target).pointsInTalent( Talent.ENCHANTED_BODY ) >= 2) for (Class c : BODY) if (c == b.getClass()) b.detach();
		}
		MagicPower magic = MagicPower.of( target );
		if (magic != null) ActionIndicator.refresh();
		return true;
	}

	@Override
	public boolean act(){
		MagicPower magic = MagicPower.of( target );
		if (!target.isAlive() || magic == null){
			detach();
			return true;
		}
		float cost = ((Hero) target).hasTalent( Talent.MAGIC_POWER_BURST ) ? 0.4f : 0.5f;
		owed += cost;
		total += cost;
		//0.4 five times is a tiny bit less than 2
		int whole = (int) (owed + 0.001f);
		owed -= whole;
		magic.spendMagic( whole );
		if (magic.magic() <= 0){
			GLog.w( Messages.get( MagicPower.class, "overlimit_empty" ) );
			detach();
			return true;
		}
		Buff.prolong( target, MagicPower.IceMagic.class, 5f );
		turns++;
		if (++focus >= FOCUS_TURNS){
			focus = 0;
			Buff.affect( target, Focus.class );
		}
		fx( true );
		spend( TICK );
		return true;
	}

	@Override
	public void detach(){
		Char ch = target;
		super.detach();
		Buff.detach( ch, MagicPower.IceMagic.class );
		Buff.detach( ch, Focus.class );
		ActionIndicator.refresh();
	}

	@Override
	public void fx( boolean on ){
		if (on) SpellFx.outline( target, OverlimitForm.class, false );
	}

	@Override
	public int icon(){ return SpellSheet.BUFF_FORM; }

	@Override
	public String desc(){ return Messages.get( this, "desc", turns, dispTurns( total ) ); }

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( "owed", owed );
		bundle.put( "total", total );
		bundle.put( "turns", turns );
		bundle.put( "focus", focus );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		owed = bundle.getFloat( "owed" );
		total = bundle.getFloat( "total" );
		turns = bundle.getInt( "turns" );
		focus = bundle.getInt( "focus" );
	}

	/** Blocks the next physical hit. */
	public static class Focus extends Buff {
		{
			type = buffType.POSITIVE;
			announced = true;
		}

		/** Hero.defenseProc: true if it took the blow. */
		static boolean blocks( Hero hero, int damage ){
			Focus focus = damage > 0 ? hero.buff( Focus.class ) : null;
			if (focus == null) return false;
			focus.detach();
			OverlimitForm form = hero.buff( OverlimitForm.class );
			if (form != null) form.focus = 0;
			Sample.INSTANCE.play( Assets.Sounds.HIT_PARRY, 1, Random.Float( 0.96f, 1.05f ) );
			GLog.i( Messages.get( Focus.class, "parried" ) );
			return true;
		}

		@Override
		public boolean act(){
			diactivate();
			return true;
		}

		@Override
		public int icon(){ return BuffIndicator.MIND_VISION; }

		@Override
		public void tintIcon( Image icon ){ icon.hardlight( 0.25f, 1.5f, 1f ); }
	}
}
