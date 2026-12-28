/*
 * Shattered Lab, content pack "Magic Ling: rare monsters".
 * DeadEye: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), rewritten for 4.0.2 on the game's evil eye.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_rare;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Eye;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PurpleParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Dewdrop;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRetribution;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfDisintegration;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DisintegrationTrap;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//rare variant of the evil eye ("eye of destruction"): tougher, sees farther (8 cells) and hits harder. Its
//death gaze also disintegrates 2 or 3 random items in the hero's backpack (never equipped or unique items,
//bags or dew). Like the evil eye it takes a quarter of the damage while charging.
public class DeadEye extends Mob {

	{
		spriteClass = RareSprites.DeadEyeSprite.class;

		HP = HT = 110;
		defenseSkill = 20;
		viewDistance = 8;

		EXP = 13;
		maxLvl = 26;

		flying = true;

		HUNTING = new Hunting();

		//as in the fork: createLoot() below decides the drop
		loot = ScrollOfRetribution.class;
		lootChance = 1f;

		properties.add( Property.DEMONIC );
	}

	private Ballistica beam;
	private int beamTarget = -1;
	private int beamCooldown;
	public boolean beamCharged;

	@Override
	protected boolean act() {
		if (beamCharged && state != HUNTING) {
			beamCharged = false;
			sprite.idle();
		}
		if (beam == null && beamTarget != -1) {
			beam = new Ballistica( pos, beamTarget, Ballistica.STOP_SOLID );
			sprite.turnTo( pos, beamTarget );
		}
		if (beamCooldown > 0)
			beamCooldown--;
		return super.act();
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 22, 35 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 30;
	}

	@Override
	public int drRoll() {
		return Random.NormalIntRange( 0, 10 );
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		if (beamCooldown == 0) {
			Ballistica aim = new Ballistica( pos, enemy.pos, Ballistica.STOP_SOLID );
			if (enemy.invisible == 0 && !isCharmedBy( enemy ) && fieldOfView[enemy.pos]
					&& (super.canAttack( enemy ) || aim.subPath( 1, aim.dist ).contains( enemy.pos ))) {
				beam = aim;
				beamTarget = enemy.pos;
				return true;
			} else {
				//if the beam is charged, it has to attack, will aim at previous location of target.
				return beamCharged;
			}
		} else {
			return super.canAttack( enemy );
		}
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		beam = new Ballistica( pos, beamTarget, Ballistica.STOP_SOLID );
		if (beamCooldown > 0 || (!beamCharged && !beam.subPath( 1, beam.dist ).contains( enemy.pos ))) {
			return super.doAttack( enemy );
		} else if (!beamCharged) {
			((RareSprites.DeadEyeSprite) sprite).charge( enemy.pos );
			spend( attackDelay() * 2f );
			beamCharged = true;
			return true;
		} else {
			spend( attackDelay() );
			if (Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[beam.collisionPos]) {
				sprite.zap( beam.collisionPos );
				return false;
			} else {
				sprite.idle();
				deathGaze();
				return true;
			}
		}
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (beamCharged) dmg /= 4;
		super.damage( dmg, src );
	}

	public void deathGaze() {
		if (!beamCharged || beamCooldown > 0 || beam == null)
			return;

		beamCharged = false;
		beamCooldown = Random.IntRange( 4, 6 );

		boolean terrainAffected = false;

		Invisibility.dispel( this );
		for (int pos : beam.subPath( 1, beam.dist )) {

			if (Dungeon.level.flamable[pos]) {
				Dungeon.level.destroy( pos );
				GameScene.updateMap( pos );
				terrainAffected = true;
			}

			Char ch = Actor.findChar( pos );
			if (ch == null) {
				continue;
			}

			if (hit( this, ch, true )) {
				int dmg = Random.NormalIntRange( 30, 50 );
				dmg = Math.round( dmg * AscensionChallenge.statModifier( this ) );
				ch.damage( dmg, new Eye.DeathGaze() );

				if (Party.isHero(ch)) {
					disintegrate();
				}

				if (Dungeon.level.heroFOV[pos] && ch.sprite != null) {
					ch.sprite.flash();
					CellEmitter.center( pos ).burst( PurpleParticle.BURST, Random.IntRange( 1, 2 ) );
				}

				if (!ch.isAlive() && Party.isHero(ch)) {
					Badges.validateDeathFromEnemyMagic();
					Dungeon.fail( this );
					GLog.n( Messages.get( this, "deathgaze_kill" ) );
				}
			} else if (ch.sprite != null) {
				ch.sprite.showStatus( CharSprite.NEUTRAL, ch.defenseVerb() );
			}
		}

		if (terrainAffected) {
			Dungeon.observe();
		}

		beam = null;
		beamTarget = -1;
	}

	//destroys 2 or 3 random items of the hero's backpack, bags included (one of a stack at a time)
	private void disintegrate() {
		ArrayList<Item> pool = new ArrayList<>();
		collect( Dungeon.hero().belongings.backpack, pool );

		ArrayList<String> lost = new ArrayList<>();
		int n = Random.IntRange( 2, 3 );
		for (int i = 0; i < n && !pool.isEmpty(); i++) {
			Item item = Random.element( pool );
			pool.remove( item );
			Item gone = item.detach( Dungeon.hero().belongings.backpack );
			if (gone != null) lost.add( gone.name() );
		}

		if (!lost.isEmpty()) {
			StringBuilder list = new StringBuilder();
			for (int i = 0; i < lost.size(); i++) {
				if (i > 0) {
					list.append( i == lost.size() - 1 ? " " + Messages.get( this, "and" ) + " " : ", " );
				}
				list.append( lost.get( i ) );
			}
			GLog.w( Messages.get( this, "disintegrate", list.toString() ) );
		}
	}

	private static void collect( Item item, ArrayList<Item> out ) {
		if (item instanceof Bag) {
			for (Item i : ((Bag) item).items) {
				collect( i, out );
			}
		} else if (item != null && !item.unique && !item.isEquipped( Dungeon.hero() ) && !(item instanceof Dewdrop)) {
			out.add( item );
		}
	}

	//generates an average of 1 dew, 0.25 seeds, and 0.25 stones
	@Override
	public Item createLoot() {
		Item loot;
		switch (Random.Int( 4 )) {
			case 0: case 1: default:
				loot = new Dewdrop();
				int ofs;
				do {
					ofs = PathFinder.NEIGHBOURS8[Random.Int( 8 )];
				} while (Dungeon.level.solid[pos + ofs] && !Dungeon.level.passable[pos + ofs]);
				if (Dungeon.level.heaps.get( pos + ofs ) == null) {
					Dungeon.level.drop( new Dewdrop(), pos + ofs ).sprite.drop( pos );
				} else {
					Dungeon.level.drop( new Dewdrop(), pos + ofs ).sprite.drop( pos + ofs );
				}
				break;
			case 2:
				loot = Generator.randomUsingDefaults( Generator.Category.SEED );
				break;
			case 3:
				loot = Generator.randomUsingDefaults( Generator.Category.STONE );
				break;
		}
		return loot;
	}

	private static final String BEAM_TARGET = "beamTarget";
	private static final String BEAM_COOLDOWN = "beamCooldown";
	private static final String BEAM_CHARGED = "beamCharged";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( BEAM_TARGET, beamTarget );
		bundle.put( BEAM_COOLDOWN, beamCooldown );
		bundle.put( BEAM_CHARGED, beamCharged );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		if (bundle.contains( BEAM_TARGET ))
			beamTarget = bundle.getInt( BEAM_TARGET );
		beamCooldown = bundle.getInt( BEAM_COOLDOWN );
		beamCharged = bundle.getBoolean( BEAM_CHARGED );
	}

	{
		resistances.add( WandOfDisintegration.class );
		resistances.add( Eye.DeathGaze.class );
		resistances.add( DisintegrationTrap.class );
	}

	private class Hunting extends Mob.Hunting {
		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			//even if enemy isn't seen, attack them if the beam is charged
			if (beamCharged && enemy != null && canAttack( enemy )) {
				enemySeen = enemyInFOV;
				return doAttack( enemy );
			}
			return super.act( enemyInFOV, justAlerted );
		}
	}
}
