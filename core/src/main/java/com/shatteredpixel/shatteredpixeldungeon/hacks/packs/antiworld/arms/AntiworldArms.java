/*
 * Shattered Lab, content pack "Antiworld: arms".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The pack: the sleeping vampire's six weapons and six armors, the betrayer's six thrown weapons and six
 * extracts, and six more weapons (Svyatozar glory, Excalibur, the barber's scissors and comb, the
 * ogribator, the Swiss knife).
 * The hooks below are called from //SHD lines in game files, most of them through the Antiworld hook hub
 * (AntiworldItems). With the pack off each returns the game's own value at once and draws no random
 * number; with the pack on, nothing random is drawn unless the item behind the hook is worn or held.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.arms;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items.AntiworldItems;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.PackLoot;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.List;

public class AntiworldArms extends ContentPack {

	public static final String ID = "antiworld_arms";

	//the blacksmith's chance to offer Excalibur as his second weapon
	public static final float EXCALIBUR_CHANCE = .15f;

	@Override
	public String id(){
		return ID;
	}

	@Override
	public Image icon(){
		return new ItemSprite( ArmsSheet.TWILIGHT_SWORD );
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add( new LibraryCatalog.Section( "sec_vampire" )
				.rowOf( VampireWeapons.TwilightSword.class, VampireWeapons.InfernalDagger.class, VampireWeapons.DeadHands.class,
						VampireWeapons.GoldenCredo.class, VampireWeapons.DonkeyJaw.class, VampireWeapons.BattleStone.class )
				.rowOf( VampireArmors.StalngornPlate.class, VampireArmors.LionSkin.class, VampireArmors.EmperorCloak.class,
						VampireArmors.BoarSkin.class, VampireArmors.GasMask.class, VampireArmors.Candibober.class ) );
		//the extracts are brews and elixirs: with the items pack on they stand there among the other brews (AntiworldItems)
		if (LibraryCatalog.packOn( "antiworld_items" )) out.add( new LibraryCatalog.Section( "sec_betrayer_thrown" )
				.rowOf( BetrayerMissiles.Aurelia.class, BetrayerMissiles.SleepyChakram.class, BetrayerMissiles.TenguShuriken.class,
						BetrayerMissiles.CriminalKnives.class, BetrayerMissiles.CupidArrow.class, BetrayerMissiles.ThrowingPear.class ) );
		else out.add( new LibraryCatalog.Section( "sec_betrayer" )
				.rowOf( BetrayerMissiles.Aurelia.class, BetrayerMissiles.SleepyChakram.class, BetrayerMissiles.TenguShuriken.class,
						BetrayerMissiles.CriminalKnives.class, BetrayerMissiles.CupidArrow.class, BetrayerMissiles.ThrowingPear.class )
				.rowOf( BetrayerExtracts.Darkness.class, BetrayerExtracts.ExtractOfExtract.class, BetrayerExtracts.Nightmare.class,
						BetrayerExtracts.Dreams.class, BetrayerExtracts.Jumping.class, BetrayerExtracts.Pain.class ) );
		out.add( new LibraryCatalog.Section( "sec_weapons" )
				.rowOf( SvyatozarGlory.class, Excalibur.class, BarberScissors.class, BarberComb.class, Ogribator.class, SwissKnife.class ) );
		return out;
	}

	//The fork draws its weapons and armors against a weight of 100 for all of the game's own items of the
	//pool; the pack loot rule counts one per class of the category (armor: one per tier). So a fork weight w is
	//w / 100 x classes here, which keeps the fork's share of each pool.
	private static Loot fork( Generator.Category cat, Class<? extends Item> item, float weight ){
		float regular = cat == Generator.Category.ARMOR ? 1 : Math.max( 1, cat.classes.length );
		return new Loot( cat, item, weight / 100f * regular, 0 );
	}

	@Override
	public ArrayList<Loot> loot(){
		ArrayList<Loot> out = new ArrayList<>();
		out.add( fork( Generator.Category.WEP_T5, VampireWeapons.TwilightSword.class, 4 ) );
		out.add( fork( Generator.Category.WEP_T5, VampireWeapons.InfernalDagger.class, 8 ) );
		out.add( fork( Generator.Category.WEP_T4, VampireWeapons.DeadHands.class, 8 ) );
		out.add( fork( Generator.Category.WEP_T3, VampireWeapons.GoldenCredo.class, 8 ) );
		out.add( fork( Generator.Category.WEP_T2, VampireWeapons.DonkeyJaw.class, 8 ) );
		out.add( fork( Generator.Category.WEP_T1, VampireWeapons.BattleStone.class, 8 ) );
		Generator.Category A = Generator.Category.ARMOR;
		out.add( fork( A, VampireArmors.StalngornPlate.class, 4 ) );
		out.add( fork( A, VampireArmors.LionSkin.class, 8 ) );
		out.add( fork( A, VampireArmors.EmperorCloak.class, 8 ) );
		out.add( fork( A, VampireArmors.BoarSkin.class, 8 ) );
		out.add( fork( A, VampireArmors.GasMask.class, 8 ) );
		out.add( fork( A, VampireArmors.Candibober.class, 8 ) );
		out.add( fork( Generator.Category.WEP_T3, SvyatozarGlory.class, 12 ) );
		out.add( fork( Generator.Category.WEP_T3, BarberScissors.class, 100 ) );
		out.add( fork( Generator.Category.WEP_T4, BarberComb.class, 100 ) );
		out.add( fork( Generator.Category.WEP_T5, Ogribator.class, 100 ) );
		//the fork deals its thrown weapons like the game's own of their tier (a deck share each). The game has
		//no tier 6 pool, and tier 1 thrown weapons never drop in it: Aurelia joins tier 5 from the prison on,
		//the pear tier 2, with weights that keep about the fork's chance per thrown weapon drop.
		out.add( new Loot( Generator.Category.MIS_T5, BetrayerMissiles.SleepyChakram.class ) );
		out.add( new Loot( Generator.Category.MIS_T4, BetrayerMissiles.TenguShuriken.class ) );
		out.add( new Loot( Generator.Category.MIS_T3, BetrayerMissiles.CriminalKnives.class ) );
		out.add( new Loot( Generator.Category.MIS_T2, BetrayerMissiles.CupidArrow.class ) );
		out.add( new Loot( Generator.Category.MIS_T5, BetrayerMissiles.Aurelia.class, .7f, 0 ).from( 6 ) );
		out.add( new Loot( Generator.Category.MIS_T2, BetrayerMissiles.ThrowingPear.class, .1f, 0 ) );
		return out;
	}

	@Override
	public List<Recipe> recipes(){
		ArrayList<Recipe> out = new ArrayList<>( BetrayerExtracts.recipes() );
		out.add( new SwissKnife.Craft() );
		return out;
	}

	//the Swiss knife takes a pickaxe, a whip and a tier 1 weapon, which the game keeps out of the pot
	@Override
	public boolean usableInRecipe( Item item ){
		return SwissKnife.ingredient( item ) && !item.isEquipped( Dungeon.hero() );
	}

	//---------------- hooks ----------------

	private static ContentPack pack;

	public static boolean on(){
		if (pack == null) pack = Packs.byId( ID );
		return pack != null && Packs.enabled( pack );
	}

	//drops from game sources come with the pack loot rule, like the pack's other loot
	private static boolean lootOn(){
		return on() && ModRules.on( PackLoot.ID );
	}

	//an ally of a hero in the emperor's cloak
	private static boolean boostedAlly( Char c ){
		return c instanceof Mob && !Party.isHero(c) && c.alignment == Char.Alignment.ALLY
				&& VampireArmors.wears( Dungeon.hero(), VampireArmors.EmperorCloak.class );
	}

	//Char.attack (through the hub): Twilight, the lion skin, the emperor's cloak
	public static float attackFactor( Char c ){
		if (!on()) return 1f;
		float f = c.buff( Twilight.class ) != null ? Twilight.DAMAGE : 1f;
		if (c instanceof Hero && VampireArmors.wears( c, VampireArmors.LionSkin.class )) f *= VampireArmors.LION_DAMAGE;
		if (boostedAlly( c )) f *= VampireArmors.ALLY_DAMAGE;
		return f;
	}

	//Char.attack: the armor of allies in the emperor's cloak's care
	public static int defenderDr( Char defender, int dr ){
		if (dr <= 0 || !on() || !boostedAlly( defender )) return dr;
		return Math.round( dr * VampireArmors.ALLY_DR );
	}

	//Hero.damage (through the hub): the Stalngorn plate counts the hurts
	public static void heroDamaged( Hero h ){
		if (on() && VampireArmors.wears( h, VampireArmors.StalngornPlate.class )){
			((VampireArmors.StalngornPlate) h.belongings.armor()).receivedDamage();
		}
	}

	//Hero.spendConstant (through the hub): the infernal dagger's energy
	public static void heroSpent( Hero h, float time ){
		if (time > 0 && on()) VampireWeapons.InfernalDagger.charge( h, time );
	}

	//Hero.attackProc (through the hub): Excalibur spares dwarves, the knives and the arrow deal no damage
	public static boolean noDamage( Hero h, Char enemy ){
		if (!on()) return false;
		KindOfWeapon w = h.belongings.attackingWeapon();
		return (w instanceof Excalibur && Excalibur.isDwarf( enemy )) || w instanceof BetrayerMissiles.NonDamaging;
	}

	//a blow of the hero's own attack (Char.attack, called by Hero.attack)
	public interface Blow {
		boolean at( Char target );
	}

	//Hero.attack: the scissors strike again, the comb also hits the enemies on the two cells beside the target
	public static boolean extraHits( Hero h, Char enemy, boolean result, Blow blow ){
		if (!on()) return result;
		KindOfWeapon current = h.belongings.attackingWeapon();
		if (current instanceof BarberScissors && enemy.isAlive()){
			result = blow.at( enemy ) || result;
		}
		if (current instanceof BarberComb){
			int w = Dungeon.level.width(), pos = h.pos;
			int dx = Integer.signum( enemy.pos % w - pos % w ), dy = Integer.signum( enemy.pos / w - pos / w );
			int[] xs = {-dy, dy}, ys = {dx, -dx};
			for (int i = 0; i < 2; i++){
				int x = pos % w + (dx != 0 && dy != 0 ? (i == 0 ? dx : 0) : dx + xs[i]);
				int y = pos / w + (dx != 0 && dy != 0 ? (i == 0 ? 0 : dy) : dy + ys[i]);
				if (x < 0 || x >= w || y < 0 || y >= Dungeon.level.height()) continue;
				int cell = x + y * w;
				Char c = Actor.findChar( cell );
				if (c != null && c != enemy && c.alignment == Char.Alignment.ENEMY && Dungeon.level.adjacent( pos, cell )) blow.at( c );
			}
		}
		return result;
	}

	//Blacksmith.Quest.generateRewards: Excalibur may take the place of the second weapon
	public static void smithRewards( ArrayList<Item> rewards ){
		if (!lootOn() || rewards.size() < 2) return;
		if (Random.Float() < Math.min( 1f, EXCALIBUR_CHANCE * AntiworldItems.packLootFactor() )){
			rewards.set( 1, new Excalibur() );
		}
	}

	//ScrollOfUpgrade.upgradeItem, after the upgrade: the battle stone's second level and the boar skin
	public static Item upgraded( Hero h, Item item ){
		if (!on() || item == null) return item;
		//the stone was at +15 or more before this scroll
		if (item instanceof VampireWeapons.BattleStone && item.trueLevel() >= 16) item.level( item.trueLevel() + 1 );
		if (VampireArmors.wears( h, VampireArmors.BoarSkin.class ) && hasCurse( item )
				&& Random.Float() < VampireArmors.BoarSkin.CURSE_CHANCE){
			ScrollOfRemoveCurse.uncurse( h, item );
		}
		return item;
	}

	private static boolean hasCurse( Item item ){
		return item.cursed || (item instanceof Weapon && ((Weapon) item).hasCurseEnchant())
				|| (item instanceof Armor && ((Armor) item).hasCurseGlyph());
	}
}
