/*
 * Shattered Lab, content pack "Re-ARranged: Knight".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * Armor ability: a prayer that gives a 25 point barrier.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.knight.abilities;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.EnergyParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.knight.KnightClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.knight.KnightSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;

public class HolyShield extends ArmorAbility {

	{
		baseChargeUse = 35f;
	}

	@Override
	protected void activate(ClassArmor armor, Hero hero, Integer target){
		int shieldAmount = 25;
		if (hero.hasTalent(Talent.BUFFER_BARRIER)){
			shieldAmount += 5 * hero.pointsInTalent(Talent.BUFFER_BARRIER);
		}
		Buff.affect(hero, Barrier.class).setShield(shieldAmount);
		if (hero.hasTalent(Talent.HOLY_LIGHT)){
			Buff.affect(hero, Light.class, 25 * hero.pointsInTalent(Talent.HOLY_LIGHT));
		}
		if (hero.hasTalent(Talent.BLESSING)){
			Buff.affect(hero, Bless.class, 5 * hero.pointsInTalent(Talent.BLESSING));
		}
		hero.sprite.operate(hero.pos);
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
		Emitter e = hero.sprite.centerEmitter();
		if (e != null) e.burst(EnergyParticle.FACTORY, 15);

		armor.charge -= chargeUse(hero);
		armor.updateQuickslot();
		hero.spendAndNext(Actor.TICK);
	}

	@Override
	public int icon(){
		return KnightClass.ICONS + KnightSheet.ICON_HOLY_SHIELD;
	}

	@Override
	public Talent[] talents(){
		return new Talent[]{Talent.BUFFER_BARRIER, Talent.HOLY_LIGHT, Talent.BLESSING, Talent.HEROIC_ENERGY};
	}
}
