/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The pack: foods, two wands, four rings, seven artifacts, eight trinkets, a brew, a spell and shards.
 * Every hook below is called from one //SHD line in a game file. With the pack off each returns the
 * game's own value at once and draws no random number; with the pack on, nothing random is drawn unless
 * the item behind the hook is worn or carried.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.arms.AntiworldArms;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.arms.BetrayerExtracts;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.gnomes.AntiworldGnomes;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.gnomes.PrismShard;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity.AntiworldRatCity;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity.RatFlute;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity.RatPotion;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.twarrior.AntiworldTaintedWarrior;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.twarrior.CursedFreedomShard;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.twarrior.SpoiledAle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.twarrior.Wine;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.crown.CrownAbility;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tarot.AntiworldTarot;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.twarrior.TaintedWarriorClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClasses;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.PackLoot;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Berry;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.food.StewedMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WornShortsword;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;

public class AntiworldItems extends ContentPack {

	public static final String ID = "antiworld_items";

	//the fork's rolls on game sources: a quest wand of the wandmaker, berries from grass
	public static final float NUCLEAR_CHANCE = .15f, CHILI_CHANCE = .10f, BLUEBERRY_CHANCE = .20f;

	@Override
	public String id(){
		return ID;
	}

	@Override
	public Image icon(){
		return new ItemSprite( AntiSheet.SAKE );
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add( new LibraryCatalog.Section( "sec_food" )
				.rowOf( Sake.class, Chili.class, Twix.class, DevilPineapple.class, SleepyAle.class, CheesyCheetos.class )
				.rowOf( HolyMango.class, AntiBlueberry.class, AstronomersSnack.class, SuperFood.class, RatCheese.class, DesertRoot.class ) );
		//items of the other Antiworld packs stand here among their kind while those packs are on; each pack
		//keeps them in its own room while this one is off
		if (LibraryCatalog.packOn( AntiworldTaintedWarrior.ID )) out.add( new LibraryCatalog.Section( "sec_tw_food" )
				.rowOf( SpoiledAle.class, Wine.class, CursedFreedomShard.class ) );
		out.add( new LibraryCatalog.Section( "sec_wands_rings" )
				.rowOf( NuclearWand.class, PermanentlyCursedWand.class )
				.rowOf( RingOfSlowing.class, RingOfNature.class, RingOfEpoch.class, RingOfMagic.class )
				.rowOf(RingOfInformation.class));
		out.add( new LibraryCatalog.Section( "sec_artifacts" )
				.rowOf( StoneSkull.class, MinerArtifacts.HandCannon.class, MinerArtifacts.StalngornSling.class, MinerArtifacts.CharmingRattle.class )
				.rowOf( MinerArtifacts.Pedometer.class, MinerArtifacts.SeedLauncher.class, MinerArtifacts.WeddingDove.class ) );
		if (LibraryCatalog.packOn( AntiworldGnomes.ID )) out.add( new LibraryCatalog.Section( "sec_gnomes" )
				.rowOf( PrismShard.class ) );
		out.add( new LibraryCatalog.Section( "sec_trinkets" )
				.rowOf( FusedVessel.class, MeatCube.class, CriminalShadowTrinket.class, MinerTrinkets.VLCFA.class )
				.rowOf( MinerTrinkets.AdvertisingPoster.class, MinerTrinkets.BichPacket.class, MinerTrinkets.CategoryYMeat.class, MinerTrinkets.Ossification.class ) );
		out.add( new LibraryCatalog.Section( "sec_other" )
				.rowOf( Superfrost.class, WallSpell.class, IceShards.class, MaskShards.class )
				.rowOf( IndorShard.Freedom.class, IndorShard.Power.class, IndorShard.Mirror.class, IndorShard.Earth.class, IndorShard.WeaponShard.class, IndorShard.Sky.class ) );
		if (LibraryCatalog.packOn( AntiworldRatCity.ID )) out.add( new LibraryCatalog.Section( "sec_ratcity" )
				.rowOf( RatFlute.class, RatPotion.class ) );
		if (LibraryCatalog.packOn( AntiworldArms.ID )) out.add( new LibraryCatalog.Section( "sec_betrayer" )
				.rowOf( BetrayerExtracts.Darkness.class, BetrayerExtracts.ExtractOfExtract.class, BetrayerExtracts.Nightmare.class,
						BetrayerExtracts.Dreams.class, BetrayerExtracts.Jumping.class, BetrayerExtracts.Pain.class ) );
		return out;
	}

	//The fork draws its items against a weight of 100 for all of the game's own items of the pool; the
	//pack loot rule counts one per class of the category. So a fork weight w is w / 100 x classes here,
	//which keeps the fork's share of each pool.
	private static Loot fork( Generator.Category cat, Class<? extends Item> item, float weight ){
		return new Loot( cat, item, weight / 100f * Math.max( 1, cat.classes.length ), 0 );
	}

	@Override
	public ArrayList<Loot> loot(){
		ArrayList<Loot> out = new ArrayList<>();
		Generator.Category F = Generator.Category.FOOD;
		out.add( fork( F, Sake.class, 3 ) );
		out.add( fork( F, Twix.class, 3 ) );
		out.add( fork( F, DevilPineapple.class, 3 ) );
		out.add( fork( F, SleepyAle.class, 8 ) );
		out.add( fork( F, CheesyCheetos.class, 3 ) );
		out.add( fork( F, HolyMango.class, 3 ) );
		out.add( fork( Generator.Category.WAND, PermanentlyCursedWand.class, 4 ) );
		//the fork deals its rings like the game's own (a deck share each)
		out.add( new Loot( Generator.Category.RING, RingOfSlowing.class ) );
		out.add( new Loot( Generator.Category.RING, RingOfNature.class ) );
		out.add( new Loot( Generator.Category.RING, RingOfEpoch.class ) );
		out.add( new Loot( Generator.Category.RING, RingOfMagic.class ) );
		out.add( new Loot( Generator.Category.RING, RingOfInformation.class ) );
		Generator.Category A = Generator.Category.ARTIFACT;
		out.add( fork( A, StoneSkull.class, 3 ) );
		out.add( fork( A, MinerArtifacts.HandCannon.class, 8 ) );
		out.add( fork( A, MinerArtifacts.StalngornSling.class, 8 ) );
		out.add( fork( A, MinerArtifacts.CharmingRattle.class, 8 ) );
		out.add( fork( A, MinerArtifacts.Pedometer.class, 8 ) );
		out.add( fork( A, MinerArtifacts.SeedLauncher.class, 8 ) );
		out.add( fork( A, MinerArtifacts.WeddingDove.class, 8 ) );
		Generator.Category T = Generator.Category.TRINKET;
		out.add( fork( T, FusedVessel.class, 6 ) );
		out.add( fork( T, MeatCube.class, 100 ) );
		out.add( fork( T, CriminalShadowTrinket.class, 6 ) );
		out.add( fork( T, MinerTrinkets.VLCFA.class, 8 ) );
		out.add( fork( T, MinerTrinkets.AdvertisingPoster.class, 8 ) );
		out.add( fork( T, MinerTrinkets.BichPacket.class, 8 ) );
		out.add( fork( T, MinerTrinkets.CategoryYMeat.class, 8 ) );
		out.add( fork( T, MinerTrinkets.Ossification.class, 8 ) );
		return out;
	}

	@Override
	public List<Recipe> recipes(){
		return Arrays.<Recipe>asList( new AstronomersSnack.Recipe(), new WallSpell.Recipe(), new Superfrost.Recipe() );
	}

	//---------------- hooks ----------------

	private static ContentPack pack;

	public static boolean on(){
		if (pack == null) pack = Packs.byId( ID );
		return pack != null && Packs.enabled( pack );
	}

	private static Hero hero(){
		return Dungeon.hero();
	}

	//Char.spend: the ring of slowing, for enemies
	public static float enemyTimeScale( Char c ){
		if (c.alignment != Char.Alignment.ENEMY || hero() == null || !on()) return 1f;
		return (float) Math.max( 0.0001, RingOfSlowing.factor( hero() ) );
	}

	//Char.attack: the wedding blessing and VLCFA, on the hero's damage before armor; the arms pack's
	//Twilight, lion skin and emperor's cloak; the tarot's reversed Chariot; the tainted heroes' crown buffs
	public static float attackFactor( Char c ){
		float f = AntiworldArms.attackFactor( c ) * AntiworldTarot.attackFactor( c ) * CrownAbility.attackFactor( c );
		if (!(c instanceof Hero) || !on()) return f;
		Hero h = (Hero) c;
		return f * MinerArtifacts.blessing( h ) * MinerTrinkets.damage( h );
	}

	//Hero.attackSkill: the wedding blessing
	public static float heroAccuracy( Hero h ){
		return on() ? MinerArtifacts.blessing( h ) : 1f;
	}

	//Hero.attackProc: the power shard (a random enchantment on each hit) and double damage; the arms pack's
	//weapons that deal no damage
	public static int heroAttack( Hero h, Char enemy, int damage ){
		if (AntiworldArms.noDamage( h, enemy )) return 0;
		if (!on()) return damage;
		if (h.buff( AntiBuffs.Power.class ) != null){
			Weapon w = h.belongings.attackingWeapon() instanceof Weapon ? (Weapon) h.belongings.attackingWeapon() : new WornShortsword();
			damage = Weapon.Enchantment.random().proc( w, h, enemy, damage );
		}
		if (h.buff( AntiBuffs.DoubleDamage.class ) != null) damage *= 2;
		return damage;
	}

	//Hero.damage, after the damage is done: the stone skull; the arms pack's Stalngorn plate
	public static void heroDamaged( Hero h, int effectiveDamage ){
		AntiworldArms.heroDamaged( h );
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.heretic.HereticClass.hurt( h ); //the heretic's meat pain and blood for blood
		if (on()) StoneSkull.onHeroDamage( h, effectiveDamage );
	}

	//Hero.updateHT: ossification; the tarot's reversed High Priestess; pack class HP (the tainted warrior's
	//talent, added before the ossification as the fork does)
	public static long heroHT( long ht ){
		ht += PackClasses.htBonus( hero() );
		if (on()) ht = MinerTrinkets.health( (int) Math.max( 1, Math.min( Hero.HT_CAP, ht ) ) );
		return AntiworldTarot.heroHT( ht );
	}

	//Hero.drRoll: ossification
	public static int heroDr( int dr ){
		return on() ? MinerTrinkets.defense( dr ) : dr;
	}

	//Hero.speed: ossification
	public static float heroSpeed(){
		return on() ? MinerTrinkets.speed() : 1f;
	}

	//Hero.spendConstant: the miner trinkets' time, the criminal shadow and the pedometer's floors; the arms
	//pack's infernal dagger; the tarot's Empress
	public static void heroSpent( Hero h, float time ){
		AntiworldArms.heroSpent( h, time );
		AntiworldTarot.heroSpent();
		if (time <= 0 || !on()) return;
		MinerTrinkets.turn( h, time );
		if (!h.isAlive()) return;
		CriminalShadowTrinket.check();
		MinerArtifacts.floor( h );
	}

	//Hero.move: the pedometer; the tainted warrior's overwhelming force
	public static void heroMoved( Hero h, int oldPos ){
		TaintedWarriorClass.moved( h, oldPos );
		if (oldPos != h.pos && on()) MinerArtifacts.moved( h );
	}

	//MissileWeapon.decrementDurability: the Stalngorn sling
	public static void missileBroken(){
		if (on()) MinerArtifacts.broken( hero() );
	}

	//PotionOfHealing.cure: clears VLCFA
	public static void cured( Char c ){
		if (c instanceof Hero && on()) MinerTrinkets.cleanse( (Hero) c );
	}

	//Food: category Y meat
	public static float foodFactor( Item food ){
		return on() ? MinerTrinkets.foodFactor( food ) : 1f;
	}

	//Mob.lootChance: the ring of nature for seeds, category Y meat for meat
	public static float dropFactor( Object loot ){
		if (!on() || hero() == null) return 1f;
		float f = 1f;
		if (loot == Generator.Category.SEED || loot instanceof Plant.Seed
				|| (loot instanceof Class && Plant.Seed.class.isAssignableFrom( (Class<?>) loot ))){
			f *= (float) RingOfNature.factor( hero() );
		}
		if (loot == MysteryMeat.class || loot instanceof MysteryMeat) f *= MinerTrinkets.meatDrop();
		return f;
	}

	//HighGrass: the ring of nature scales the seed part of a grass drop, not the stone part
	private static double natureFactor(){
		return !on() || hero() == null ? 1 : RingOfNature.factor( hero() );
	}

	public static float grassChance( float lootChance ){
		double f = natureFactor();
		if (f == 1) return lootChance;
		double stone = lootChance * com.shatteredpixel.shatteredpixeldungeon.items.trinkets.PetrifiedSeed.stoneInsteadOfSeedChance();
		double seed = Math.min( 1 - stone, lootChance * (1 - com.shatteredpixel.shatteredpixeldungeon.items.trinkets.PetrifiedSeed.stoneInsteadOfSeedChance()) * f );
		return (float) (stone + seed);
	}

	public static float grassStoneChance( float lootChance ){
		float stoneChance = com.shatteredpixel.shatteredpixeldungeon.items.trinkets.PetrifiedSeed.stoneInsteadOfSeedChance();
		double f = natureFactor();
		if (f == 1) return stoneChance;
		return (float) (lootChance * stoneChance / Math.max( .000001, grassChance( lootChance ) ));
	}

	//the fork's own drops from game sources come with the pack loot rule, like the pack's other loot
	private static boolean lootOn(){
		return on() && ModRules.on( PackLoot.ID );
	}

	//HighGrass: berries
	public static Item berry(){
		if (!lootOn()) return new Berry();
		float boost = packLootFactor();
		if (Random.Float() < Math.min( 1f, CHILI_CHANCE * boost )) return new Chili();
		return Random.Float() < Math.min( 1f, BLUEBERRY_CHANCE * boost ) ? new AntiBlueberry() : new Berry();
	}

	//Wandmaker: the second reward wand
	public static Wand questWand(){
		if (!lootOn()) return null;
		return Random.Float() < Math.min( 1f, NUCLEAR_CHANCE * packLootFactor() ) ? new NuclearWand() : null;
	}

	//ParchmentScrap.curseChanceMultiplier, Wand, Ring, Artifact: the ring of epoch
	public static float curseFactor(){
		if (hero() == null || !on()) return 1f;
		return (float) RingOfEpoch.factor( hero() );
	}

	//Generator.random(): the ring of magic moves drops into or out of wands and runestones
	public static Generator.Category magicCategory( Generator.Category cat, HashMap<Generator.Category, Float> defaults ){
		if (hero() == null || !on()) return cat;
		double factor = RingOfMagic.factor( hero() );
		if (factor == 1) return cat;
		double wand = defaults.get( Generator.Category.WAND ), stone = defaults.get( Generator.Category.STONE ), total = 0;
		for (float w : defaults.values()) total += w;
		double p = (wand + stone) / total, q = weightedChance( p, factor );
		boolean magic = cat == Generator.Category.WAND || cat == Generator.Category.STONE;
		if (!magic && q > p && Random.Float() < (q - p) / (1 - p)){
			return Random.Float() < wand / (wand + stone) ? Generator.Category.WAND : Generator.Category.STONE;
		}
		if (magic && q < p && Random.Float() < (p - q) / p){
			LinkedHashMap<Generator.Category, Float> other = new LinkedHashMap<>( defaults );
			other.put( Generator.Category.WAND, 0f );
			other.put( Generator.Category.STONE, 0f );
			return Random.chances( other );
		}
		return cat;
	}

	//V7Rules.weightedChance
	static double weightedChance( double p, double factor ){
		if (p <= 0) return 0;
		if (p >= 1 || Double.isInfinite( factor )) return 1;
		return p * factor / (1 - p + p * factor);
	}

	//Generator.randomUsingDefaults(): the ring of magic on the category weights
	public static Generator.Category magicChances( HashMap<Generator.Category, Float> weights ){
		double factor = hero() == null || !on() ? 1 : RingOfMagic.factor( hero() );
		if (factor == 1) return Random.chances( weights );
		LinkedHashMap<Generator.Category, Float> adjusted = new LinkedHashMap<>();
		for (Generator.Category c : Generator.Category.values()){
			Float w = weights.get( c );
			if (w == null) continue;
			adjusted.put( c, (float) (w * ((c == Generator.Category.WAND || c == Generator.Category.STONE) ? Math.min( 1e12, factor ) : 1)) );
		}
		return Random.chances( adjusted );
	}

	//PackLoot: the fused vessel raises the chance of pack items
	public static float packLootFactor(){
		if (!on() || hero() == null) return 1f;
		return 1f + FusedVessel.bonusPercent() / 100f;
	}

	//RegularLevel.createItems: the meat cube
	public static Item meatCube( Item item ){
		return on() && hero() != null ? MeatCube.replace( item ) : item;
	}

	//Recipe.findRecipes: the instant noodle packet and category Y meat
	public static ArrayList<Recipe> recipes( ArrayList<Item> ingredients, ArrayList<Recipe> result ){
		if (!on()) return result;
		ArrayList<Item> base = MinerTrinkets.PacketRecipe.base( ingredients );
		if (!base.isEmpty() && base.size() != ingredients.size()){
			ArrayList<Recipe> wrapped = new ArrayList<>();
			for (Recipe r : Recipe.findRecipes( base )){
				if (!(r instanceof TrinketCatalyst.Recipe)) wrapped.add( new MinerTrinkets.PacketRecipe( r ) );
			}
			return wrapped;
		}
		if (MinerTrinkets.meatCost() > 1){
			for (Iterator<Recipe> i = result.iterator(); i.hasNext(); ){
				Recipe r = i.next();
				if (r instanceof StewedMeat.oneMeat || r instanceof StewedMeat.twoMeat || r instanceof StewedMeat.threeMeat) i.remove();
			}
			Recipe meat = new MinerTrinkets.MeatRecipe();
			if (meat.testIngredients( ingredients )) result.add( meat );
		}
		return result;
	}

	//AlchemyScene: raw meat goes in as a whole stack when stewing takes more pieces
	public static boolean wholeStack( Item item ){
		return item instanceof MysteryMeat && on() && MinerTrinkets.meatCost() > 1;
	}
}
