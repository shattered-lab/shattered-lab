/*
 * Shattered Lab, content pack "Experienced: Black Mimic".
 * MimicPylon: from Experienced Pixel Dungeon Redone (TrashboxBobylev, GPLv3),
 * based on Shattered Pixel Dungeon (Evan Debenham, GPLv3).
 *
 * A pack-local Pylon for BlackMimicLevel with Experienced's cycle HP table,
 * cycle-scaled shock damage, cycle-gated soft damage cap, fire immunity, and
 * random gas clouds while active on depth > 26.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.mimic;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blizzard;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ConfusionGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Inferno;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Web;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.EndlessCycles;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.PylonSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MimicPylon extends Mob {

	private static final int[] CYCLE_HP = { 50, 450, 3456, 50000, 10000000 };

	{
		spriteClass = PylonSprite.class;

		int cycle = EndlessCycles.cycleNow();
		if (cycle == 0) {
			HP = HT = Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 80 : CYCLE_HP[0];
		} else {
			HP = HT = CYCLE_HP[Math.min(cycle, CYCLE_HP.length - 1)];
		}

		maxLvl = -2;

		properties.add(Property.MINIBOSS);
		properties.add(Property.BOSS_MINION);
		properties.add(Property.INORGANIC);
		properties.add(Property.ELECTRIC);
		properties.add(Property.IMMOVABLE);
		properties.add(Property.STATIC);

		immunities.add(Fire.class);

		state = PASSIVE;
		alignment = Alignment.NEUTRAL;
	}

	private int targetNeighbor = Random.Int(8);

	@Override
	protected boolean act() {
		//char logic
		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()) {
			fieldOfView = new boolean[Dungeon.level.length()];
		}
		Dungeon.level.updateFieldOfView(this, fieldOfView);

		throwItems();

		if (sprite != null) {
			sprite.hideAlert();
			sprite.hideLost();
		}

		//mob logic
		enemy = chooseEnemy();

		enemySeen = enemy != null && enemy.isAlive() && fieldOfView[enemy.pos] && enemy.invisible <= 0;
		//end of char/mob logic

		if (alignment == Alignment.NEUTRAL) {
			spend(TICK);
			return true;
		}

		ArrayList<Integer> shockCells = new ArrayList<>();

		shockCells.add(pos + PathFinder.CIRCLE8[targetNeighbor]);

		if (Random.Float() < 0.5f && Dungeon.depth > 26) {
			List<Class<? extends Blob>> blobs = Arrays.asList(
					ToxicGas.class, ConfusionGas.class, Blizzard.class,
					Inferno.class, Electricity.class, Web.class);
			GameScene.add(Blob.seed(pos, 500, Random.element(blobs)));
		}

		if (Dungeon.isChallenged(Challenges.STRONGER_BOSSES)) {
			shockCells.add(pos + PathFinder.CIRCLE8[(targetNeighbor + 3) % 8]);
			shockCells.add(pos + PathFinder.CIRCLE8[(targetNeighbor + 5) % 8]);
		} else {
			shockCells.add(pos + PathFinder.CIRCLE8[(targetNeighbor + 4) % 8]);
		}

		if (sprite != null) {
			sprite.flash();
		}

		boolean visible = Dungeon.level.heroFOV[pos];
		for (int cell : shockCells) {
			if (Dungeon.level.heroFOV[cell]) {
				visible = true;
			}
		}

		if (visible && sprite != null && sprite.parent != null) {
			for (int cell : shockCells) {
				sprite.parent.add(new Lightning(sprite.center(),
						DungeonTilemap.raisedTileCenterToWorld(cell), null));
				CellEmitter.get(cell).burst(SparkParticle.FACTORY, 3);
			}
			Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
		}

		for (int cell : shockCells) {
			shockChar(Actor.findChar(cell));
		}

		targetNeighbor = (targetNeighbor + 1) % 8;

		spend(TICK);

		return true;
	}

	private void shockChar(Char ch) {
		if (ch != null && !(ch instanceof BlackMimic)) {
			if (ch.sprite != null) ch.sprite.flash();
			int cycle = EndlessCycles.cycleNow();
			ch.damage(Random.NormalIntRange(10, 20) + cycle * 60, new Electricity());

			if (Party.isHero(ch) && !ch.isAlive()) {
				Dungeon.fail(BlackMimic.class);
				GLog.n(Messages.get(Electricity.class, "ondeath"));
			}
		}
	}

	public void activate() {
		alignment = Alignment.ENEMY;
		state = HUNTING; //so allies know to attack it
		if (sprite instanceof PylonSprite) {
			((PylonSprite) sprite).activate();
		}
	}

	@Override
	public CharSprite sprite() {
		PylonSprite p = (PylonSprite) super.sprite();
		if (alignment != Alignment.NEUTRAL) p.activate();
		return p;
	}

	@Override
	public void beckon(int cell) {
		//do nothing
	}

	@Override
	public String description() {
		if (alignment == Alignment.NEUTRAL) {
			return Messages.get(this, "desc_inactive");
		} else {
			return Messages.get(this, "desc_active");
		}
	}

	@Override
	public boolean interact(Char c) {
		return true;
	}

	@Override
	public boolean add(Buff buff) {
		//immune to all buffs/debuffs when inactive
		if (alignment != Alignment.NEUTRAL) {
			return super.add(buff);
		}
		return false;
	}

	@Override
	public boolean isInvulnerable(Class effect) {
		//immune to damage when inactive
		return alignment == Alignment.NEUTRAL || super.isInvulnerable(effect);
	}

	@Override
	public void damage(int dmg, Object src) {
		int cycle = EndlessCycles.cycleNow();
		if (dmg >= 15 + cycle * 60 && cycle < 2) {
			//takes 15/16/17/18/19/20 dmg at 15/17/20/24/29/36 incoming dmg at cycle 0
			dmg = 14 + cycle * 60 + (int) (Math.sqrt(8 * (dmg - 14) + 1) - 1) / 2;
		}

		LockedFloor lock = Dungeon.hero() != null ? Dungeon.hero().buff(LockedFloor.class) : null;
		if (lock != null && (src == null || (!isImmune(src.getClass()) && !isInvulnerable(src.getClass())))) {
			if (Dungeon.isChallenged(Challenges.STRONGER_BOSSES)) LockedFloor.addTimeToAll(dmg / 2f);
			else LockedFloor.addTimeToAll(dmg);
		}
		super.damage(dmg, src);
	}

	@Override
	public void die(Object cause) {
		super.die(cause);
		if (Dungeon.level instanceof BlackMimicLevel) {
			((BlackMimicLevel) Dungeon.level).eliminatePylon();
		}
	}

	private static final String ALIGNMENT = "alignment";
	private static final String TARGET_NEIGHBOUR = "target_neighbour";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(ALIGNMENT, alignment);
		bundle.put(TARGET_NEIGHBOUR, targetNeighbor);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		alignment = bundle.getEnum(ALIGNMENT, Alignment.class);
		super.restoreFromBundle(bundle);
		targetNeighbor = bundle.getInt(TARGET_NEIGHBOUR);
	}
}
