/*
 * Shattered Lab, content pack "RKPD2: Rat King".
 * Ported from Rat King Pixel Dungeon (rkpd2) by Zrp200 (GPLv3), based on Shattered Pixel Dungeon by Evan
 * Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The King can have several special actions at once (combo, preparation, sniper's mark, momentum, berserk),
 * but the action button shows one. Here the button remembers every action offered to the King: a new action
 * shows at once, when the one shown runs out the button shows another that is still there instead of hiding,
 * and a long press on it switches to the next one. For every other hero the button works as before (the last
 * action offered, no long press).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rkpd2.ratking;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;

import java.util.ArrayList;

public class RatKingActions {

	//the King's actions, the newest last
	private static final ArrayList<ActionIndicator.Action> offered = new ArrayList<>();

	private static boolean king(){
		return Dungeon.hero() != null && Dungeon.hero().subClass == HeroSubClass.KING;
	}

	//ActionIndicator.setAction: the action to show. Every action is kept, for every hero, as buffs restored from a
	//save offer theirs before the hero's subclass is known; only the King uses the list. A new action shows at
	//once; one the King already has (buffs offer theirs again every turn or hit) leaves the shown one in place, so
	//the action he switched to stays.
	public static synchronized ActionIndicator.Action offer(ActionIndicator.Action action){
		if (action == null) return null;
		boolean known = offered.remove(action);
		offered.add(action);
		ActionIndicator.Action shown = ActionIndicator.action;
		if (known && shown != null && shown != action && king() && offered.contains(shown)) return shown;
		return action;
	}

	//ActionIndicator.clearAction (null clears every action)
	public static synchronized void drop(ActionIndicator.Action action){
		if (action == null) offered.clear();
		else offered.remove(action);
	}

	//ActionIndicator.clearAction: the action to show instead of the one that ran out, null for none
	public static synchronized ActionIndicator.Action next(){
		if (!king()) return null;
		prune();
		if (offered.isEmpty()) return null;
		ActionIndicator.refresh();
		return offered.get(offered.size() - 1);
	}

	//a long press on the action button: shows the King's next action; false if he has fewer than two. The order
	//stays, so presses go round all of them.
	public static boolean cycle(){
		synchronized (ActionIndicator.class){
			synchronized (RatKingActions.class){
				if (!king()) return false;
				prune();
				if (offered.size() < 2) return false;
				int i = offered.indexOf(ActionIndicator.action);
				ActionIndicator.action = offered.get((i + 1) % offered.size());
				ActionIndicator.refresh();
				return true;
			}
		}
	}

	//the actions the King has now, the one shown last
	public static synchronized ArrayList<ActionIndicator.Action> actions(){
		prune();
		return new ArrayList<>(offered);
	}

	//buffs that ended or belong to another hero (a run left or loaded) are no longer actions. Only called once the
	//hero is in play (never while buffs are restored from a save).
	private static void prune(){
		if (Dungeon.hero() == null) return;
		for (ActionIndicator.Action a : offered.toArray(new ActionIndicator.Action[0])){
			if (a instanceof Buff && (!Party.isHero(((Buff) a).target) || !Dungeon.hero().buffs().contains(a))) offered.remove(a);
		}
	}
}
