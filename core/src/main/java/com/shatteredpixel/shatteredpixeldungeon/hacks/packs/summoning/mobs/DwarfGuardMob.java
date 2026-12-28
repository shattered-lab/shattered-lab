/*
 * Shattered Lab, content pack "Summoning: monsters".
 * DwarfGuardMob: from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3), rewritten for 4.0.2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.mobs;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Chains;
import com.shatteredpixel.shatteredpixeldungeon.effects.Effects;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//A dwarven guard that pulls its target in with a chain (once), and leaves 2-3 warding wraiths when it dies
public class DwarfGuardMob extends Mob {

	//they can only use their chains once
	private boolean chainsUsed = false;

	{
		spriteClass = SummoningMobSprites.DwarfGuardSprite.class;

		HP = HT = 72;
		defenseSkill = 20;

		EXP = 13;
		maxLvl = 23;

		loot = Generator.Category.SCROLL;
		lootChance = 0.25f;

		properties.add( Property.UNDEAD );

		HUNTING = new Hunting();
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 8, 16 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 30;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 8 );
	}

	private boolean chain( int target ) {
		if (chainsUsed || enemy.properties().contains( Property.IMMOVABLE )) {
			return false;
		}

		Ballistica chain = new Ballistica( pos, target, Ballistica.PROJECTILE );

		if (chain.collisionPos != enemy.pos
				|| chain.path.size() < 6
				|| Dungeon.level.pit[chain.path.get( 1 )]) {
			return false;
		} else {
			int newPos = -1;
			for (int i : chain.subPath( 1, chain.dist )) {
				//find the closest position to the guard that's open for the target
				if (!Dungeon.level.solid[i] && Actor.findChar( i ) == null
						&& (Dungeon.level.openSpace[i] || !Char.hasProp( enemy, Property.LARGE ))) {
					newPos = i;
					break;
				}
			}

			if (newPos == -1) {
				return false;
			} else {
				final int newPosFinal = newPos;
				this.target = newPos;

				if (sprite.visible || enemy.sprite.visible) {
					yell( Messages.get( this, "scorpion" ) );
					new Item().throwSound();
					Sample.INSTANCE.play( Assets.Sounds.CHAINS );
					sprite.parent.add( new Chains( sprite.center(),
							enemy.sprite.destinationCenter(),
							Effects.Type.CHAIN,
							new Callback() {
								public void call() {
									Actor.add( new Pushing( enemy, enemy.pos, newPosFinal, new Callback() {
										public void call() {
											pullEnemy( enemy, newPosFinal );
										}
									} ) );
									next();
								}
							} ) );
				} else {
					pullEnemy( enemy, newPos );
				}
			}
		}
		chainsUsed = true;
		return true;
	}

	private void pullEnemy( Char enemy, int pullPos ) {
		enemy.pos = pullPos;
		enemy.sprite.place( pullPos );
		Dungeon.level.occupyCell( enemy );
		Cripple.prolong( enemy, Cripple.class, 4f );
		if (Party.isHero(enemy)) {
			Party.interruptAll();
			Dungeon.observe();
			GameScene.updateFog();
		} else {
			enemy.sprite.visible = Dungeon.level.heroFOV[pullPos];
		}
	}

	@Override
	public void die( Object cause ) {
		super.die( cause );
		if (cause != Chasm.class) {
			ArrayList<Integer> spawnPoints = new ArrayList<>();
			for (int offset : PathFinder.NEIGHBOURS8) {
				int p = pos + offset;
				if (Actor.findChar( p ) == null && Dungeon.level.passable[p]) {
					spawnPoints.add( p );
				}
			}
			int count = Random.Int( 2, 4 );
			while (count > 0 && !spawnPoints.isEmpty()) {
				int index = Random.index( spawnPoints );
				WardingWraith wraith = new WardingWraith();
				wraith.lifespan = 20;
				GameScene.add( wraith );
				wraith.state = wraith.WANDERING;
				ScrollOfTeleportation.appear( wraith, spawnPoints.get( index ) );
				spawnPoints.remove( index );
				count--;
			}
		}
	}

	private static final String CHAINS_USED = "chainsused";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( CHAINS_USED, chainsUsed );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		chainsUsed = bundle.getBoolean( CHAINS_USED );
	}

	private class Hunting extends Mob.Hunting {
		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			enemySeen = enemyInFOV;

			if (!chainsUsed
					&& enemyInFOV
					&& !isCharmedBy( enemy )
					&& !canAttack( enemy )
					&& Dungeon.level.distance( pos, enemy.pos ) < 8
					&& Random.Int( 3 ) == 0
					&& chain( enemy.pos )) {
				return !(sprite.visible || enemy.sprite.visible);
			} else {
				return super.act( enemyInFOV, justAlerted );
			}
		}
	}
}
