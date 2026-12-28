/*
 * Shattered Lab, content pack "Experienced: fishing & smithing".
 * StarlightSmasher: from Experienced Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel
 * Dungeon. A slow, accurate crystal hammer that stuns both sides; a hit charges it with starlight, and a
 * charged hammer can be thrown to strike a 3x3 area from above. Its Duelist ability is a celestial flashbang.
 * Numbers differ from the fork: its damage there (x8.5 to x8 of a tier 3 weapon) is tuned for that fork's
 * much tougher monsters, here it is x3 to x2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.fishing;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

public class StarlightSmasher extends BlacksmithWeapon {

	{
		image = FishingSheet.STARLIGHT_SMASHER;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 0.5f;
		usesTargeting = true;

		ACC = 1.30f; //30% boost to accuracy
		DLY = 2f;
	}

	public boolean starlight_power = false;

	@Override
	public int min(int lvl) {
		return super.min(lvl)*3;
	}

	@Override
	public int max(int lvl) {
		return super.max(lvl)*2;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		attacker.sprite.centerEmitter().start( Speck.factory( Speck.STAR ), 0.05f, 10 );
		Buff.affect(attacker, Paralysis.class, Random.Int(1, 4)
				* (Math.round((1f/(1f + (speedMultiplier(attacker) - 1f) * 0.75f))*100))/100f);
		Buff.affect(defender, Paralysis.class, Random.Int(2, 4));
		if (!starlight_power){
			starlight_power = true;
			QuickSlotButton.refresh();
			defender.sprite.emitter().burst( MagicMissile.MagicParticle.FACTORY, 15);
			attacker.sprite.showStatus(0x66B3FF, Messages.get(this, "charging"));
		}
		return super.proc(attacker, defender, damage);
	}

	@Override
	public String defaultAction() {
		if (starlight_power)
			return AC_THROW;
		return super.defaultAction();
	}

	@Override
	public float castDelay(Char user, int dst ){
		if (starlight_power)
			return TIME_TO_THROW*3.5f;
		return super.castDelay(user, dst);
	}

	//a charged hammer is thrown as a shooting star: the target and the 8 cells around it are struck
	@Override
	public void cast(Hero user, int dst) {
		final int cell = throwPos( user, dst );
		user.sprite.zap( cell );
		user.busy();

		throwSound();

		final Char enemy = Actor.findChar( cell );
		QuickSlotButton.target(enemy);

		if (!Dungeon.level.insideMap(cell)) return;

		final float delay = castDelay(user, dst);
		final Item item = this;

		if (enemy != null && starlight_power && new Ballistica( user.pos, enemy.pos, Ballistica.PROJECTILE ).collisionPos == enemy.pos) {
			final int[] struck = {0};
			for (int i : PathFinder.NEIGHBOURS9){
				mark(enemy.pos + i, 0x66B3FF);
			}
			Sample.INSTANCE.play( Assets.Sounds.EVOKE, 1f, 0.8f );
			((MissileSprite) user.sprite.parent.recycle(MissileSprite.class)).
					reset(user.sprite, enemy.sprite, item, new Callback() {
						@Override
						public void call() {
							curUser = user;
							for (int k = 0; k < PathFinder.NEIGHBOURS9.length; k++){
								final int c = enemy.pos + PathFinder.NEIGHBOURS9[k];
								if (c < 0 || c >= Dungeon.level.length()) {
									struck[0]++;
									continue;
								}
								mark(c, 0xBAFFFF);
								MagicMissile missile = ((MagicMissile)enemy.sprite.parent.recycle( MagicMissile.class ));
								PointF baseBeginning = DungeonTilemap.raisedTileCenterToWorld( c );
								baseBeginning.offset(0f, -DungeonTilemap.SIZE*20f);
								//the bolts come slanting from the sides
								float offX = 0f, offY = 0f;
								switch (k){
									case 0: case 3: case 6: offX = -1f; break;
									case 2: case 5: case 8: offX = +1f; break;
								}
								switch (k){
									case 0: case 1: case 2: offY = -1f; break;
									case 6: case 7: case 8: offY = +1f; break;
								}
								baseBeginning.offset(DungeonTilemap.SIZE*offX, DungeonTilemap.SIZE*offY);
								missile.reset(MagicMissile.FROST_CONE, baseBeginning, DungeonTilemap.raisedTileCenterToWorld( c ), () -> {
									Sample.INSTANCE.play( Assets.Sounds.HIT_MAGIC, 1, Random.Float(0.87f, 1.15f) );
									Char target = Actor.findChar(c);
									struck[0]++;
									if (target != null && target.isAlive() && target.alignment != curUser.alignment){
										target.sprite.burst(0xBAFFFF, 25);

										int dmg = Math.round(damageRoll(curUser)*0.85f);

										if (dmg > 0){
											target.damage(dmg, new WandOfMagicMissile());
											Buff.affect(target, Blindness.class, delay+2f);
										}
									}
									if (struck[0] >= PathFinder.NEIGHBOURS9.length){
										finishThrow(user, cell, delay);
									}
								});

								missile.setSpeed(500f);
							}
							Invisibility.dispel();
							((MissileSprite) user.sprite.parent.recycle(MissileSprite.class)).
									reset(cell, user.pos, item, NOOP);
						}
					});
		} else {
			((MissileSprite) user.sprite.parent.recycle(MissileSprite.class)).
					reset(user.sprite, cell, item, new Callback() {
						@Override
						public void call() {
							curUser = user;
							user.spendAndNext(delay);
							Sample.INSTANCE.play(Assets.Sounds.MISS);
							((MissileSprite) user.sprite.parent.recycle(MissileSprite.class)).
									reset(cell, user.pos, item, NOOP);
						}
					});
		}
	}

	//all nine bolts landed: the hammer is spent and the hero is free again
	private void finishThrow(Hero user, int cell, float delay){
		if (user.buff(Talent.LethalMomentumTracker.class) != null){
			user.buff(Talent.LethalMomentumTracker.class).detach();
			user.next();
		} else {
			user.spendAndNext(delay);
		}
		starlight_power = false;
		QuickSlotButton.refresh();
		flash(cell, 1.5f);
	}

	//a ring of frost rays from a cell
	private static void flash(int cell, float radius){
		if (Dungeon.hero() == null || Dungeon.hero().sprite == null || Dungeon.hero().sprite.parent == null) return;
		Ballistica aim;
		if (cell % Dungeon.level.width() > 10){
			aim = new Ballistica(cell, cell - 1, Ballistica.WONT_STOP);
		} else {
			aim = new Ballistica(cell, cell + 1, Ballistica.WONT_STOP);
		}
		ConeAOE aoe = new ConeAOE(aim, radius, 360, Ballistica.PROJECTILE);
		for (Ballistica ray : aoe.rays) {
			((MagicMissile) Dungeon.hero().sprite.parent.recycle(MagicMissile.class)).reset(
					MagicMissile.FROST,
					DungeonTilemap.tileCenterToWorld(cell),
					DungeonTilemap.tileCenterToWorld(ray.path.get(ray.dist)),
					null
			);
		}
	}

	@Override
	public String targetingPrompt() {
		return prompt();
	}

	//a lunge of light at a cell in sight: blinds and cripples everything around it, and hurts if charged
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		if (target == null){
			return;
		}

		final int dest = new Ballistica(hero.pos, target, Ballistica.PROJECTILE).collisionPos;
		final Hero user = hero;

		PathFinder.buildDistanceMap( dest, BArray.not( Dungeon.level.solid, null ), 3 );

		hero.sprite.zap(dest);
		hero.busy();
		for (int i = 0; i < PathFinder.distance.length; i++) {
			if (PathFinder.distance[i] < Integer.MAX_VALUE) {
				mark(i, 0xBAFFFF);
			}
		}
		Sample.INSTANCE.play(Assets.Sounds.MISS);
		((MissileSprite) hero.sprite.parent.recycle(MissileSprite.class)).
				reset(hero.sprite, dest, this, new Callback() {
					@Override
					public void call() {
						boolean charged = starlight_power;
						if (Dungeon.hero().fieldOfView != null && Dungeon.hero().fieldOfView[dest]){
							GameScene.flash(0x80FFFFFF);
						}
						beforeAbilityUsed(user, null);
						Sample.INSTANCE.play( Assets.Sounds.BLAST );
						Invisibility.dispel();
						for (int i = 0; i < PathFinder.distance.length; i++) {
							if (PathFinder.distance[i] < Integer.MAX_VALUE) {
								Char targetCh = Actor.findChar(i);
								if (targetCh != null && targetCh.alignment != user.alignment){
									int power = 16 - 4*Dungeon.level.distance(targetCh.pos, dest);
									if (power > 0) {
										Buff.prolong(targetCh, Blindness.class, power);
										Buff.prolong(targetCh, Cripple.class, power);
										if (charged){
											targetCh.sprite.burst(0xBAFFFF, 15);

											int dmg = Math.round(damageRoll(user)*0.25f);

											if (dmg > 0){
												targetCh.damage(dmg, new WandOfMagicMissile());
											}
										}
									}
								}
							}
						}
						flash(dest, 4f);
						user.spendAndNext(user.attackDelay());
						starlight_power = false;
						afterAbilityUsed(user);
						((MissileSprite) user.sprite.parent.recycle(MissileSprite.class)).
								reset(dest, user.pos, StarlightSmasher.this, NOOP);
					}
				});
	}

	@Override
	public Emitter emitter() {
		if (!starlight_power) return super.emitter();
		Emitter emitter = new Emitter();
		emitter.pos(0f, 0f);
		emitter.fillTarget = true;
		emitter.pour(MagicMissile.MagicParticle.FACTORY, 0.035f);
		return emitter;
	}

	private static final String STARLIGHT_BOOL = "starlight";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(STARLIGHT_BOOL, starlight_power);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		starlight_power = bundle.getBoolean(STARLIGHT_BOOL);
	}
}
