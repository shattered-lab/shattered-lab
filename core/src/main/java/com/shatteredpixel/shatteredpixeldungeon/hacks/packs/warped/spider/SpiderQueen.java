// From Warped Pixel Dungeon by GabriWar (GPLv3), based on Remixed Dungeon by NYRDS.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.spider;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b.SpiderEgg;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b.SpiderServant;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Blazing;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

//ported from Remixed PD's Spider Nest: the mother of the brood and the nest's boss,
//holding its deepest floor. It lays eggs, poisons heavily, and skitters away once
//wounded; engaging it seals the floor until it dies.
public class SpiderQueen extends Mob {

	public boolean guard;

	{
		spriteClass = SpiderQueenSprite.class;

		HP = HT = 120;
		defenseSkill = 18;

		EXP = 11;
		maxLvl = 12;

		properties.add( Property.BOSS );

		immunities.add( Burning.class );
		immunities.add( Blazing.class );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 12, 20 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 21;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 10 );
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (guard && isAlive() && !BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss( this );
			Dungeon.level.seal();
		}
		boolean bleeding = (HP*2 <= HT);
		super.damage( dmg, src );
		if (guard && isAlive() && (HP*2 <= HT) && !bleeding) {
			BossHealthBar.bleed( true );
		}
		LockedFloor lock = Dungeon.hero().buff( LockedFloor.class );
		if (guard && lock != null && !isImmune( src.getClass() ) && !isInvulnerable( src.getClass() )) {
			if (Dungeon.isChallenged( Challenges.STRONGER_BOSSES )) LockedFloor.addTimeToAll( dmg );
			else                                                    LockedFloor.addTimeToAll( dmg*1.5f );
		}
	}

	@Override
	protected boolean act() {
		//lays an egg now and then, within the brood cap
		if (state == HUNTING && Random.Int( 20 ) == 0
				&& SpiderServant.population() < SpiderServant.POPULATION_CAP) {
			for (int i : PathFinder.NEIGHBOURS8) {
				int c = pos + i;
				if (c >= 0 && c < Dungeon.level.length()
						&& Dungeon.level.passable[c] && Actor.findChar( c ) == null) {
					SpiderEgg egg = new SpiderEgg();
					egg.pos = c;
					GameScene.add( egg );
					break;
				}
			}
		}
		return super.act();
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		//once bloodied it stops committing to melee and keeps its distance
		return Dungeon.level.adjacent( pos, enemy.pos ) && HP > HT / 2;
	}

	@Override
	protected boolean getCloser( int target ) {
		if (HP < HT / 2 && state == HUNTING && Dungeon.level.distance( pos, target ) < 5) {
			return getFurther( target );
		}
		return super.getCloser( target );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (Random.Int( 2 ) == 0) {
			Buff.affect( enemy, Poison.class ).set( Random.NormalIntRange( 7, 9 ) );
		}
		return damage;
	}

	@Override
	public void die( Object cause ) {
		Dungeon.level.drop( new PotionOfHealing(), pos ).sprite.drop();
		Dungeon.level.drop( Generator.random( Generator.Category.WAND ), pos ).sprite.drop();
		Dungeon.level.drop(new SpiderCharm(), pos).sprite.drop();
		super.die( cause );
		if (!guard) return;
		Dungeon.level.unseal();
		GameScene.bossSlain();
		yell( Messages.get( this, "die" ) );
	}

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put("guard", guard);
	}

	@Override
	public void notice() {
		super.notice();
		if (guard && !BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss( this );
			Dungeon.level.seal();
			yell( Messages.get( this, "notice" ) );
		}
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		guard = bundle.getBoolean("guard");
		if (!guard) return;
		if (state != SLEEPING) BossHealthBar.assignBoss( this );
		if ((HP*2 <= HT)) BossHealthBar.bleed( true );
	}
}
