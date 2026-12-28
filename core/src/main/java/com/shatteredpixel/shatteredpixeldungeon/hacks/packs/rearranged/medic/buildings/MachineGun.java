/*
 * Shattered Lab, content pack "Re-ARranged: Medic".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The machine gun turret: an allied turret that shoots enemies within 4 tiles, through other characters.
 * The fork's Adventurer talent that makes it stronger cannot be had by the Medic and is left out.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.buildings;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.GunSheet;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.MedicSheet;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.MedicShot;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfAccuracy;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

public class MachineGun extends Building {

	{
		HP = HT = 20;

		alignment = Alignment.ALLY;

		spriteClass = MachineGunSprite.class;

		//before other mobs
		actPriority = MOB_PRIO + 1;

		properties.add(Property.IMMOVABLE);
		properties.add(Property.INORGANIC);

		state = WANDERING;
		viewDistance = 4;
	}

	@Override
	public void beckon( int cell ) {

		notice();

		if (state != HUNTING && state != FLEEING) {
			state = WANDERING;
		}
		target = cell;
	}

	@Override
	public int attackSkill( Char target ) {
		if (summoner() != null) {
			//same base attack skill as hero, benefits from accuracy ring
			return (int)((9 + summoner().lvl) * RingOfAccuracy.accuracyMultiplier(summoner()));
		} else {
			return 0;
		}
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(4, 4 + Math.round(Dungeon.scalingDepth()*1.33f));
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 5);
	}

	@Override
	public boolean canInteract( Char c ) {
		return true;
	}

	@Override
	public boolean interact( Char c ) {
		if (!Party.isHero(c)){
			return true;
		}
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show(new WndOptions( sprite(),
						Messages.get(MachineGun.this, "dismiss_title"),
						Messages.get(MachineGun.this, "dismiss_body"),
						Messages.get(MachineGun.this, "dismiss_confirm"),
						Messages.get(MachineGun.this, "dismiss_cancel") ){
					@Override
					protected void onSelect( int index ) {
						if (index == 0){
							die(null);
						}
					}
				});
			}
		});
		return true;
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		Ballistica aim = new Ballistica(this.pos, enemy.pos, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID); //the fork's DASH: ignores chars
		return aim.collisionPos == enemy.pos;
	}

	@Override
	protected boolean getCloser( int target ) {
		return false;
	}

	@Override
	protected boolean getFurther( int target ) {
		return false;
	}

	public static class MachineGunSprite extends MobSprite {

		private int cellToAttack;

		public MachineGunSprite() {
			super();

			texture( MedicSheet.MACHINE_GUN );

			TextureFilm frames = new TextureFilm( texture, 16, 11 );

			idle = new Animation( 20, true );
			idle.frames( frames, 0 );

			die = new Animation( 20, false );
			die.frames( frames, 0 );

			attack = new Animation( 15, false );
			attack.frames( frames, 1, 2, 3, 4, 3, 4, 0 );

			zap = attack.clone();

			play( idle );
		}

		@Override
		public void attack( int cell ) {
			cellToAttack = cell;
			zap(cell);

			CellEmitter.get(ch.pos).burst(SmokeParticle.FACTORY, 2);
			CellEmitter.center(ch.pos).burst(BlastParticle.FACTORY, 2);
			Sample.INSTANCE.play( Assets.Sounds.HIT_CRUSH, 1, Random.Float(0.33f, 0.66f) );

			((MissileSprite)parent.recycle( MissileSprite.class )).
					reset( this, cellToAttack, new MedicShot(GunSheet.SINGLE_BULLET, 3f), new Callback() {
						@Override
						public void call() {
							ch.onAttackComplete();
						}
					} );
		}

		@Override
		public void onComplete( Animation anim ) {
			if (anim == zap) {
				idle();
			} else {
				super.onComplete(anim);
			}
		}
	}
}
