/*
 * Shattered Lab, content pack "Antiworld: tarot".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The pack: the 43 tarot cards, the three phantom items two of them give, and the divination recipe (a card
 * and a scroll of identify make a scroll of divination).
 * With the "pack loot" rule a newly made floor has the fork's 12% chance of one card (not the Library, the
 * boss floors, the last shop or a dead end). The hooks below are called from //SHD lines in game files, most
 * through the Antiworld hook hub (AntiworldItems); with the pack off each gives the game's own value at once
 * and draws no random number.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tarot;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Ghost;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Imp;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Wandmaker;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items.AntiworldItems;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.PackLoot;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.TcRush;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfDivination;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.DeadEndLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.LastShopLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.MiningLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.VaultLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.watabou.utils.Point;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AntiworldTarot extends ContentPack {

	public static final String ID = "antiworld_tarot";

	//the fork's chance of a card on a newly made floor
	public static final float CARD_CHANCE = .12f;
	//the reversed High Priestess: maximum health for good
	public static final int VITALITY = 20;

	@SuppressWarnings("unchecked")
	public static final Class<? extends TarotCard>[] CARDS = new Class[]{
			TarotCard.Priestess.class, TarotCard.ReversedPriestess.class, TarotCard.Death.class, TarotCard.ReversedDeath.class,
			TarotCard.Lovers.class, TarotCard.ReversedLovers.class, TarotCard.Hierophant.class, TarotCard.ReversedHierophant.class,
			TarotCard.Fool.class, TarotCard.ReversedFool.class, TarotCard.Magician.class, TarotCard.ReversedMagician.class,
			TarotCard.Chariot.class, TarotCard.ReversedChariot.class, TarotCard.HangedMan.class, TarotCard.ReversedHangedMan.class,
			TarotCard.Empress.class, TarotCard.ReversedEmpress.class, TarotCard.Judgement.class, TarotCard.ReversedJudgement.class,
			TarotCard.WheelOfFortune.class, TarotCard.ReversedWheelOfFortune.class, TarotCard.Devil.class, TarotCard.ReversedDevil.class,
			TarotCard.Moon.class, TarotCard.ReversedMoon.class,
			TarotCard.Emperor.class,
			TarotCard.Strength.class,
			TarotCard.ReversedStrength.class,
			TarotCard.Hermit.class,
			TarotCard.ReversedHermit.class,
			TarotCard.Justice.class,
			TarotCard.ReversedJustice.class,
			TarotCard.Star.class,
			TarotCard.ReversedStar.class,
			TarotCard.Temperance.class,
			TarotCard.ReversedTemperance.class,
			TarotCard.ReversedTower.class,
			TarotCard.World.class,
			TarotCard.Sun.class,
			TarotCard.ReversedSun.class,
			TarotCard.ReversedWorld.class,
			TarotCard.ReversedEmperor.class
	};

	@Override
	public String id(){
		return ID;
	}

	@Override
	public Image icon(){
		return new ItemSprite( TarotSheet.DEATH );
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add( new LibraryCatalog.Section( "sec_upright" )
				.rowOf( TarotCard.Priestess.class, TarotCard.Death.class, TarotCard.Lovers.class, TarotCard.Hierophant.class,
						TarotCard.Fool.class, TarotCard.Magician.class, TarotCard.Chariot.class )
				.rowOf( TarotCard.HangedMan.class, TarotCard.Empress.class, TarotCard.Judgement.class,
						TarotCard.WheelOfFortune.class, TarotCard.Devil.class, TarotCard.Moon.class )
				.rowOf( TarotCard.Emperor.class, TarotCard.Strength.class, TarotCard.Hermit.class, TarotCard.Justice.class, TarotCard.Star.class, TarotCard.Temperance.class, TarotCard.World.class )
				.rowOf( TarotCard.Sun.class ) );
		out.add( new LibraryCatalog.Section( "sec_reversed" )
				.rowOf( TarotCard.ReversedPriestess.class, TarotCard.ReversedDeath.class, TarotCard.ReversedLovers.class,
						TarotCard.ReversedHierophant.class, TarotCard.ReversedFool.class, TarotCard.ReversedMagician.class,
						TarotCard.ReversedChariot.class )
				.rowOf( TarotCard.ReversedHangedMan.class, TarotCard.ReversedEmpress.class, TarotCard.ReversedJudgement.class,
						TarotCard.ReversedWheelOfFortune.class, TarotCard.ReversedDevil.class, TarotCard.ReversedMoon.class )
				.rowOf( TarotCard.ReversedStrength.class, TarotCard.ReversedHermit.class, TarotCard.ReversedJustice.class, TarotCard.ReversedStar.class, TarotCard.ReversedTemperance.class, TarotCard.ReversedTower.class )
				.rowOf( TarotCard.ReversedEmperor.class, TarotCard.ReversedSun.class, TarotCard.ReversedWorld.class ) );
		out.add( new LibraryCatalog.Section( "sec_phantom" )
				.rowOf( PhantomTome.class, PhantomCookbook.class, PhantomMagicMissile.class ) );
		return out;
	}

	@Override
	public List<Recipe> recipes(){
		return Arrays.<Recipe>asList( new Divination() );
	}

	//a tarot card and a scroll of identify make a scroll of divination
	public static class Divination extends Recipe {

		@Override
		public boolean testIngredients( ArrayList<Item> a ){
			if (a.size() != 2) return false;
			boolean card = false, scroll = false;
			for (Item i : a){
				if (i.cursed || !i.isIdentified() || i.quantity() < 1) return false;
				if (i instanceof TarotCard) card = true;
				else if (i instanceof ScrollOfIdentify) scroll = true;
				else return false;
			}
			return card && scroll;
		}

		@Override
		public int cost( ArrayList<Item> a ){
			return 2;
		}

		@Override
		public Item brew( ArrayList<Item> a ){
			if (!testIngredients( a )) return null;
			for (Item i : a) i.quantity( i.quantity() - 1 );
			return sampleOutput( a );
		}

		@Override
		public Item sampleOutput( ArrayList<Item> a ){
			return new ScrollOfDivination();
		}
	}

	//---------------- hooks ----------------

	private static ContentPack pack;

	public static boolean on(){
		if (pack == null) pack = Packs.byId( ID );
		return pack != null && Packs.enabled( pack );
	}

	private static boolean lootOn(){
		return on() && ModRules.on( PackLoot.ID );
	}

	//what the cards leave on the hero for good: maximum health, talent points and the floors Death made anew
	public static class TarotState extends Buff {

		{
			revivePersists = true;
		}

		public int vitality;
		public int[] fortune = new int[4];
		private final HashMap<Integer, Integer> resets = new HashMap<>();

		public int resets( int depth, int branch ){
			Integer n = resets.get( depth + 1000 * branch );
			return n == null ? 0 : n;
		}

		public void reset( int depth, int branch ){
			resets.put( depth + 1000 * branch, resets( depth, branch ) + 1 );
		}

		@Override
		public void storeInBundle( Bundle b ){
			super.storeInBundle( b );
			b.put( "vitality", vitality );
			b.put( "fortune", fortune );
			int[] keys = new int[resets.size()], values = new int[resets.size()];
			int i = 0;
			for (Map.Entry<Integer, Integer> e : resets.entrySet()){
				keys[i] = e.getKey();
				values[i++] = e.getValue();
			}
			b.put( "reset_floors", keys );
			b.put( "reset_counts", values );
		}

		@Override
		public void restoreFromBundle( Bundle b ){
			super.restoreFromBundle( b );
			vitality = b.getInt( "vitality" );
			if (b.contains( "fortune" ) && b.getIntArray( "fortune" ).length == 4) fortune = b.getIntArray( "fortune" );
			resets.clear();
			if (b.contains( "reset_floors" )){
				int[] keys = b.getIntArray( "reset_floors" ), values = b.getIntArray( "reset_counts" );
				for (int i = 0; i < keys.length && i < values.length; i++) resets.put( keys[i], values[i] );
			}
		}
	}

	public static TarotState state( Hero h ){
		return Buff.affect( h, TarotState.class );
	}

	private static TarotState stateIfAny(){
		return Dungeon.hero() == null ? null : Dungeon.hero().buff( TarotState.class );
	}

	//Char.attack (through the hub): the reversed Chariot doubles the hero's damage while it roots
	public static float attackFactor( Char c ){
		return c instanceof Hero && on() && TarotCard.ChariotCycle.active( c ) ? 2f : 1f;
	}

	//Hero.attackDelay: and halves the time of an attack
	public static float attackDelay( Hero h ){
		return on() && TarotCard.ChariotCycle.active( h ) ? .5f : 1f;
	}

	//Hero.updateHT (through the hub): the reversed High Priestess
	public static long heroHT( long ht ){
		if (!on()) return ht;
		TarotState s = stateIfAny();
		return s == null ? ht : ht + s.vitality;
	}

	//Hero.bonusTalentPoints: the reversed Wheel of Fortune
	public static int fortunePoints( Hero h, int tier ){
		if (tier < 1 || tier > 4 || !on()) return 0;
		TarotState s = h.buff( TarotState.class );
		return s == null ? 0 : s.fortune[tier - 1];
	}

	//Dungeon.seedForDepth: a floor Death made anew gets a seed of its own each time (the fork's formula)
	public static long seed( int depth, int branch, long seed ){
		if (!on()) return seed;
		TarotState s = stateIfAny();
		int n = s == null ? 0 : s.resets( depth, branch );
		return n == 0 ? seed : seed ^ (0x9E3779B97F4A7C15L * n);
	}

	//---------------- Death and the reversed Hanged Man ----------------

	private static boolean rushing( Hero h ){
		return !h.buffs( TcRush.class ).isEmpty() || com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush.active();
	}

	//a quest giver would be lost with the floor, and his quest with him
	private static boolean questGiver( Level l ){
		for (Mob m : l.mobs){
			if (m instanceof Ghost || m instanceof Wandmaker || m instanceof Blacksmith || m instanceof Imp) return true;
		}
		return false;
	}

	public static String libraryRefusal( Item card ){
		return Dungeon.depth == 0 || Dungeon.level instanceof LibraryLevel ? Messages.get( TarotCard.class, "cant_here" ) : null;
	}

	//Death makes the current floor anew: not in the Library, a branch, the Amulet's floor or the way up with it,
	//a boss floor (the fork allowed an unlocked one, which brought a killed boss and its drops back), a rush, or
	//where a quest giver stands
	public static String resetRefusal( Item card ){
		Hero h = Dungeon.hero();
		if (Dungeon.depth < 1 || Dungeon.depth > 25 || Dungeon.branch != 0 || Dungeon.level instanceof LibraryLevel
				|| Dungeon.level.locked || Dungeon.bossLevel() || rushing( h ) || questGiver( Dungeon.level )
				|| h.belongings.getItem( com.shatteredpixel.shatteredpixeldungeon.items.Amulet.class ) != null){
			return Messages.get( TarotCard.class, "cant_here" );
		}
		return null;
	}

	public static void resetFloor( Hero h ){
		state( h ).reset( Dungeon.depth, Dungeon.branch );
		Level.beforeTransition();
		InterlevelScene.mode = InterlevelScene.Mode.RESET;
		ShatteredPixelDungeon.switchNoFade( InterlevelScene.class );
	}

	//the reversed Hanged Man: another floor of the hero's region of the main dungeon, where the game's own
	//teleports between floors may go
	public static String warpRefusal( Item card ){
		Hero h = Dungeon.hero();
		if (Dungeon.depth < 1 || Dungeon.depth > 26 || Dungeon.branch != 0 || Dungeon.level instanceof LibraryLevel
				|| !Dungeon.interfloorTeleportAllowed() || rushing( h )){
			return Messages.get( TarotCard.class, "cant_here" );
		}
		return null;
	}

	public static ArrayList<Integer> regionFloors( int depth ){
		int start = (Math.min( depth, 25 ) - 1) / 5 * 5 + 1;
		ArrayList<Integer> out = new ArrayList<>();
		for (int d = start; d < start + 5; d++) if (d != depth) out.add( d );
		return out;
	}

	public static void warp( Hero h ){
		Level.beforeTransition();
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnDepth = Random.element( regionFloors( Dungeon.depth ) );
		InterlevelScene.returnBranch = 0;
		InterlevelScene.returnPos = -1;
		ShatteredPixelDungeon.switchNoFade( InterlevelScene.class );
	}

	//---------------- the Empress ----------------

	private static TarotCard.Empress empressCard;
	private static MeleeWeapon empressWeapon;

	public static void empress( final Hero h, final MeleeWeapon w, final TarotCard.Empress card ){
		if (w.targetingPrompt() == null){
			empressAbility( h, w, card, h.pos );
		} else {
			GameScene.selectCell( new CellSelector.Listener(){
				@Override
				public void onSelect( Integer c ){
					if (c != null && w.isEquipped( h )) empressAbility( h, w, card, c );
				}

				@Override
				public String prompt(){
					return w.targetingPrompt();
				}
			} );
		}
	}

	private static void empressAbility( Hero h, MeleeWeapon w, TarotCard.Empress card, int cell ){
		if (!h.belongings.contains( card ) || !w.isEquipped( h )) return;
		empressCard = card;
		empressWeapon = w;
		try {
			Method m = MeleeWeapon.class.getDeclaredMethod( "duelistAbility", Hero.class, Integer.class );
			m.setAccessible( true );
			m.invoke( w, h, cell );
		} catch (Exception e){
			com.watabou.noosa.Game.reportException( e );
		}
		//the ability refused (no target, out of reach): the card stays, and so do the charges next time
		if (h.ready) empressCard = null;
		Item.updateQuickslot();
	}

	//MeleeWeapon.beforeAbilityUsed: the Empress pays for the ability instead of the weapon's charges
	public static boolean empressPays( Hero h, MeleeWeapon w ){
		if (empressCard == null) return false;
		TarotCard.Empress card = empressCard;
		empressCard = null;
		if (w != empressWeapon || !h.belongings.contains( card )) return false;
		card.used( h );
		return true;
	}

	//Hero.spendConstant (through the hub): an ability the card was meant for never came
	public static void heroSpent(){
		empressCard = null;
	}

	//---------------- floors ----------------

	//AntiworldMobs.afterGeneration, at the end of Level.create in the level's own random generator: the card of a
	//new floor, and the High Priestess's extra or missing items
	public static void afterGeneration( Level l ){
		//as in the fork: not the quest mine or the vault either
		if (!on() || Dungeon.hero() == null || Dungeon.depth == 0 || l instanceof LibraryLevel || l instanceof DeadEndLevel
				|| l instanceof MiningLevel || l instanceof VaultLevel) return;
		int delta = lootDelta();
		if (lootOn() && !Dungeon.bossLevel() && !(l instanceof LastShopLevel)
				&& Random.Float() < Math.min( 1f, CARD_CHANCE * AntiworldItems.packLootFactor() )){
			place( l, Reflection.newInstance( Random.element( CARDS ) ) );
		}
		for (int i = 0; i < delta; i++) place( l, Generator.randomUsingDefaults() );
		for (int i = 0; i < -delta; i++){
			ArrayList<Heap> choices = new ArrayList<>();
			for (Heap heap : l.heaps.valueList()){
				if (heap.type != Heap.Type.HEAP || heap.items.size() != 1) continue;
				Item item = heap.peek();
				if ((item instanceof Potion && !(item instanceof PotionOfStrength)) || (item instanceof Scroll && !(item instanceof ScrollOfUpgrade))){
					choices.add( heap );
				}
			}
			if (choices.isEmpty()) break;
			l.heaps.remove( Random.element( choices ).pos );
		}
	}

	//the High Priestess: the first new floor after the one where the card was used
	private static int lootDelta(){
		int result = 0;
		for (Hero h : Party.heroes){
			TarotCard.NextFloor b = h.buff( TarotCard.NextFloor.class );
			if (b == null || b.source == Dungeon.depth + 1000 * Dungeon.branch) continue;
			result += b.penalty + (b.chances > 0 && Random.Float() < 1 - Math.pow( .8, b.chances ) ? 2 : 0);
			b.detach();
		}
		return result;
	}

	private static void place( Level level, Item item ){
		if (item == null) return;
		ArrayList<Integer> cells = new ArrayList<>();
		for (int c = 0; c < level.length(); c++){
			if (level.insideMap( c ) && level.passable[c] && !level.pit[c] && !level.avoid[c] && level.heaps.get( c ) == null
					&& level.traps.get( c ) == null && level.findMob( c ) == null && !onTransition( level, c )){
				cells.add( c );
			}
		}
		if (!cells.isEmpty()) level.drop( item, Random.element( cells ) );
	}

	//Level.getTransition(cell) reads Dungeon.level, which is null while a floor is being made
	private static boolean onTransition( Level level, int c ){
		Point p = level.cellToPoint( c );
		for (LevelTransition t : level.transitions) if (t.inside( p )) return true;
		return false;
	}
}
