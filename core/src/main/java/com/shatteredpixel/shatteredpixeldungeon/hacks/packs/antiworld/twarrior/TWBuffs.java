/*
 * Shattered Lab, content pack "Antiworld: tainted warrior".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 *
 * Buffs of the Tainted Warrior (the fork's TaintedHeroAPI buffs and Alpha25Buffs.KettlebellStrength).
 * Their effects are in TaintedWarriorClass. The fork draws three of them with icons of its own; this
 * game has no way for a pack to add buff icons, so they use the game's icons, tinted.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.twarrior;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public class TWBuffs {

	//the first 750 turns: accuracy x4
	public static class StartingAccuracy extends FlavourBuff {

		{
			type = buffType.POSITIVE;
		}

		@Override
		public int icon(){
			return BuffIndicator.BLESS;
		}

		@Override
		public String desc(){
			return Messages.get(this, "desc", dispTurns());
		}
	}

	//a used ghost kettlebell: +amount strength; several stack
	public static class GhostStrength extends FlavourBuff {

		public int amount;

		{
			type = buffType.POSITIVE;
		}

		@Override
		public int icon(){
			return BuffIndicator.UPGRADE;
		}

		@Override
		public void tintIcon(Image icon){
			icon.hardlight(0.6f, 0.85f, 1f);
		}

		@Override
		public String desc(){
			return Messages.get(this, "desc", dispTurns());
		}

		private static final String AMOUNT = "amount";

		@Override
		public void storeInBundle(Bundle bundle){
			super.storeInBundle(bundle);
			bundle.put(AMOUNT, amount);
		}

		@Override
		public void restoreFromBundle(Bundle bundle){
			super.restoreFromBundle(bundle);
			amount = bundle.getInt(AMOUNT);
		}
	}

	//wine: +1 strength; several stack
	public static class WineStrength extends FlavourBuff {

		{
			type = buffType.POSITIVE;
		}

		@Override
		public int icon(){
			return BuffIndicator.UPGRADE;
		}

		@Override
		public void tintIcon(Image icon){
			icon.hardlight(0.85f, 0.25f, 0.3f);
		}

		@Override
		public String desc(){
			return Messages.get(this, "desc", dispTurns());
		}
	}

	//power throw can't deal its damage again yet
	public static class ThrowCooldown extends FlavourBuff {

		{
			type = buffType.NEUTRAL;
		}

		@Override
		public int icon(){
			return BuffIndicator.TIME;
		}

		@Override
		public void tintIcon(Image icon){
			icon.hardlight(0.6f, 0.6f, 0.65f);
		}

		@Override
		public String desc(){
			return Messages.get(this, "desc", dispTurns());
		}
	}

	//iron stomach: no damage while eating
	public static class EatingGuard extends FlavourBuff {

		{
			type = buffType.POSITIVE;
		}
	}

	//the broken kettlebell, for any hero: +1 strength
	public static class KettlebellStrength extends FlavourBuff {

		{
			type = buffType.POSITIVE;
		}

		@Override
		public int icon(){
			return BuffIndicator.UPGRADE;
		}

		@Override
		public String desc(){
			return Messages.get(this, "desc", dispTurns());
		}
	}

	//the warrior had his crown ability when eternal strength +3 could add its 4 strength: given once
	public static class CrownStrength extends Buff {

		{
			type = buffType.NEUTRAL;
			revivePersists = true;
		}
	}
}
