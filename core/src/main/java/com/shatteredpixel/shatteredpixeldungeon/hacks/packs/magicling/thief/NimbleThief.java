/*
 * Shattered Lab, content pack "Magic Ling: the nimble thief".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * NimbleThief: steals the most valuable thing that isn't worn or unique and runs with the speed of adrenaline. At the
 * end of his strength he gives up, drops the thing and begs.
 * Changes from the fork: what he says of the tombs is about his pawn shop here. He leaves in smoke when he is struck
 * again after he gave up (the fork made him invulnerable until the talk), and one who fell into a chasm or is an
 * ally of the hero dies like any other monster.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.thief;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LostInventory;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Honeypot;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class NimbleThief extends Mob {

	{
		spriteClass = ThiefSprites.Robber.class;

		HP = HT = 36;
		defenseSkill = 16;
		EXP = 5;
		maxLvl = 11;

		state = HUNTING;
		WANDERING = new Wandering();
		FLEEING = new Fleeing();
	}

	public Item item;
	private boolean surrendered, gone;

	public boolean surrendered(){ return surrendered; }

	@Override
	public int attackSkill( Char target ){ return 16; }

	@Override
	public int damageRoll(){ return Random.NormalIntRange( 6, 13 ); }

	@Override
	public int attackProc( Char enemy, int damage ){
		damage = super.attackProc( enemy, damage );
		if (alignment == Alignment.ENEMY && item == null && enemy instanceof Hero && steal( (Hero) enemy )){
			state = FLEEING;
			target = enemy.pos;
			Buff.affect( this, Haste.class, 10f );
		}
		return damage;
	}

	protected boolean steal( Hero hero ){
		Item best = hero.buff( LostInventory.class ) != null ? null : mostValuable( hero );
		if (best == null) return false;
		GLog.w( Messages.get( this, "stole", best.name() ) );
		if (!best.stackable) hero.quickslot.convertToPlaceholder( best );
		Item.updateQuickslot();
		item = best.detach( hero.belongings.backpack );
		if (item instanceof Honeypot) item = ((Honeypot) item).shatter( this, pos );
		else if (item instanceof Honeypot.ShatteredPot) ((Honeypot.ShatteredPot) item).pickupPot( this );
		return true;
	}

	private static Item mostValuable( Hero hero ){
		Item best = null;
		for (Item i : hero.belongings.backpack.items){
			if (i == null || i.unique || i.value() <= 0) continue;
			if (best == null || i.value() > best.value() || i.value() == best.value() && i.level() > best.level()) best = i;
		}
		return best;
	}

	//a curse that throws its victim elsewhere would make him give up where nobody sees it
	@Override
	public boolean isImmune( Class effect ){
		return effect == ScrollOfTeleportation.class || super.isImmune( effect );
	}

	@Override
	public void damage( int dmg, Object src ){
		if (surrendered) vanish( true );
		else super.damage( dmg, src );
	}

	@Override
	public void die( Object cause ){
		if (surrendered) return;
		drop();
		if (alignment != Alignment.ENEMY || cause == Chasm.class){
			super.die( cause );
			return;
		}
		surrendered = true;
		HP = 1;
		alignment = Alignment.NEUTRAL;
		state = PASSIVE;
		enemy = null;
		if (sprite != null){
			((ThiefSprites.Robber) sprite).surrender();
			sprite.showStatus( CharSprite.NEUTRAL, Messages.get( this, "surrender" ) );
		}
	}

	private void drop(){
		if (item == null) return;
		Item stolen = item;
		item = null;
		Dungeon.level.drop( stolen, pos ).sprite.drop();
		if (stolen instanceof Honeypot.ShatteredPot) ((Honeypot.ShatteredPot) stolen).dropPot( this, pos );
		GLog.w( Messages.get( this, "drops", stolen.name() ) );
	}

	@Override
	protected boolean act(){
		if (!surrendered) return super.act();
		if (sprite != null){
			((ThiefSprites.Robber) sprite).surrender();
			sprite.turnTo( pos, Party.nearestOrFirst( pos ).pos );
		}
		spend( TICK );
		return true;
	}

	@Override
	public boolean interact( Char c ){
		if (!surrendered || !(c instanceof Hero)) return super.interact( c );
		sprite.turnTo( pos, c.pos );
		final Hero hero = (Hero) c;
		Game.runOnRenderThread( () -> GameScene.show( new WndOptions( new Image( MagicLingThief.DIR + "portrait.png" ),
				Messages.titleCase( name() ), Messages.get( this, "plea" ), Messages.get( this, "yes" ), Messages.get( this, "no" ) ){
			@Override
			protected void onSelect( int index ){
				if (gone) return;
				if (index == 0) spare( hero );
				else refuse();
			}
		} ) );
		return true;
	}

	/** He lives and takes the hero to his shop. */
	public void spare( Hero hero ){
		GLog.p( Messages.get( this, "accepted" ) );
		vanish( false );
		PawnShopBranch.enter( hero );
	}

	public void refuse(){
		yell( Messages.get( this, "mock" ) );
		vanish( true );
	}

	//leaves the floor: no experience, no loot
	private void vanish( boolean smoke ){
		if (gone) return;
		gone = true;
		if (sprite != null){
			CellEmitter.get( pos ).burst( smoke ? SmokeParticle.FACTORY : ElmoParticle.FACTORY, smoke ? 24 : 6 );
			if (smoke) Sample.INSTANCE.play( Assets.Sounds.PUFF );
			sprite.killAndErase();
		}
		destroy();
	}

	@Override
	public String description(){
		return surrendered ? Messages.get( this, "desc_surrendered" ) : super.description();
	}

	private static final String SURRENDERED = "surrendered", ITEM = "item";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( SURRENDERED, surrendered );
		bundle.put( ITEM, item );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		surrendered = bundle.getBoolean( SURRENDERED );
		item = (Item) bundle.get( ITEM );
		if (surrendered){
			alignment = Alignment.NEUTRAL;
			state = PASSIVE;
		}
	}

	private class Wandering extends Mob.Wandering {
		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ){
			super.act( enemyInFOV, justAlerted );
			if (state == HUNTING && item != null) state = FLEEING;
			return true;
		}
	}

	private class Fleeing extends Mob.Fleeing {
		@Override
		protected void escaped(){
			if (item == null){
				state = WANDERING;
				return;
			}
			if (Dungeon.level.heroFOV[pos] || Party.anyHero( h -> Dungeon.level.distance( h.pos, pos ) < 6 )) return;
			int count = 32, to;
			do {
				to = Dungeon.level.randomRespawnCell( NimbleThief.this );
				if (count-- <= 0) break;
			} while (to == -1 || Dungeon.level.heroFOV[to] || Dungeon.level.distance( to, pos ) < count / 3);
			if (to != -1){
				pos = to;
				sprite.place( pos );
				sprite.visible = Dungeon.level.heroFOV[pos];
				if (sprite.visible) CellEmitter.get( pos ).burst( Speck.factory( Speck.WOOL ), 6 );
			}
			GLog.n( Messages.get( NimbleThief.this, "escapes", item.name() ) );
			item = null;
			state = WANDERING;
		}
	}
}
