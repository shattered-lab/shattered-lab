/*
 * Shattered Lab, content pack "Experienced: fishing & smithing".
 * FiringSnapper: from Experienced Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon.
  * A whip that reaches any visible enemy and explodes everything on its path. Its Duelist ability makes a ring of fire and calls short-lived demons.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.fishing;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RipperDemon;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class FiringSnapper extends BlacksmithWeapon {

	{
		image = FishingSheet.FIRING_SNAPPER;
		hitSound = Assets.Sounds.HIT;
		hitSoundPitch = 1.35f;

		DLY = 1f;
	}

	@Override
	public boolean canReach(Char owner, int target) {
		return new Ballistica(owner.pos, target, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID).collisionPos == target;
	}

	@Override
	public int min(int lvl) {
		return super.min(lvl)/2;
	}

	@Override
	public int max(int lvl) {
		return super.max(lvl)/2;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		Ballistica path = new Ballistica(attacker.pos, defender.pos, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID);
		for (int cell : path.subPath(1, path.dist)){
			CellEmitter.center(cell).burst(BlastParticle.FACTORY, 10);
			CellEmitter.center(cell).burst(FlameParticle.FACTORY, 20);
			if (Actor.findChar(cell) != null){
				mark(cell, 0xFF7F00);
				CellEmitter.center(cell).burst(BlastParticle.FACTORY, 30);
				CellEmitter.center(cell).burst(FlameParticle.FACTORY, 40);
				this.hitSound(0.85f);
				ArrayList<Char> affected = new ArrayList<>();

				for (int n : PathFinder.NEIGHBOURS9) {
					int c = cell + n;
					if (c >= 0 && c < Dungeon.level.length()) {
						if (Dungeon.level.heroFOV[c]) {
							CellEmitter.get(c).burst(SmokeParticle.FACTORY, 6);
						}

						Char ch = Actor.findChar(c);
						if (ch != null && ch.alignment != attacker.alignment) {
							affected.add(ch);
						}
					}
				}

				for (Char ch : affected){
					//it may have been killed by an earlier blast
					if (!ch.isAlive()){
						continue;
					}

					int dmg = super.proc(attacker, ch, damage);

					//those not at the center of the blast take less damage
					if (ch.pos != cell){
						dmg = Math.round(dmg*0.5f);
					}

					if (dmg > 0) {
						ch.damage(dmg, this);
					}
				}
			}
		}

		//the blasts did all the damage
		return 0;
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target ){
		beforeAbilityUsed(hero, null);
		Buff.affect(hero, DemonFireImmune.class, 15f);
		PathFinder.buildDistanceMap( hero.pos, BArray.not( Dungeon.level.solid, null ), 2 );
		for (int i = 0; i < PathFinder.distance.length; i++) {
			if (PathFinder.distance[i] < Integer.MAX_VALUE) {
				this.hitSound(0.85f);
				GameScene.add(Blob.seed(i, 1, Fire.class));
				if (Dungeon.level.pit[i])
					GameScene.add(Blob.seed(i, 1, FireKeeper.class));
				else
					GameScene.add(Blob.seed(i, 4, FireKeeper.class));
				CellEmitter.get(i).burst(FlameParticle.FACTORY, 20);
				if (Random.Int(15) == 0 && Actor.findChar(i) == null){
					RipperDemon demon = new RipperDemon();
					demon.alignment = Char.Alignment.ALLY;
					demon.state = demon.HUNTING;
					Buff.affect(demon, DemonAlly.class);
					Buff.affect(demon, DemonKiller.class, 10f);
					Buff.affect(demon, DemonFireImmune.class, 10f);
					Buff.affect(demon, AscensionChallenge.AscensionBuffBlocker.class);
					GameScene.add( demon );
					ScrollOfTeleportation.appear( demon, i );
				}
			}
		}
		Sample.INSTANCE.play(Assets.Sounds.BURNING);
		hero.sprite.attack(hero.pos);
		hero.next();
		afterAbilityUsed(hero);
	}

	public static class DemonFireImmune extends FlavourBuff {
		{
			immunities.add(Fire.class);
			immunities.add(Burning.class);
		}
	}

	//when it runs out, the summoned demon goes back where it came from
	public static class DemonKiller extends FlavourBuff {
		{
			type = buffType.NEUTRAL;
			announced = false;
		}

		@Override
		public boolean act() {
			target.die(null);
			if (Dungeon.level.heroFOV[target.pos])
				CellEmitter.get( target.pos ).burst( Speck.factory( Speck.STEAM ), 15 );
			return super.act();
		}
	}

	public static class DemonAlly extends AllyBuff {}

	//flames that keep burning for a few turns, put out by freezing
	public static class FireKeeper extends Blob {

		{
			actPriority = HERO_PRIO;
		}

		@Override
		protected void evolve() {

			int cell;

			Freezing freeze = (Freezing)Dungeon.level.blobs.get( Freezing.class );

			for (int i = area.left; i < area.right; i++){
				for (int j = area.top; j < area.bottom; j++){
					cell = i + j*Dungeon.level.width();
					off[cell] = cur[cell] > 0 ? cur[cell] - 1 : 0;

					if (freeze != null && freeze.volume > 0 && freeze.cur[cell] > 0){
						freeze.clear(cell);
						off[cell] = cur[cell] = 0;
						continue;
					}

					if (off[cell] > 0) {
						volume += off[cell];

						GameScene.add(Blob.seed(cell, 5, Fire.class));
					}
				}
			}
		}

		@Override
		public void use( BlobEmitter emitter ) {
			super.use( emitter );
		}

		@Override
		public String tileDesc() {
			return null;
		}
	}
}
