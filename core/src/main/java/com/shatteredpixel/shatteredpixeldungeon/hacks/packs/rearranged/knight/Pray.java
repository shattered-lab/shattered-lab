/*
 * Shattered Lab, content pack "Re-ARranged: Knight".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The Crusader's prayer: an action button that spends 5 experience for a short, stackable blessing (and
 * the rosary's barrier). While praying (the turn after) the hero takes less elemental damage, and attackers
 * can be marked or struck by lightning, depending on talents.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.knight;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.CounterBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.AntiMagic;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.HashSet;

public class Pray extends Buff implements ActionIndicator.Action {

	public static final int EXP_FOR_PRAY = 5;

	{
		revivePersists = true;
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		ActionIndicator.setAction(this);
	}

	@Override
	public String actionName(){
		return Messages.get(this, "action_name");
	}

	@Override
	public int actionIcon(){
		return KnightClass.ICONS + KnightSheet.ICON_PRAY;
	}

	@Override
	public int indicatorColor(){
		return 0xFF6F1B;
	}

	@Override
	public void doAction(){
		Hero hero = Party.of(this);

		hero.sprite.operate(hero.pos);
		Sample.INSTANCE.play(Assets.Sounds.READ);

		if (KnightClass.useExp(hero, EXP_FOR_PRAY)){
			onPray(hero);
			GLog.p(Messages.get(this, "pray_sucess"));
		} else {
			GLog.i(Messages.get(this, "pray_fail"));
		}

		hero.spendAndNext(Actor.TICK);
	}

	public void onPray(Hero hero){
		Buff.affect(hero, Praying.class, 1f);

		if (hero.buff(KnightBuffs.PrayForDeadTracker.class) != null){
			switch (hero.pointsInTalent(Talent.PRAY_FOR_DEAD)){
				case 3:
					KnightClass.heal(hero, 3, true);
				case 2:
					hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(EXP_FOR_PRAY), FloatingText.EXPERIENCE);
					hero.earnExp(EXP_FOR_PRAY, this.getClass());
				case 1: default:
					Buff.affect(hero, Bless.class, 3f);
			}
			hero.buff(KnightBuffs.PrayForDeadTracker.class).detach();
		}
		if (hero.buff(Bless.class) != null){
			//an extended buff misses the extra turn Buff.affect gives, so it is added here: 3 turns more
			Buff.affect(hero, Bless.class, 3f + 1f);
		} else {
			Buff.affect(hero, Bless.class, 3f);
		}
		Rosary rosary = hero.belongings.getItem(Rosary.class);
		if (rosary != null){
			rosary.onPray(hero);
		}
	}

	@Override
	public boolean attachTo(Char target){
		if (super.attachTo(target)){
			if (target instanceof Hero && ((Hero) target).subClass == HeroSubClass.CRUSADER){
				ActionIndicator.setAction(this);
			}
			return true;
		} else {
			return false;
		}
	}

	@Override
	public void detach(){
		super.detach();
		ActionIndicator.clearAction(this);
	}

	public static class Praying extends FlavourBuff {

		//a physical attack hit the praying hero
		public void defenseProc(Char enemy, int damage){
			Hero hero = Party.of(this);
			if (hero.hasTalent(Talent.GODS_JUDGEMENT)){
				Buff.affect(enemy, KnightBuffs.JudgementTracker.class, KnightBuffs.JudgementTracker.DURATION);
			}
			if (hero.hasTalent(Talent.PUNISHMENT)){
				Buff.affect(hero, Punishment.class);
			}
		}

		public static final HashSet<Class> RESISTS = new HashSet<>();
		static {
			RESISTS.add(Burning.class);
			RESISTS.add(Chill.class);
			RESISTS.add(Frost.class);
			RESISTS.add(Ooze.class);
			RESISTS.add(Paralysis.class);
			RESISTS.add(Poison.class);
			RESISTS.add(Corrosion.class);

			RESISTS.add(ToxicGas.class);
			RESISTS.add(Electricity.class);

			RESISTS.addAll(AntiMagic.RESISTS);
		}

		public static float resist(Char target, Class effect){
			if (!(target instanceof Hero)) return 1f;
			if (!((Hero) target).hasTalent(Talent.CLEANSING_PRAY)) return 1f;

			for (Class c : RESISTS){
				if (c.isAssignableFrom(effect)){
					return 1f - ((Hero) target).pointsInTalent(Talent.CLEANSING_PRAY) / 3f; //67%/33%/0% damage at +1/+2/+3
				}
			}

			return 1f;
		}
	}

	//divine punishment: lightning strikes the next attackers
	public static class Punishment extends CounterBuff {

		@Override
		public boolean attachTo(Char target){
			Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
			return super.attachTo(target);
		}

		public void hit(Char enemy, int damage){
			enemy.damage(Hero.heroDamageIntRange(Math.round(damage * 0.2f), Math.round(damage * 0.6f)), target);
			Party.of(this).sprite.parent.addToFront(new Lightning(Party.of(this).pos, enemy.pos, null));
			enemy.sprite.centerEmitter().burst(SparkParticle.FACTORY, 3);
			countUp(1);
			if (count() >= Party.of(this).pointsInTalent(Talent.PUNISHMENT)){ //it counts from 0, so the count become +1 after 1 hit
				detach();
			}
		}
	}
}
