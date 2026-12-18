/*
 * Shattered Lab, content pack "Re-ARranged: Knight".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * Armor ability: the knight pays a part of his health for 20 turns of adrenaline.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.knight.abilities;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.knight.KnightClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.knight.KnightSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

public class StimPack extends ArmorAbility {

	{
		baseChargeUse = 50f;
	}

	@Override
	protected void activate(ClassArmor armor, Hero hero, Integer target){
		int damage = Math.round(hero.HT * (0.3f - 0.05f * (hero.pointsInTalent(Talent.BURDEN_RELIEF))));
		if (hero.HP <= damage){
			GLog.w(Messages.get(this, "cannot_use"));
		} else {
			hero.damage(damage, hero);
			hero.sprite.operate(hero.pos);
			Sample.INSTANCE.play(Assets.Sounds.DRINK);
			int duration = 20;
			if (hero.hasTalent(Talent.LASTING_PACK)){
				duration += 5 * hero.pointsInTalent(Talent.LASTING_PACK);
			}
			Buff.prolong(hero, Adrenaline.class, duration);
			if (hero.hasTalent(Talent.TIME_STOP)){
				Buff.affect(hero, Swiftthistle.TimeBubble.class).reset(hero.pointsInTalent(Talent.TIME_STOP));
			}
			armor.charge -= chargeUse(hero);
			armor.updateQuickslot();
			hero.spendAndNext(Actor.TICK);
		}
	}

	@Override
	public int icon(){
		return KnightClass.ICONS + KnightSheet.ICON_STIMPACK;
	}

	@Override
	public Talent[] talents(){
		return new Talent[]{Talent.BURDEN_RELIEF, Talent.LASTING_PACK, Talent.TIME_STOP, Talent.HEROIC_ENERGY};
	}
}
