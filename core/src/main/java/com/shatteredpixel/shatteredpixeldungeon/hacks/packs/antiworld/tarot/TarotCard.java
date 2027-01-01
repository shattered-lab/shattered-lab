/*
 * Shattered Lab, content pack "Antiworld: tarot".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The tarot: 13 cards, each upright and reversed, used once from the backpack ("use"). Upright and reversed
 * forms are separate classes. Death, the reversed Hanged Man, the reversed Death and the reversed Devil
 * refuse to work where they would break the run (AntiworldTarot.refusal), and the card is kept.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tarot;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.archaeologist.ArchaeologyWell;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.archaeologist.MagicReplay;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goo;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.UpgradeLimit;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Berserk;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Recharging;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bee;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Firebomb;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.RemainsItem;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingStone;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.watabou.noosa.Game;
import com.watabou.noosa.Halo;
import com.watabou.utils.Bundle;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SuperNovaTracker;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM200;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogDzewa;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.RatKing;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Pickaxe;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.IceGolem;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

public abstract class TarotCard extends Item {

	public static final String AC_READ = "READ";

	{
		stackable = true;
		defaultAction = AC_READ;
	}

	@Override
	public boolean isIdentified(){
		return true;
	}

	@Override
	public boolean isUpgradable(){
		return false;
	}

	@Override
	public int value(){
		return 40 * quantity;
	}

	@Override
	public ArrayList<String> actions( Hero h ){
		ArrayList<String> a = super.actions( h );
		a.add( AC_READ );
		return a;
	}

	@Override
	public void execute( Hero h, String action ){
		super.execute( h, action );
		if (!AC_READ.equals( action ) || !h.belongings.contains( this )) return;
		String refusal = refusal( h );
		if (refusal != null){
			GLog.w( refusal );
			return;
		}
		if (choose( h )) return;
		consume( h );
		apply( h );
		if (h.isAlive() && takesTurn( h )) h.spendAndNext( 1 );
	}

	protected abstract void apply( Hero h );

	//why the card can't be used here, or null
	protected String refusal( Hero h ){
		return null;
	}

	//cards that ask for a target first: they are used up only when one is chosen
	protected boolean choose( Hero h ){
		return false;
	}

	protected boolean takesTurn( Hero h ){
		return true;
	}

	//the effect without the card, for the archaeologist's well and the Sun (the fork's archaeologyReplay); true if
	//it takes the hero off the floor. A card that can't work here, or needs a choice, does nothing
	public boolean replay( Hero h, int cell ){
		if (refusal( h ) != null) return false;
		if (this instanceof Chariot){
			Level l = Dungeon.level;
			if (!l.passable[cell] || Actor.findChar( cell ) != null) return false;
			ScrollOfTeleportation.appear( h, cell );
			l.occupyCell( h );
			Dungeon.observe();
			GameScene.updateFog();
			return false;
		}
		if (this instanceof Empress) return false;
		apply( h );
		return this instanceof Death || this instanceof ReversedHangedMan;
	}

	protected final void consume( Hero h ){
		if (!(this instanceof Empress)) ArchaeologyWell.cardUsed( h, this );
		detach( h.belongings.backpack );
		Catalog.countUse( getClass() );
		updateQuickslot();
	}

	static void give( Hero h, Item i ){
		if (!i.collect()) Dungeon.level.drop( i, h.pos ).sprite.drop();
	}

	//the fork's text: the card kills the hero who used it
	protected void died(){
		Dungeon.fail( this );
		GLog.n( Messages.get( this, "ondeath" ) );
	}

	//------------------------------------------------------------ the High Priestess

	//the floor after the one where the card was used: extra or fewer items (AntiworldTarot.afterGeneration)
	public static class NextFloor extends Buff {

		public int chances, penalty, source = -1;

		@Override
		public boolean act(){
			spend( TICK );
			return true;
		}

		@Override
		public void storeInBundle( Bundle b ){
			super.storeInBundle( b );
			b.put( "chances", chances );
			b.put( "penalty", penalty );
			b.put( "source", source );
		}

		@Override
		public void restoreFromBundle( Bundle b ){
			super.restoreFromBundle( b );
			chances = b.getInt( "chances" );
			penalty = b.getInt( "penalty" );
			source = b.getInt( "source" );
		}
	}

	private static NextFloor nextFloor( Hero h ){
		NextFloor b = Buff.affect( h, NextFloor.class );
		b.source = Dungeon.depth + 1000 * Dungeon.branch;
		return b;
	}

	public static class Priestess extends TarotCard {
		{ image = TarotSheet.PRIESTESS; }

		@Override
		protected void apply( Hero h ){
			nextFloor( h ).chances++;
		}
	}

	public static class ReversedPriestess extends TarotCard {
		{ image = TarotSheet.REV_PRIESTESS; }

		@Override
		protected void apply( Hero h ){
			nextFloor( h ).penalty -= 2;
			AntiworldTarot.state( h ).vitality += AntiworldTarot.VITALITY;
			h.updateHT( true );
		}
	}

	//------------------------------------------------------------ Death

	public static class Death extends TarotCard {
		{ image = TarotSheet.DEATH; }

		@Override
		protected String refusal( Hero h ){
			return AntiworldTarot.resetRefusal( this );
		}

		@Override
		protected void apply( Hero h ){
			AntiworldTarot.resetFloor( h );
		}

		@Override
		protected boolean takesTurn( Hero h ){
			return false;
		}
	}

	public static class ReversedDeath extends TarotCard implements Hero.Doom {
		{ image = TarotSheet.REV_DEATH; }

		@Override
		protected String refusal( Hero h ){
			return AntiworldTarot.libraryRefusal( this );
		}

		@Override
		protected void apply( Hero h ){
			give( h, new ScrollOfUpgrade().quantity( 4 ) );
			h.HP = 0;
			h.die( this );
		}

		@Override
		protected boolean takesTurn( Hero h ){
			return h.HP > 0;
		}

		@Override
		public void onDeath(){
			died();
		}
	}

	//------------------------------------------------------------ the Lovers

	private static void randomEffects( Hero h, boolean good, int count ){
		ArrayList<Class<? extends FlavourBuff>> pool = new ArrayList<>();
		if (good){
			pool.add( Haste.class );
			pool.add( Bless.class );
			pool.add( Invisibility.class );
			pool.add( Levitation.class );
			pool.add( Adrenaline.class );
			pool.add( MindVision.class );
			pool.add( Recharging.class );
		} else {
			pool.add( Blindness.class );
			pool.add( Weakness.class );
			pool.add( Vulnerable.class );
			pool.add( Slow.class );
			pool.add( Roots.class );
			pool.add( Vertigo.class );
			pool.add( Cripple.class );
			pool.add( Hex.class );
		}
		for (int i = 0; i < count; i++) Buff.prolong( h, pool.remove( Random.Int( pool.size() ) ), 15 );
	}

	public static class Lovers extends TarotCard {
		{ image = TarotSheet.LOVERS; }

		@Override
		protected void apply( Hero h ){
			randomEffects( h, true, 3 );
		}
	}

	public static class ReversedLovers extends TarotCard {
		{ image = TarotSheet.REV_LOVERS; }

		@Override
		protected void apply( Hero h ){
			randomEffects( h, false, 5 );
			h.HP = h.HT;
		}
	}

	//------------------------------------------------------------ the Hierophant

	public static class Hierophant extends TarotCard {
		{ image = TarotSheet.HIEROPHANT; }

		@Override
		protected void apply( Hero h ){
			give( h, new PhantomTome() );
		}
	}

	public static class ReversedHierophant extends TarotCard {
		{ image = TarotSheet.REV_HIEROPHANT; }

		@Override
		protected void apply( Hero h ){
			give( h, new PhantomCookbook() );
		}
	}

	//------------------------------------------------------------ the Fool

	public static class Fool extends TarotCard {
		{ image = TarotSheet.FOOL; }

		@Override
		protected void apply( Hero h ){
			ThrowingStone stone = new ThrowingStone();
			stone.level( 15 );
			stone.quantity( 1 );
			give( h, stone );
		}
	}

	//one damage to everyone in the hero's room, the hero too (in a level without rooms: everyone in sight)
	public static class ReversedFool extends TarotCard implements Hero.Doom {
		{ image = TarotSheet.REV_FOOL; }

		@Override
		protected void apply( Hero h ){
			Level l = Dungeon.level;
			Room room = l instanceof RegularLevel ? ((RegularLevel) l).room( h.pos ) : null;
			for (Char c : new ArrayList<>( Actor.chars() )){
				if (!c.isAlive()) continue;
				boolean inside = c == h || (room != null ? room.inside( new Point( c.pos % l.width(), c.pos / l.width() ) ) : l.heroFOV[c.pos]);
				if (inside) c.damage( 1, this );
			}
		}

		@Override
		public void onDeath(){
			died();
		}
	}

	//------------------------------------------------------------ the Magician

	public static class Magician extends TarotCard {
		{ image = TarotSheet.MAGICIAN; }

		@Override
		protected void apply( Hero h ){
			//the fork's six heroes: a pack class's remains would come from a pack that may be off
			give( h, RemainsItem.get( Random.element( new HeroClass[]{ HeroClass.WARRIOR, HeroClass.MAGE, HeroClass.ROGUE,
					HeroClass.HUNTRESS, HeroClass.DUELIST, HeroClass.CLERIC } ) ) );
		}
	}

	public static class ReversedMagician extends TarotCard {
		{ image = TarotSheet.REV_MAGICIAN; }

		@Override
		protected void apply( Hero h ){
			give( h, new PhantomMagicMissile() );
		}
	}

	//------------------------------------------------------------ the Chariot

	public static class Chariot extends TarotCard {
		{ image = TarotSheet.CHARIOT; }

		@Override
		protected void apply( Hero h ){
		}

		@Override
		protected boolean choose( final Hero h ){
			GameScene.selectCell( new CellSelector.Listener(){
				@Override
				public void onSelect( Integer c ){
					Level l = Dungeon.level;
					if (c == null || !h.belongings.contains( Chariot.this ) || c < 0 || c >= l.length() || !(l.visited[c] || l.mapped[c])
							|| !l.passable[c] || l.pit[c] || Actor.findChar( c ) != null) return;
					consume( h );
					ScrollOfTeleportation.appear( h, c );
					l.occupyCell( h );
					Dungeon.observe();
					GameScene.updateFog();
					h.spendAndNext( 1 );
				}

				@Override
				public String prompt(){
					return Messages.get( Chariot.this, "prompt" );
				}
			} );
			return true;
		}
	}

	public static class ReversedChariot extends TarotCard {
		{ image = TarotSheet.REV_CHARIOT; }

		@Override
		protected void apply( Hero h ){
			Buff.affect( h, ChariotCycle.class ).start();
		}
	}

	//a lasting curse: forty turns rooted with double damage and attack speed, then a quiet spell of 60-240 turns
	public static class ChariotCycle extends Buff {

		public static final int ACTIVE = 40;

		{
			revivePersists = true;
		}

		private int left = ACTIVE;
		private boolean active = true;

		@Override
		public int icon(){
			return active ? BuffIndicator.ROOTS : BuffIndicator.NONE;
		}

		@Override
		public String desc(){
			return Messages.get( this, "desc", left );
		}

		public static boolean active( Char ch ){
			ChariotCycle b = ch.buff( ChariotCycle.class );
			return b != null && b.active;
		}

		public void start(){
			active = true;
			left = ACTIVE;
			target.rooted = true;
		}

		@Override
		public boolean attachTo( Char ch ){
			boolean attached = super.attachTo( ch );
			if (attached && active) ch.rooted = true;
			return attached;
		}

		@Override
		public boolean act(){
			if (--left <= 0){
				active = !active;
				left = active ? ACTIVE : Random.IntRange( 60, 240 );
				if (!active && target.buff( Roots.class ) == null) target.rooted = false;
				BuffIndicator.refreshHero();
			}
			if (active) target.rooted = true;
			spend( TICK );
			return true;
		}

		@Override
		public void detach(){
			if (target.buff( Roots.class ) == null) target.rooted = false;
			super.detach();
		}

		@Override
		public void storeInBundle( Bundle b ){
			super.storeInBundle( b );
			b.put( "left", left );
			b.put( "active", active );
		}

		@Override
		public void restoreFromBundle( Bundle b ){
			super.restoreFromBundle( b );
			left = b.getInt( "left" );
			active = b.getBoolean( "active" );
		}
	}

	//------------------------------------------------------------ the Hanged Man

	//the item with the most upgrades is destroyed for that many scrolls of upgrade, plus one
	public static class HangedMan extends TarotCard {
		{ image = TarotSheet.HANGED_MAN; }

		@Override
		protected void apply( Hero h ){
			ArrayList<Item> best = new ArrayList<>();
			int lvl = -1;
			for (Item i : h.belongings){
				if (!i.isUpgradable() || i.level() < 0) continue;
				if (i.level() > lvl){
					best.clear();
					lvl = i.level();
				}
				if (i.level() == lvl) best.add( i );
			}
			if (best.isEmpty()) return;
			Item i = Random.element( best );
			if (i.isEquipped( h ) && i instanceof EquipableItem){
				boolean wasCursed = i.cursed;
				i.cursed = false;
				boolean removed = ((EquipableItem) i).doUnequip( h, false, false );
				i.cursed = wasCursed;
				if (!removed) return;
			} else {
				i.detachAll( h.belongings.backpack );
			}
			give( h, new ScrollOfUpgrade().quantity( lvl + 1 ) );
		}
	}

	public static class ReversedHangedMan extends TarotCard {
		{ image = TarotSheet.REV_HANGED_MAN; }

		@Override
		protected String refusal( Hero h ){
			return AntiworldTarot.warpRefusal( this );
		}

		@Override
		protected void apply( Hero h ){
			AntiworldTarot.warp( h );
		}

		@Override
		protected boolean takesTurn( Hero h ){
			return false;
		}
	}

	//------------------------------------------------------------ the Empress

	//one use of the equipped melee weapon's ability, without charges (AntiworldTarot.empress)
	public static class Empress extends TarotCard {
		{ image = TarotSheet.EMPRESS; }

		@Override
		protected void apply( Hero h ){
		}

		@Override
		protected boolean choose( Hero h ){
			if (!(h.belongings.weapon() instanceof MeleeWeapon)){
				GLog.w( Messages.get( this, "no_weapon" ) );
				return true;
			}
			AntiworldTarot.empress( h, (MeleeWeapon) h.belongings.weapon(), this );
			return true;
		}

		//the ability went off: the card is spent
		void used( Hero h ){
			if (h.belongings.contains( this )) consume( h );
		}
	}

	private static ArrayList<Integer> freeCells(){
		Level l = Dungeon.level;
		ArrayList<Integer> cells = new ArrayList<>();
		for (int i = 0; i < l.length(); i++){
			if (l.insideMap( i ) && l.passable[i] && !l.pit[i] && Actor.findChar( i ) == null && l.heaps.get( i ) == null && l.getTransition( i ) == null){
				cells.add( i );
			}
		}
		return cells;
	}

	public static class ReversedEmpress extends TarotCard {
		{ image = TarotSheet.REV_EMPRESS; }

		@Override
		protected void apply( Hero h ){
			ArrayList<Integer> cells = freeCells();
			for (int i = 0; i < 4 && !cells.isEmpty(); i++){
				Bee bee = new Bee();
				bee.spawn( Dungeon.scalingDepth() );
				bee.HP = bee.HT;
				bee.pos = cells.remove( Random.Int( cells.size() ) );
				bee.setPotInfo( -1, null );
				GameScene.add( bee );
			}
		}
	}

	//------------------------------------------------------------ Judgement

	public static class Judgement extends TarotCard {
		{ image = TarotSheet.JUDGEMENT; }

		@Override
		protected void apply( Hero h ){
			ArrayList<Mob> mobs = new ArrayList<>();
			for (Mob m : Dungeon.level.mobs){
				if (m.isAlive() && m.alignment == Char.Alignment.ENEMY && !Char.hasProp( m, Char.Property.BOSS )) mobs.add( m );
			}
			if (!mobs.isEmpty()){
				Mob m = Random.element( mobs );
				m.HP = 0;
				m.die( this );
			}
		}
	}

	public static class ReversedJudgement extends TarotCard {
		{ image = TarotSheet.REV_JUDGEMENT; }

		@Override
		protected void apply( Hero h ){
			ArrayList<Integer> cells = freeCells();
			for (int i = 0; i < 3 && !cells.isEmpty(); i++){
				Firebomb b = new Firebomb();
				int pos = cells.remove( Random.Int( cells.size() ) );
				Actor.addDelayed( b.fuse = new Bomb.Fuse().ignite( b ), 2 );
				Dungeon.level.drop( b, pos );
			}
		}
	}

	//------------------------------------------------------------ the Wheel of Fortune

	//each piece of gear, the equipped and the carried, on its own
	private static void fortune( Hero h, boolean reversed ){
		int half = Math.max( 0, h.HP / 2 );
		Set<Item> seen = Collections.newSetFromMap( new IdentityHashMap<Item, Boolean>() );
		for (Item i : h.belongings) seen.add( i );
		for (Item i : seen){
			if (!i.isUpgradable() && !(i instanceof EquipableItem) && !(i instanceof Wand)) continue;
			boolean upgrade = i.isUpgradable() && (reversed || Random.Int( 2 ) == 0);
			if (upgrade) i.upgrade( UpgradeLimit.levels( i, 2 ) );
			if (reversed || !upgrade) i.cursed = true;
		}
		h.updateHT( false );
		updateQuickslot();
		GameScene.updateItemDisplays = true;
		if (reversed){
			AntiworldTarot.state( h ).fortune[Random.Int( 4 )] += 2;
			h.HP = Math.max( 1, h.HP - half );
		}
	}

	public static class WheelOfFortune extends TarotCard {
		{ image = TarotSheet.WHEEL; }

		@Override
		protected void apply( Hero h ){
			fortune( h, false );
		}
	}

	public static class ReversedWheelOfFortune extends TarotCard {
		{ image = TarotSheet.REV_WHEEL; }

		@Override
		protected void apply( Hero h ){
			fortune( h, true );
		}
	}

	//------------------------------------------------------------ the Devil

	public static class Devil extends TarotCard {
		{ image = TarotSheet.DEVIL; }

		@Override
		protected void apply( Hero h ){
			for (Char c : new ArrayList<>( Actor.chars() )){
				if (c != h && c.isAlive() && Dungeon.level.distance( h.pos, c.pos ) <= 5) c.damage( Random.IntRange( 60, 100 ), this );
			}
			GameScene.flash( 0x80AA3322 );
		}
	}

	//the hero dies, and the run is recorded as a deal with the devil
	public static class ReversedDevil extends TarotCard implements Hero.Doom {
		{ image = TarotSheet.REV_DEVIL; }

		@Override
		protected String refusal( Hero h ){
			return AntiworldTarot.libraryRefusal( this );
		}

		@Override
		protected void apply( Hero h ){
			Buff.detach( h, Berserk.class );
			h.HP = 0;
			h.die( this );
		}

		@Override
		protected boolean takesTurn( Hero h ){
			return h.HP > 0;
		}

		@Override
		public void onDeath(){
			Dungeon.fail( this );
			final String deal = Messages.get( this, "deal" );
			GLog.n( deal );
			Game.runOnRenderThread( () -> GameScene.show( new WndMessage( deal ) ) );
		}
	}

	//------------------------------------------------------------ the Moon

	public static class Moon extends TarotCard {
		{ image = TarotSheet.MOON; }

		@Override
		protected void apply( Hero h ){
			Buff.affect( h, MoonAura.class ).start( false, h.pos );
		}
	}

	public static class ReversedMoon extends TarotCard {
		{ image = TarotSheet.REV_MOON; }

		@Override
		protected void apply( Hero h ){
			Buff.affect( h, ReverseMoonAura.class ).start( true, h.pos );
		}
	}

	//30 turns: the upright aura follows the hero and hurts enemies within 3 cells (5-10 a turn); the reversed one
	//stays where the card was used, and enemies within 4 cells of it heal 8 a turn and are doomed
	public static class MoonAura extends Buff {

		private int left, center, depth, branch;
		private boolean reversed;

		public void start( boolean reverse, int at ){
			left = 30;
			center = at;
			depth = Dungeon.depth;
			branch = Dungeon.branch;
			reversed = reverse;
		}

		@Override
		public boolean act(){
			if (Dungeon.level == null || !target.isAlive() || left-- <= 0 || (reversed && (depth != Dungeon.depth || branch != Dungeon.branch))){
				detach();
				return true;
			}
			int at = reversed ? center : target.pos, r = reversed ? 4 : 3;
			Level l = Dungeon.level;
			for (Char c : new ArrayList<>( Actor.chars() )){
				if (c == target || !c.isAlive() || c.alignment != Char.Alignment.ENEMY || l.distance( at, c.pos ) > r) continue;
				if (reversed){
					c.HP = Math.min( c.HT, c.HP + 8 );
					Buff.affect( c, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Doom.class );
				} else {
					c.damage( Random.IntRange( 5, 10 ), this );
				}
			}
			if (l.insideMap( at ) && l.heroFOV[at]){
				final int radius = r * 16, color = reversed ? 0xAA55CC : 0xAADDFF;
				final float x = (at % l.width() + .5f) * 16, y = (at / l.width() + .5f) * 16;
				Game.runOnRenderThread( () -> {
					Halo halo = new Halo( radius, color, .25f ){
						float life = .4f;

						@Override
						public void update(){
							super.update();
							life -= Game.elapsed;
							if (life <= 0) killAndErase();
						}
					};
					halo.point( x, y );
					GameScene.effect( halo );
				} );
			}
			spend( TICK );
			return true;
		}

		@Override
		public void storeInBundle( Bundle b ){
			super.storeInBundle( b );
			b.put( "left", left );
			b.put( "center", center );
			b.put( "depth", depth );
			b.put( "branch", branch );
			b.put( "reversed", reversed );
		}

		@Override
		public void restoreFromBundle( Bundle b ){
			super.restoreFromBundle( b );
			left = b.getInt( "left" );
			center = b.getInt( "center" );
			depth = b.getInt( "depth" );
			branch = b.getInt( "branch" );
			reversed = b.getBoolean( "reversed" );
		}
	}

	public static class ReverseMoonAura extends MoonAura {
	}

	private static ArrayList<Integer> near(Hero hero, int radius){
		ArrayList<Integer> cells = freeCells();
		cells.removeIf(i -> Dungeon.level.distance(i, hero.pos)>radius || Dungeon.level.traps.get(i)!=null);
		Random.shuffle(cells);
		return cells;
	}

	private static void summon(Mob mob, int cell, boolean ally){
		mob.pos = cell;
		if (ally){
			mob.alignment = Char.Alignment.ALLY;
			mob.EXP = 0;
			mob.state = mob.WANDERING;
		} else mob.state = mob.HUNTING;
		GameScene.add(mob);
		Dungeon.level.occupyCell(mob);
	}

	private static void ally(Hero h, Mob mob){
		ArrayList<Integer> cells = near(h,5);
		if (!cells.isEmpty()) summon(mob,cells.get(0),true);
	}

	private static void cache(Hero h){
		Level l = Dungeon.level;
		ArrayList<Integer> cells = near(h,Math.max(8,l.width()/2));
		if (l instanceof RegularLevel){
			RegularLevel level = (RegularLevel)l;
			Room current = level.room(h.pos);
			int best = -1;
			for (Room room : level.rooms()){
				if (room == current) continue;
				int center = l.pointToCell(room.center());
				if (!l.insideMap(center) || !l.passable[center] || Actor.findChar(center)!=null) continue;
				int score = l.distance(h.pos,center) + (room.connected.isEmpty()?l.length():0);
				if (score <= best) continue;
				ArrayList<Integer> available = freeCells();
				available.removeIf(i -> !room.inside(l.cellToPoint(i)) || l.traps.get(i)!=null);
				if (available.isEmpty()) continue;
				best = score;
				cells = available;
			}
		}
		if (cells.isEmpty()) return;
		Random.shuffle(cells);
		ScrollOfTeleportation.appear(h,cells.remove(0));
		l.occupyCell(h);
		Dungeon.observe();
		GameScene.updateFog();
		for (int i=0; i<8 && !cells.isEmpty(); i++){
			Item item = Generator.randomUsingDefaults();
			if (item!=null) l.drop(item,cells.remove(0)).sprite.drop();
		}
	}

	private static void chargeAll(Hero h, boolean full){
		for (Item item : h.belongings){
			if (item instanceof Wand){
				Wand wand = (Wand)item;
				wand.curCharges = full ? wand.maxCharges : 0;
				wand.partialCharge = 0;
			} else if (item instanceof Artifact) ((Artifact)item).tarotCharge(full);
		}
		updateQuickslot();
		GameScene.updateItemDisplays = true;
	}

	public static class PermanentRecharge extends Buff {
		{ revivePersists = true; type = buffType.POSITIVE; }
	}

	public static float recharge(Char target){
		return target instanceof Hero && target.buff(PermanentRecharge.class)!=null ? 2f : 1f;
	}

	public static class TemperanceBlessing extends Buff {
		{ revivePersists = true; type = buffType.POSITIVE; }
	}

	public static boolean useBlessing(Hero h){
		TemperanceBlessing blessing = h.buff(TemperanceBlessing.class);
		if (blessing==null) return false;
		blessing.detach();
		return true;
	}

	private static void reveal(){
		Level l = Dungeon.level;
		for (int i=0; i<l.length(); i++){
			if (!l.discoverable[i]) continue;
			l.mapped[i] = true;
			if ((Terrain.flags[l.map[i]] & Terrain.SECRET)!=0){
				int old = l.map[i];
				l.discover(i);
				if (l.heroFOV[i]) GameScene.discoverTile(i,old);
			}
		}
		GameScene.updateFog();
	}

	public static class Repeat extends Buff {
		{ revivePersists = true; }
		public int left;
		@Override public boolean act(){
			if (--left > 0){ spend(TICK); return true; }
			if (target != null && target.isAlive()) repeat();
			detach();
			return true;
		}
		protected void repeat(){ reveal(); }
		@Override public void storeInBundle(Bundle b){ super.storeInBundle(b); b.put("turns_left",left); }
		@Override public void restoreFromBundle(Bundle b){ super.restoreFromBundle(b); left=b.getInt("turns_left"); }
	}

	public static class RepeatNova extends Repeat {
		@Override protected void repeat(){ Buff.append(target,SuperNovaTracker.class).pos=target.pos; }
	}

	public static class Guard extends DM200 { { intelligentAlly = true; alignment = Alignment.ALLY; EXP = 0; } }
	public static class King extends RatKing { { intelligentAlly = true; alignment = Alignment.ALLY; EXP = 0; } }
	public static class Emperor extends TarotCard {
		{ image = TarotSheet.EXTRA.base + 1; }
		@Override protected void apply(Hero h){
			ally(h,new Guard());
		}
	}

	//a blank robot of the pack "Antiworld: robots": its menu works even with that pack off
	public static class ReversedEmperor extends TarotCard {
		{ image = TarotSheet.EXTRA.base + 10; }
		@Override protected void apply(Hero h){
			ally(h,new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.robots.RobotMob());
		}
	}

	public static class Strength extends TarotCard {
		{ image = TarotSheet.EXTRA.base + 2; }
		@Override protected void apply(Hero h){
			ArrayList<Integer> cells = near(h,5);
			for (int i=0; i<10 && !cells.isEmpty(); i++){
				YogDzewa.Larva larva = new YogDzewa.Larva();
				larva.HT = larva.HP = 1;
				summon(larva,cells.remove(0),false);
			}
		}
	}

	public static class ReversedStrength extends TarotCard {
		{ image = TarotSheet.EXTRA.base + 11; }
		@Override protected void apply(Hero h){
			for (int i=0; i<Dungeon.level.length(); i++){
				if (!Dungeon.level.insideMap(i) || !Dungeon.level.passable[i]) continue;
				GameScene.targetedCell(i,.2f);
				Char victim = Actor.findChar(i);
				if (victim!=null && victim.isAlive()) victim.damage(Random.IntRange(3,6),new IceGolem.Icicle());
			}
		}
	}

	public static class Hermit extends TarotCard {
		{ image = TarotSheet.EXTRA.base + 3; }
		@Override protected void apply(Hero h){
			ally(h,new King());
		}
	}

	public static class ReversedHermit extends TarotCard {
		{ image = TarotSheet.EXTRA.base + 12; }
		@Override protected void apply(Hero h){
			cache(h);
		}
	}

	public static class Justice extends TarotCard {
		{ image = TarotSheet.EXTRA.base + 4; }
		@Override protected void apply(Hero h){
			chargeAll(h,true);
		}
	}

	public static class ReversedJustice extends TarotCard {
		{ image = TarotSheet.EXTRA.base + 13; }
		@Override protected void apply(Hero h){
			chargeAll(h,false);
			Buff.affect(h,PermanentRecharge.class);
		}
	}

	public static class Star extends TarotCard {
		{ image = TarotSheet.EXTRA.base + 5; }
		@Override protected String refusal(Hero h){
			return h.lvl >= com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.NoLevelCap.maxLevel() ? Messages.get(this,"limit") : null;
		}
		@Override protected void apply(Hero h){
			h.tarotLevel();
			for (int i=1;i<=4;i++) if (h.lvl>=Talent.tierLevelThresholds[i] && h.lvl<Talent.tierLevelThresholds[i+1]){
				AntiworldTarot.state(h).fortune[i-1]--;
				break;
			}
			Buff.prolong(h,Weakness.class,100f);
		}
	}

	public static class ReversedStar extends TarotCard {
		{ image = TarotSheet.EXTRA.base + 14; }
		@Override protected void apply(Hero h){
			Buff.append(h,SuperNovaTracker.class).pos=h.pos;
			Buff.affect(h,RepeatNova.class).left=250;
		}
	}

	public static class Temperance extends TarotCard {
		{ image = TarotSheet.EXTRA.base + 6; }
		@Override protected void apply(Hero h){
			Buff.affect(h,TemperanceBlessing.class);
		}
	}

	public static class ReversedTemperance extends TarotCard {
		{ image = TarotSheet.EXTRA.base + 15; }
		@Override protected void apply(Hero h){
			h.HP=h.HT;
			chargeAll(h,true);
			h.STR=Math.max(1,h.STR-2);
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
				if (m.alignment!=Char.Alignment.ENEMY || !m.isAlive()) continue;
				if (Dungeon.level.distance(h.pos,m.pos)<=3) m.damage(Random.IntRange(80,120),this);
				if (m.isAlive()){ m.HP=0; m.die(this); }
			}
			GameScene.flash(0xAAFFCC66);
		}
	}

	public static class ReversedTower extends TarotCard {
		{ image = TarotSheet.EXTRA.base + 16; }
		@Override protected void apply(Hero h){
			give(h,new Pickaxe().level(7).identify());
		}
	}

	public static class World extends TarotCard {
		{ image = TarotSheet.EXTRA.base + 8; }
		@Override protected void apply(Hero h){
			reveal();
			Buff.affect(h,Repeat.class).left=1234;
		}
	}

	//------------------------------------------------------------ the Sun (V8)

	private static boolean magic(Item item){
		return item instanceof TarotCard || MagicReplay.supported(item) || MagicReplay.spellSupported(item);
	}

	//three random magic items work at once, without being found
	public static class Sun extends TarotCard {
		{ image = TarotSheet.EXTRA.base; }
		@Override protected void apply(Hero h){
			int applied = 0;
			for (int attempts=0; applied<3 && attempts<12 && h.isAlive(); attempts++){
				Item spell = Generator.randomUsingDefaults(Random.oneOf(Generator.Category.POTION,Generator.Category.SCROLL,
						Generator.Category.WAND,Generator.Category.STONE));
				if (spell==null || !magic(spell)) continue;
				applied++;
				if (MagicReplay.replay(h,spell,MagicReplay.target(h))) break;
			}
		}
	}

	//up to four magic items of the hero are used up, and each works three times
	public static class ReversedSun extends TarotCard {
		{ image = TarotSheet.EXTRA.base + 9; }
		@Override protected void apply(Hero h){
			ArrayList<Item> found = new ArrayList<>();
			for (Item item : h.belongings) if (magic(item)) found.add(item);
			Random.shuffle(found);
			for (int i=0; i<Math.min(4,found.size()); i++){
				Item source = found.get(i).detach(h.belongings.backpack);
				if (source==null) continue;
				for (int n=0; n<3 && h.isAlive(); n++){
					if (MagicReplay.replay(h,source,MagicReplay.target(h))) break;
				}
			}
			updateQuickslot();
			GameScene.updateItemDisplays = true;
		}
	}

	//------------------------------------------------------------ the reversed World (V8)

	//five bosses at once. The fork's Tengu, DM-300, Dwarf King and Yog-Dzewa only work in their own arenas here,
	//and its Vanishing is not ported: Antiworld bosses that fight anywhere take their places
	@SuppressWarnings("unchecked")
	public static final Class<? extends Mob>[] BOSSES = new Class[]{ Goo.class,
			com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.IceGolem.class,
			com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity.Multirat.class,
			com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.gnomes.GnomeMobs.Wizard.class,
			com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.forge.IndorBoss.class,
			com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.barber.BarberBoss.class,
			com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien.SaucerMobs.Commander.class };

	public static class ReversedWorld extends TarotCard {
		{ image = TarotSheet.EXTRA.base + 17; }
		@Override protected String refusal(Hero h){
			return AntiworldTarot.libraryRefusal(this);
		}
		@Override protected void apply(Hero h){
			ArrayList<Class<? extends Mob>> bosses = new ArrayList<>(java.util.Arrays.asList(BOSSES));
			Random.shuffle(bosses);
			for (int i=0; i<5; i++){
				ArrayList<Integer> cells = near(h,5);
				Mob boss = com.watabou.utils.Reflection.newInstance(bosses.get(i));
				if (boss!=null && !cells.isEmpty()) summon(boss,cells.get(0),false);
			}
			Buff.prolong(h,Invulnerability.class,10f);
			for (Item item : h.belongings) if (item.isUpgradable()) item.upgrade(2);
			updateQuickslot();
			GameScene.updateItemDisplays = true;
		}
	}
}
