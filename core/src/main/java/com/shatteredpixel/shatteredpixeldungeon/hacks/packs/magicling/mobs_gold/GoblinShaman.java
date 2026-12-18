/*
 * Shattered Lab, content pack "Magic Ling: gold monsters".
 * GoblinShaman: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_gold;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.Random;

import java.util.ArrayList;

//Goblin shamans of four kinds. Each time one attacks it also casts on a random ally near it.
public abstract class GoblinShaman extends Mob {

	{
		HP = HT = 70;
		defenseSkill = 5;
		viewDistance = 4;
		baseSpeed = 1.25f;

		EXP = 10;
		maxLvl = 15;

		immunities.add( Terror.class );

		loot = Generator.Category.RING;
		lootChance = 0.03f;
	}

	//cast on an ally when attacking
	protected abstract void empower( Char ally );

	//whether this ally is worth a cast
	protected boolean wants( Char ally ) {
		return true;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 9, 20 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 20;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 1, 4 );
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return super.canAttack( enemy )
				|| (new Ballistica( pos, enemy.pos, Ballistica.MAGIC_BOLT ).collisionPos == enemy.pos && distance( enemy ) < 5);
	}

	@Override
	public boolean attack( Char enemy, float dmgMulti, float dmgBonus, float accMulti ) {
		ArrayList<Char> allies = new ArrayList<>();
		for (Mob ch : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (ch.isAlive() && distance( ch ) < 5 && ch.alignment == alignment && wants( ch )) {
				allies.add( ch );
			}
		}
		if (!allies.isEmpty()) {
			empower( Random.element( allies ) );
		}
		return super.attack( enemy, dmgMulti, dmgBonus, accMulti );
	}

	public static class ShamanStrength extends GoblinShaman {
		{
			spriteClass = GoldSprites.ShamanStrengthSprite.class;
		}

		@Override
		protected boolean wants( Char ally ) {
			return ally.buff( ChampionEnemy.class ) == null;
		}

		@Override
		protected void empower( Char ally ) {
			Buff.affect( ally, ChampionEnemy.Blessed.class );
			CellEmitter.get( ally.pos ).burst( Speck.factory( Speck.UP ), 4 );
		}
	}

	public static class ShamanShield extends GoblinShaman {
		{
			spriteClass = GoldSprites.ShamanShieldSprite.class;
		}

		@Override
		protected void empower( Char ally ) {
			Buff.affect( ally, Barrier.class ).setShield( Random.Int( 3, 6 ) );
			CellEmitter.get( ally.pos ).burst( Speck.factory( Speck.LIGHT ), 6 );
		}
	}

	public static class ShamanRegen extends GoblinShaman {
		{
			spriteClass = GoldSprites.ShamanRegenSprite.class;
		}

		@Override
		protected boolean wants( Char ally ) {
			return ally.HP < ally.HT;
		}

		@Override
		protected void empower( Char ally ) {
			GoldUtil.heal( ally, 10 );
			CellEmitter.get( ally.pos ).burst( Speck.factory( Speck.HEALING ), 4 );
		}
	}

	//only pretends to cast
	public static class ShamanFake extends GoblinShaman {
		{
			spriteClass = GoldSprites.ShamanFakeSprite.class;
		}

		@Override
		protected void empower( Char ally ) {
			Buff.affect( ally, Bless.class, 10f );
		}
	}
}
