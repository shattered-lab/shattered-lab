/*
 * Shattered Lab, content pack "Warped: monsters II".
 * PitcherPlant: ported from Warped Pixel Dungeon (GabriWar, GPLv3) (made for Warped's plant levels).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//a wandering carnivorous plant: poisons what it bites and bursts into gas when struck
public class PitcherPlant extends Mob {

	private static final String LEVEL = "level";

	private int level;

	{
		spriteClass = BSprites.PitcherPlant.class;

		viewDistance = 3;

		EXP = 0;

		state = WANDERING;

		immunities.add( ToxicGas.class );
	}

	public PitcherPlant() {
		super();
		setLevel( Math.max( 1, Dungeon.scalingDepth() ), false );
	}

	//level sets its strength: 4 health per point plus 8
	public void setLevel( int level, boolean keepHealth ) {
		this.level = level;
		int hp = HP;
		HT = (2 + level) * 4;
		HP = keepHealth ? Math.min( hp, HT ) : HT;
		defenseSkill = 9 + level;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( LEVEL, level );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		setLevel( bundle.getInt( LEVEL ), true );
	}

	@Override
	public int attackSkill( Char target ) {
		return defenseSkill;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( HT / 10, HT / 4 );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (enemy instanceof Mob) ((Mob) enemy).aggro( this );
		Buff.affect( enemy, Poison.class ).set( Random.Int( 5, 5 + damage ) );
		return damage;
	}

	@Override
	public int defenseProc( Char enemy, int damage ) {
		GameScene.add( Blob.seed( pos, 20, ToxicGas.class ) );
		return super.defenseProc( enemy, damage );
	}
}
