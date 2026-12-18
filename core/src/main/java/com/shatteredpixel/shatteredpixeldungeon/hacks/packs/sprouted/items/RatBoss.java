/*
 * Shattered Lab, content pack "Sprouted: loose items".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F actors/mobs/RatBoss.java): the rat boss, a big brown rat, rare on floor 1 (the fork's weight 0.02 against
 * 3 for the floor's other monsters; here with the "pack monsters" rule, as a variant of the marsupial rat).
 * HP 12 + depth x 2..5, defense 5 + depth/4, damage 2 + depth/2 to 8 + depth, accuracy 11 + depth, armor
 * up to depth/2. The first time it notices the hero it calls a pack of marsupial rats onto the free cells next
 * to it. It drops a berry half the time, else a scroll of regrowth one time in ten.
 * Port notes: the berries come from warped_pantry (and the moon berry from this pack) and the scroll from
 * warped_armory, each only while its pack is on. Warped Pixel Dungeon's port was the API template.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class RatBoss extends Rat {

	//F Rat.spawnAt
	private static final float SPAWN_DELAY = 2f;

	//the fork's loot chain: a berry at 0.5, else a scroll of regrowth at 0.1
	public static final float BERRY_CHANCE = 0.5f;
	public static final float SCROLL_CHANCE = 0.1f;

	{
		spriteClass = ItemSprites.RatBoss.class;

		HP = HT = 12 + Dungeon.depth * Random.NormalIntRange( 2, 5 );
		defenseSkill = 5 + Dungeon.depth / 4;

		//the fork's monster defaults (4.0.2's marsupial rat stops giving exp at level 5)
		EXP = 1;
		maxLvl = 30;

		loot = Item.class;
		lootChance = BERRY_CHANCE + (1 - BERRY_CHANCE) * SCROLL_CHANCE;
	}

	private boolean spawnedRats = false;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 2 + Dungeon.depth / 2, 8 + Dungeon.depth );
	}

	@Override
	public int attackSkill( Char target ) {
		return 11 + Dungeon.depth;
	}

	//Char.drRoll plus the fork's dr of depth / 2 (not the marsupial rat's)
	@Override
	public int drRoll() {
		return Random.NormalIntRange( 0, Barkskin.currentLevel( this ) )
				+ com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel.drBonus( this )
				+ Random.NormalIntRange( 0, Dungeon.depth / 2 );
	}

	@Override
	public void notice() {
		super.notice();
		yell( Messages.get( this, "notice" ) );
		if (!spawnedRats) {
			spawnRats();
			GLog.n( Messages.get( this, "rat_pack" ) );
			spawnedRats = true;
		}
	}

	//F Rat.spawnAround: a marsupial rat on each free orthogonal neighbour
	public void spawnRats() {
		for (int n : PathFinder.NEIGHBOURS4) {
			int cell = pos + n;
			if (cell >= 0 && cell < Dungeon.level.length() && Dungeon.level.passable[cell] && Actor.findChar( cell ) == null) {
				Rat rat = new Rat();
				rat.pos = cell;
				rat.state = rat.HUNTING;
				GameScene.add( rat, SPAWN_DELAY );
			}
		}
	}

	@Override
	public Item createLoot() {
		if (Random.Float() * lootChance < BERRY_CHANCE) {
			return ItemHooks.berry();
		}
		return ItemHooks.regrowth();
	}

	private static final String SPAWNED_RATS = "spawned_rats";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( SPAWNED_RATS, spawnedRats );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		spawnedRats = bundle.getBoolean( SPAWNED_RATS );
	}
}
