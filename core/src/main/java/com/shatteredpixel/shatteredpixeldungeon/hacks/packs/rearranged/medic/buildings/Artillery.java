/*
 * Shattered Lab, content pack "Re-ARranged: Medic".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * What the fork's cannon and mortar share: the hero talks to one, pays bullets and picks a cell; the shell
 * blows up the 3x3 area around where it lands, then the hero spends 3 turns. The fork paid with its global
 * bullet counter; here the bullets are the rearranged_guns pack's bullet stacks in the backpack.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.buildings;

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
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public abstract class Artillery extends Building {

	{
		HP = HT = 20;

		state = PASSIVE;

		alignment = Alignment.ALLY;

		properties.add(Property.IMMOVABLE);
		properties.add(Property.INORGANIC);
	}

	//bullets the hero must have to fire, and bullets a shot takes (the fork's mortar asks 10 and takes 6)
	protected abstract int bulletsNeeded();
	protected abstract int bulletsUsed();
	protected abstract int minDamage();
	protected abstract int maxDamage();
	//where a shell aimed at a cell lands
	protected abstract int landing( int target );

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
				if (BulletItem.count(Dungeon.hero()) < bulletsNeeded()) {
					GLog.w(Messages.get(Artillery.this, "no_bullet"));
					return;
				}
				GameScene.selectCell(shooter);
			}
		});
		return true;
	}

	public int cell = -1;

	//fires at a cell: split from the cell selector so tests can call it
	public void fire( int target ) {
		if (target == pos) return;
		cell = landing(target);
		sprite.zap(target);
		summoner().sprite.zap(pos);
		CellEmitter.get(pos).burst(SmokeParticle.FACTORY, 4);
		CellEmitter.center(pos).burst(BlastParticle.FACTORY, 4);
		Sample.INSTANCE.play(Assets.Sounds.HIT_CRUSH, 0.7f, 0.3f);
		Sample.INSTANCE.play(Assets.Sounds.HIT_CRUSH, 0.7f, 0.2f);
		BulletItem.spend(summoner(), bulletsUsed());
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
			if (!ch.isAlive()){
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
		summoner().spendAndNext(Actor.TICK*3);
	}

	private final CellSelector.Listener shooter = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer target ) {
			if (target != null) {
				fire(target);
			}
		}

		@Override
		public String prompt() {
			return Messages.get(SpiritBow.class, "prompt");
		}
	};

	private static final String CELL = "cell";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(CELL, cell);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		cell = bundle.contains(CELL) ? bundle.getInt(CELL) : -1;
	}
}
