/*
 * Shattered Lab, content pack "Re-ARranged: spellbooks & pills".
 * SpellBook: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * A reusable book: reading casts its spell, then it needs 100 turns to rest. The fork made books from
 * wands in alchemy and gave Wizards extras (talents); here any hero can read them and the numbers
 * grow with the hero's level only.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.spellbooks;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public abstract class SpellBook extends Item {

	public static final String AC_READ = "READ";

	public static final int COOLDOWN = 100;

	{
		defaultAction = AC_READ;
		bones = false;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_READ);
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute(hero, action);

		if (action.equals(AC_READ)) {
			if (hero.buff(SpellBookCoolDown.class) != null) {
				GLog.w(Messages.get(SpellBook.class, "cooldown"));
				return;
			}
			Invisibility.dispel();
			hero.busy();
			((HeroSprite)hero.sprite).read();
			Sample.INSTANCE.play(Assets.Sounds.READ);
			Buff.affect(hero, SpellBookCoolDown.class).set(COOLDOWN);
			readEffect(hero);
			Catalog.countUse(getClass());
			hero.spendAndNext(1f);
		}
	}

	//the spell itself
	protected abstract void readEffect( Hero hero );

	//living enemies the hero sees within radius tiles
	protected static ArrayList<Mob> enemiesInSight( Hero hero, int radius ) {
		ArrayList<Mob> out = new ArrayList<>();
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (m.alignment == Char.Alignment.ENEMY && m.isAlive() && !(m instanceof NPC)
					&& Dungeon.level.heroFOV[m.pos] && Dungeon.level.distance(hero.pos, m.pos) <= radius) {
				out.add(m);
			}
		}
		return out;
	}

	//the line of the description that tells what a reading would do now, or null
	protected String effectInfo( Hero hero ) {
		return null;
	}

	@Override
	public String info() {
		String info = super.info();
		Hero hero = Dungeon.hero();
		if (hero != null && hero.buff(SpellBookCoolDown.class) == null) {
			String time = effectInfo(hero);
			if (time != null) info += "\n\n" + time;
		}
		return info;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public int value() {
		return 75;
	}

	public static class SpellBookCoolDown extends Buff {

		private int duration = 0;
		private int maxDuration = 0;

		{
			type = buffType.NEUTRAL;
			announced = false;
		}

		public void set( int time ) {
			maxDuration = time;
			duration = maxDuration;
		}

		@Override
		public boolean act() {
			duration--;
			if (duration <= 0) {
				detach();
			}
			spend(TICK);
			return true;
		}

		@Override
		public int icon() {
			return BuffIndicator.TIME;
		}

		@Override
		public void tintIcon( Image icon ) {
			icon.hardlight(0xD4A04F);
		}

		@Override
		public float iconFadePercent() {
			return Math.max(0, (maxDuration - duration) / (float)maxDuration);
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString(duration);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", duration);
		}

		private static final String MAX_DURATION = "maxDuration";
		private static final String DURATION = "duration";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle(bundle);
			bundle.put(MAX_DURATION, maxDuration);
			bundle.put(DURATION, duration);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle(bundle);
			maxDuration = bundle.getInt(MAX_DURATION);
			duration = bundle.getInt(DURATION);
		}
	}
}
