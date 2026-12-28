/*
 * Shattered Lab, content pack "Magic Ling: items".
 * PotionOfLightStormCloud: from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), a fork of Shattered Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

//a stand-alone potion (the fork's was an exotic potion; its name there had a typo, "LightStrom"). For 20
//turns lightning strikes every enemy in sight. Changes: the fork also struck allies and counted a turn off
//per creature hit, so it could last far longer than 20 turns; here it is one turn per turn
public class PotionOfLightStormCloud extends Potion {

	{
		image = MLItemSheet.POTION_STORM;
	}

	@Override
	public void reset() {
		super.reset();
		image = MLItemSheet.POTION_STORM;
	}

	@Override
	public boolean isKnown() {
		return true;
	}

	@Override
	public void apply(Hero hero) {
		Buff.affect(hero, LightningKing.class).set(LightningKing.DURATION);
	}

	@Override
	public int value() {
		return 60 * quantity;
	}

	@Override
	public int energyVal() {
		return 12 * quantity;
	}

	public static class LightningBolt {}

	public static class LightningKing extends Buff {

		public static final float DURATION = 20f;

		{
			type = buffType.POSITIVE;
			announced = true;
		}

		private float left;

		public void set(float duration){
			left = duration;
		}

		private int damage(){
			return 3 + Party.of(this).lvl / 5 + Dungeon.depth / 5;
		}

		@Override
		public boolean act() {
			ArrayList<Lightning.Arc> arcs = new ArrayList<>();
			for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])){
				if (mob.isAlive() && mob.alignment == Char.Alignment.ENEMY && Dungeon.level.heroFOV[mob.pos]){
					arcs.add(new Lightning.Arc(target.sprite.center(), mob.sprite.center()));
					mob.damage(damage(), new LightningBolt());
				}
			}
			for (int i = 0; i < 3; i++){
				int c = Random.Int(Dungeon.level.length());
				if (Dungeon.level.heroFOV[c] && !Dungeon.level.solid[c]){
					arcs.add(new Lightning.Arc(target.sprite.center(), c));
					CellEmitter.center(c).burst(SparkParticle.FACTORY, 3);
				}
			}
			if (!arcs.isEmpty()) target.sprite.parent.addToFront(new Lightning(arcs, null));
			left -= TICK;
			if (left <= 0) detach();
			else spend(TICK);
			return true;
		}

		@Override
		public int icon() {
			return BuffIndicator.LIGHT;
		}

		@Override
		public float iconFadePercent() {
			return Math.max(0, (DURATION - left) / DURATION);
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString((int) left);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", damage(), dispTurns(left));
		}

		private static final String LEFT = "left";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(LEFT, left);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			left = bundle.getFloat(LEFT);
		}
	}
}
