/*
 * Shattered Lab, content pack "Re-ARranged: Adventurer".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The Adventurer (HeroClass.ADVENTURER): his kit, talents and looks, and his talents' effects on attacks
 * and meals (the fork's hunks in Talent). Other effects are in AdventurerHooks.
 * Subclasses: the Engineer builds with vine ropes (Build), the Explorer reaches farther with them, and the
 * Researcher gets more out of plants and covers enemies in caustic ooze.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Regeneration;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.LeafParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.abilities.Root;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.abilities.Sprout;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.abilities.TreasureMap;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.engineer.Build;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.engineer.WatchTower;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.items.AdventurerArmor;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.items.HoledPouch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.items.Shovel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.ExtrasSheet;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.melee.Machete;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfPurity;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.RemainsItem;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Lucky;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingStone;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;

public class AdventurerClass extends PackClass {

	//first icon number of the adventurer's icon sheets
	public static final int ICONS = 6000;

	private final ContentPack pack;

	public AdventurerClass(ContentPack pack){
		this.pack = pack;
	}

	@Override
	public HeroClass cls(){
		return HeroClass.ADVENTURER;
	}

	@Override
	public ContentPack pack(){
		return pack;
	}

	@Override
	public int iconBase(){
		return ICONS;
	}

	@Override
	public void initHero(Hero hero){
		Shovel shovel = new Shovel();
		(hero.belongings.weapon = shovel).identify();

		Machete machete = new Machete();
		machete.identify().collect();

		ThrowingStone stones = new ThrowingStone();
		stones.identify().collect();

		Dungeon.hero().quickslot.setSlot(0, shovel);
		Dungeon.hero().quickslot.setSlot(1, machete);
		Dungeon.hero().quickslot.setSlot(2, stones);

		new ScrollOfMagicMapping().identify();
		new PotionOfPurity().identify();
	}

	@Override
	public ArmorAbility[] armorAbilities(){
		return new ArmorAbility[]{new Sprout(), new TreasureMap(), new Root()};
	}

	@Override
	public ClassArmor classArmor(){
		return new AdventurerArmor();
	}

	@Override
	public RemainsItem remains(){
		return new HoledPouch();
	}

	@Override
	public void classTalents(int tier, ArrayList<Talent> out){
		switch (tier){
			case 1:
				Collections.addAll(out, Talent.HARVEST_BERRY, Talent.SAFE_POTION, Talent.ROOT,
						Talent.PROTECTIVE_SLASH, Talent.KINETIC_ATTACK);
				break;
			case 2:
				Collections.addAll(out, Talent.NATURES_MEAL, Talent.PHARMACEUTICS, Talent.HERB_EXTRACTION,
						Talent.FIREWATCH, Talent.ROPE_REBOUND, Talent.WEAKENING_POISON);
				break;
			case 3:
				Collections.addAll(out, Talent.LONG_MACHETE, Talent.BLOOMING_WEAPON);
				break;
		}
	}

	@Override
	public void subclassTalents(HeroSubClass sub, ArrayList<Talent> out){
		switch (sub){
			case ENGINEER:
				Collections.addAll(out, Talent.BARRICADE, Talent.WIRE, Talent.WATCHTOWER,
						Talent.CANNON, Talent.MACHINEGUN, Talent.MORTAR);
				break;
			case EXPLORER:
				Collections.addAll(out, Talent.JUNGLE_EXPLORE, Talent.DURABLE_ROPE, Talent.LASSO,
						Talent.ROPE_COLLECTOR, Talent.ROPE_MASTER, Talent.VINE_BIND);
				break;
			case RESEARCHER:
				Collections.addAll(out, Talent.BIOLOGY_PROJECT, Talent.RAPID_GROWTH, Talent.BIO_ENERGY,
						Talent.WATER_ABSORB, Talent.POWERFUL_ACID, Talent.STICKY_OOZE);
				break;
			default:
				break;
		}
	}

	@Override
	public int heroicEnergyIcon(){
		return ICONS + AdventurerSheet.TALENT_HEROIC_ENERGY;
	}

	@Override
	public String spritesheet(){
		return AdventurerSheet.HERO;
	}

	@Override
	public String splashArt(){
		return AdventurerSheet.SPLASH;
	}

	@Override
	public String avatar(){
		return AdventurerSheet.AVATAR;
	}

	@Override
	public String talentIcons(){
		return AdventurerSheet.TALENT_ICONS;
	}

	@Override
	public String heroIcons(){
		return AdventurerSheet.HERO_ICONS;
	}

	@Override
	public Image icon(){
		return new ItemSprite(AdventurerSheet.SHOVEL);
	}

	@Override
	public Image tabIcon(){
		return new ItemSprite(AdventurerSheet.SPADE, null);
	}

	@Override
	public Image[] infoIcons(){
		return new Image[]{new ItemSprite(ExtrasSheet.MACHETE),
				Icons.GRASS.get(),
				new ItemSprite(AdventurerSheet.SHOVEL),
				new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ)};
	}

	@Override
	public void onClassSet(Hero hero, boolean gained){
		if (!gained){
			Buff.detach(hero, Build.class);
		}
	}

	@Override
	public void act(Hero hero){
		//the Engineer's building button
		if (hero.subClass == HeroSubClass.ENGINEER && hero.buff(Build.class) == null){
			Buff.affect(hero, Build.class);
		}
	}

	//---------------- talents ----------------

	//blooming weapon: grass sprouts like the blooming enchantment's
	private static boolean plantGrass(int cell){
		int t = Dungeon.level.map[cell];
		if ((t == Terrain.EMPTY || t == Terrain.EMPTY_DECO || t == Terrain.EMBERS
				|| t == Terrain.GRASS || t == Terrain.FURROWED_GRASS)
				&& Dungeon.level.plants.get(cell) == null){
			if (!Regeneration.regenOn()){
				Level.set(cell, Terrain.FURROWED_GRASS);
			} else {
				Level.set(cell, Terrain.HIGH_GRASS);
			}
			GameScene.updateMap(cell);
			CellEmitter.get( cell ).burst( LeafParticle.LEVEL_SPECIFIC, 4 );
			return true;
		}
		return false;
	}

	@Override
	public int attackProc(Hero hero, Char enemy, int damage){
		if (hero.hasTalent(Talent.BLOOMING_WEAPON)
				&& Random.Float() < 0.05f*hero.pointsInTalent(Talent.BLOOMING_WEAPON)) {
			boolean secondPlant = Random.Float() <= 0.33f;
			ArrayList<Integer> positions = new ArrayList<>();
			for (int i : PathFinder.NEIGHBOURS8){
				positions.add(i);
			}
			Random.shuffle( positions );
			for (int i : positions){
				if (plantGrass(enemy.pos + i)) {
					if (secondPlant) secondPlant = false;
					else break;
				}
			}
			Dungeon.observe();
		}

		//biology project: +10% damage per point to living enemies
		if (hero.hasTalent(Talent.BIOLOGY_PROJECT)) {
			if (!(enemy.properties().contains(Char.Property.INORGANIC) || enemy.properties().contains(Char.Property.UNDEAD))){
				enemy.sprite.emitter().start( ShadowParticle.UP, 0.05f, 3 );
				Sample.INSTANCE.play(Assets.Sounds.BURNING);
				damage = Math.round(damage * (1f + 0.1f*hero.pointsInTalent(Talent.BIOLOGY_PROJECT)));
			}
		}

		//gold hunter: the attack after picking up gold while lucky
		TreasureMap.GoldTracker gold = hero.buff(TreasureMap.GoldTracker.class);
		if (gold != null) {
			damage = Math.round(damage * (1 + 0.1f * hero.pointsInTalent(Talent.GOLD_HUNTER)));
			gold.detach();
		}

		//the Researcher covers enemies in caustic ooze
		if (hero.subClass == HeroSubClass.RESEARCHER && Random.Float() < 0.2f) {
			Buff.affect(enemy, Ooze.class).set(Ooze.DURATION/4f * (1+0.5f*hero.pointsInTalent(Talent.POWERFUL_ACID)));
		}

		//lucky: an enemy this blow kills drops extra loot
		if (hero.buff(TreasureMap.LuckTracker.class) != null && enemy.HP <= damage) {
			Buff.affect(enemy, Lucky.LuckProc.class);
		}

		if (hero.hasTalent(Talent.PROTECTIVE_SLASH)
				&& hero.buff(AdventurerTalents.ProtectiveSlashCooldown.class) == null
				&& !Dungeon.level.adjacent(hero.pos, enemy.pos)) {
			Buff.affect(hero, Barrier.class).setShield(1+2*hero.pointsInTalent(Talent.PROTECTIVE_SLASH));
			Buff.affect(hero, AdventurerTalents.ProtectiveSlashCooldown.class, AdventurerTalents.ProtectiveSlashCooldown.DURATION);
		}

		AdventurerTalents.KineticAttackTracker kinetic = hero.buff(AdventurerTalents.KineticAttackTracker.class);
		if (kinetic != null) {
			damage += Random.IntRange(hero.pointsInTalent(Talent.KINETIC_ATTACK), 2); //1~2 at +1, 2 at +2
			Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
			kinetic.detach();
		}

		return damage;
	}

	@Override
	public boolean quickMeal(Hero hero){
		return hero.hasTalent(Talent.NATURES_MEAL);
	}

	@Override
	public void onFoodEaten(Hero hero, float foodVal, Item food){
		//nature's meal: tall grass grows around the hero, on 4 tiles at +1 and 8 at +2
		if (hero.hasTalent(Talent.NATURES_MEAL)) {
			int[] around = hero.pointsInTalent(Talent.NATURES_MEAL) == 1 ? PathFinder.NEIGHBOURS4 : PathFinder.NEIGHBOURS8;
			for (int i : around) {
				int c = Dungeon.level.map[hero.pos + i];
				if (c == Terrain.EMPTY || c == Terrain.EMPTY_DECO
						|| c == Terrain.EMBERS || c == Terrain.GRASS) {
					Level.set(hero.pos + i, Terrain.HIGH_GRASS);
					GameScene.updateMap(hero.pos + i);
					CellEmitter.get(hero.pos + i).burst(LeafParticle.LEVEL_SPECIFIC, 4);
				}
			}
			Dungeon.observe();
		}
	}

	@Override
	public void onTalentUpgraded(Hero hero, Talent talent){
		//watchtower +2: the towers already standing see farther
		if (talent == Talent.WATCHTOWER && hero.pointsInTalent(Talent.WATCHTOWER) > 1) {
			for (Char ch : Actor.chars()) {
				if (ch instanceof WatchTower) {
					((WatchTower) ch).updateFOV();
				}
			}
			Dungeon.observe();
		}
	}
}
