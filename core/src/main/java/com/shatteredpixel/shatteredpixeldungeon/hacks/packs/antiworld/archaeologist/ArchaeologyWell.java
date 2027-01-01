/*
 * Shattered Lab, content pack "Antiworld: archaeologist".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The archaeologist's hidden well (the fork's ArchaeologistAPI): magic he uses is remembered as effects, not
 * as items, and comes out all at once in a burst. The well is a buff without an icon on the hero it belongs to,
 * so every hero of a party has his own and it is saved with him.
 *  - A burst starts when he loses a quarter of his health at once or the well is full; the perfected one's
 *    at any damage and at the sight of a new enemy, the petrified one's only by the action button.
 *  - It runs in Hero.act (ArchaeologistClass.endsAct), never inside an animation or a damage callback. An
 *    effect that takes him to another floor pauses it; the rest follows there.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.archaeologist;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.arms.BetrayerExtracts;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.arms.VampireWeapons;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tarot.TarotCard;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.Runestone;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.CursedWand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Collection;

public class ArchaeologyWell extends Buff implements ActionIndicator.Action {

	public enum Kind { SCROLL, DRINK, THROW, WAND, CURSED_WAND, STONE, ENCHANTMENT, GLYPH, TAROT, SPELL }

	//one remembered effect; curse is the class of the cursed wand effect that happened
	public static class Effect implements Bundlable {
		public Class<?> type, curse;
		public Kind kind;
		public int level;

		public Effect(){}

		public Effect(Class<?> type, Kind kind, int level, Class<?> curse){
			this.type = type;
			this.kind = kind;
			this.level = level;
			this.curse = curse;
		}

		@Override
		public void storeInBundle(Bundle b){
			b.put("type", type);
			b.put("kind", kind);
			b.put("level", level);
			if (curse != null) b.put("curse", curse);
		}

		@Override
		public void restoreFromBundle(Bundle b){
			type = b.getClass("type");
			kind = b.getEnum("kind", Kind.class);
			level = b.getInt("level");
			if (b.contains("curse")) curse = b.getClass("curse");
		}
	}

	{
		revivePersists = true;
	}

	//pool: gone after a burst; fixed: bound wands (autolamp); queue: what is left of the burst going on
	public final ArrayList<Effect> pool = new ArrayList<>(), fixed = new ArrayList<>(), queue = new ArrayList<>();
	public boolean requested, bursting;
	private int burstSize;

	//---------------- whose well ----------------

	public static boolean active(Object o){
		return o instanceof Hero && ((Hero) o).heroClass == HeroClass.ARCHAEOLOGIST;
	}

	public static ArchaeologyWell of(Hero h){
		if (!active(h)) return null;
		ArchaeologyWell w = h.buff(ArchaeologyWell.class);
		return w != null ? w : Buff.affect(h, ArchaeologyWell.class);
	}

	private boolean petrified(){
		return hero().subClass == HeroSubClass.PETRIFIED;
	}

	private boolean perfected(){
		return hero().subClass == HeroSubClass.PERFECTED;
	}

	private int points(Talent t){
		return hero().pointsInTalent(t);
	}

	private static boolean chance(int percent){
		return percent > 0 && Random.Int(100) < percent;
	}

	public int capacity(){
		return ArchaeologistRules.capacity(petrified(), points(Talent.BEWITCHMENT), points(Talent.MAGIC_POOL));
	}

	public int size(){
		return points(Talent.SEALED_MAGIC) + fixed.size() + pool.size();
	}

	//---------------- remembering ----------------

	private void add(Effect e){
		if (size() < capacity()) pool.add(e);
		if (!petrified() && size() >= capacity()) requested = true;
	}

	private static void record(Hero h, Item item, Kind kind, Class<?> curse){
		if (!active(h) || item == null || MagicReplay.running() || !h.isAlive()) return;
		ArchaeologyWell w = of(h);
		if (w.bursting) return;
		Effect e = new Effect(item.getClass(), kind, item.trueLevel(), curse);
		w.add(e);
		if (chance(ArchaeologistRules.demonismChance(w.points(Talent.DEMONISM)))) w.add(e);
		if (kind == Kind.DRINK){
			if (item instanceof BetrayerExtracts.Drinkable && h.hasTalent(Talent.INFERNAL_K)) w.add(e);
			if (w.petrified() && chance(ArchaeologistRules.trialChance(w.points(Talent.LAZY_COMPUTATION)))) w.add(e);
		}
	}

	//Potion.drink (ArchaeologistClass.onPotionDrunk) and the exotic potions that ask for a target first
	public static void drunk(Hero h, Potion potion){
		record(h, potion, Kind.DRINK, null);
	}

	public static void shattered(Hero h, Potion potion){
		record(h, potion, Kind.THROW, null);
	}

	//Scroll.readAnimation: true if a replay reads the scroll, which takes no time and shows nothing
	public static boolean scrollRead(Hero h, Scroll scroll){
		if (MagicReplay.running()) return true;
		if (active(h) && MagicReplay.scrollSupported(scroll)) record(h, scroll, Kind.SCROLL, null);
		return false;
	}

	//TargetedSpell.onSpellused and InventorySpell: true if a replay casts the spell
	public static boolean spellCast(Hero h, Item spell){
		if (MagicReplay.running()) return true;
		if (MagicReplay.spellSupported(spell)) record(h, spell, Kind.SPELL, null);
		return false;
	}

	//Wand.wandUsed; a cursed wand is remembered with its effect instead
	public static void wandUsed(Hero h, Wand wand){
		if (!wand.cursed) record(h, wand, Kind.WAND, null);
	}

	public static void cursedZapped(Char user, Item origin, CursedWand.CursedEffect effect){
		if (active(user) && origin instanceof Wand) record((Hero) user, origin, Kind.CURSED_WAND, effect.getClass());
	}

	//Talent.onRunestoneUsed
	public static void stoneUsed(Hero h, Class<?> cls){
		if (active(h) && Runestone.class.isAssignableFrom(cls) && !MagicReplay.running()){
			record(h, (Item) Reflection.newInstance(cls), Kind.STONE, null);
		}
	}

	public static void cardUsed(Hero h, TarotCard card){
		record(h, card, Kind.TAROT, null);
	}

	//Weapon.proc and Armor.proc
	public static void enchantProc(Char attacker, Weapon weapon, Weapon.Enchantment enchant){
		if (active(attacker) && enchant != null) curse((Hero) attacker, enchant.getClass(), enchant.curse(), Kind.ENCHANTMENT, weapon.trueLevel());
	}

	public static void glyphProc(Char defender, Armor armor, Armor.Glyph glyph){
		if (active(defender) && glyph != null) curse((Hero) defender, glyph.getClass(), glyph.curse(), Kind.GLYPH, armor.trueLevel());
	}

	private static void curse(Hero h, Class<?> type, boolean curse, Kind kind, int level){
		if (MagicReplay.running() || h.pointsInTalent(Talent.ARCHAEOLOGY_CURSE) < (curse ? 2 : 1)) return;
		ArchaeologyWell w = of(h);
		if (!w.bursting && chance(15)) w.add(new Effect(type, kind, level, null));
	}

	//---------------- autolamp ----------------

	public static boolean canBind(Hero h, Item wand){
		if (!active(h) || !(wand instanceof Wand) || h.subClass != HeroSubClass.PERFECTED || !h.belongings.contains(wand)) return false;
		ArchaeologyWell w = of(h);
		return w.fixed.size() < h.pointsInTalent(Talent.AUTOLAMP) && w.size() < w.capacity();
	}

	public static void bind(Hero h, Wand wand){
		if (!canBind(h, wand)) return;
		ArchaeologyWell w = of(h);
		w.fixed.add(new Effect(wand.getClass(), wand.cursed ? Kind.CURSED_WAND : Kind.WAND, wand.trueLevel(), null));
		wand.detachAll(h.belongings.backpack);
		if (w.size() >= w.capacity()) w.requested = true;
		h.spendAndNext(1);
	}

	//---------------- what sets it off ----------------

	public static void damaged(Hero h, int damage){
		if (!active(h) || !h.isAlive()) return;
		ArchaeologyWell w = of(h);
		if (!w.bursting && ArchaeologistRules.damageTriggers(w.petrified(), w.perfected(), damage, h.HT)) w.requested = true;
	}

	public static void spotted(Hero h){
		if (!active(h)) return;
		ArchaeologyWell w = of(h);
		if (w.perfected() && !w.bursting) w.requested = true;
	}

	//---------------- the burst ----------------

	private void start(){
		requested = false;
		if (size() == 0) return;
		ArrayList<Effect> old = new ArrayList<>(pool);
		pool.clear();
		queue.clear();
		int sealed = points(Talent.SEALED_MAGIC);
		if (sealed > 0) queue.add(new Effect(WandOfMagicMissile.class, Kind.WAND, 0, null));
		if (sealed > 1) queue.add(new Effect(WandOfFrost.class, Kind.WAND, 0, null));
		queue.addAll(fixed);
		queue.addAll(old);
		Random.shuffle(queue);
		burstSize = queue.size();
		bursting = true;
		if (perfected()){
			Random.shuffle(old);
			int kept = ArchaeologistRules.retention(old.size(), points(Talent.ART_OF_MAGIC));
			for (int i = 0; i < kept; i++) pool.add(old.get(i));
		}
	}

	//the hero's turn: true if it can't go on (he left the floor or died)
	public boolean burst(){
		Hero h = hero();
		if (!h.isAlive()) return false;
		if (requested && !bursting) start();
		if (!bursting) return false;
		Level origin = Dungeon.level;
		while (!queue.isEmpty() && h.isAlive() && Dungeon.level == origin){
			Effect e = queue.remove(0);
			//what is left is saved, and goes on where the hero arrives
			if (replay(h, e)) return true;
			if (petrified() && rareUseful(e) && chance(ArchaeologistRules.trialChance(points(Talent.ROCK_STABILITY))) && replay(h, e)) return true;
		}
		if (!h.isAlive() || Dungeon.level != origin) return true;
		finish();
		return !h.isAlive();
	}

	private static boolean rareUseful(Effect e){
		return e.type == ScrollOfUpgrade.class || e.type == PotionOfStrength.class || e.type == PotionOfHealing.class
				|| e.type == ScrollOfRemoveCurse.class || e.type == BetrayerExtracts.Dreams.class;
	}

	private static boolean replay(Hero h, Effect e){
		if (e.type == null || e.kind == null) return false;
		Object magic = Reflection.newInstance(e.type);
		if (magic == null) return false;
		int cell = MagicReplay.target(h);
		Char ch = Actor.findChar(cell);
		if (e.kind == Kind.ENCHANTMENT){
			if (ch == null || ch == h || ch.alignment != Char.Alignment.ENEMY) return false;
			Weapon.Enchantment en = (Weapon.Enchantment) magic;
			Weapon w = new VampireWeapons.BattleStone();
			w.level(e.level);
			int base = Math.max(1, h.lvl);
			int damage = en.proc(w, h, ch, base) - base;
			if (ch.isAlive() && damage > 0) ch.damage(damage, en);
			return false;
		}
		if (e.kind == Kind.GLYPH){
			if (ch == null || ch == h) return false;
			Armor armor = new ClothArmor();
			armor.level(e.level);
			((Armor.Glyph) magic).proc(armor, ch, h, Math.max(1, h.lvl));
			return false;
		}
		Item item = (Item) magic;
		item.level(e.level);
		switch (e.kind){
			case SCROLL:      return MagicReplay.scroll(h, (Scroll) item, cell);
			case DRINK:       MagicReplay.drink(h, (Potion) item, cell); return false;
			case THROW:       MagicReplay.shatter(h, (Potion) item, cell); return false;
			case WAND:        MagicReplay.wand(h, (Wand) item, cell); return false;
			case CURSED_WAND: return MagicReplay.cursedWand(h, item, cell, e.curse);
			case STONE:       MagicReplay.stone(h, (Runestone) item, cell); return false;
			case SPELL:       MagicReplay.spell(h, item, cell); return false;
			case TAROT:       return ((TarotCard) item).replay(h, cell);
			default:          return false;
		}
	}

	private void finish(){
		Hero h = hero();
		int released = burstSize;
		bursting = false;
		burstSize = 0;
		ArrayList<Class<? extends Scroll>> known = new ArrayList<>();
		for (Class<? extends Scroll> c : Scroll.getKnown()){
			known.add(c);
			Class<? extends Scroll> exotic = ExoticScroll.regToExo.get(c);
			if (exotic != null) known.add(exotic);
		}
		int pushed = points(Talent.PUSH_MY_SCROLL);
		for (int i = 0; i < pushed && !known.isEmpty(); i++){
			if (size() < capacity()) pool.add(new Effect(Random.element(known), Kind.SCROLL, 0, null));
		}
		if (petrified() && h.hasTalent(Talent.INFERNAL_SLEEP)){
			int rank = points(Talent.INFERNAL_SLEEP);
			Buff.prolong(h, Afterglow.class, Math.max(3, released) * rank);
			Buff.prolong(h, Bless.class, 3f * rank);
		}
		if (perfected() && h.hasTalent(Talent.CHIAROSCURO)){
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
				if (m.isAlive() && m.alignment == Char.Alignment.ENEMY && Dungeon.level.distance(h.pos, m.pos) <= 2){
					m.damage(released * points(Talent.CHIAROSCURO), this);
				}
			}
		}
		GameScene.flash(0x446F22AA);
	}

	//infernal sleep
	public static int damageBonus(Hero h){
		return active(h) && h.buff(Afterglow.class) != null ? 2 * h.pointsInTalent(Talent.INFERNAL_SLEEP) : 0;
	}

	public static int defenseBonus(Hero h){
		if (!active(h)) return 0;
		ArchaeologyWell w = h.buff(ArchaeologyWell.class);
		return w != null && w.bursting ? 2 * h.pointsInTalent(Talent.INFERNAL_SLEEP) : 0;
	}

	//---------------- the petrified one's button ----------------

	//every turn of the hero
	public void maintain(){
		if (petrified()){
			if (ActionIndicator.actionOf(hero()) != this) ActionIndicator.setAction(this);
		} else if (ActionIndicator.actionOf(hero()) == this){
			ActionIndicator.clearAction(this);
		}
	}

	@Override
	public void detach(){
		super.detach();
		ActionIndicator.clearAction(this);
	}

	@Override
	public String actionName(){
		return Messages.get(this, "burst");
	}

	@Override
	public int actionIcon(){
		return ArchaeologistClass.ICONS + ArchaeologistSheet.ICON_BURST;
	}

	@Override
	public int indicatorColor(){
		return 0x66449C;
	}

	@Override
	public void doAction(){
		Hero h = hero();
		if (!active(h) || !petrified() || size() == 0) return;
		requested = true;
		h.spendAndNext(1);
	}

	//---------------- saves ----------------

	@Override
	public void storeInBundle(Bundle b){
		super.storeInBundle(b);
		b.put("pool", pool);
		b.put("fixed", fixed);
		b.put("queue", queue);
		b.put("requested", requested);
		b.put("bursting", bursting);
		b.put("burst_size", burstSize);
	}

	@Override
	public void restoreFromBundle(Bundle b){
		super.restoreFromBundle(b);
		read(b.getCollection("pool"), pool);
		read(b.getCollection("fixed"), fixed);
		read(b.getCollection("queue"), queue);
		requested = b.getBoolean("requested");
		bursting = b.getBoolean("bursting");
		burstSize = b.getInt("burst_size");
	}

	private static void read(Collection<Bundlable> from, ArrayList<Effect> to){
		to.clear();
		for (Bundlable v : from) if (v instanceof Effect && ((Effect) v).type != null && ((Effect) v).kind != null) to.add((Effect) v);
	}
}
