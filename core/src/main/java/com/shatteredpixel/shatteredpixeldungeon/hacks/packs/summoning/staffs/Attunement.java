/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Attunement from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (Hero.attunement, usedAttunement(), maxAttunement()). Here it is a hero buff instead of a hero field, so
 * the game's Hero is not changed; the buff is saved with the hero.
 *
 * The hero's attunement caps the total cost of the summons on the hero's floor. Summoning PD gave the
 * Conjurer 1 (plus 0.5 every 3 levels) and everybody else 0 (plus 1 at level 6). There is no Conjurer here
 * and any class can use staffs, so every class starts with 1 and gets +1 at level 6. Elixirs of attunement
 * add to bonus, and the mod rule "summoning_attunement" gives 1 more for the whole run.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.SummoningAttunement;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.Summon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public class Attunement extends Buff {

	{
		type = buffType.POSITIVE;
		revivePersists = true;
	}

	//permanent extra attunement from items
	public float bonus = 0;

	//what the summons on the floor cost, as of this buff's last turn (read by the buff icon)
	private float shownUsed = 0;

	//the same for every class for now; one place to give classes their own
	public static float base(HeroClass cls){
		return 1f;
	}

	public static float levelBonus(Hero hero){
		return hero.lvl >= 6 ? 1f : 0f;
	}

	public static float max(Hero hero){
		if (hero == null) return 0;
		Attunement a = hero.buff(Attunement.class);
		return base(hero.heroClass) + levelBonus(hero) + (a != null ? a.bonus : 0) + SummoningAttunement.bonus();
	}

	//attunement taken by the summons on the hero's floor: minions left on other floors free theirs
	public static float used(){
		if (Dungeon.level == null) return 0;
		float sum = 0;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m instanceof Summon && m.isAlive()) sum += ((Summon) m).stats().attunement;
		}
		return sum;
	}

	public static int count(){
		if (Dungeon.level == null) return 0;
		int n = 0;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m instanceof Summon && m.isAlive()) n++;
		}
		return n;
	}

	public static float free(Hero hero){
		return max(hero) - used();
	}

	public static String format(float value){
		return Messages.decimalFormat("#.##", value);
	}

	//the hero gets the buff with the first staff
	public static Attunement affect(Hero hero){
		return Buff.affect(hero, Attunement.class);
	}

	//called after a summon appears or dies, to show or hide the icon at once
	public void refresh(){
		float u = used();
		boolean changed = (u > 0) != (shownUsed > 0);
		shownUsed = u;
		if (changed) BuffIndicator.refreshHero();
	}

	@Override
	public boolean act(){
		refresh();
		spend(TICK);
		return true;
	}

	@Override
	public int icon(){
		return shownUsed > 0 ? BuffIndicator.MANY_POWER : BuffIndicator.NONE;
	}

	@Override
	public void tintIcon(Image icon){
		icon.hardlight(0.6f, 0.8f, 1f);
	}

	@Override
	public String iconTextDisplay(){
		return format(shownUsed);
	}

	@Override
	public String desc(){
		Hero hero = target instanceof Hero ? (Hero) target : Party.of(this);
		return Messages.get(this, "desc", format(used()), format(max(hero)), count());
	}

	private static final String BONUS = "bonus";

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(BONUS, bonus);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		bonus = bundle.getFloat(BONUS);
	}
}
