/*
 * Shattered Lab, content pack "Sprouted: loose items".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F items/misc/AutoPotion.java, its Hero.damage trigger and the PotionOfInvisibility change): the auto potion
 * charm. While worn, when damage leaves the hero below 10% of max HP, it drinks a potion of healing from the
 * backpack, or warns that there is none. A potion of invisibility drunk while it is worn lasts twice as long.
 * In the fork it lies in a Sokoban vault; Zot regenerates only 1 HP a turn while the hero wears it.
 * Port notes: the fork's misc slot item becomes an artifact; its charm checks after every turn whether the
 * hero lost HP and is below 10% (the fork checked inside Hero.damage). Never cursed, as in the fork.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfInvisibility;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class AutoPotion extends Artifact {

	{
		image = ItemSheet.AUTO_POTION;
		levelCap = 0;
		unique = true;
		bones = false;
	}

	//whether the hero wears one (Zot's regeneration in the fork)
	public static boolean worn( Char ch ) {
		return ch != null && ch.buff( AutoHeal.class ) != null;
	}

	//PackClasses.onPotionDrunk: F PotionOfInvisibility.apply, twice the time while the charm is worn
	public static void onPotionDrunk( Hero hero, Potion potion ) {
		if (potion instanceof PotionOfInvisibility && worn( hero )) {
			Buff.prolong( hero, Invisibility.class, Invisibility.DURATION * 2 );
		}
	}

	@Override
	protected ArtifactBuff passiveBuff() {
		return new AutoHeal();
	}

	@Override
	public Item random() {
		return this;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	public class AutoHeal extends ArtifactBuff {

		//the hero's HP at the last check (artifact buffs are made anew on load, so it is not saved)
		private int lastHP = -1;

		@Override
		public boolean act() {
			if (target.isAlive()) check();
			spend( TICK );
			return true;
		}

		//F Hero.damage: after damage, below 10% of max HP
		public void check() {
			int hp = target.HP;
			boolean hurt = lastHP >= 0 && hp < lastHP;
			lastHP = hp;
			if (!hurt || (float) hp / target.HT >= 0.1f || !(target instanceof Hero)) return;

			Hero hero = (Hero) target;
			PotionOfHealing pot = hero.belongings.getItem( PotionOfHealing.class );
			if (pot != null) {
				pot.detach( hero.belongings.backpack );
				GLog.w( Messages.get( AutoPotion.class, "triggered" ) );
				pot.apply( hero );
				lastHP = hero.HP;
			} else {
				GLog.w( Messages.get( AutoPotion.class, "no_potion" ) );
			}
		}

	}
}
