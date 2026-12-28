/*
 * Shattered Lab, content pack "Re-ARranged: Samurai".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The Slayer's awakening, switched on and off with an action button. While awake he loses 1 HP a turn,
 * gains evasion, gets extra critical chance from his evasion, and his critical hits take no time. It ends
 * at 1 HP or when switched off, then he is vulnerable for a while and must wait before awakening again.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.samurai;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BlobImmunity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

public class Awakening extends Buff implements ActionIndicator.Action {

	{
		actPriority = BUFF_PRIO - 1;
		announced = false;
	}

	public enum State {
		OFF, ON
	}

	public State state = State.OFF;

	@Override
	public boolean act(){
		if (isAwaken() && target instanceof Hero){
			Hero hero = (Hero) target;
			if (hero.HP > 1){
				//no damage under blob immunity
				if (hero.buff(BlobImmunity.class) == null){
					hero.damage(1, this);
				}
			} else {
				//the hero's turn isn't spent here: this runs as the buff's own action
				sleep(hero);
			}
		}
		spend(TICK);
		return true;
	}

	public int evasionBonus(int heroLvl, int excessArmorStr){
		if (isAwaken()){
			return heroLvl / 2 + excessArmorStr * (Party.of(this) == null ? 0 : Party.of(this).pointsInTalent(Talent.AFTERIMAGE));
		} else {
			return 0;
		}
	}

	public boolean isAwaken(){
		return state == State.ON;
	}

	@Override
	public void detach(){
		super.detach();
		ActionIndicator.clearAction(this);
	}

	@Override
	public int icon(){
		return BuffIndicator.BERSERK;
	}

	@Override
	public void tintIcon(Image icon){
		if (isAwaken()) icon.hardlight(1f, 0.15f, 0.15f);
		else icon.hardlight(0.45f, 0.45f, 0.55f);
	}

	@Override
	public String desc(){
		return Messages.get(this, isAwaken() ? "desc_on" : "desc_off");
	}

	private static final String STATE = "state";

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(STATE, state);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		state = bundle.getEnum(STATE, State.class);
		ActionIndicator.setAction(this);
	}

	@Override
	public String actionName(){
		return Messages.get(this, isAwaken() ? "action_off" : "action_on");
	}

	@Override
	public int actionIcon(){
		return SamuraiClass.ICONS + (isAwaken() ? SamuraiSheet.ICON_AWAKEN_OFF : SamuraiSheet.ICON_AWAKEN_ON);
	}

	@Override
	public int indicatorColor(){
		return isAwaken() ? 0x26058C : 0xC21313;
	}

	@Override
	public void doAction(){
		if (!(target instanceof Hero)) return;
		Hero hero = (Hero) target;
		if (!isAwaken()){
			if (hero.buff(AwakeningCooldown.class) == null){
				awaken(hero);
				hero.spendAndNext(Actor.TICK);
			} else {
				GLog.w(Messages.get(this, "not_prepared"));
			}
		} else {
			sleep(hero);
			hero.spendAndNext(Actor.TICK);
		}
	}

	public void awaken(Hero hero){
		state = State.ON;
		hero.sprite.showStatus(CharSprite.NEUTRAL, Messages.get(this, "name"));
		BuffIndicator.refreshHero();
		ActionIndicator.refresh();
		Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
		hero.sprite.centerEmitter().start(Speck.factory(Speck.SCREAM), 0.3f, 3);
		if (hero.hasTalent(Talent.FASTER_THAN_LIGHT)){
			Buff.prolong(hero, EvasiveMove.class, hero.pointsInTalent(Talent.FASTER_THAN_LIGHT) + 0.0001f);
		}
	}

	public void sleep(Hero hero){
		state = State.OFF;
		Buff.affect(hero, AwakeningCooldown.class, AwakeningCooldown.DURATION * (float) Math.pow(0.8f, hero.pointsInTalent(Talent.QUICK_RECOVER)));
		Buff.affect(hero, Vulnerable.class, 5f);
		BuffIndicator.refreshHero();
		ActionIndicator.refresh();
	}

	public void indicate(){
		ActionIndicator.setAction(this);
	}

	public static class AwakeningCooldown extends FlavourBuff {

		{
			type = buffType.NEUTRAL;
			announced = false;
		}

		public static final float DURATION = 30f;

		@Override
		public int icon(){
			return BuffIndicator.TIME;
		}

		@Override
		public void tintIcon(Image icon){
			icon.hardlight(0x99992E);
		}

		@Override
		public float iconFadePercent(){
			return Math.max(0, (DURATION - visualcooldown()) / DURATION);
		}
	}
}
