/*
 * Shattered Lab, content pack "Magic Ling: the spell swordswoman".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * DemonicWill: an enemy is possessed, and when it dies the possession goes on to others.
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

public class DemonicWill extends ArmorAbility {

	{ baseChargeUse = 50f; }

	@Override
	public String targetingPrompt(){ return Messages.get( this, "prompt" ); }

	@Override
	public int targetedPos( Char user, int dst ){ return dst; }

	@Override
	protected void activate( ClassArmor armor, Hero hero, Integer target ){
		if (target == null) return;
		Char ch = Actor.findChar( target );
		if (ch == null || ch.alignment == Char.Alignment.ALLY || ch instanceof Hero || !Dungeon.level.heroFOV[target]){
			GLog.w( Messages.get( this, "no_target" ) );
			return;
		}
		Buff.affect( ch, DemonicPossession.class ).setup( hero, 8 + hero.pointsInTalent( Talent.DEMONIC_ENDLESS ),
				2 + hero.pointsInTalent( Talent.DEMONIC_WRATH ), 2 * hero.pointsInTalent( Talent.DEMONIC_VITALITY ) );
		Splash.at( ch.pos, 0x8FD8FF, 10 );
		SpellFx.burst( ch.pos, SpellFx.CHILL, 72f, .55f );
		hero.sprite.zap( target );
		Sample.INSTANCE.play( Assets.Sounds.CURSED );
		Invisibility.dispel();
		armor.charge -= chargeUse( hero );
		armor.updateQuickslot();
		hero.spendAndNext( Actor.TICK );
	}

	@Override
	public int icon(){ return SpellSheet.ICON_WILL; }

	@Override
	public Talent[] talents(){
		return new Talent[]{ Talent.DEMONIC_ENDLESS, Talent.DEMONIC_VITALITY, Talent.DEMONIC_WRATH, Talent.HEROIC_ENERGY };
	}
}
