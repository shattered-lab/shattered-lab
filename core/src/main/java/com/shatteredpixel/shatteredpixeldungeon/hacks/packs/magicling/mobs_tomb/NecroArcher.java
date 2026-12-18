/*
 * Shattered Lab, content pack "Magic Ling: tomb monsters".
 * NecroArcher: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * An undead crossbowman. It keeps its distance and shoots; with comrades in its aura (NecroAura) it fires one
 * extra bolt per comrade, up to 3. When it first acts it calls a comrade (a crossbowman or a guard).
 * The fork's combo state machine is replaced by extra shots resolved with the first one.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_tomb;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.Random;

public class NecroArcher extends TombMob implements TombMob.Necro {

	{
		spriteClass = TombSprites.NecroArcherSprite.class;

		HP = HT = 50;
		defenseSkill = 20;
		EXP = 7;
		maxLvl = 14;

		properties.add( Property.UNDEAD );
	}

	public static final int MAX_EXTRA = 3;

	//extra bolts of the volley being shot, resolved with the first bolt
	private int volley = 0;

	//shots a volley holds now: 1 plus one per comrade in the aura, up to 3 more
	public int shots(){
		return 1 + Math.min( MAX_EXTRA, NecroAura.comrades( this ) );
	}

	@Override
	protected boolean act() {
		if (!legionDone){
			legionDone = true;
			callLegion( Random.Int( 2 ) == 0 ? NecroArcher.class : NecroGuard.class );
		}
		if (buff( NecroAura.class ) == null) Buff.affect( this, NecroAura.class );
		return super.act();
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		volley = shots() - 1;
		if (volley > 0 && sprite != null && sprite.visible){
			sprite.showStatus( volley > 1 ? CharSprite.NEGATIVE : CharSprite.WARNING, Messages.get( this, "volley", volley + 1 ) );
		}
		boolean done = super.doAttack( enemy );
		//no animation: the first bolt has hit already
		if (done) fireVolley( enemy );
		return done;
	}

	@Override
	public void onAttackComplete() {
		fireVolley( enemy );
		super.onAttackComplete();
	}

	private void fireVolley( Char target ){
		int n = volley;
		volley = 0;
		for (int i = 0; i < n; i++){
			if (target == null || !target.isAlive()) return;
			if (sprite instanceof TombSprites.NecroArcherSprite && sprite.visible){
				((TombSprites.NecroArcherSprite)sprite).volley( target.pos );
			}
			attack( target );
		}
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return !Dungeon.level.adjacent( pos, enemy.pos )
				&& (super.canAttack( enemy ) || new Ballistica( pos, enemy.pos, Ballistica.PROJECTILE ).collisionPos == enemy.pos);
	}

	@Override
	protected boolean getCloser( int target ) {
		if (state == HUNTING) {
			return enemySeen && getFurther( target );
		} else {
			return super.getCloser( target );
		}
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 7, 15 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 25;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 4 );
	}
}
