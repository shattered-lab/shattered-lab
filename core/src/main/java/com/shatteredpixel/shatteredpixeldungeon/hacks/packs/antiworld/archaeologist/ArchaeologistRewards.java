/*
 * Shattered Lab, content pack "Antiworld: archaeologist".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The fork's four rewards for the archaeologist: a sword, a spray, salt and a crown, and the twelve good
 * effects the spray and the crown give.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.archaeologist;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Awareness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BlobImmunity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Foresight;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Recharging;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Stamina;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HornOfPlenty;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class ArchaeologistRewards {

	public static final float TURNS = 20f;

	@SuppressWarnings("unchecked")
	private static final Class<? extends FlavourBuff>[] EFFECTS = new Class[]{
			Bless.class, Haste.class, Invisibility.class, Levitation.class, MindVision.class, Recharging.class,
			Stamina.class, BlobImmunity.class, Adrenaline.class, MagicImmune.class, Foresight.class, Awareness.class};

	//ArchaeologistClass.act, for any hero: the sword blesses whoever carries it
	static void turn(Hero hero){
		if (hero.isAlive() && hero.belongings.getItem(HolyPunisherSword.class) != null) Buff.prolong(hero, Bless.class, 2f);
	}

	public static class HolyPunisherSword extends MeleeWeapon {

		{
			image = ArchaeologistSheet.HOLY_PUNISHER;
			hitSound = Assets.Sounds.HIT_SLASH;
			hitSoundPitch = 0.8f;
			tier = 6;
		}

		@Override
		public int proc(Char attacker, Char defender, int damage){
			damage = super.proc(attacker, defender, damage);
			if (defender.isAlive() && Random.Float() < 0.2f && !defender.isImmune(Burning.class)){
				Buff.affect(defender, Burning.class).reignite(defender, 8f);
			}
			return damage;
		}
	}

	//a potion whose look never changes and that everybody knows
	public abstract static class KnownPotion extends Potion {

		protected abstract int picture();

		{
			image = picture();
		}

		@Override
		public void reset(){
			super.reset();
			image = picture();
		}

		@Override
		public boolean isKnown(){
			return true;
		}

		@Override
		public void setKnown(){}
	}

	public static class ThroatSpray extends KnownPotion {

		@Override
		protected int picture(){
			return ArchaeologistSheet.THROAT_SPRAY;
		}

		@Override
		public void apply(Hero hero){
			hero.HP = Math.min(hero.HT, hero.HP + 5);
			for (int i = 0; i < 12; i++) Buff.prolong(hero, EFFECTS[Random.Int(EFFECTS.length)], TURNS);
		}
	}

	public static class WaltzCrown extends KnownPotion {

		@Override
		protected int picture(){
			return ArchaeologistSheet.WALTZ_CROWN;
		}

		@Override
		public void apply(Hero hero){
			for (Char ch : new ArrayList<>(Actor.chars())){
				if (!ch.isAlive()) continue;
				for (Class<? extends FlavourBuff> effect : EFFECTS) Buff.prolong(ch, effect, TURNS);
			}
			GLog.i(Messages.get(this, "thanks"));
		}
	}

	public static class Salt extends Food {

		{
			image = ArchaeologistSheet.SALT;
			energy = 0;
		}

		@Override
		protected void satisfy(Hero hero){
			HornOfPlenty horn = hero.belongings.getItem(HornOfPlenty.class);
			if (horn != null) horn.level(10);
			Buff.affect(hero, Hunger.class).affectHunger(-100f);
			hero.damage(5, this);
		}
	}
}
