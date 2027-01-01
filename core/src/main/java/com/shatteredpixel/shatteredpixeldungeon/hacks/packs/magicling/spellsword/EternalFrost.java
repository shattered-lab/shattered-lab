/*
 * Shattered Lab, content pack "Magic Ling: the spell swordswoman".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * EternalFrost: frozen for good, until something hurts. Bosses break out at once and can't be frozen again for 9 turns.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.spellsword;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;

public class EternalFrost extends Buff {

	{
		type = buffType.NEGATIVE;
		announced = true;
	}

	@Override
	public boolean attachTo( Char target ){
		Buff.detach( target, Frost.class );
		if (!super.attachTo( target )) return false;
		target.paralysed++;
		Buff.detach( target, Chill.class );
		return true;
	}

	@Override
	public void detach(){
		if (target.paralysed > 0) target.paralysed--;
		super.detach();
	}

	@Override
	public boolean act(){
		if (!target.isAlive()) detach();
		spend( TICK );
		return true;
	}

	static void hurt( Char target ){
		EternalFrost frost = target.buff( EternalFrost.class );
		if (frost == null) return;
		if (Char.hasProp( target, Char.Property.BOSS )){
			Buff.prolong( target, Immunity.class, 9f );
			frost.detach();
		} else if (Random.Float() < 0.5f){
			frost.detach();
		}
	}

	@Override
	public int icon(){ return BuffIndicator.FROST; }

	@Override
	public void tintIcon( Image icon ){ icon.hardlight( 0.35f, 0.55f, 1f ); }

	@Override
	public void fx( boolean on ){
		if (on){
			target.sprite.add( CharSprite.State.FROZEN );
			target.sprite.add( CharSprite.State.PARALYSED );
			SpellFx.shell( target, EternalFrost.class );
		} else {
			target.sprite.remove( CharSprite.State.FROZEN );
			if (target.paralysed <= 0) target.sprite.remove( CharSprite.State.PARALYSED );
		}
	}

	public static class Immunity extends FlavourBuff {
		{ type = buffType.POSITIVE; }

		@Override
		public int icon(){ return BuffIndicator.IMMUNITY; }
	}
}
