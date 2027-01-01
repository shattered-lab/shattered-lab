/*
 * Shattered Lab, content pack "Warped: thrown weapons".
 * HolyWater: from Warped Pixel Dungeon (GabriWar, GPLv3).
 * Tier 2, a stack of 30 vials; splashes a blessed pool, heals the thrower a little, and from +6 never runs out.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.missiles;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;

public class HolyWater extends MissileWeapon {

	{
		image = MissileSheet.HOLY_WATER;
		hitSound = Assets.Sounds.HIT_MAGIC;
		hitSoundPitch = 1.2f;

		tier = 2;
		baseUses = 1;
		sticky = false;
	}

	@Override
	public int defaultQuantity() {
		return 30;
	}

	//splash radius: 1, +1 at +3 levels, capped at 3
	private int splashRadius(){
		return Math.min(3, 1 + buffedLvl()/3);
	}

	//pool duration in turns: 3 base, +1 per level, capped at 10
	private int poolTurns(){
		return Math.min(10, 3 + buffedLvl());
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		//the blessing mends the thrower
		int healAmt = Math.min(damage / 5, attacker.HT - attacker.HP);
		if (healAmt > 0 && attacker.isAlive()) {
			attacker.HP += healAmt;
			attacker.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(healAmt), FloatingText.HEALING);
		}
		shatter(defender.pos, attacker, defender, damage);
		return super.proc(attacker, defender, damage);
	}

	//from +6 the vial comes back together after every throw and returns to the pack; below that it is
	//spent whether it hits, misses or lands on bare ground
	private boolean reconstitutes(){
		return buffedLvl() >= 6;
	}

	//the magic quiver's coating: the hit mends the attacker a little and bursts like a thrown vial
	public static void bless(Char attacker, Char defender, int damage){
		int heal = Math.min(damage / 5, attacker.HT - attacker.HP);
		if (heal > 0 && attacker.isAlive()){
			attacker.HP += heal;
			if (attacker.sprite != null) attacker.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
		}
		new HolyWater().shatter(defender.pos, attacker, defender, damage);
	}

	private void returnToPack(){
		if (spawnedForEffect) return;
		parent = null;
		Hero hero = Dungeon.hero();
		if (collect( hero.belongings.backpack )){
			if (hero.sprite != null) hero.sprite.emitter().burst( Speck.factory( Speck.LIGHT ), 3 );
		} else {
			Dungeon.level.drop( this, hero.pos ).sprite.drop();
		}
	}

	@Override
	protected void onThrow(int cell) {
		if (Actor.findChar(cell) != null && Actor.findChar(cell) != curUser){
			super.onThrow(cell);
		} else {
			//no target: the vial still shatters and soaks the ground
			shatter(cell, null, null, 0);
			if (reconstitutes()) returnToPack();
		}
	}

	//a hit: the splash already happened in proc(); the vial is gone, or back in the pack
	@Override
	protected void rangedHit(Char enemy, int cell) {
		if (reconstitutes()){
			returnToPack();
		} else {
			super.rangedHit(enemy, cell);
		}
	}

	//a miss still shatters the vial where it lands
	@Override
	protected void rangedMiss(int cell) {
		shatter(cell, Dungeon.hero(), null, 0);
		if (reconstitutes()) returnToPack();
	}

	private void shatter(int center, Char attacker, Char target, int damage){
		SpatialSound.play(Assets.Sounds.SHATTER, center);
		if (Dungeon.level.heroFOV[center]){
			Splash.at(center, 0xAADDFF, 5);
		}

		PathFinder.buildDistanceMap(center, BArray.not(Dungeon.level.solid, null), splashRadius());
		for (int i = 0; i < PathFinder.distance.length; i++){
			if (PathFinder.distance[i] == Integer.MAX_VALUE) continue;
			GameScene.add(Blob.seed(i, poolTurns(), HolyWaterPool.class));
			if (Dungeon.level.heroFOV[i]){
				CellEmitter.get(i).burst(FlowParticle.FACTORY, 4);
			}
			//the splash carries half of the impact to everything else caught in it
			Char ch = Actor.findChar(i);
			if (ch != null && ch != attacker && ch != target && damage > 0){
				ch.damage(damage / 2, this);
			}
		}
	}

	//no wear at +6, to match reconstitutes(): the stack never thins
	@Override
	public float durabilityPerUse(int level){
		if (level >= 6) return 0;
		return super.durabilityPerUse(level);
	}

	@Override
	public int value() {
		return 6 * quantity;
	}
}
