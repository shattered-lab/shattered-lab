/*
 * Shattered Lab, content pack "Sprouted: dew".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the dew vial (F items/DewVial, with the text of F windows/WndDewVial in its description).
 *
 * Holds 100 drops (300 once the Tinkerer gave it wings, SproutedState.wings). Every dewdrop picked up goes in
 * while there is room (SproutedDew.pickUp): plain 1, yellow 2, red 5, violet 50. The actions come with the
 * volume, as in the fork:
 * - SIP (more than 0): heals 3 x (1 + (depth-1)/5) HP, Huntress +1 per drop, for 3 drops;
 * - DRINK (more than 2): heals max(v x v x HT/100, v x (1 + (depth-1)/5)), v = the whole volume, for 10 drops;
 *   from 10 drops that is a full heal;
 * - SPLASH (more than 29): haste and invisibility (and levitation with wings) for 10 drops, taking no time;
 * - WATER (more than 49, in place of SIP once the Tinkerer taught it, SproutedState.dewWater): waters the grass
 *   in sight around the hero for 2 drops, taking 3 turns;
 * - BLESS (more than 99): lifts the curses of everything carried and gives each upgradable item a 33% chance
 *   (Mage 38%) of +1 while it is below max(5, 5 + deepest/3) (Mage one more), for 50 drops. With Dew Draw
 *   (SproutedState.dewDraw, set by the Tinkerer) it upgrades one chosen item instead, for 90 drops.
 * Port notes: the buff lengths are the fork's (haste 10, invisibility 15, levitation 20 turns). The fork also
 * refilled the vial in a well of health and blessed an ankh with it; those stay with the waterskin here.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedState;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.UpgradeLimit;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class DewVial extends Item {

	public static final int MAX_VOLUME = 100;
	public static final int EXT_VOLUME = 300;

	public static final String AC_SIP    = "SIP";
	public static final String AC_DRINK  = "DRINK";
	public static final String AC_WATER  = "WATER";
	public static final String AC_SPLASH = "SPLASH";
	public static final String AC_BLESS  = "BLESS";

	//drops each action uses
	public static final int SIP_COST = 3, DRINK_COST = 10, WATER_COST = 2, SPLASH_COST = 10, BLESS_COST = 50, DRAW_BLESS_COST = 90;

	private static final float TIME_TO_DRINK = 1f;
	private static final float TIME_TO_WATER = 3f;

	//the fork's buff lengths (SPD 0.2.4)
	public static final float HASTE = 10f, INVISIBILITY = 15f, LEVITATION = 20f;

	{
		image = DewSheet.DEW_VIAL;

		defaultAction = AC_DRINK;

		unique = true;
	}

	private int volume = 0;

	public int volume() {
		return volume;
	}

	public void setVolume( int vol ) {
		volume = vol;
	}

	//the run's dew flags, set by the Tinkerers
	public static boolean wings() {
		SproutedState s = SproutedState.peek();
		return s != null && s.wings;
	}

	public static boolean dewWater() {
		SproutedState s = SproutedState.peek();
		return s != null && s.dewWater;
	}

	//BLESS's Dew Draw mode: one chosen item for 90 drops
	public static boolean dewDraw() {
		SproutedState s = SproutedState.peek();
		return s != null && s.dewDraw;
	}

	public static int maxVolume() {
		return wings() ? EXT_VOLUME : MAX_VOLUME;
	}

	private static final String VOLUME = "volume";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( VOLUME, volume );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		volume = bundle.getInt( VOLUME );
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (volume > 99) {
			actions.add( AC_DRINK );
			actions.add( dewWater() ? AC_WATER : AC_SIP );
			actions.add( AC_SPLASH );
			actions.add( AC_BLESS );
		} else if (volume > 49) {
			actions.add( AC_DRINK );
			actions.add( dewWater() ? AC_WATER : AC_SIP );
			actions.add( AC_SPLASH );
		} else if (volume > 29) {
			actions.add( AC_DRINK );
			actions.add( AC_SIP );
			actions.add( AC_SPLASH );
		} else if (volume > 2) {
			actions.add( AC_DRINK );
			actions.add( AC_SIP );
		} else if (volume > 0) {
			actions.add( AC_SIP );
		}
		return actions;
	}

	//HP of one drop: 1 + (depth-1)/5, and one more for the Huntress
	private static int dropValue( Hero hero ) {
		int value = 1 + (Dungeon.depth - 1) / 5;
		if (hero.heroClass == HeroClass.HUNTRESS) {
			value++;
		}
		return value;
	}

	@Override
	public void execute( final Hero hero, String action ) {

		super.execute( hero, action );

		if (action.equals( AC_SIP )) {

			if (volume > 0) {
				heal( hero, dropValue( hero ) * Math.min( volume, SIP_COST ), 1 );
				volume = Math.max( 0, volume - SIP_COST );
				drank( hero );
			} else {
				GLog.w( Messages.get( this, "empty" ) );
			}

		} else if (action.equals( AC_DRINK )) {

			if (volume > 0) {
				int value = dropValue( hero ) * volume;
				value = (int) Math.max( volume * volume * .01 * hero.HT, value );
				heal( hero, value, volume > 5 ? 2 : 1 );
				volume = Math.max( 0, volume - DRINK_COST );
				drank( hero );
			} else {
				GLog.w( Messages.get( this, "empty" ) );
			}

		} else if (action.equals( AC_WATER )) {

			water( hero );
			volume = Math.max( 0, volume - WATER_COST );
			GLog.i( Messages.get( this, "watered" ) );
			hero.sprite.operate( hero.pos );
			hero.busy();
			hero.spend( TIME_TO_WATER );
			updateQuickslot();

		} else if (action.equals( AC_SPLASH )) {

			//no time spent, as in the fork
			Buff.affect( hero, Haste.class, HASTE );
			Buff.affect( hero, Invisibility.class, INVISIBILITY );
			if (wings()) {
				Buff.affect( hero, Levitation.class, LEVITATION );
				GLog.i( Messages.get( this, "float" ) );
			}
			GLog.i( Messages.get( this, "refreshed" ) );
			GLog.i( Messages.get( this, "invisible" ) );
			GLog.i( Messages.get( this, "faster" ) );
			volume = Math.max( 0, volume - SPLASH_COST );
			updateQuickslot();

		} else if (action.equals( AC_BLESS )) {

			if (dewDraw()) {

				curUser = hero;
				GameScene.selectItem( itemSelector );

			} else {

				//no time spent, as in the fork
				boolean procced = uncurse( hero, hero.belongings.backpack.items.toArray( new Item[0] ) );
				procced = uncurse( hero, hero.belongings.weapon, hero.belongings.armor, hero.belongings.artifact,
						hero.belongings.misc, hero.belongings.ring, hero.belongings.secondWep ) || procced;

				if (procced) {
					GLog.p( Messages.get( this, "procced" ) );
				} else {
					GLog.i( Messages.get( this, "not_procced" ) );
				}

				volume = Math.max( 0, volume - BLESS_COST );
				hero.updateHT( false );
				updateQuickslot();
			}
		}
	}

	private static void heal( Hero hero, int value, int bursts ) {
		int effect = Math.min( hero.HT - hero.HP, value );
		if (effect > 0) {
			hero.HP += effect;
			hero.sprite.emitter().burst( Speck.factory( Speck.HEALING ), bursts );
			hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( effect ), FloatingText.HEALING );
		}
	}

	private void drank( Hero hero ) {
		hero.spend( TIME_TO_DRINK );
		hero.busy();

		Sample.INSTANCE.play( Assets.Sounds.DRINK );
		hero.sprite.operate( hero.pos );

		updateQuickslot();
	}

	//dew water on the grass in sight, in the 3x3 around the hero; it grows the grass high (F Water)
	private static void water( Hero hero ) {
		Level level = Dungeon.level;
		int w = level.width();
		int cx = hero.pos % w, cy = hero.pos / w;
		for (int y = Math.max( 0, cy - 1 ); y <= Math.min( level.height() - 1, cy + 1 ); y++) {
			for (int x = Math.max( 0, cx - 1 ); x <= Math.min( w - 1, cx + 1 ); x++) {
				int p = x + y * w;
				if (level.heroFOV[p] && level.map[p] == Terrain.GRASS) {
					GameScene.add( Blob.seed( p, 2 * 20, DewWater.class ) );
				}
			}
		}
	}

	// ===== bless =====

	//items below this level can be blessed: max(5, 5 + deepest/3), the Mage one more
	public static int levelLimit( Hero hero ) {
		int limit = Math.max( 5, 5 + Statistics.deepestFloor / 3 );
		if (hero.heroClass == HeroClass.MAGE) limit++;
		return limit;
	}

	public static float blessChance( Hero hero ) {
		return hero.heroClass == HeroClass.MAGE ? 0.38f : 0.33f;
	}

	private static boolean cursed( Item item ) {
		return item.cursed
				|| (item instanceof Weapon && ((Weapon) item).hasCurseEnchant())
				|| (item instanceof Armor && ((Armor) item).hasCurseGlyph());
	}

	//F DewVial.uncurse: every item (and what its bags hold) loses its curse and a negative level, then may get +1
	public static boolean uncurse( Hero hero, Item... items ) {

		int levelLimit = levelLimit( hero );
		float chance = blessChance( hero );

		boolean procced = false;
		boolean proccedUp = false;
		for (Item item : items) {
			if (item != null && cursed( item )) {
				procced |= cleanse( item );
				hero.sprite.emitter().start( ShadowParticle.UP, 0.05f, 10 );
			}

			if (item != null && Random.Float() < chance && item.isUpgradable() && item.trueLevel() < levelLimit && UpgradeLimit.allows( item )) {
				blessUp( hero, item );
				proccedUp = true;
			}

			if (item instanceof Bag) {
				for (Item bagItem : ((Bag) item).items.toArray( new Item[0] )) {
					if (bagItem != null && cursed( bagItem )) {
						procced |= cleanse( bagItem );
					}

					if (bagItem != null && Random.Float() < chance && bagItem.isUpgradable() && bagItem.trueLevel() < levelLimit && UpgradeLimit.allows( bagItem )) {
						blessUp( hero, bagItem );
						proccedUp = true;
					}
				}
			}
		}

		if (proccedUp) {
			GLog.i( Messages.get( DewVial.class, "blessed" ) );
		}

		return procced;
	}

	//the curse goes (with a cursed enchantment or glyph, as a scroll of remove curse takes them) and a negative
	//level is raised to +0
	private static boolean cleanse( Item item ) {
		ScrollOfRemoveCurse.uncurse( null, item );
		if (item.trueLevel() < 0) {
			item.upgrade( -item.trueLevel() );
		}
		return !cursed( item );
	}

	private static void blessUp( Hero hero, Item item ) {
		item.upgrade();
		hero.sprite.emitter().start( Speck.factory( Speck.UP ), 0.2f, 3 );
		GLog.p( Messages.get( DewVial.class, "looks_better", item.name() ) );
		Badges.validateItemLevelAquired( item );
	}

	private final WndBag.ItemSelector itemSelector = new WndBag.ItemSelector() {

		@Override
		public String textPrompt() {
			return Messages.get( DewVial.class, "select" );
		}

		@Override
		public boolean itemSelectable( Item item ) {
			return item.isUpgradable() && item.trueLevel() < levelLimit( Dungeon.hero() ) && UpgradeLimit.allows( item );
		}

		@Override
		public void onSelect( Item item ) {
			if (item != null && UpgradeLimit.allows( item )) {
				upgrade( item );
				volume = Math.max( 0, volume - DRAW_BLESS_COST );
				updateQuickslot();
			}
		}
	};

	//Dew Draw's bless: +1 to the chosen item; no time spent (the hero only waits for the animation)
	private void upgrade( Item item ) {

		GLog.w( Messages.get( DewVial.class, "looks_better", item.name() ) );

		item.upgrade();

		curUser.sprite.operate( curUser.pos );
		curUser.sprite.emitter().start( Speck.factory( Speck.UP ), 0.2f, 3 );
		Badges.validateItemLevelAquired( item );
		curUser.updateHT( false );

		curUser.busy();
	}

	// ===== dew =====

	public boolean isFull() {
		return volume >= maxVolume();
	}

	public void collectDew( int units ) {

		GLog.i( Messages.get( this, "collected" ) );
		volume += units;
		if (volume >= maxVolume()) {
			volume = maxVolume();
			GLog.p( Messages.get( this, "full" ) );
		}

		updateQuickslot();
	}

	@Override
	public boolean doPickUp( Hero hero, int pos ) {
		if (super.doPickUp( hero, pos )) {
			GLog.w( Messages.get( this, "faded" ) );
			return true;
		}
		return false;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public String info() {
		String info = super.info();
		Hero hero = Dungeon.hero();
		int limit = hero == null ? 5 : levelLimit( hero );
		info += "\n\n" + Messages.get( this, "desc_dew" );
		info += "\n\n" + Messages.get( this, "desc_actions", limit );
		if (dewWater()) info += " " + Messages.get( this, "desc_water" );
		if (dewDraw()) info += " " + Messages.get( this, "desc_draw", limit );
		if (wings()) info += " " + Messages.get( this, "desc_wings" );
		//Dew Draw: the floor's moves and goal, the moves to spare and the charge left (the fork's hero window)
		info += DewDraw.vialInfo();
		return info;
	}

	@Override
	public String status() {
		return Messages.format( "%d/%d", volume, maxVolume() );
	}
}
