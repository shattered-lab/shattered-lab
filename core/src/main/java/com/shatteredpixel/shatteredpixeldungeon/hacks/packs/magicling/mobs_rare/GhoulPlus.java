/*
 * Shattered Lab, content pack "Magic Ling: rare monsters".
 * GhoulPlus: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), rewritten for 4.0.2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_rare;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Ghoul;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.lang.reflect.Field;
import java.util.ArrayList;

//rare variant of the dwarven ghoul ("ghoul mound"): a heap of ghouls stuck together. Each ghoul within 2
//cells makes it take 15% less damage (down to 10%) and hit 15% harder, and those ghouls take 30% more damage
//(Ghoul.damage calls ghoulDamage()). A ghoul that falls within 2 cells of it doesn't wait for its partner to
//raise it: it dies for good and the mound absorbs it, +50 health, +30 max health, +10 damage and +5 armor.
//The fork's Ghoul.die fed the mound; here the mound watches the level's ghouls and does it on its own turn.
public class GhoulPlus extends Mob {

	public static final int RANGE = 2;
	public static final float PER_GHOUL = 0.15f;
	public static final float GHOUL_VULNERABILITY = 1.3f;
	public static final int BASE_HT = 100;

	private int permanentHPBonus = 0;
	private int permanentAttackBonus = 0;
	private int permanentDefenseBonus = 0;

	//the level's ghouls at the mound's last turn, and whether each was standing then (a downed ghoul waits
	//for its partner to raise it). Not saved: rebuilt on the mound's next turn.
	private final ArrayList<Ghoul> watched = new ArrayList<>();
	private final ArrayList<Boolean> standing = new ArrayList<>();

	{
		spriteClass = RareSprites.GhoulMoundSprite.class;

		HP = HT = BASE_HT;
		defenseSkill = 10;

		EXP = 20;
		maxLvl = 20;

		loot = Gold.class;
		lootChance = 1f;

		WANDERING = new Wandering();

		properties.add( Property.UNDEAD );
	}

	//ghouls within range
	public int ghoulsNearby() {
		int n = 0;
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (mob instanceof Ghoul && Dungeon.level.distance( pos, mob.pos ) <= RANGE) {
				n++;
			}
		}
		return n;
	}

	//damage a ghoul takes: 30% more within range of a mound (vanilla Ghoul.damage, //SHD). No mound on the
	//level (pack off, or none spawned): the damage is returned as it is
	public static int ghoulDamage( Ghoul ghoul, int dmg ) {
		if (Dungeon.level == null) return dmg;
		for (Mob mob : Dungeon.level.mobs) {
			if (mob instanceof GhoulPlus && Dungeon.level.distance( ghoul.pos, mob.pos ) <= RANGE) {
				return (int) (dmg * GHOUL_VULNERABILITY);
			}
		}
		return dmg;
	}

	public void absorbGhoul() {
		HP = Math.min( HP + 50, HT );
		permanentHPBonus += 30;
		permanentAttackBonus += 10;
		permanentDefenseBonus += 5;
		//the fork sets HT = 100 + bonus, which would undo the ascension challenge's scaling of HT (and leave HP
		//above HT after a load); without that challenge it is the same number
		HT += 30;
		if (sprite != null && sprite.visible) {
			sprite.emitter().burst( Speck.factory( Speck.HEALING ), 4 );
			sprite.showStatus( CharSprite.POSITIVE, "+30" );
		}
	}

	public void watchGhouls() {
		if (Dungeon.level == null) return;

		ArrayList<Ghoul> downed = new ArrayList<>();
		for (int i = 0; i < watched.size(); i++) {
			Ghoul g = watched.get( i );
			boolean near = Dungeon.level.distance( pos, g.pos ) <= RANGE;
			if (!g.isAlive()) {
				//died for good: it feeds the mound if it died next to it
				if (near) absorbGhoul();
			} else if (!Dungeon.level.mobs.contains( g )) {
				//downed: if it fell next to the mound since its last turn, it doesn't rise again
				if (standing.get( i ) && near && finishDowned( g )) {
					absorbGhoul();
				} else {
					downed.add( g );
				}
			}
		}

		watched.clear();
		standing.clear();
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (mob instanceof Ghoul) {
				watched.add( (Ghoul) mob );
				standing.add( true );
			}
		}
		for (Ghoul g : downed) {
			watched.add( g );
			standing.add( false );
		}
	}

	private static Field linkGhoul, beingLifeLinked;

	//takes a downed ghoul off its partner's life link and lets it die for good (the link and the ghoul's flag
	//are private to Ghoul). False, and the ghoul is left as it is, if its link isn't found
	private static boolean finishDowned( Ghoul g ) {
		try {
			if (linkGhoul == null || beingLifeLinked == null) {
				linkGhoul = Ghoul.GhoulLifeLink.class.getDeclaredField( "ghoul" );
				linkGhoul.setAccessible( true );
				beingLifeLinked = Ghoul.class.getDeclaredField( "beingLifeLinked" );
				beingLifeLinked.setAccessible( true );
			}
			for (Char ch : Actor.chars()) {
				for (Ghoul.GhoulLifeLink link : ch.buffs( Ghoul.GhoulLifeLink.class )) {
					if (linkGhoul.get( link ) == g) {
						ch.remove( link );
						beingLifeLinked.setBoolean( g, false );
						g.die( Ghoul.GhoulLifeLink.class );
						return true;
					}
				}
			}
		} catch (Exception e) {
			Game.reportException( e );
		}
		return false;
	}

	@Override
	protected boolean act() {
		watchGhouls();
		return super.act();
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (Dungeon.level != null) {
			float factor = Math.max( 0.1f, 1f - ghoulsNearby() * PER_GHOUL );
			dmg = Math.round( dmg * factor );
		}
		super.damage( dmg, src );
	}

	@Override
	public int damageRoll() {
		int base = Random.NormalIntRange( 15, 20 );
		float bonus = 1f + ghoulsNearby() * PER_GHOUL;
		return Math.round( base * bonus + permanentAttackBonus );
	}

	@Override
	public int attackSkill( Char target ) {
		return 25;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 3 ) + permanentDefenseBonus;
	}

	//it goes for any enemy it sees at once; otherwise it shambles towards the nearest ghoul within 5 cells
	private class Wandering extends Mob.Wandering {
		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			if (enemyInFOV) {
				enemySeen = true;
				alerted = true;
				state = HUNTING;
				target = enemy.pos;
			} else {
				enemySeen = false;

				int oldPos = pos;
				int minDistance = 5;
				int nearestPos = -1;

				for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
					if (mob instanceof Ghoul) {
						int distance = Dungeon.level.distance( pos, mob.pos );
						if (distance < minDistance) {
							minDistance = distance;
							nearestPos = mob.pos;
						}
					}
				}

				if (nearestPos == -1) {
					return super.act( false, justAlerted );
				} else {
					target = nearestPos;
					if (getCloser( target )) {
						spend( 1 / speed() );
						return moveSprite( oldPos, pos );
					} else {
						spend( TICK );
					}
				}
			}
			return true;
		}
	}

	private static final String PERMANENT_HP_BONUS = "permanent_hp_bonus";
	private static final String PERMANENT_ATTACK_BONUS = "permanent_attack_bonus";
	private static final String PERMANENT_DEFENSE_BONUS = "permanent_defense_bonus";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( PERMANENT_HP_BONUS, permanentHPBonus );
		bundle.put( PERMANENT_ATTACK_BONUS, permanentAttackBonus );
		bundle.put( PERMANENT_DEFENSE_BONUS, permanentDefenseBonus );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		permanentHPBonus = bundle.getInt( PERMANENT_HP_BONUS );
		permanentAttackBonus = bundle.getInt( PERMANENT_ATTACK_BONUS );
		permanentDefenseBonus = bundle.getInt( PERMANENT_DEFENSE_BONUS );
	}
}
