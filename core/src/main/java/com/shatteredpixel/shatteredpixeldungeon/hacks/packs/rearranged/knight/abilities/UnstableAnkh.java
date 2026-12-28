/*
 * Shattered Lab, content pack "Re-ARranged: Knight".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * Armor ability: the knight is invulnerable for a very short time.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.knight.abilities;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.knight.KnightClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.knight.KnightSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

public class UnstableAnkh extends ArmorAbility {

	{
		baseChargeUse = 100f;
	}

	@Override
	protected void activate(ClassArmor armor, Hero hero, Integer target){
		int duration = 1;
		if (hero.hasTalent(Talent.ANKH_ENHANCE)){
			int points = hero.pointsInTalent(Talent.ANKH_ENHANCE);
			if (points == 1) duration = (Random.Int(2) == 0) ? 1 : 2;
			if (points == 2) duration = 2;
			if (points == 3) duration = (Random.Int(2) == 0) ? 2 : 3;
			if (points == 4) duration = 3;
		}

		Buff.prolong(hero, Invulnerability.class, duration);

		if (hero.hasTalent(Talent.COMPLETE_ANKH) && Random.Int(100) < hero.pointsInTalent(Talent.COMPLETE_ANKH)){
			Ankh ankh = new Ankh();
			Dungeon.level.drop(ankh, Dungeon.hero().pos).sprite.drop();
			new Flare(6, 32).color(0xFFAA00, true).show(hero.sprite, 4f);
			GLog.p(Messages.get(this, "ankh_dropped"));
		}

		if (hero.hasTalent(Talent.BLESSED_ANKH)){
			int healAmt = 5 * hero.pointsInTalent(Talent.BLESSED_ANKH);
			KnightClass.heal(hero, healAmt, true);
		}
		hero.sprite.operate(hero.pos);
		Sample.INSTANCE.play(Assets.Sounds.TELEPORT);

		armor.charge -= chargeUse(hero);
		armor.updateQuickslot();
		Invisibility.dispel();
		hero.spendAndNext(Actor.TICK);
	}

	@Override
	public int icon(){
		return KnightClass.ICONS + KnightSheet.ICON_UNSTABLE_ANKH;
	}

	@Override
	public Talent[] talents(){
		return new Talent[]{Talent.BLESSED_ANKH, Talent.ANKH_ENHANCE, Talent.COMPLETE_ANKH, Talent.HEROIC_ENERGY};
	}
}
