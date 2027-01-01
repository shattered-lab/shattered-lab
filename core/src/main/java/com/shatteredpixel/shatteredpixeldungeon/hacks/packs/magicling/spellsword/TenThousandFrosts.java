/*
 * Shattered Lab, content pack "Magic Ling: the spell swordswoman".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * TenThousandFrosts: a snowstorm over the chosen place.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.spellsword;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

public class TenThousandFrosts extends ArmorAbility {

	{ baseChargeUse = 50f; }

	@Override
	public String targetingPrompt(){ return Messages.get( this, "prompt" ); }

	@Override
	public int targetedPos( Char user, int dst ){ return dst; }

	@Override
	protected void activate( ClassArmor armor, Hero hero, Integer target ){
		if (target == null) return;
		if (Dungeon.level.distance( hero.pos, target ) > 9){
			GLog.w( Messages.get( this, "too_far" ) );
			return;
		}
		int wide = hero.pointsInTalent( Talent.WIDE_STORM );
		int w = wide <= 1 ? 3 : wide == 2 ? 5 : 7, h = wide == 0 ? 3 : wide == 4 ? 7 : 5;
		Blizzard storm = Buff.affect( hero, Blizzard.class );
		storm.setup( target, w, h, 8 + 4 * hero.pointsInTalent( Talent.MILLENNIUM_FROST ) );
		Splash.at( target, 0x86B4E2, 14 );
		hero.sprite.zap( target );
		Sample.INSTANCE.play( Assets.Sounds.GAS, 1f, 0.7f );
		Invisibility.dispel();
		armor.charge -= chargeUse( hero );
		armor.updateQuickslot();
		hero.spendAndNext( Actor.TICK );
	}

	@Override
	public int icon(){ return SpellSheet.ICON_FROSTS; }

	@Override
	public Talent[] talents(){
		return new Talent[]{ Talent.WIDE_STORM, Talent.BONE_CHILL, Talent.MILLENNIUM_FROST, Talent.HEROIC_ENERGY };
	}
}
