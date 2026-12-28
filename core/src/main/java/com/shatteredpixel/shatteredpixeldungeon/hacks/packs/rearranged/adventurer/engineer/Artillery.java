/*
 * Shattered Lab, content pack "Re-ARranged: Adventurer".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * What the cannon and the mortar share (the fork has the same code in both): talking to one aims a shot
 * that costs bullets, and the shell bursts on the 3x3 tiles around where it lands. It burns away what
 * can burn, blows up the items there and hurts everyone caught, the hero too. Firing takes the hero 3
 * turns. Bullets are the firearms pack's (rearranged_guns) spare ammunition in the backpack.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.engineer;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.BulletItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public abstract class Artillery extends Structure {

	//where the shell in flight will land, -1 when nothing is fired
	public int cell = -1;

	//bullets one shot costs
	public abstract int bulletReq();

	//the most damage the shell does at the centre (the least is minDamage())
	protected abstract int minDamage();
	protected abstract int maxDamage();

	//where a shot aimed at target lands
	protected abstract int landing(int target);

	@Override
	public boolean interact( Char c ) {
		if (!Party.isHero(c)){
			return true;
		}
		Game.runOnRenderThread(() -> {
			if (BulletItem.count(summoner()) < bulletReq()) {
				GLog.w(Messages.get(Artillery.class, "no_bullet"));
				return;
			}
			GameScene.selectCell(shooter);
		});
		return true;
	}

	//fires at target: the sprite's shell lands and calls onAttackComplete
	public void fire(int target){
		cell = landing(target);
		summoner().busy();
		sprite.zap(target);
		summoner().sprite.zap(pos);
		CellEmitter.get(pos).burst(SmokeParticle.FACTORY, 4);
		CellEmitter.center(pos).burst(BlastParticle.FACTORY, 4);
		Sample.INSTANCE.play(Assets.Sounds.HIT_CRUSH, 0.7f, 0.3f);
		Sample.INSTANCE.play(Assets.Sounds.HIT_CRUSH, 0.7f, 0.2f);
		BulletItem.spend(summoner(), bulletReq());
		Item.updateQuickslot();
	}

	@Override
	public void onAttackComplete() {
		if (cell == -1) return;

		ArrayList<Char> affected = new ArrayList<>();

		if (Dungeon.level.heroFOV[cell]) {
			CellEmitter.center(cell).burst(BlastParticle.FACTORY, 30);
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
		}

		boolean terrainAffected = false;
		for (int n : PathFinder.NEIGHBOURS9) {
			int c = cell + n;
			if (c >= 0 && c < Dungeon.level.length()) {
				if (Dungeon.level.heroFOV[c]) {
					CellEmitter.get(c).burst(SmokeParticle.FACTORY, 4);
				}

				if (Dungeon.level.flamable[c]) {
					Dungeon.level.destroy(c);
					GameScene.updateMap(c);
					terrainAffected = true;
				}

				//destroys items / triggers bombs caught in the blast.
				Heap heap = Dungeon.level.heaps.get(c);
				if (heap != null)
					heap.explode();

				Char ch = Actor.findChar(c);
				if (ch != null) {
					affected.add(ch);
				}
			}
		}

		for (Char ch : affected){
			//if they have already been killed by another bomb
			if( !ch.isAlive() ){
				continue;
			}

			int dmg = Random.NormalIntRange(minDamage(), maxDamage());

			//those not at the center of the blast take less damage
			if (ch.pos != cell){
				dmg = Math.round(dmg*0.67f);
			}

			dmg -= ch.drRoll();

			if (dmg > 0) {
				ch.damage(dmg, this);
			}

			if (Party.isHero(ch) && !ch.isAlive()) {
				Badges.validateDeathFromFriendlyMagic();
				GLog.n(Messages.get(Artillery.class, "ondeath"));
				Dungeon.fail(this);
			}
		}

		if (terrainAffected) {
			Dungeon.observe();
		}

		cell = -1;
		next();
		if (summoner().isAlive()) summoner().spendAndNext(Actor.TICK*3);
	}

	private final CellSelector.Listener shooter = new CellSelector.Listener() {
		@Override
		public void onSelect(Integer target) {
			if (target == null || target == Artillery.this.pos) return;
			fire(target);
		}

		@Override
		public String prompt() {
			return Messages.get(SpiritBow.class, "prompt");
		}
	};
}
