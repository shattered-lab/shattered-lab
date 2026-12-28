/*
 * Shattered Lab, content pack "Antiworld: heretic".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 *
 * The Heretic, the tainted cleric (HeroClass.TAINTED_CLERIC): the fork's HereticAPI on the pack class hooks.
 *  - Kit: cudgel, cloth armor, food, velvet pouch, waterskin and the anarchist's cookbook in the first quickslot;
 *    the scroll of identify is not known.
 *  - He takes off cursed gear freely, and cursed rings work for him as if they were not cursed. Cursed artifacts
 *    keep their curse here: the fork rewrote the curse checks of every artifact for him, and that is not ported.
 *  - Talents: cursed charms (equipped cursed items count more levels while the spell lasts), blight (cursed luck),
 *    blood for blood (a good effect when hurt), bloody light, cursed pain (upgrades keep curses), exsanguination.
 *  - Beggar: no satiety from anything, and no food is found; each hit gives two different debuffs; timed
 *    negative effects last 20% longer on everyone. Forever big, devouring, meat pain.
 *  - Doomed: curses on weapons and armor pile up, each with a blessing (HereticEffects). Liberation, permanent
 *    charms, enchanted.
 *  - Crown: heresy, bloodletting, lethal injection (Crown33).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.heretic;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Doom;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Recharging;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.WellFed;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.crown.Crown33;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tainted.AlchemistEffects;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tainted.TaintedClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClasses;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClericArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.RemainsItem;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Cudgel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;

public class HereticClass extends TaintedClass {

	public static final int ICONS = 13000;

	//talent icons: cell n of HereticSheet.TALENT_ICONS (the enum's numbers are ICONS + n)
	public static final Talent[] TALENTS = {
			Talent.CURSED_CHARMS, Talent.BLIGHT, Talent.BLOOD_FOR_BLOOD,
			Talent.BLOODY_LIGHT, Talent.CURSED_PAIN, Talent.EXSANGUINATION,
			Talent.LIBERATION, Talent.PERMANENT_CHARMS, Talent.ENCHANTED,
			Talent.FOREVER_BIG, Talent.BEGGAR_DEVOUR, Talent.MEAT_PAIN};

	private final ContentPack pack;

	public HereticClass(ContentPack pack){
		this.pack = pack;
	}

	@Override
	public HeroClass cls(){
		return HeroClass.TAINTED_CLERIC;
	}

	@Override
	public HeroClass base(){
		return HeroClass.CLERIC;
	}

	@Override
	public ContentPack pack(){
		return pack;
	}

	@Override
	public int iconBase(){
		return ICONS;
	}

	public static boolean heretic(Char c){
		return c instanceof Hero && ((Hero) c).heroClass == HeroClass.TAINTED_CLERIC;
	}

	public static boolean beggar(Char c){
		return heretic(c) && ((Hero) c).subClass == HeroSubClass.BEGGAR;
	}

	public static boolean doomed(Char c){
		return heretic(c) && ((Hero) c).subClass == HeroSubClass.DOOMED;
	}

	//---------------- the class ----------------

	@Override
	public void initHero(Hero hero){
		//the common kit already gave the cloth armor, food, velvet pouch and waterskin
		(hero.belongings.weapon = new Cudgel()).identify();
		hero.belongings.weapon.activate(hero);
		AnarchistCookbook book = new AnarchistCookbook();
		book.collect();
		Dungeon.hero().quickslot.setSlot(0, book);
		Scroll.getKnown().remove(ScrollOfIdentify.class);
		Statistics.itemTypesDiscovered.remove(ScrollOfIdentify.class);
	}

	@Override
	public ArmorAbility[] armorAbilities(){
		return Crown33.heretic();
	}

	@Override
	public ClassArmor classArmor(){
		return new ClericArmor();
	}

	@Override
	public RemainsItem remains(){
		return new BloodyPage();
	}

	@Override
	public void classTalents(int tier, ArrayList<Talent> out){
		switch (tier){
			case 1:
				Collections.addAll(out, Talent.CURSED_CHARMS, Talent.BLIGHT, Talent.BLOOD_FOR_BLOOD);
				break;
			case 2:
				Collections.addAll(out, Talent.BLOODY_LIGHT, Talent.CURSED_PAIN, Talent.EXSANGUINATION);
				break;
		}
	}

	@Override
	public void subclassTalents(HeroSubClass sub, ArrayList<Talent> out){
		switch (sub){
			case DOOMED:
				Collections.addAll(out, Talent.LIBERATION, Talent.PERMANENT_CHARMS, Talent.ENCHANTED);
				break;
			case BEGGAR:
				Collections.addAll(out, Talent.FOREVER_BIG, Talent.BEGGAR_DEVOUR, Talent.MEAT_PAIN);
				break;
			default:
				break;
		}
	}

	@Override
	public int heroicEnergyIcon(){
		//the game's own picture (below the pack icons): the crown gives no tier 4 talents anyway
		return HereticSheet.TALENT_HEROIC_ENERGY;
	}

	@Override
	public String spritesheet(){
		return HereticSheet.HERO;
	}

	@Override
	public String avatar(){
		return HereticSheet.AVATAR;
	}

	@Override
	public String talentIcons(){
		return HereticSheet.TALENT_ICONS;
	}

	@Override
	public String heroIcons(){
		return HereticSheet.HERO_ICONS;
	}

	@Override
	public Image icon(){
		return new Image(HereticSheet.EMBLEM);
	}

	@Override
	public Image tabIcon(){
		return new ItemSprite(HereticSheet.ANARCHIST_BOOK, null);
	}

	@Override
	public Image[] infoIcons(){
		//the fork's three perks: the cookbook, cursed gear taken off freely, power from suffering
		return new Image[]{new ItemSprite(HereticSheet.ANARCHIST_BOOK), new ItemSprite(HereticSheet.INVERTED_CROSS),
				new ItemSprite(HereticSheet.POWERFUL_LIGHT)};
	}

	@Override
	public void onClassSet(Hero hero, boolean gained){
		if (gained){
			//the hero editor: a heretic needs his book to cast (a new one, empty of charges)
			if (hero.belongings.getItem(AnarchistCookbook.class) == null){
				AnarchistCookbook book = new AnarchistCookbook();
				book.empty();
				if (!book.collect()) Dungeon.level.drop(book, hero.pos);
			}
		} else {
			Buff.detach(hero, HereticBuffs.Charms.class);
			Buff.detach(hero, HereticBuffs.BloodyLight.class);
			Buff.detach(hero, HereticBuffs.CursedLuck.class);
			Buff.detach(hero, Crown33.Injection.class);
		}
	}

	//---------------- curses (the fork's HereticAPI) ----------------

	//curse effects on an item, at least 1 if it is cursed at all
	public static int curses(Item i){
		Bundlable own = HereticEffects.own(i);
		int n = HereticEffects.count(own, HereticEffects.added(i));
		return Math.max(n, i.cursed ? 1 : 0);
	}

	public static boolean canCurse(Hero h, Item i){
		if (i == null || !(i instanceof EquipableItem || i instanceof Wand)) return false;
		if (!doomed(h) || !(i instanceof Weapon || i instanceof Armor)) return !i.cursed;
		//the doomed piles curses up: repeats once every kind is there
		return true;
	}

	public static boolean curse(Hero h, Item i){
		if (!canCurse(h, i) || !h.belongings.contains(i)) return false;
		if (doomed(h) && (i instanceof Weapon || i instanceof Armor)){
			boolean weapon = i instanceof Weapon;
			Bundlable own = HereticEffects.own(i);
			ArrayList<Bundlable> added = HereticEffects.added(i);
			Class<?>[] cursePool = weapon ? Weapon.Enchantment.curses : Armor.Glyph.curses;
			Class<?>[] goodPool = weapon ? join(Weapon.Enchantment.common, Weapon.Enchantment.uncommon, Weapon.Enchantment.rare)
					: join(Armor.Glyph.common, Armor.Glyph.uncommon, Armor.Glyph.rare);
			ArrayList<Class<?>> existing = new ArrayList<>();
			for (Bundlable e : added) if (HereticEffects.curse(e)) existing.add(e.getClass());
			if (HereticEffects.curse(own)) existing.add(own.getClass());
			Bundlable c = (Bundlable) Reflection.newInstance(Random.element(HereticRules.curseCandidates(cursePool, existing)));
			if (c == null) return false;
			added.add(c);
			//a blessing of a kind the item has none of, while there is one
			addBlessing(added, goodPool, own);
			if (Random.Float() < HereticRules.enchantChance(h.pointsInTalent(Talent.ENCHANTED))) addBlessing(added, goodPool, own);
			HereticEffects.set(i, own, added);
		} else if (i instanceof Weapon){
			((Weapon) i).enchant(Weapon.Enchantment.randomCurse());
		} else if (i instanceof Armor){
			((Armor) i).inscribe(Armor.Glyph.randomCurse());
		}
		i.cursed = true;
		i.cursedKnown = true;
		Item.updateQuickslot();
		return true;
	}

	private static void addBlessing(ArrayList<Bundlable> added, Class<?>[] pool, Bundlable own){
		ArrayList<Class<?>> list = new ArrayList<>(Arrays.asList(pool));
		for (Bundlable e : added) list.remove(e.getClass());
		if (own != null) list.remove(own.getClass());
		if (list.isEmpty()) return;
		Bundlable b = (Bundlable) Reflection.newInstance(Random.element(list));
		if (b != null) added.add(b);
	}

	private static Class<?>[] join(Class<?>[] a, Class<?>[] b, Class<?>[] c){
		ArrayList<Class<?>> out = new ArrayList<>(Arrays.asList(a));
		out.addAll(Arrays.asList(b));
		out.addAll(Arrays.asList(c));
		return out.toArray(new Class<?>[0]);
	}

	private static Bundlable ownCurse(Item i){
		Bundlable e = HereticEffects.own(i);
		return HereticEffects.curse(e) ? e : null;
	}

	//liberation: the kinds of curse on an item; a null kind is a plain curse with no enchantment or glyph
	public static ArrayList<Class<?>> removableCurses(Hero h, Item i){
		ArrayList<Class<?>> types = new ArrayList<>();
		if (!doomed(h) || !h.hasTalent(Talent.LIBERATION) || i == null || !h.belongings.contains(i)) return types;
		LinkedHashSet<Class<?>> unique = new LinkedHashSet<>();
		Bundlable own = ownCurse(i);
		if (own != null) unique.add(own.getClass());
		for (Bundlable e : HereticEffects.added(i)) if (HereticEffects.curse(e)) unique.add(e.getClass());
		types.addAll(unique);
		if (types.isEmpty() && i.cursed) types.add(null);
		return types;
	}

	public static String curseName(Item i, Class<?> type){
		if (type == null) return Messages.get(HereticEffects.class, "ordinary_curse");
		Bundlable e = ownCurse(i);
		if (e == null || e.getClass() != type){
			e = null;
			for (Bundlable x : HereticEffects.added(i)){
				if (x.getClass() == type && HereticEffects.curse(x)){
					e = x;
					break;
				}
			}
		}
		String name = HereticEffects.name(e);
		return name.isEmpty() ? type.getSimpleName() : name;
	}

	public static boolean liberate(Hero h, Item i, Class<?> type){
		if (!removableCurses(h, i).contains(type)) return false;
		if (type != null){
			Bundlable own = HereticEffects.own(i);
			if (own != null && own.getClass() == type && HereticEffects.curse(own)) own = null;
			ArrayList<Bundlable> added = HereticEffects.added(i);
			ArrayList<Bundlable> kept = new ArrayList<>();
			for (Bundlable x : added) if (!(x.getClass() == type && HereticEffects.curse(x))) kept.add(x);
			HereticEffects.set(i, own, kept);
		}
		boolean remaining = ownCurse(i) != null;
		for (Bundlable e : HereticEffects.added(i)) remaining |= HereticEffects.curse(e);
		i.cursed = remaining;
		i.cursedKnown = true;
		Item.updateQuickslot();
		return true;
	}

	//cursed charms: extra levels of an equipped cursed item
	public static int levelBonus(Hero h, Item i){
		if (!heretic(h) || !i.isEquipped(h)) return 0;
		int c = curses(i);
		int base = HereticRules.charm(doomed(h) ? c : (c > 0 ? 1 : 0), h.pointsInTalent(Talent.CURSED_CHARMS));
		int rank = doomed(h) ? h.pointsInTalent(Talent.PERMANENT_CHARMS) : 0;
		return HereticRules.charms(base, rank, h.buff(HereticBuffs.Charms.class) != null);
	}

	//the hunger-powered spell: more damage the hungrier the hero is
	public static int hungerDamage(Hero h){
		Hunger hunger = h.buff(Hunger.class);
		if (hunger != null && hunger.isStarving()) return Random.NormalIntRange(10, 20);
		if (hunger != null && hunger.hunger() >= Hunger.HUNGRY) return Random.NormalIntRange(5, 10);
		return Random.NormalIntRange(2, 5);
	}

	//---------------- the beggar ----------------

	//devouring: an adjacent enemy that is no boss, miniboss or object
	public static boolean canDevour(Hero h, Char enemy){
		return beggar(h) && h.hasTalent(Talent.BEGGAR_DEVOUR) && enemy instanceof Mob && enemy.isAlive()
				&& enemy.alignment == Char.Alignment.ENEMY && !Char.hasProp(enemy, Char.Property.BOSS)
				&& !Char.hasProp(enemy, Char.Property.MINIBOSS) && !Char.hasProp(enemy, Char.Property.OBJECT)
				&& Dungeon.level.adjacent(h.pos, enemy.pos);
	}

	//a removal, not an attack: the usual death, loot and experience
	public static boolean devour(Hero h, Char enemy){
		if (!canDevour(h, enemy)) return false;
		enemy.HP = 0;
		enemy.die(h);
		//linked monsters that stay at 1 health on dying are finished once
		if (Dungeon.level.mobs.contains(enemy)){
			enemy.destroy();
			if (enemy.sprite != null) enemy.sprite.die();
		}
		if (h.isAlive()){
			Poison p = Buff.affect(h, Poison.class);
			//the fork's exact duration, not lengthened as the beggar's other debuffs are
			p.set(HereticRules.devourPoison(h.pointsInTalent(Talent.BEGGAR_DEVOUR)) / PackClasses.debuffDuration(p));
		}
		return true;
	}

	//one of the 13 debuffs of the beggar's hits, meat pain and blight
	public static void debuff(Char c, int id){
		switch (id){
			case 0: Buff.prolong(c, Weakness.class, 8); break;
			case 1: Buff.prolong(c, Vulnerable.class, 8); break;
			case 2: Buff.prolong(c, Blindness.class, 5); break;
			case 3: Buff.prolong(c, Slow.class, 5); break;
			case 4: Buff.prolong(c, Paralysis.class, 3); break;
			case 5: Buff.prolong(c, Hex.class, 8); break;
			case 6: Buff.affect(c, Poison.class).set(5); break;
			case 7: Buff.affect(c, Bleeding.class).set(4); break;
			case 8: Buff.affect(c, Doom.class); break;
			case 9:
				Buff.prolong(c, AlchemistEffects.BurningCold.class, 8);
				Buff.affect(c, AlchemistEffects.ColdTicker.class);
				break;
			case 10: Buff.prolong(c, AlchemistEffects.Dying.class, 8); break;
			case 11: Buff.affect(c, Corrosion.class).set(4, 2); break;
			default: Buff.prolong(c, Cripple.class, 5); break;
		}
	}

	//meat pain: real starvation damage gives every enemy in the beggar's room 1 to 3 different debuffs
	public static void meatPain(Hero h){
		int rank = h.pointsInTalent(Talent.MEAT_PAIN);
		Level l = Dungeon.level;
		if (!beggar(h) || rank <= 0 || l == null || !l.insideMap(h.pos)) return;
		Room room = l instanceof RegularLevel ? ((RegularLevel) l).room(h.pos) : null;
		boolean[] area = room == null ? roomArea(l, h.pos) : null;
		for (Mob m : new ArrayList<>(l.mobs)){
			if (!m.isAlive() || m.alignment != Char.Alignment.ENEMY || !l.insideMap(m.pos)) continue;
			if (room != null ? ((RegularLevel) l).room(m.pos) != room : !area[m.pos]) continue;
			ArrayList<Integer> ids = new ArrayList<>();
			for (int n = 0; n < 13; n++) ids.add(n);
			Random.shuffle(ids);
			for (int n = 0; n < Math.min(rank, 3) && m.isAlive(); n++) debuff(m, ids.get(n));
		}
	}

	private static boolean door(int t){
		return t == Terrain.DOOR || t == Terrain.OPEN_DOOR || t == Terrain.LOCKED_DOOR || t == Terrain.CRYSTAL_DOOR
				|| t == Terrain.SECRET_DOOR;
	}

	//a level with no rooms: the open area around origin, bounded by doors and walls
	private static boolean[] roomArea(Level l, int origin){
		boolean[] visited = new boolean[l.length()];
		ArrayDeque<Integer> pending = new ArrayDeque<>();
		visited[origin] = true;
		pending.add(origin);
		int w = l.width();
		while (!pending.isEmpty()){
			int p = pending.removeFirst();
			for (int q : new int[]{p - 1, p + 1, p - w, p + w}){
				if (!l.insideMap(q) || visited[q] || l.solid[q] || l.pit[q] || door(l.map[q])) continue;
				visited[q] = true;
				pending.addLast(q);
			}
		}
		return visited;
	}

	//blood for blood: real damage may give a random good effect for 7 turns
	public static void bloodForBlood(Hero h){
		if (!heretic(h) || !h.isAlive() || Random.Float() >= HereticRules.bloodChance(h.pointsInTalent(Talent.BLOOD_FOR_BLOOD))) return;
		switch (Random.Int(7)){
			case 0: Buff.prolong(h, Adrenaline.class, 7); break;
			case 1: Buff.prolong(h, Bless.class, 7); break;
			case 2: Buff.prolong(h, Haste.class, 7); break;
			case 3: Buff.prolong(h, Invisibility.class, 7); break;
			case 4: Buff.prolong(h, MindVision.class, 7); break;
			case 5: Buff.affect(h, Barrier.class).incShield(5); break;
			default: Buff.prolong(h, Recharging.class, 7); break;
		}
	}

	//the source of the damage the hero is taking (damageTaken), for meat pain after it lands
	private static Object damageSrc;

	//AntiworldItems.heroDamaged (Hero.damage, real damage only): meat pain on starvation, then blood for blood
	public static void hurt(Hero h){
		if (!heretic(h)) return;
		if (damageSrc instanceof Hunger) meatPain(h);
		bloodForBlood(h);
	}

	//the hunger of a beggar is kept as the game's numbers divided by his stomach (see stomach); when the stomach
	//grows the kept number shrinks so the real hunger stays the same. The difference goes in as satiety, with
	//the stomach rules off for that one call
	private static boolean rawHunger;

	static void rescaleHunger(Hero h, float from, float to){
		Hunger hunger = h.buff(Hunger.class);
		if (hunger == null || from == to) return;
		Bundle b = new Bundle();
		hunger.storeInBundle(b);
		float level = b.getFloat("level");
		float delta = level - level * from / to;
		if (delta == 0) return;
		rawHunger = true;
		try {
			hunger.affectHunger(delta, true);
		} finally {
			rawHunger = false;
		}
	}

	//---------------- hooks ----------------

	@Override
	public int damageRoll(Hero hero, KindOfWeapon wep, int dmg){
		if (heretic(hero) && hero.buff(HereticBuffs.BloodyLight.class) != null) dmg += 2;
		return dmg;
	}

	@Override
	public float attackSpeed(Hero hero){
		return Crown33.injected(hero) ? 2f : 1f;
	}

	@Override
	public float speed(Hero hero, float speed){
		return Crown33.injected(hero) ? speed * 2f : speed;
	}

	@Override
	public int attackProc(Hero hero, Char enemy, int dmg){
		if (!heretic(hero) || enemy == null || !enemy.isAlive()) return dmg;
		if (beggar(hero)){
			int n = Random.Int(13), m = (n + 1 + Random.Int(12)) % 13;
			debuff(enemy, n);
			debuff(enemy, m);
		}
		if (hero.pointsInTalent(Talent.BLIGHT) >= 3 && hero.buff(HereticBuffs.CursedLuck.class) != null && Random.Float() < .25f){
			debuff(enemy, Random.Int(13));
		}
		return dmg;
	}

	@Override
	public void onSpend(Hero hero, float time){
		if (!heretic(hero) || time <= 0) return;
		AnarchistCookbook b = hero.belongings.getItem(AnarchistCookbook.class);
		if (b != null) b.recharge(hero, time);
	}

	@Override
	public void onMobDie(Hero hero, Mob mob, Object cause){
		if (mob.alignment == Char.Alignment.ENEMY) Crown33.enemyKilled(hero, cause);
	}

	@Override
	public int itemBoost(Hero hero, Item item){
		return heretic(hero) ? levelBonus(hero, item) : 0;
	}

	@Override
	public int damageTaken(Hero hero, int dmg, Object src){
		if (heretic(hero)) damageSrc = src;
		return dmg;
	}

	//passive glyphs among a doomed armor's piled-up ones, and its own one inside the pile
	@Override
	public int glyphLevel(Hero hero, Class<? extends Armor.Glyph> glyph){
		if (!heretic(hero)) return -1;
		Armor a = hero.belongings.armor();
		if (a == null || !(a.glyph instanceof HereticEffects.Glyphs) || hero.buff(MagicImmune.class) != null) return -1;
		HereticEffects.Glyphs g = (HereticEffects.Glyphs) a.glyph;
		if ((g.own != null && g.own.getClass() == glyph) || g.hasAdded(glyph)) return a.buffedLvl();
		return -1;
	}

	@Override
	public boolean itemBlocked(Hero hero, Item item){
		return beggar(hero) && item instanceof Food && !(item instanceof DarknessShard);
	}

	@Override
	public void act(Hero hero){
		//well fed never stops the beggar's hunger
		if (beggar(hero) && hero.buff(WellFed.class) != null) Buff.detach(hero, WellFed.class);
	}

	@Override
	public void onTalentUpgraded(Hero hero, Talent talent){
		if (talent == Talent.FOREVER_BIG && beggar(hero)){
			int rank = hero.pointsInTalent(Talent.FOREVER_BIG);
			rescaleHunger(hero, HereticRules.stomachFactor(rank - 1), HereticRules.stomachFactor(rank));
		}
	}

	@Override
	public float debuffDuration(Hero hero, Char target, Class<?> buff){
		return beggar(hero) && PackClasses.buffType(buff) == Buff.buffType.NEGATIVE ? 1.2f : 1f;
	}

	@Override
	public float lootFactor(Hero hero, Mob mob){
		if (!heretic(hero) || hero.buff(HereticBuffs.CursedLuck.class) == null) return 1f;
		int cursed = 0, negative = 0;
		for (Item i : hero.belongings) if (curses(i) > 0) cursed++;
		for (Buff b : mob.buffs()) if (b.type == Buff.buffType.NEGATIVE) negative++;
		return HereticRules.loot(cursed, negative, hero.pointsInTalent(Talent.BLIGHT));
	}

	//forever big: the beggar's hunger thresholds and capacity are 2 to 4 times the game's
	@Override
	public float stomach(Hero hero){
		return beggar(hero) && !rawHunger ? HereticRules.stomachFactor(hero.pointsInTalent(Talent.FOREVER_BIG)) : 1f;
	}

	@Override
	public boolean noSatiety(Hero hero){
		return beggar(hero) && !rawHunger;
	}

	@Override
	public boolean cursedGearWorks(Hero hero){
		return heretic(hero);
	}

	//cursed pain (scrolls of upgrade, magical infusion): the curse, its enchantment or glyph stay; for any
	//heretic the piled-up effects stay even when the upgrade takes the item's own one away
	private static Item upgrading;
	private static boolean oldCurse, preserve;
	private static Bundlable oldEffect;
	private static ArrayList<Bundlable> oldAdded;

	@Override
	public void beforeUpgrade(Hero hero, Item item){
		upgrading = null;
		if (!heretic(hero)) return;
		upgrading = item;
		preserve = hero.hasTalent(Talent.CURSED_PAIN) && item.cursed;
		oldCurse = item.cursed;
		oldEffect = item instanceof Weapon ? ((Weapon) item).enchantment : item instanceof Armor ? ((Armor) item).glyph : null;
		oldAdded = HereticEffects.added(item);
	}

	@Override
	public Item afterUpgrade(Hero hero, Item item){
		if (upgrading == null || !heretic(hero)) return item;
		upgrading = null;
		Bundlable now = item instanceof Weapon ? ((Weapon) item).enchantment : item instanceof Armor ? ((Armor) item).glyph : null;
		if (preserve){
			item.cursed = oldCurse;
			if (oldEffect != null && HereticEffects.curse(oldEffect) && now != oldEffect){
				if (item instanceof Weapon) ((Weapon) item).enchant((Weapon.Enchantment) oldEffect);
				else if (item instanceof Armor) ((Armor) item).inscribe((Armor.Glyph) oldEffect);
				now = oldEffect;
			}
		}
		//the piled-up effects are the item's, apart from its own one
		if (!oldAdded.isEmpty() && !(now instanceof HereticEffects.Enchantments || now instanceof HereticEffects.Glyphs)){
			HereticEffects.set(item, now, oldAdded);
		}
		oldEffect = null;
		oldAdded = null;
		return item;
	}

}
