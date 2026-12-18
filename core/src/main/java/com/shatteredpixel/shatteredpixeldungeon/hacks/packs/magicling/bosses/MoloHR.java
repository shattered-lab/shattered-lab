// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class MoloHR extends Boss {
	private int combo;

	public MoloHR() {
		this.spriteClass = MolotovHuntsmanSprite.BossMolotovHuntsmanSprite.class;

		HP = HT = BossRush.rushFloor() ? 120 : 180;
		state = HUNTING;
		this.defenseSkill = 10;
		flying = true;
		this.EXP = 15;
		this.baseSpeed = Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 1F : 2F;
		this.combo = 0;
		properties.add(Property.BOSS);
		properties.add(Property.FIERY);
	}

	public int attackProc(Char var1, int var2) {
		int var4;
		if (Random.Int(0, 8) > 7) {
			var4 = Random.IntRange(1, 8);
			this.sprite.showStatus(16711680, Messages.get(this, "attack_msg_" + var4));
		}

		int var5 = super.attackProc(var1, var2);
		var4 = var1.pos;
		CellEmitter.center(var4).burst(BlastParticle.FACTORY, 30);

		++this.combo;
		return var5;
	}

	@Override
	public boolean isInvulnerable(Class effect) {
		if (!(Dungeon.level instanceof CaveTwoBossLevel)) {
			return false;
		}
		boolean invulnerable = false;
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (mob instanceof NewDM720) {
				invulnerable = true;
				break;
			}
		}
		return (BossRush.rushFloor() || Dungeon.isChallenged(Challenges.STRONGER_BOSSES)) && invulnerable;
	}

	public int attackSkill(Char var1) { return 56; }

	protected boolean canAttack(Char var1) {
		Ballistica var2 = new Ballistica(this.pos, var1.pos, 7);
		boolean var3;
		var3 = !Dungeon.level.adjacent(this.pos, var1.pos) && var2.collisionPos == var1.pos;

		return var3;
	}

	public int damageRoll() {
		if (BossRush.rushFloor()) return Random.NormalIntRange(15, 50);
		return Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? Random.NormalIntRange(15, 20)
		                                                        : Random.NormalIntRange(30, 40);
	}

	@Override
	public void die(Object cause) {
		if (!(Dungeon.level instanceof CaveTwoBossLevel)) {
			super.die(cause);
			return;
		}
		super.die(cause);
		Badges.validateBossSlain();

		GameScene.bossSlain();
		Dungeon.level.unseal();
		if (cause != Chasm.class) {
			this.sprite.showStatus(16711680, Messages.get(this, "death_msg_" + 1));
		}

		Statistics.bossScores[2] += 4000;
		Dungeon.level.drop((Generator.randomUsingDefaults(Generator.Category.SCROLL)), this.pos);
		Dungeon.level.drop((Generator.randomUsingDefaults(Generator.Category.POTION)), this.pos);
		Dungeon.level.drop((Generator.randomUsingDefaults(Generator.Category.WAND)), this.pos);
	}

	protected boolean getCloser(int var1) {
		boolean var2 = false;
		this.combo = 0;
		if (this.state == this.HUNTING) {
			boolean var3 = var2;
			if (this.enemySeen) {
				if (this.getFurther(var1)) {
					var3 = true;
				}
			}

			return var3;
		} else {
			return super.getCloser(var1);
		}
	}

	public void storeInBundle(Bundle var1) {
		super.storeInBundle(var1);
		var1.put("combo", this.combo);
	}

	@Override
	public void notice() {
		if (!(Dungeon.level instanceof CaveTwoBossLevel)) {
			super.notice();
			return;
		}
		if (!BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss(this);
			yell(Messages.get(this, "notice"));
			for (Char ch : Actor.chars()) {
				if (ch instanceof DriedRose.GhostHero) {
					((DriedRose.GhostHero) ch).sayBoss();
				}
			}
		}
		super.notice();
	}

	{
		immunities.add(ToxicGas.class);
		immunities.add(Terror.class);
	}
}
