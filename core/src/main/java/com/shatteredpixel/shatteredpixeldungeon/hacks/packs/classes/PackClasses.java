/*
 * Shattered Lab
 * Registry of the hero classes that content packs add (PackClass), and the entry point of the //SHD hooks
 * in the game's code that a hero class needs. For the game's own six classes every lookup gives null or
 * false and every hook returns its input, so they play exactly as before.
 *
 * A pack class is offered (hero select, its random pick, the cheat class editor) only while its pack is
 * on. Everything else about it always works, so a save of that class keeps loading and playing with the
 * pack switched off.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.RemainsItem;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfMight;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Image;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.RectF;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;

public class PackClasses {

	//the game's own classes, in their order. Random picks that must not change with packs draw from these.
	public static final HeroClass[] VANILLA = {HeroClass.WARRIOR, HeroClass.MAGE, HeroClass.ROGUE,
			HeroClass.HUNTRESS, HeroClass.DUELIST, HeroClass.CLERIC};

	public static final int ICON_BASE = 1000;

	private static ArrayList<PackClass> all;
	private static HashMap<HeroClass, PackClass> byClass;

	//every registered class, its pack on or off
	public static synchronized ArrayList<PackClass> all(){
		if (all == null){
			ArrayList<PackClass> list = new ArrayList<>();
			HashMap<HeroClass, PackClass> map = new HashMap<>();
			for (ContentPack p : Packs.all()){
				for (PackClass c : p.heroClasses()){
					list.add(c);
					map.put(c.cls(), c);
				}
			}
			byClass = map;
			all = list;
		}
		return all;
	}

	//the pack class of cls, null for the game's own classes
	public static PackClass of(HeroClass cls){
		if (cls == null) return null;
		all();
		return byClass.get(cls);
	}

	//Hero.tier: a class can dress by something else than the armor; -1 if it doesn't
	public static int costume(Hero hero){
		PackClass c = of(hero.heroClass);
		return c == null ? -1 : c.costume(hero);
	}

	public static boolean isVanilla(HeroClass cls){
		return Arrays.asList(VANILLA).contains(cls);
	}

	public static PackClass ofSubclass(HeroSubClass sub){
		for (PackClass c : all()){
			if (Arrays.asList(c.cls().subClasses()).contains(sub)) return c;
		}
		return null;
	}

	//offered at hero select, by its random pick and by the cheat class editor: the game's own classes, and
	//a pack's class while the pack is on, and the packs it needs
	public static boolean available(HeroClass cls){
		if (isVanilla(cls)) return true;
		PackClass c = of(cls);
		if (c == null || !Packs.enabled(c.pack())) return false;
		//and the packs it needs (the Gunner needs the guns of rearranged_guns)
		for (String id : c.needsPacks()){
			ContentPack p = Packs.byId(id);
			if (p == null || !Packs.enabled(p)) return false;
		}
		return true;
	}

	public static HeroClass[] availableClasses(){
		ArrayList<HeroClass> out = new ArrayList<>();
		for (HeroClass c : HeroClass.values()) if (available(c)) out.add(c);
		return out.toArray(new HeroClass[0]);
	}

	//the hero is of a pack class (its class badges and other per-class records are skipped)
	public static boolean packHero(){
		return Dungeon.hero() != null && of(Dungeon.hero().heroClass) != null;
	}

	//---------------- class description (HeroClass, Talent, windows) ----------------

	public static void initHero(HeroClass cls, Hero hero){
		PackClass c = of(cls);
		if (c != null) c.initHero(hero);
	}

	//Talent.initClassTalents: fills tiers 1-3 for a pack class (honouring metamorphosis replacements as
	//the game does); false for the game's own classes
	public static boolean classTalents(HeroClass cls, ArrayList<LinkedHashMap<Talent, Integer>> talents,
	                                   LinkedHashMap<Talent, Talent> replacements){
		PackClass c = of(cls);
		if (c == null) return false;
		for (int tier = 1; tier <= 3; tier++){
			ArrayList<Talent> list = new ArrayList<>();
			c.classTalents(tier, list);
			for (Talent t : list){
				if (replacements.containsKey(t)) t = replacements.get(t);
				talents.get(tier - 1).put(t, 0);
			}
		}
		return true;
	}

	//Talent.initSubclassTalents: false for the game's own subclasses
	public static boolean subclassTalents(HeroSubClass sub, ArrayList<LinkedHashMap<Talent, Integer>> talents){
		PackClass c = ofSubclass(sub);
		if (c == null) return false;
		ArrayList<Talent> list = new ArrayList<>();
		c.subclassTalents(sub, list);
		for (Talent t : list) talents.get(2).put(t, 0);
		return true;
	}

	public static ArmorAbility[] armorAbilities(HeroClass cls){
		PackClass c = of(cls);
		return c == null ? null : c.armorAbilities();
	}

	public static String spritesheet(HeroClass cls){
		PackClass c = of(cls);
		return c == null ? null : c.spritesheet();
	}

	public static String splashArt(HeroClass cls){
		PackClass c = of(cls);
		return c == null ? null : c.splashArt();
	}

	public static ClassArmor classArmor(HeroClass cls){
		PackClass c = of(cls);
		return c == null ? null : c.classArmor();
	}

	public static RemainsItem remains(HeroClass cls){
		PackClass c = of(cls);
		return c == null ? null : c.remains();
	}

	public static Image icon(HeroClass cls){
		PackClass c = of(cls);
		return c == null ? null : c.icon();
	}

	public static Image tabIcon(HeroClass cls, Image vanilla){
		PackClass c = of(cls);
		return c == null ? vanilla : c.tabIcon();
	}

	public static Image[] infoIcons(HeroClass cls, Image[] vanilla){
		PackClass c = of(cls);
		return c == null ? vanilla : c.infoIcons();
	}

	//Talent.icon for heroic energy: -1 for the game's own classes
	public static int heroicEnergyIcon(HeroClass cls){
		PackClass c = of(cls);
		return c == null ? -1 : c.heroicEnergyIcon();
	}

	//SurfaceScene's avatar: shows the pack class's portrait; false for the game's own classes
	public static boolean avatar(Image img, HeroClass cls){
		PackClass c = of(cls);
		if (c == null) return false;
		img.texture(c.avatar());
		img.frame(0, 0, 24, 32);
		return true;
	}

	//HeroSprite and MirrorSprite: animations of a pack class whose sheet has frames of its own size, found by
	//the sheet the sprite shows (a disguise shows another class's); null keeps the warrior layout
	public static MovieClip.Animation[] heroAnimations(SmartTexture sheet, int tier){
		if (sheet == null) return null;
		for (PackClass c : all()){
			if (c.ownFrames() && TextureCache.get(c.spritesheet()) == sheet){
				return c.heroAnimations(tier);
			}
		}
		return com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.christmas.XmasLook.animations(sheet);
	}

	//a still frame of a hero of the class in armor of the tier (HeroSprite.avatar, game slots)
	public static Image heroStill(HeroClass cls, int tier){
		PackClass c = of(cls);
		return c == null || !c.ownFrames() ? null : c.heroStill(tier);
	}

	//the start scene's picture of a game slot: the warrior layout's frame of the tier, or the class's own
	public static Image slotImage(HeroClass cls, int tier){
		Image still = heroStill(cls, tier);
		return still != null ? still : new Image(cls.spritesheet(), 0, 15*tier, 12, 15);
	}

	//the start scene's game slot (StartScene.SaveSlotButton.set): the name of a pack class, or of its subclass,
	//that would run into the depth icon on the right is drawn smaller, down to SLOT_NAME_MIN of its size, and
	//cut short past that. slotWidth is the slot's width, hero and steps its hero picture and depth icon, which
	//its layout() puts at 8 from the left and 40 from the right. The game's own classes are left as they are.
	public static final float SLOT_NAME_MIN = 0.6f;

	public static void fitSlotName(HeroClass cls, RenderedTextBlock name, int slotWidth, Image hero, Image steps){
		if (of(cls) == null) return;
		float maxWidth = slotWidth - 40 + (16 - steps.width()) / 2f - (8 + hero.width() + 6) - 1;
		float zoom = 1f / Math.round(PixelScene.defaultZoom * DeviceCompat.getRealPixelScaleX());
		name.zoom(zoom);
		if (name.width() <= maxWidth) return;
		//word gaps don't scale, so step down from the plain ratio until it fits
		float f = Math.max(SLOT_NAME_MIN, Math.min(1f, maxWidth / name.width()));
		name.zoom(zoom * f);
		while (name.width() > maxWidth && f > SLOT_NAME_MIN){
			f = Math.max(SLOT_NAME_MIN, f - 0.02f);
			name.zoom(zoom * f);
		}
		String text = name.text();
		for (int n = text.length() - 1; n > 0 && name.width() > maxWidth; n--){
			name.text(text.substring(0, n).trim() + "..");
		}
	}

	//the hero select button: the warrior layout's frame in class armor, or the class's own
	public static Image selectIcon(HeroClass cls){
		PackClass c = of(cls);
		Image own = c == null ? null : c.selectIcon();
		if (own != null) return own;
		Image still = heroStill(cls, 6);
		return still != null ? still : new Image(cls.spritesheet(), 0, 90, 12, 15);
	}

	//the cheat hero editor changed the hero's class from was to now
	public static void onClassSet(Hero hero, HeroClass was, HeroClass now){
		PackClass c = of(was);
		if (c != null && was != now) c.onClassSet(hero, false);
		c = of(now);
		if (c != null) c.onClassSet(hero, true);
	}

	//---------------- icons ----------------

	private static final HashMap<String, TextureFilm> films = new HashMap<>();

	//HeroIcon: draws an icon of a pack sheet into img; false for the game's own icons
	public static boolean heroIcon(Image img, int icon){
		return packIcon(img, icon, false);
	}

	//TalentIcon: as heroIcon, for talents
	public static boolean talentIcon(Image img, int icon){
		return packIcon(img, icon, true);
	}

	private static boolean packIcon(Image img, int icon, boolean talent){
		if (icon < ICON_BASE) return false;
		for (PackClass c : all()){
			if (icon >= c.iconBase() && icon < c.iconBase() + ICON_BASE){
				String asset = talent ? c.talentIcons() : c.heroIcons();
				img.texture(asset);
				TextureFilm film;
				synchronized (films){
					film = films.get(asset);
					if (film == null){
						film = new TextureFilm(img.texture, 16, 16);
						films.put(asset, film);
					}
				}
				RectF frame = film.get(icon - c.iconBase());
				if (frame != null) img.frame(frame);
				else img.frame(0, 0, 0, 0);
				return true;
			}
		}
		//an icon no class owns: draw nothing rather than crash
		img.frame(0, 0, 0, 0);
		return true;
	}

	//---------------- hooks: each asks every registered class ----------------

	public static float accuracy(Hero hero, Char target, float accuracy){
		for (PackClass c : all()) accuracy = c.accuracy(hero, target, accuracy);
		return accuracy;
	}

	public static boolean dodgesAll(Hero hero){
		for (PackClass c : all()) if (c.dodgesAll(hero)) return true;
		return false;
	}

	public static void onDodge(Hero hero){
		for (PackClass c : all()) c.onDodge(hero);
	}

	public static int drRoll(Hero hero, int dr){
		for (PackClass c : all()) dr = c.drRoll(hero, dr);
		return dr;
	}

	public static int damageRoll(Hero hero, KindOfWeapon wep, int dmg){
		for (PackClass c : all()) dmg = c.damageRoll(hero, wep, dmg);
		dmg = com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items.MoonFury.apply(hero, dmg); //Sprouted moon berries: x4 on the next hit
		return dmg;
	}

	public static float attackSpeed(Hero hero){
		float speed = 1f;
		for (PackClass c : all()) speed *= c.attackSpeed(hero);
		return speed;
	}

	public static boolean attackUsesTurn(Hero hero){
		boolean uses = true;
		for (PackClass c : all()) if (!c.attackUsesTurn(hero)) uses = false;
		return uses;
	}

	public static void afterAttack(Hero hero, Char target, boolean hit){
		for (PackClass c : all()) c.afterAttack(hero, target, hit);
	}

	public static void act(Hero hero){
		if(hero.HP<hero.HT/4) com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.MazeTreasure.saveHero(hero);
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush.onHeroAct(hero);
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedHooks.onHeroAct(hero);
		for (PackClass c : all()) c.act(hero);
	}

	public static int attackProc(Hero hero, Char enemy, int dmg){
		for (PackClass c : all()) dmg = c.attackProc(hero, enemy, dmg);
		return dmg;
	}

	public static float attackMulti(Char attacker, Char defender){
		Hero hero = attacker instanceof Hero ? (Hero) attacker : defender instanceof Hero ? (Hero) defender : Dungeon.hero();
		if (hero == null) return 1f;
		float multi = 1f;
		for (PackClass c : all()) multi *= c.attackMulti(hero, attacker, defender);
		return multi;
	}

	public static int attackerDr(Char attacker, Char enemy, int dr){
		if (!(attacker instanceof Hero)) return dr;
		if (((Hero) attacker).belongings.attackingWeapon() instanceof com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_b.ReedPipe) return 0;
		for (PackClass c : all()) dr = c.attackerDr((Hero) attacker, enemy, dr);
		return dr;
	}

	public static void onKill(Mob mob, Object cause){
		Hero killer = Party.causer(cause);
		if (killer == null) return;
		for (PackClass c : all()) c.onKill(killer, mob);
	}

	public static boolean eyesClosed(Char c){
		if (!(c instanceof Hero)) return false;
		if (c.buff(com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bzmdr.DarkEyes.class) != null) return true;
		for (PackClass p : all()) if (p.eyesClosed((Hero) c)) return true;
		return false;
	}

	public static int mindVisionRange(Hero hero, int range){
		for (PackClass c : all()) range = c.mindVisionRange(hero, range);
		return range;
	}

	public static float evasion(Char owner, Armor armor, float evasion, int excessStr){
		if (!(owner instanceof Hero)) return evasion;
		for (PackClass c : all()) evasion = c.evasion((Hero) owner, armor, evasion, excessStr);
		return evasion;
	}

	//text to add to a weapon's info: "" when no class has any
	public static String weaponInfo(Weapon wep){
		Hero hero = Party.holder(wep);
		String out = wep.gilding == null ? "" : wep.gilding.info();
		if (hero == null) return out;
		for (PackClass c : all()){
			String s = c.weaponInfo(hero, wep);
			if (s != null) out += "\n\n" + s;
		}
		return out;
	}

	public static boolean quickMeal(Hero hero){
		if (hero == null) return false;
		for (PackClass c : all()) if (c.quickMeal(hero)) return true;
		return false;
	}

	public static String damageText(Char defender, Object src, String text){
		for (PackClass c : all()) text = c.damageText(defender, src, text);
		return text;
	}

	public static void onTalentUpgraded(Hero hero, Talent talent){
		for (PackClass c : all()) c.onTalentUpgraded(hero, talent);
	}

	public static void onFoodEaten(Hero hero, float foodVal, Item food){
		for (PackClass c : all()) c.onFoodEaten(hero, foodVal, food);
	}

	public static void onScrollUsed(Hero hero, float factor){
		for (PackClass c : all()) c.onScrollUsed(hero, factor);
	}

	public static void onItemEquipped(Hero hero, Item item){
		for (PackClass c : all()) c.onItemEquipped(hero, item);
	}

	public static void onItemCollected(Hero hero, Item item){
		for (PackClass c : all()) c.onItemCollected(hero, item);
	}

	//---------------- added for the Gunner (pack rearranged_gunner) ----------------

	public static float speed(Hero hero, float speed){
		if(hero.belongings.getItem(com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.MazeTreasure.Dust.class)!=null) speed*=1.2f;
		for (PackClass c : all()) speed = c.speed(hero, speed);
		return speed;
	}

	public static int defenseProc(Hero hero, Char enemy, int damage){
		for (PackClass c : all()) damage = c.defenseProc(hero, enemy, damage);
		return damage;
	}

	public static int damageTaken(Hero hero, int dmg, Object src){
		for (PackClass c : all()) dmg = c.damageTaken(hero, dmg, src);
		return com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bzmdr.DeathDamage.raise(hero, dmg);
	}

	//-1: no pack class gives the hero this glyph
	public static int glyphLevel(Hero hero, Class<? extends Armor.Glyph> glyph){
		int level = -1;
		for (PackClass c : all()) level = Math.max(level, c.glyphLevel(hero, glyph));
		return level;
	}

	public static boolean preventDeath(Hero hero, Object cause){
		if(com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.MazeTreasure.saveHero(hero)) return true;
		for (PackClass c : all()) if (c.preventDeath(hero, cause)) return true;
		return false;
	}

	public static boolean aliveAtZero(Hero hero){
		for (PackClass c : all()) if (c.aliveAtZero(hero)) return true;
		return false;
	}

	public static void onLevelUp(Hero hero){
		for (PackClass c : all()) c.onLevelUp(hero);
	}

	//the defender of an attack is the hero's ally and a class has the hero take the hit
	//the hero who steps in front of the defender and takes the hit, or null
	public static Hero redirect(Char defender){
		if (defender.alignment != Char.Alignment.ALLY || !Dungeon.level.heroFOV[defender.pos]) return null;
		for (Hero hero : Party.heroes){
			if (defender == hero || !Party.isStanding(hero)) continue;
			for (PackClass c : all()) if (c.takesHitFor(hero, defender)) return hero;
		}
		return null;
	}

	public static float redirectMulti(Hero hero){
		float multi = 1f;
		for (PackClass c : all()) multi *= c.hitForMulti(hero);
		return multi;
	}

	public static float resist(Char ch, Class effect){
		if (!(ch instanceof Hero)) return timedDuration(ch, effect);
		if (!(ch instanceof Hero)) return 1f;
		float resist = 1f;
		for (PackClass c : all()) resist *= c.resist((Hero) ch, effect);
		resist *= timedDuration(ch, effect);
		return resist;
	}

	public static int armorMax(Armor armor, int lvl, int max){
		Hero hero = Party.holder(armor);
		if (hero == null) return max;
		for (PackClass c : all()) max = c.armorMax(hero, armor, lvl, max);
		return max;
	}

	public static int itemBoost(Item item){
		Hero hero = Party.holder(item);
		if (hero == null) return 0;
		int boost = 0;
		for (PackClass c : all()) boost += c.itemBoost(hero, item);
		return boost;
	}

	public static float stealth(Char ch, float stealth){
		if (!(ch instanceof Hero)) return stealth;
		for (PackClass c : all()) stealth = c.stealth((Hero) ch, stealth);
		return stealth;
	}

	public static float viewDistance(Hero hero){
		float factor = 1f;
		if (hero == null) return factor;
		for (PackClass c : all()) factor *= c.viewDistance(hero);
		return factor;
	}

	public static boolean noHunger(Char ch){
		if (!(ch instanceof Hero)) return false;
		for (PackClass c : all()) if (c.noHunger((Hero) ch)) return true;
		return false;
	}

	public static void onRest(Hero hero, boolean fullRest){
		for (PackClass c : all()) c.onRest(hero, fullRest);
	}

	public static void onMove(Hero hero){
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.MazeTreasure.onMove(hero);
		for (PackClass c : all()) c.onMove(hero);
	}

	public static void onSpend(Hero hero, float time){
		for (PackClass c : all()) c.onSpend(hero, time);
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel.heroSpent(hero, time); //Too Cruel: Racing the Death
	}

	public static boolean keepsGrass(Char ch){
		if (!(ch instanceof Hero)) return false;
		for (PackClass c : all()) if (c.keepsGrass((Hero) ch)) return true;
		return false;
	}

	public static void onGrassTrampled(Char ch){
		if (!(ch instanceof Hero)) return;
		for (PackClass c : all()) c.onGrassTrampled((Hero) ch);
	}

	public static void onMobDie(Mob mob, Object cause){
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush.onMobDie(mob);
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_tomb.GraveRat.onMobDie(mob);
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.christmas.XmasLook.onMobDie(mob, cause);
		Hero hero = Party.causer(cause);
		if (hero == null) return;
		for (PackClass c : all()) c.onMobDie(hero, mob, cause);
	}

	public static void itemActions(Hero hero, Item item, ArrayList<String> actions){
		if (hero == null) return;
		for (PackClass c : all()) c.itemActions(hero, item, actions);
	}

	public static void itemExecute(Hero hero, Item item, String action){
		if (hero == null || action == null) return;
		for (PackClass c : all()) c.itemExecute(hero, item, action);
	}

	public static int strBonus(Hero hero){
		int bonus = 0;
		for (PackClass c : all()) bonus += c.strBonus(hero);
		return bonus;
	}

	//AntiworldItems.heroHT: the classes' HP bonus, multiplied by the ring of might as the game's own HP is
	public static long htBonus(Hero hero){
		if (hero == null) return 0;
		long bonus = 0;
		for (PackClass c : all()) bonus += c.htBonus(hero);
		return bonus == 0 ? 0 : Math.round(RingOfMight.HTMultiplier(hero) * bonus);
	}

	public static int maxExp(Hero hero, int exp){
		for (PackClass c : all()) exp = c.maxExp(hero, exp);
		return exp;
	}

	public static boolean itemBlocked(Item item){
		if (item == null || Party.heroes.isEmpty()) return false;
		for (Hero hero : Party.heroes) if (!itemBlocked(hero, item)) return false;
		return true;
	}

	//of no use to this hero; found only as long as somebody of the party can use it
	public static boolean itemBlocked(Hero hero, Item item){
		for (PackClass c : all()) if (c.itemBlocked(hero, item)) return true;
		return false;
	}

	public static boolean strengthPotion(Hero hero){
		for (PackClass c : all()) if (!c.strengthPotion(hero)) return false;
		return true;
	}

	public static boolean readUpgrade(Scroll scroll, Hero hero){
		if (hero == null) return false;
		for (PackClass c : all()) if (c.readUpgrade(hero, scroll)) return true;
		return false;
	}

	public static void onPotionDrunk(Hero hero, Potion potion, boolean mustThrow, boolean wasFull){
		if (hero == null) return;
		for (PackClass c : all()) c.onPotionDrunk(hero, potion, mustThrow, wasFull);
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items.AutoPotion.onPotionDrunk(hero, potion); //Sprouted auto potion: invisibility x2
	}

	//MeleeWeapon.damageRoll: the game's random 0 to excess, unless a class changes it
	public static int excessStrDamage(Hero hero, int excess){
		for (PackClass c : all()){
			int dmg = c.excessStrDamage(hero, excess);
			if (dmg >= 0) return dmg;
		}
		return Hero.heroDamageIntRange(0, excess);
	}

	public static void onThrown(Hero hero, Item item, Char enemy, int cell){
		if (hero == null) return;
		for (PackClass c : all()) c.onThrown(hero, item, enemy, cell);
	}

	public static boolean hasTalentTier(Hero hero, int tier){
		for (PackClass c : all()) if (!c.hasTalentTier(hero, tier)) return false;
		return true;
	}

	//---------------- added for the Antiworld heretic (pack antiworld_heretic) ----------------

	private static final HashMap<Class<?>, Buff.buffType> buffTypes = new HashMap<>();

	//the type of a buff class (positive, negative, neutral), from one instance made once; NEUTRAL when it
	//can't be made (an inner class). Only asked by a hook that needs it (a beggar in the run)
	public static Buff.buffType buffType(Class<?> cls){
		synchronized (buffTypes){
			Buff.buffType t = buffTypes.get(cls);
			if (t == null){
				Object b = null;
				try { b = Reflection.newInstanceUnhandled(cls); } catch (Throwable ignored){}
				t = b instanceof Buff ? ((Buff) b).type : Buff.buffType.NEUTRAL;
				buffTypes.put(cls, t);
			}
			return t;
		}
	}

	//resist: timed buffs (FlavourBuff, given with a duration by Buff.append, affect and prolong, which multiply it
	//by the target's resist) last this many times as long on ch; 1 for any other effect
	private static float timedDuration(Char ch, Class effect){
		Hero hero = ch instanceof Hero ? (Hero) ch : Dungeon.hero();
		if (hero == null || effect == null || !FlavourBuff.class.isAssignableFrom(effect)) return 1f;
		float f = 1f;
		for (PackClass c : all()) f *= c.debuffDuration(hero, ch, effect);
		return f;
	}

	//Poison, Corrosion and Burning: a factor on the duration they are set to
	public static float debuffDuration(Buff buff){
		if (buff == null) return 1f;
		Hero hero = buff.target instanceof Hero ? (Hero) buff.target : Dungeon.hero();
		if (hero == null) return 1f;
		synchronized (buffTypes){
			if (!buffTypes.containsKey(buff.getClass())) buffTypes.put(buff.getClass(), buff.type);
		}
		float f = 1f;
		for (PackClass c : all()) f *= c.debuffDuration(hero, buff.target, buff.getClass());
		return f;
	}

	//Mob.lootChance
	public static float lootFactor(Mob mob){
		Hero hero = Dungeon.hero();
		if (hero == null) return 1f;
		float f = 1f;
		for (PackClass c : all()) f *= c.lootFactor(hero, mob);
		return f;
	}

	private static float stomach(Char ch){
		if (!(ch instanceof Hero)) return 1f;
		float f = 1f;
		for (PackClass c : all()) f *= c.stomach((Hero) ch);
		return f;
	}

	//Hunger.act: the hero's hunger grows this many times slower (a bigger stomach)
	public static float hungerDelay(Char ch){
		return stomach(ch);
	}

	//Hunger.affectHunger: the satiety (energy > 0) or hunger (energy < 0) that really reaches the hero
	public static float hungerEnergy(Char ch, float energy){
		if (!(ch instanceof Hero) || energy == 0) return energy;
		if (energy > 0){
			for (PackClass c : all()) if (c.noSatiety((Hero) ch)) return 0;
		}
		float f = stomach(ch);
		return f == 1f ? energy : energy / f;
	}

	//EquipableItem.doUnequip and Ring.soloBonus
	public static boolean cursedGearWorks(Hero hero){
		if (hero == null) return false;
		for (PackClass c : all()) if (c.cursedGearWorks(hero)) return true;
		return false;
	}

	//ScrollOfUpgrade.upgradeItem and MagicalInfusion.upgradeItem
	public static void beforeUpgrade(Hero hero, Item item){
		if (hero == null || item == null) return;
		for (PackClass c : all()) c.beforeUpgrade(hero, item);
	}

	public static Item afterUpgrade(Hero hero, Item item){
		if (hero == null || item == null) return item;
		for (PackClass c : all()) item = c.afterUpgrade(hero, item);
		return item;
	}

	//---------------- added for the Antiworld Archaeologist (pack antiworld_archaeologist) ----------------

	//Hero.act: 0 go on; 1 the turn stops here (the scene changes, or the run is over); 2 the hero is down while a
	//partner still stands, so the turn is over but the game goes on
	public static int endsAct(Hero hero){
		for (PackClass c : all()){
			if (c.endsAct(hero)) return hero.isAlive() || Party.allDowned() ? 1 : 2;
		}
		return 0;
	}

	public static void onDamaged(Hero hero, int damage, Object src){
		for (PackClass c : all()) c.onDamaged(hero, damage, src);
	}

	public static void onMobSpotted(Hero hero){
		for (PackClass c : all()) c.onMobSpotted(hero);
	}

	//---------------- added for the spell swordswoman (pack magicling_spellsword) ----------------

	public static float evasionBonus(Hero hero){
		float bonus = 0;
		for (PackClass c : all()) bonus += c.evasionBonus(hero);
		return bonus;
	}

	public static int armorRoll(Hero hero, int dr){
		for (PackClass c : all()) dr = c.armorRoll(hero, dr);
		return dr;
	}

	public static boolean evades(Char attacker, Char defender, boolean magic){
		if (!(defender instanceof Hero) || attacker == null || attacker == defender) return false;
		for (PackClass c : all()) if (c.evades((Hero) defender, attacker, magic)) return true;
		return false;
	}

	public static float damageDealt(Char target, Object src, float damage){
		if (damage <= 0) return damage;
		damage *= com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.spellsword.Blizzard.damaged(target);
		damage *= com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items.Expose.damaged(target);
		Hero hero = src instanceof Hero ? (Hero) src : Party.causer(src);
		if (hero != null) for (PackClass c : all()) damage *= c.damageDealt(hero, target, src);
		return damage;
	}

	public static float regeneration(Char ch){
		float factor = 1f;
		if (ch instanceof Hero) for (PackClass c : all()) factor *= c.regeneration((Hero) ch);
		return factor;
	}

	public static boolean seesThroughWalls(Char ch){
		if (ch instanceof Hero) for (PackClass c : all()) if (c.seesThroughWalls((Hero) ch)) return true;
		return false;
	}

	//sight blocked by nothing but the edge of the map, which ShadowCaster must never look past
	public static boolean[] onlyEdges(com.shatteredpixel.shatteredpixeldungeon.levels.Level level){
		int w = level.width(), n = level.length();
		boolean[] blocking = new boolean[n];
		for (int x = 0; x < w; x++) blocking[x] = blocking[n-1-x] = true;
		for (int i = 0; i < n; i += w) blocking[i] = blocking[i+w-1] = true;
		return blocking;
	}

	public static float identifySpeed(Hero hero, Item item){
		float factor = 1f;
		for (PackClass c : all()) factor *= c.identifySpeed(hero, item);
		return factor;
	}

	public static boolean refusesEquip(Hero hero, Item item){
		for (PackClass c : all()) if (c.refusesEquip(hero, item)) return true;
		return false;
	}
}
