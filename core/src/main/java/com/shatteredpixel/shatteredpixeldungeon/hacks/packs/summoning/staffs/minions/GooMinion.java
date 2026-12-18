/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (actors/mobs/minions/GooMinion.java, sprites/GooMinionSprite.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.GooWarn;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Viscosity;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GooSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.Camera;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

//tier 5 melee minion: a little goo. Sometimes it pumps up for a few turns, then blasts everything within
//2 steps. Damage reaches it slowly (deferred), it heals in water and dodges better when hurt
public class GooMinion extends Minion {

	{
		spriteClass = Sprite.class;

		properties.add(Property.DEMONIC);
		properties.add(Property.ACIDIC);
	}

	//per rank: turns of pumping up, and the blast's damage
	public static final int[] PUMP_TURNS = {2, 4, 6};
	public static final int[] BLAST_MIN = {35, 60, 90};
	public static final int[] BLAST_MAX = {75, 120, 150};

	private int pumpedUp = 0;
	private boolean pumping = false;

	private int r(){
		return Math.max(0, Math.min(2, lvl()));
	}

	@Override
	public int attackSkill(Char target){
		int attack = super.attackSkill(target);
		if (pumpedUp > 0) attack *= 2;
		return attack;
	}

	@Override
	public int defenseSkill(Char enemy){
		return (int) (super.defenseSkill(enemy) * ((HP * 2 <= HT) ? 1.5f : 1f));
	}

	@Override
	protected boolean act(){
		if (Dungeon.level.water[pos] && HP < HT){
			if (sprite != null) sprite.emitter().burst(Speck.factory(Speck.HEALING), 1);
			HP++;
			if (HP * 2 > HT && sprite instanceof Sprite) ((Sprite) sprite).spray(false);
		}
		if (pumpedUp < 0){
			pumping = false;
			pumpedUp = 0;
		}
		return super.act();
	}

	@Override
	protected boolean canAttack(Char enemy){
		return pumpedUp > 0 ? Dungeon.level.distance(pos, enemy.pos) <= 2 : super.canAttack(enemy);
	}

	@Override
	public int attackProc(Char enemy, int damage){
		damage = super.attackProc(enemy, damage);
		if (enemy.isAlive() && Random.Int(3) == 0){
			Buff.affect(enemy, Ooze.class).set(Ooze.DURATION);
			if (enemy.sprite != null) enemy.sprite.burst(0x000000, 5);
		}
		return damage;
	}

	@Override
	protected boolean doAttack(Char enemy){
		if (pumping){
			pumpedUp--;
			if (pumpedUp == 0){
				pumping = false;
				if (sprite instanceof Sprite && sprite.visible){
					((Sprite) sprite).pumpAttack();
					return false;
				}
				blast();
				spend(attackDelay());
				return true;
			}
			spend(attackDelay());
			return true;
		}

		if (Random.Int(3) <= 1) return super.doAttack(enemy);

		pumpedUp = PUMP_TURNS[r()];
		pumping = true;
		if (sprite instanceof Sprite) ((Sprite) sprite).pumpUp();
		spend(attackDelay());
		PathFinder.buildDistanceMap(pos, BArray.not(Dungeon.level.solid, null), 2);
		for (int i = 0; i < PathFinder.distance.length; i++){
			if (PathFinder.distance[i] < Integer.MAX_VALUE){
				GameScene.add(Blob.seed(i, pumpedUp + 1, GooWarn.class));
			}
		}
		return true;
	}

	//the end of the pump-up animation
	public void onPumpAttack(){
		blast();
		spend(attackDelay());
		next();
	}

	private void blast(){
		pumpedUp = 0;
		PathFinder.buildDistanceMap(pos, BArray.not(Dungeon.level.solid, null), 2);
		for (int i = 0; i < PathFinder.distance.length; i++){
			if (PathFinder.distance[i] < Integer.MAX_VALUE){
				CellEmitter.get(i).burst(ElmoParticle.FACTORY, 10);
				Char ch = Actor.findChar(i);
				if (ch != null && ch.alignment == Alignment.ENEMY && ch.isAlive()){
					ch.damage(Random.NormalIntRange(BLAST_MIN[r()], BLAST_MAX[r()]), this);
				}
			}
		}
		if (Dungeon.level.heroFOV[pos]){
			Sample.INSTANCE.play(Assets.Sounds.BURNING);
			Camera.main.shake(2f, 0.4f);
		}
	}

	@Override
	public boolean attack(Char enemy, float dmgMulti, float dmgBonus, float accMulti){
		if (pumping && pumpedUp != 0) return false;
		boolean result = super.attack(enemy, dmgMulti, dmgBonus, accMulti);
		pumpedUp = 0;
		return result;
	}

	@Override
	protected boolean getCloser(int target){
		//the enemy got away while it pumped up: the blast is lost
		if (pumping){
			pumping = false;
			pumpedUp = 0;
			if (sprite != null) sprite.idle();
		}
		return super.getCloser(target);
	}

	//half of each blow hurts at once and half reaches it later, a little every turn, as deferred damage;
	//while it pumps up, a blow hurts three times as much, all of it deferred. (The fork meant this, but its
	//GooMinion.damage clamped the part at once to 0, so its goo only ever took the deferred half.)
	@Override
	public void damage(int dmg, Object src){
		boolean bleeding = HP * 2 <= HT;
		if (!(src instanceof Viscosity.DeferedDamage) && dmg > 0){
			float part = 0.5f;
			if (pumping){
				dmg *= 3;
				part = 1f;
			}
			int deferred = (int) (dmg * part);
			if (deferred > 0) Buff.affect(this, Viscosity.DeferedDamage.class).extend(deferred);
			dmg -= deferred;
		}
		super.damage(dmg, src);
		if (isAlive() && HP * 2 <= HT && !bleeding){
			if (sprite != null) sprite.showStatus(CharSprite.NEGATIVE, Messages.get(this, "enraged"));
			if (sprite instanceof Sprite) ((Sprite) sprite).spray(true);
			yell(Messages.get(this, "gluuurp"));
		}
	}

	private static final String PUMPEDUP = "pumped_up";
	private static final String PUMPING  = "pumping";

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(PUMPEDUP, pumpedUp);
		bundle.put(PUMPING, pumping);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		pumpedUp = bundle.getInt(PUMPEDUP);
		pumping = bundle.getBoolean(PUMPING);
	}

	//the fork's GooMinionSprite: the game's goo, brighter, with its own pump-up and blast
	public static class Sprite extends MobSprite {

		private Animation pump;
		private Animation pumpAttack;

		private Emitter spray;

		public Sprite(){
			super();

			texture(Assets.Sprites.GOO);

			TextureFilm frames = new TextureFilm(texture, 20, 14);

			idle = new Animation(10, true);
			idle.frames(frames, 2, 1, 0, 0, 1);

			run = new Animation(15, true);
			run.frames(frames, 3, 2, 1, 2);

			pump = new Animation(20, true);
			pump.frames(frames, 4, 3, 2, 1, 0);

			pumpAttack = new Animation(20, false);
			pumpAttack.frames(frames, 4, 3, 2, 1, 0, 7);

			attack = new Animation(10, false);
			attack.frames(frames, 8, 9, 10);

			die = new Animation(10, false);
			die.frames(frames, 5, 6, 7);

			play(idle);

			spray = centerEmitter();
			spray.autoKill = false;
			spray.pour(GooSprite.GooParticle.FACTORY, 0.04f);
			spray.on = false;

			brightness(1.25f);
		}

		@Override
		public void link(Char ch){
			super.link(ch);
			if (ch.HP * 2 <= ch.HT) spray(true);
		}

		public void pumpUp(){
			play(pump);
		}

		public void pumpAttack(){
			play(pumpAttack);
		}

		public void spray(boolean on){
			spray.on = on;
		}

		@Override
		public int blood(){
			return 0xFF000000;
		}

		@Override
		public void update(){
			super.update();
			spray.pos(center());
			spray.visible = visible;
		}

		@Override
		public void onComplete(Animation anim){
			super.onComplete(anim);
			if (anim == pumpAttack){
				idle();
				if (ch instanceof GooMinion) ((GooMinion) ch).onPumpAttack();
			} else if (anim == die){
				spray.killAndErase();
			}
		}
	}
}
