/*
 * Shattered Lab
 * Mod rule from Experienced Pixel Dungeon Redone (TrashboxBobylev, GPLv3): perks. At fixed hero levels
 * (5, 10, 16, 23, 31, ...: each next perk needs 5 + the number of perks held more levels than the last)
 * the hero learns a perk. The fork picked it at random; here the hero chooses one of three random ones.
 * 12 of the fork's 18 perks are ported (the others need systems this game does not have), plus two that need
 * the packs "Experienced: fishing" and "Experienced: treasure & curiosities". State: the perks owned, saved
 * in the run. All hooks are static and do nothing while no perk is owned.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ArtifactRecharge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HoldFast;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bee;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.LeafParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.Scene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class ExpPerks extends ModRule {

	public static final String ID = "exp_perks";

	public enum Perk {
		SUCKER_PUNCH,
		DIRECTIVE,
		FOLLOW_UP_STRIKE,
		HOLD_FAST,
		PROTEIN_INFUSION,
		WAND_PRO,
		IRON_WILL,
		MYSTICAL_MEAL,
		ADDITIONAL_MONEY,
		NO_ONESHOTS,
		GRASS_HEALING,
		FRIENDLY_BEES,
		//need a pack
		FISHING_PRO("experienced_fishing"),
		MORE_BAG("experienced_loot");

		public final String pack;

		Perk(){ this(null); }
		Perk(String pack){ this.pack = pack; }

		public String key(){
			return name().toLowerCase();
		}

		public String title(){
			return Messages.titleCase(Messages.get(ExpPerks.class, key() + "_name"));
		}

		public String desc(){
			return Messages.get(ExpPerks.class, key() + "_desc");
		}

		//a perk of a pack is offered while its pack is on
		public boolean offered(){
			if (pack == null) return true;
			com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack p = Packs.byId(pack);
			return p != null && Packs.enabled(p);
		}
	}

	public static final int CHOICES = 3;
	public static final int FIRST_LEVEL = 5;

	private static final String KEY = "shd_perks";

	//perks the hero owns in this run
	public static final ArrayList<Perk> owned = new ArrayList<>();

	@Override
	public String id(){
		return ID;
	}

	@Override
	public String[] conflicts(){
		return new String[0];
	}

	@Override
	public void store(Bundle bundle){
		String[] names = new String[owned.size()];
		for (int i = 0; i < names.length; i++) names[i] = owned.get(i).name();
		bundle.put(KEY, names);
	}

	@Override
	public void restore(Bundle bundle){
		owned.clear();
		if (bundle.contains(KEY)){
			for (String n : bundle.getStringArray(KEY)){
				try {
					Perk p = Perk.valueOf(n);
					if (!owned.contains(p)) owned.add(p);
				} catch (IllegalArgumentException ignored){} //a perk this version does not know
			}
		}
	}

	public static boolean has(Perk p){
		return !owned.isEmpty() && owned.contains(p);
	}

	// ---------------------------------------------------------- levels

	//hero level at which the (index+1)-th perk is learned: 5, 10, 16, 23, 31, 40, ...
	public static int levelFor(int index){
		int lvl = FIRST_LEVEL;
		for (int i = 0; i < index; i++) lvl += 5 + i;
		return lvl;
	}

	public static ArrayList<Perk> available(){
		ArrayList<Perk> out = new ArrayList<>();
		for (Perk p : Perk.values()) if (!owned.contains(p) && p.offered()) out.add(p);
		return out;
	}

	//perks the hero has earned by level and not yet chosen
	public static int owed(Hero hero){
		int n = 0;
		while (levelFor(owned.size() + n) <= hero.lvl && n < available().size()) n++;
		return n;
	}

	//up to CHOICES random perks to choose from
	public static ArrayList<Perk> offer(){
		ArrayList<Perk> pool = available();
		ArrayList<Perk> out = new ArrayList<>();
		while (!pool.isEmpty() && out.size() < CHOICES){
			out.add(pool.remove(Random.Int(pool.size())));
		}
		return out;
	}

	private static boolean choosing = false;

	public static void doneChoosing(){
		choosing = false;
	}

	//Hero.earnExp: after the level-ups, open the choice if a perk is owed
	public static void check(Hero hero){
		if (!ModRules.on(ID) || hero.sprite == null || owed(hero) <= 0) return;
		Scene scene = Game.scene();
		Game.runOnRenderThread(() -> {
			if (scene != Game.scene() || !(scene instanceof GameScene) || !Party.isHero(hero)
					|| choosing || !ModRules.on(ID) || !hero.isAlive() || owed(hero) <= 0) return;
			ArrayList<Perk> offer = offer();
			if (offer.isEmpty()) return;
			choosing = true;
			GameScene.show(new WndPerkChoice(offer));
		});
	}

	public static void learn(Hero hero, Perk perk){
		if (owned.contains(perk)) return;
		owned.add(perk);
		if (hero.buff(PerksBuff.class) == null) Buff.affect(hero, PerksBuff.class);
		GLog.p(Messages.get(ExpPerks.class, "learned", perk.title()));
		if (hero.sprite != null) hero.sprite.emitter().burst(Speck.factory(Speck.STAR), 20);
	}

	// ---------------------------------------------------------- hero perks

	public static class SuckerTracker extends Buff {}
	public static class DirectiveTracker extends Buff {}
	public static class FollowUpTracker extends Buff {}

	//Hero.attackProc: surprise attacks and follow-up strikes
	public static int attackProc(Hero hero, Char enemy, int damage){
		if (owned.isEmpty()) return damage;
		boolean surprise = enemy instanceof Mob && ((Mob) enemy).surprisedBy(hero);
		if (has(Perk.SUCKER_PUNCH) && surprise && enemy.buff(SuckerTracker.class) == null){
			damage += hero.damageRoll() / 4;
			Buff.affect(enemy, SuckerTracker.class);
		}
		if (has(Perk.DIRECTIVE) && surprise && enemy.buff(DirectiveTracker.class) == null){
			Buff.affect(hero, Haste.class, 1.5f);
			Buff.affect(enemy, DirectiveTracker.class);
		}
		if (has(Perk.FOLLOW_UP_STRIKE)){
			if (hero.belongings.attackingWeapon() instanceof MissileWeapon){
				Buff.affect(enemy, FollowUpTracker.class);
			} else if (enemy.buff(FollowUpTracker.class) != null){
				damage += hero.damageRoll() / 4;
				if (!surprise) Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG, 0.75f, 1.2f);
				enemy.buff(FollowUpTracker.class).detach();
			}
		}
		return damage;
	}

	//Hero.rest: waiting in place gives armor (the buff of the Hold fast talent)
	public static void onRest(Hero hero, boolean fullRest){
		if (!fullRest && has(Perk.HOLD_FAST)) Buff.affect(hero, HoldFast.class).pos = hero.pos;
	}

	//HoldFast.armorBonus: the perk works as 2 points in the talent (2-4 armor)
	public static int holdFastBlock(int block){
		return has(Perk.HOLD_FAST) ? Math.max(block, Random.NormalIntRange(2, 4)) : block;
	}

	//share of the hero's satiety: 1 when full, 0 when starving
	private static float satiety(Hero hero){
		Hunger h = hero.buff(Hunger.class);
		if (h == null) return 0;
		return Math.max(0f, Math.min(1f, (Hunger.STARVING - h.hunger()) / Hunger.STARVING));
	}

	public static float evasion(Hero hero, float evasion){
		if (!has(Perk.PROTEIN_INFUSION)) return evasion;
		return evasion * (1f + 0.5f * satiety(hero));
	}

	public static float speed(Hero hero, float speed){
		if (!has(Perk.PROTEIN_INFUSION)) return speed;
		return speed * (1f + satiety(hero));
	}

	public static float wandFactor(){
		return has(Perk.WAND_PRO) ? 0.75f : 1f;
	}

	//Hero.damage: a hit that would kill from full health is halved
	public static int noOneShot(Hero hero, int dmg){
		if (has(Perk.NO_ONESHOTS) && dmg >= hero.HT && hero.HP == hero.HT) return dmg / 2;
		return dmg;
	}

	//Hero.damage: below half health, being hit by a character hurts the enemies around
	public static void ironWill(Hero hero, int taken, Object src){
		if (!has(Perk.IRON_WILL) || !(src instanceof Char) || hero.HP > hero.HT / 2 || !hero.isAlive()) return;
		Sample.INSTANCE.play(Assets.Sounds.HIT_PARRY);
		for (Char c : Actor.chars().toArray(new Char[0])){
			if (c.alignment != Char.Alignment.ENEMY || !c.isAlive() || Dungeon.level.distance(hero.pos, c.pos) > IRON_RADIUS) continue;
			int dmg = Random.NormalIntRange(taken / 3, taken / 2);
			if (dmg > 0) c.damage(dmg, hero);
		}
	}

	public static final int IRON_RADIUS = 2;

	public static void onEat(Hero hero){
		if (has(Perk.MYSTICAL_MEAL)) {
			ArtifactRecharge buff = Buff.affect(hero, ArtifactRecharge.class);
			if (buff.left() < 6) buff.set(6);
		}
	}

	//a killed monster: bonus gold
	public static void onKill(Mob mob){
		if (!has(Perk.ADDITIONAL_MONEY)) return;
		int d = Dungeon.scalingDepth();
		Dungeon.level.drop(new Gold(Random.IntRange(6 + 2 * d, 12 + 4 * d)), mob.pos).sprite.drop();
	}

	//a potion was drunk: healing grows grass around the hero and roots the enemies in it
	public static void onDrink(Potion potion, Hero hero){
		if (!has(Perk.GRASS_HEALING) || !(potion instanceof PotionOfHealing)) return;
		int radius = 2, w = Dungeon.level.width();
		for (int dy = -radius; dy <= radius; dy++){
			for (int dx = -radius; dx <= radius; dx++){
				int x = hero.pos % w + dx, y = hero.pos / w + dy;
				if (x < 0 || y < 0 || x >= w || y >= Dungeon.level.height()) continue;
				int cell = x + y * w;
				Char ch = Actor.findChar(cell);
				if (ch != null && ch.alignment == Char.Alignment.ENEMY) Buff.affect(ch, Roots.class, 3f);
				int t = Dungeon.level.map[cell];
				if ((t == Terrain.EMPTY || t == Terrain.EMBERS || t == Terrain.EMPTY_DECO) && Dungeon.level.plants.get(cell) == null){
					Level.set(cell, Terrain.GRASS);
					GameScene.updateMap(cell);
				}
				if (Dungeon.level.heroFOV[cell]) CellEmitter.get(cell).burst(LeafParticle.LEVEL_SPECIFIC, 3);
			}
		}
	}

	//a bee from a honeypot the hero shattered
	public static void bee(Bee bee){
		if (!has(Perk.FRIENDLY_BEES)) return;
		bee.alignment = Char.Alignment.ALLY;
		bee.setPotInfo(-1, null);
	}

	// ---------------------------------------------------------- pack perks

	//fishing catches: 25% of them are doubled
	public static void fishing(ArrayList<Item> catches){
		if (!has(Perk.FISHING_PRO)) return;
		for (Item i : catches) if (Random.Int(4) == 0) i.quantity(i.quantity() * 2);
	}

	//treasure bags: about 50% more items (half of the items come twice)
	public static ArrayList<Item> moreBag(ArrayList<Item> items){
		if (!has(Perk.MORE_BAG)) return items;
		ArrayList<Item> out = new ArrayList<>(items);
		for (Item i : items) if (i != null && Random.Int(2) == 0) out.add(i.duplicate());
		return out;
	}
}
