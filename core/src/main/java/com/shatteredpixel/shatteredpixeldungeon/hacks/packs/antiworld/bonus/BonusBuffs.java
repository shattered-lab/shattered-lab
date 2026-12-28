/*
 * Shattered Lab, content pack "Antiworld: bonus floors".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * BonusBuffs: the statuses of the bonus floors. Marked lets phagocytes find the hero; caustic slime burns
 * 2 HP a turn for 5 turns after the last touch of sludge or slime; emotional damage costs 1 HP per stack
 * on the next descent (never the last HP) and loses a stack every 8 turns.
 * The fork draws these three with icons of their own (its BuffIcon): here each buff swaps them in when
 * its icon is tinted, over the game's icon of the same kind.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.HackCheats;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public final class BonusBuffs {

	private BonusBuffs(){}

	public static final String DIR = "sprites/packs/antiworld_bonus/";

	//the fork's own icon: <name>_icon.png (8x8, drawn at 7/8 in the small 7x7 slot) or <name>_icon_large.png
	static void customIcon( Image icon, String name ){
		String small = DIR + name + "_icon.png", large = DIR + name + "_icon_large.png";
		boolean big = icon.texture == TextureCache.get( Assets.Interfaces.BUFFS_LARGE ) || icon.texture == TextureCache.get( large );
		icon.texture( big ? large : small );
		icon.frame( 0, 0, big ? 16 : 8, big ? 16 : 8 );
		icon.scale.set( big ? 1f : 7f/8f );
	}

	public static class Marked extends FlavourBuff {

		{
			type = buffType.NEGATIVE;
			announced = true;
		}

		@Override
		public int icon(){
			return BuffIndicator.WEAKNESS;
		}

		@Override
		public void tintIcon( Image icon ){
			customIcon( icon, "marked" );
		}
	}

	public static class CausticSlime extends Buff implements Hero.Doom {

		{
			type = buffType.NEGATIVE;
			announced = true;
		}

		private int left = BonusRules.SLIME_DURATION;

		public void refresh(){
			left = BonusRules.SLIME_DURATION;
		}

		public int left(){
			return left;
		}

		@Override
		public int icon(){
			return BuffIndicator.OOZE;
		}

		@Override
		public void tintIcon( Image icon ){
			customIcon( icon, "caustic_slime" );
		}

		@Override
		public String iconTextDisplay(){
			return Integer.toString( left );
		}

		@Override
		public boolean act(){
			if (target.isAlive()) target.damage( BonusRules.SLIME_DAMAGE, this );
			if (--left <= 0 || !target.isAlive()) detach();
			else spend( TICK );
			return true;
		}

		@Override
		public void onDeath(){
			Dungeon.fail( this );
			GLog.n( Messages.get( this, "ondeath" ) );
		}

		private static final String LEFT = "left";

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle( bundle );
			bundle.put( LEFT, left );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle( bundle );
			left = bundle.getInt( LEFT );
		}
	}

	public static class EmotionalDamage extends Buff {

		{
			type = buffType.NEGATIVE;
			announced = true;
		}

		private int stacks, clock;

		public void addStack(){
			stacks++;
			clock = 0;
		}

		public int stacks(){
			return stacks;
		}

		//on a descent: one HP per stack, never the last one (the god cheat stands in for the fork's dev god mode)
		public void onDescent(){
			if (target != null && target.isAlive() && !HackCheats.god( target ) && target.HP > 1){
				int n = BonusRules.moralDamage( target.HP, stacks );
				target.HP -= n;
				if (n > 0) GLog.w( Messages.get( this, "descent", n ) );
			}
		}

		@Override
		public boolean act(){
			if (++clock >= BonusRules.MORAL_DECAY_TURNS){
				clock = 0;
				if (--stacks <= 0){
					detach();
					return true;
				}
			}
			spend( TICK );
			return true;
		}

		@Override
		public int icon(){
			return BuffIndicator.DEGRADE;
		}

		@Override
		public void tintIcon( Image icon ){
			customIcon( icon, "emotional_damage" );
		}

		@Override
		public String iconTextDisplay(){
			return Integer.toString( stacks );
		}

		@Override
		public String desc(){
			return Messages.get( this, "desc", stacks );
		}

		private static final String STACKS = "stacks", CLOCK = "clock";

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle( bundle );
			bundle.put( STACKS, stacks );
			bundle.put( CLOCK, clock );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle( bundle );
			stacks = bundle.getInt( STACKS );
			clock = bundle.getInt( CLOCK );
		}
	}
}
