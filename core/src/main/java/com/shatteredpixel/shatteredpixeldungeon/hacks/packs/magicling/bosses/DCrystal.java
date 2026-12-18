// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.watabou.utils.Random;
import static com.shatteredpixel.shatteredpixeldungeon.Challenges.STRONGER_BOSSES;

public class DCrystal extends Mob {
	{
		spriteClass = DCrystalSprites.class;

		HP = HT = Dungeon.isChallenged(STRONGER_BOSSES) ? 120 : 40;

		properties.add(Property.MINIBOSS);
		properties.add(Property.INORGANIC);
		properties.add(Property.ELECTRIC);
		properties.add(Property.IMMOVABLE);

		state = PASSIVE;
	}

	@Override
	protected boolean act() {
		if (!(Dungeon.level instanceof ColdChestBossLevel))
			return super.act();
		ColdChestBossLevel.State level = ((ColdChestBossLevel) Dungeon.level).pro();
		if (level == ColdChestBossLevel.State.VSBOSS_START || level == ColdChestBossLevel.State.VSYOU_START
		    || level == ColdChestBossLevel.State.VSLINK_START) {
			onZapComplete();
			spend(2f);
		}
		return super.act();
	}

	public void onZapComplete() {
		for (Mob boss : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (boss instanceof DiamondKnight && Dungeon.level.distance(pos, boss.pos) <= 5) {
				if (Dungeon.isChallenged(STRONGER_BOSSES)) {
					Buff.affect(boss, Barrier.class).setShield(Random.Int(5, 12));
				}

				if (boss.HP < boss.HT / 2) {
					if (sprite.visible || boss.sprite.visible) {
						sprite.parent.add(new Beam.HealthRay(sprite.center(), boss.sprite.center()));
					}

					boss.HP = Math.min(boss.HP + 3, boss.HT / 2);
					if (boss.sprite.visible)
						boss.sprite.emitter().burst(Speck.factory(Speck.HEALING), 1);

				} else if (boss.buff(Adrenaline.class) == null) {
					if (sprite.visible || boss.sprite.visible) {
						sprite.parent.add(new Beam.HealthRay(sprite.center(), boss.sprite.center()));
					}

					Buff.affect(boss, Adrenaline.class, 3f);
				}
			}
		}
	}
}
