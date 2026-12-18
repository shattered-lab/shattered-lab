// From Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged and Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.labs;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.watabou.utils.Random;

public class Medic extends Mob {

	{
		spriteClass = MedicSprite.class;

		HP = HT = 80;
		defenseSkill = 15;
		viewDistance = Light.DISTANCE;

		EXP = 27;
		maxLvl = 30;

		loot = new PotionOfHealing();
		lootChance = 0.2f; //see createloot
	}

	@Override
	public float attackDelay() {
		return super.attackDelay()*0.5f;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 10, 20 );
	}

	@Override
	public int attackProc(Char enemy, int damage) {
		if (this.alignment != Alignment.ALLY) {
			for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
				if (mob.alignment == Alignment.ENEMY && Dungeon.level.distance(this.pos, mob.pos) <= 6) {
					int healAmt = 2*(7-Dungeon.level.distance(pos, mob.pos)); //different per each distance
					healAmt = Math.min(healAmt, mob.HT-mob.HP);
					if (healAmt > 0 && mob.isAlive()){
						mob.HP += healAmt;
						mob.sprite.emitter().start(Speck.factory(Speck.HEALING), 0.4f, 1);
						mob.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(healAmt), FloatingText.HEALING);
					}
				}
			} //heals nearby enemies and herself per every attack
		}

		return damage;
	}

	@Override
	public void rollToDropLoot() {
		lootChance *= ((6f - RearrangedLabs.drops().potions) / 6f);
		super.rollToDropLoot();
	}

	@Override
	public Item createLoot(){
		if (Dungeon.level instanceof LabsBossLevel) {
			return null;
		} else {
			RearrangedLabs.drops().potions++;
			return super.createLoot();
		}
	}

	@Override
	public int attackSkill( Char target ) {
		return 40;
	}

	@Override
	public int drRoll() {
		return Random.NormalIntRange(0, 15);
	}

}
