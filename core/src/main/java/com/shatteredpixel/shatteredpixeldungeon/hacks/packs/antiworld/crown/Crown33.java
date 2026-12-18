/*
 * Shattered Lab, Antiworld tainted heroes (packs antiworld_tainted_*).
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 *
 * The fork's last pair of crown ability sets (Crown33): here the heretic's three, heresy, bloodletting and
 * lethal injection; the mechanical hunter's (spring charge, infernal heat, rapid modification) join this class
 * when that hero is ported. Their texts are in the bundle of antiworld_heretic.
 *  - Heresy (40): 60 satiety for a loyal disciple on a free cell next to the hero; not while starving.
 *  - Bloodletting (91, aimed): every spell of the anarchist's cookbook at once (AnarchistCookbook.crownAll),
 *    no book charges spent; needs the book and a visible cell other than the hero's own.
 *  - Lethal injection (88): for 30 turns the hero moves, attacks and hits twice as fast and hard; unless he
 *    kills 5 enemies by then, he dies. Kills count when the hero, his weapon or its enchantment is the cause.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.crown;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.heretic.AnarchistCookbook;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.heretic.HereticClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.heretic.HereticSheet;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.heretic.LoyalDisciple;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

public abstract class Crown33 extends CrownAbility {

	//the fork's Crown33Rules
	public static final int HERESY = 40, BLOOD = 91, INJECTION = 88;
	public static final int HUNGER = 60, KILLS = 5, TURNS = 30;

	public static int discipleHP(int level){
		return 12 + Math.max(1, level) * 2;
	}

	public static int discipleDamage(int level){
		return 2 + Math.max(1, level) / 3;
	}

	public static boolean injectionSurvives(int kills){
		return kills >= KILLS;
	}

	protected Crown33(int cost, int icon, boolean aimed){
		super(cost, icon, aimed);
	}

	public static ArmorAbility[] heretic(){
		return new ArmorAbility[]{new Heresy(), new Bloodletting(), new LethalInjection()};
	}

	public static boolean injected(Hero h){
		return HereticClass.heretic(h) && h.buff(Injection.class) != null;
	}

	//the target is the chosen cell itself, not where a bolt to it would stop
	@Override
	public int targetedPos(Char user, int dst){
		return dst;
	}

	//the fork's one-frame effect over a cell
	private static void fx(Hero h, int pos, String asset){
		if (h.sprite != null && h.sprite.parent != null) GameScene.effect(new CrownVisual(pos, pos, asset, false));
	}

	public static class Heresy extends Crown33 {

		public Heresy(){
			super(HERESY, HereticClass.ICONS + HereticSheet.ICON_HERESY, false);
		}

		@Override
		protected void activate(ClassArmor armor, Hero h, Integer target){
			int cell = -1;
			Hunger hunger = h.buff(Hunger.class);
			if (hunger == null || hunger.isStarving()){
				invalid();
				return;
			}
			for (int p : PathFinder.NEIGHBOURS8){
				int c = h.pos + p;
				if (Dungeon.level.insideMap(c) && Dungeon.level.passable[c] && !Dungeon.level.pit[c] && Actor.findChar(c) == null){
					cell = c;
					break;
				}
			}
			if (cell < 0){
				invalid();
				return;
			}
			if (!pay(armor, h)) return;
			hunger.affectHunger(-HUNGER);
			if (!h.isAlive()) return;
			LoyalDisciple ally = new LoyalDisciple();
			ally.scale(h.lvl);
			ally.pos = cell;
			GameScene.add(ally);
			Dungeon.level.occupyCell(ally);
			finish(h);
		}
	}

	public static class Bloodletting extends Crown33 {

		public Bloodletting(){
			super(BLOOD, HereticClass.ICONS + HereticSheet.ICON_BLOODLETTING, true);
		}

		@Override
		protected void activate(ClassArmor armor, Hero h, Integer target){
			if (target == null) return;
			AnarchistCookbook book = h.belongings.getItem(AnarchistCookbook.class);
			if (book == null || target == h.pos || !visible(h, target) || !Dungeon.level.insideMap(target)){
				invalid();
				return;
			}
			if (!pay(armor, h)) return;
			fx(h, target, HereticSheet.FX_SIGIL);
			book.crownAll(h, target);
			if (h.isAlive()) finish(h);
		}
	}

	public static class LethalInjection extends Crown33 {

		public LethalInjection(){
			super(INJECTION, HereticClass.ICONS + HereticSheet.ICON_INJECTION, false);
		}

		@Override
		protected void activate(ClassArmor armor, Hero h, Integer target){
			if (injected(h)){
				invalid();
				return;
			}
			if (!pay(armor, h)) return;
			Buff.affect(h, Injection.class);
			fx(h, h.pos, HereticSheet.FX_INJECTION);
			finish(h);
		}
	}

	//a kill by the hero himself, his weapon or its enchantment; not by allies or the dungeon
	public static void enemyKilled(Hero h, Object cause){
		if (!injected(h)) return;
		if (cause == h || cause instanceof Weapon || cause instanceof Weapon.Enchantment){
			Injection b = h.buff(Injection.class);
			b.kills = Math.min(KILLS, b.kills + 1);
			BuffIndicator.refreshHero();
		}
	}

	//world turns, not the hero's faster actions; saved apart from the crown's charge
	public static class Injection extends Buff implements Hero.Doom, CrownAbility.AttackBoost {

		private int left = TURNS + 1, kills = 0;

		{
			type = buffType.POSITIVE;
		}

		public int kills(){
			return kills;
		}

		public int left(){
			return Math.min(TURNS, left);
		}

		@Override
		public float attackFactor(){
			return HereticClass.heretic(target) ? 2f : 1f;
		}

		@Override
		public int icon(){
			return BuffIndicator.TIME;
		}

		@Override
		public String iconTextDisplay(){
			return Math.min(TURNS, left) + ":" + kills;
		}

		@Override
		public String desc(){
			return Messages.get(this, "desc", Math.min(TURNS, left), kills);
		}

		@Override
		public boolean act(){
			if (!target.isAlive()){
				detach();
				return true;
			}
			if (--left <= 0){
				Char victim = target;
				detach();
				if (!injectionSurvives(kills)){
					victim.HP = 0;
					victim.die(this);
				}
				return true;
			}
			BuffIndicator.refreshHero();
			spend(TICK);
			return true;
		}

		@Override
		public void onDeath(){
			Dungeon.fail(this);
		}

		@Override
		public void storeInBundle(Bundle b){
			super.storeInBundle(b);
			b.put("left", left);
			b.put("kills", kills);
		}

		@Override
		public void restoreFromBundle(Bundle b){
			super.restoreFromBundle(b);
			left = b.getInt("left");
			kills = b.getInt("kills");
		}
	}
}
