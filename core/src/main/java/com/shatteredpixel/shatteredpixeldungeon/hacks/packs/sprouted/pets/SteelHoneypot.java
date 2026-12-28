/*
 * Shattered Lab, content pack "Sprouted: pets".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * items/SteelHoneypot.java. Shattered (thrown, or broken in hand) by a hero with no pet, it lets out a
 * steel bee that becomes their pet, and leaves a potion of strength behind. With a pet already, it stays
 * whole. The fork also had a shattered steel pot that it never made; it is not ported.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedState;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class SteelHoneypot extends Item {

	public static final String AC_SHATTER = "SHATTER";

	{
		image = PetSheet.STEEL_HONEYPOT;
		defaultAction = AC_THROW;
		usesTargeting = true;
		stackable = true;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_SHATTER);
		return actions;
	}

	@Override
	public void execute(final Hero hero, String action) {
		super.execute(hero, action);

		if (action.equals(AC_SHATTER)){
			if (hero.sprite != null) hero.sprite.zap(hero.pos);
			detach(hero.belongings.backpack);
			Item item = shatter(hero.pos);
			if (!item.collect()) Dungeon.level.drop(item, hero.pos).sprite.drop();
			hero.next();
		}
	}

	@Override
	protected void onThrow(int cell) {
		if (Dungeon.level.pit[cell]){
			super.onThrow(cell);
		} else {
			Dungeon.level.drop(shatter(cell), cell).sprite.drop();
		}
	}

	//the bee comes out at pos or next to it: a potion of strength, or this pot if no bee came out
	public Item shatter(int pos){
		if (Dungeon.level.heroFOV[pos]){
			Sample.INSTANCE.play(Assets.Sounds.SHATTER);
			Splash.at(pos, 0xffd500, 5);
		}

		int newPos = pos;
		if (Actor.findChar(pos) != null){
			ArrayList<Integer> candidates = new ArrayList<>();
			for (int n : PathFinder.NEIGHBOURS4){
				int c = pos + n;
				if (Dungeon.level.passable[c] && Actor.findChar(c) == null) candidates.add(c);
			}
			newPos = candidates.isEmpty() ? -1 : Random.element(candidates);
		}

		SproutedState s = SproutedState.peek();
		if (newPos != -1 && (s == null || !s.hasPet)){
			Egg.place(new SteelBee(), pos, newPos);
			Sample.INSTANCE.play(Assets.Sounds.BEE);
			GLog.w(Messages.get(this, "strength"));
			Egg.giveWhistle(Dungeon.hero());
			return new PotionOfStrength();
		}
		//a new pot of one: the one detached for SHATTER may be the rest of a stack still in the pack
		return new SteelHoneypot();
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
		return 30 * quantity;
	}
}
