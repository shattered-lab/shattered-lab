/*
 * Shattered Lab, content pack "Magic Ling: tomb monsters".
 * ThiefSoul: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * A dead thief that steals souls (StolenSoul: 10 maximum health each) and runs, like the game's thief.
 * Killing it gives every soul it took back and leaves a soul essence. If it gets away, it is gone (it dies, as in
 * the fork, without experience or loot) and the soul with it, until a soul calling crystal brings it back.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_tomb;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.MasterThievesArmband;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class ThiefSoul extends TombMob {

	{
		spriteClass = TombSprites.ThiefSoulSprite.class;

		HP = HT = 45;
		defenseSkill = 17;
		EXP = 9;
		maxLvl = 17;

		properties.add( Property.UNDEAD );
		properties.add( Property.INORGANIC );

		WANDERING = new Wandering();
		FLEEING = new Fleeing();
	}

	public boolean hasStolenSoul = false;

	//a stolen soul slows it down
	@Override
	public float speed() {
		return super.speed() * (hasStolenSoul ? 0.8f : 1f);
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 8, 18 );
	}

	@Override
	public float attackDelay() {
		return super.attackDelay() * 0.5f;
	}

	@Override
	public int attackSkill( Char target ) {
		return 25;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 4 );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (alignment == Alignment.ENEMY && enemy instanceof Hero){
			stealSoul( (Hero)enemy );
			state = FLEEING;
		}
		return damage;
	}

	private boolean escaped = false;

	@Override
	public void rollToDropLoot() {
		if (escaped) return;
		super.rollToDropLoot();
		if (heroesOutleveled()) return;
		MasterThievesArmband.StolenTracker stolen = buff( MasterThievesArmband.StolenTracker.class );
		if (stolen != null && stolen.itemWasStolen()) return;
		Dungeon.level.drop( new SoulEssence(), pos ).sprite.drop();
		if (Random.Float() < 0.6f) Dungeon.level.drop( new Gold( Random.IntRange( 220, 360 ) ), pos ).sprite.drop();
	}

	public void stealSoul( Hero hero ){
		StolenSoul.steal( hero, id() );
		hasStolenSoul = true;
		GLog.w( Messages.get( this, "soul_stolen" ) );
	}

	//the cause of death of a thief that got away
	public static class Escaped {}

	@Override
	public void die( Object cause ) {
		if (hasStolenSoul && cause != Escaped.class){
			boolean back = false;
			for (Hero h : Party.heroes) while (StolenSoul.recover( h, id() )) back = true;
			hasStolenSoul = false;
			if (back) GLog.p( Messages.get( this, "soul_recovered" ) );
		}
		super.die( cause );
	}

	@Override
	public String description() {
		String desc = super.description();
		if (hasStolenSoul) desc += "\n\n" + Messages.get( this, "carries_soul" );
		return desc;
	}

	private static final String STOLEN_SOUL = "hasStolenSoul";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( STOLEN_SOUL, hasStolenSoul );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		hasStolenSoul = bundle.getBoolean( STOLEN_SOUL );
	}

	private class Wandering extends Mob.Wandering {
		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			super.act( enemyInFOV, justAlerted );
			if (state == HUNTING && hasStolenSoul) state = FLEEING;
			return true;
		}
	}

	private class Fleeing extends Mob.Fleeing {
		@Override
		protected void escaped() {
			if (hasStolenSoul && !Dungeon.level.heroFOV[pos] && !Party.anyHero( h -> Dungeon.level.distance( h.pos, pos ) < 6 )) {
				int count = 32;
				int newPos;
				do {
					newPos = Dungeon.level.randomRespawnCell( ThiefSoul.this );
					if (count-- <= 0) break;
				} while (newPos == -1 || Dungeon.level.heroFOV[newPos] || Dungeon.level.distance( newPos, pos ) < (count / 3));

				if (newPos != -1) {
					pos = newPos;
					sprite.place( pos );
					sprite.visible = Dungeon.level.heroFOV[pos];
					if (Dungeon.level.heroFOV[pos]) CellEmitter.get( pos ).burst( Speck.factory( Speck.WOOL ), 6 );
				}

				for (Hero h : Party.heroes) StolenSoul.gone( h, id() );
				escaped = true;
				EXP = 0;
				die( Escaped.class );
				GLog.n( Messages.get( ThiefSoul.class, "escapes_with_soul" ) );
				hasStolenSoul = false;
			}
			state = WANDERING;
		}
	}
}
