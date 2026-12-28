/*
 * Shattered Lab, content pack "Warped: wands, rings, artifacts & bombs".
 * RingOfSating: from Warped Pixel Dungeon (GabriWar, GPLv3), which took it from Unleashed Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.arcana;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.WellFed;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

//stretches how long food lasts. Warped hooked its multiplier into Hunger; here the ring's buff gives
//back (or takes away) the difference every turn instead, so Hunger itself stays untouched.
public class RingOfSating extends Ring {

	{
		icon = ItemSpriteSheet.Icons.RING_ENERGY;
		buffClass = Satiety.class;
	}

	//a fixed look, always known: pack rings take no part in the random gem handler
	@Override
	public void reset() {
		super.reset();
		image = ArcanaSheet.RING_SATING;
	}

	@Override
	public boolean isKnown() {
		return true;
	}

	@Override
	public void setKnown() {
	}

	@Override
	public String statsInfo() {
		if (isIdentified()){
			String info = Messages.get(this, "stats",
					Messages.decimalFormat("#.##", 100f * (hungerMultiplier(soloBuffedBonus()) - 1f)));
			if (isEquipped(Dungeon.hero()) && soloBuffedBonus() != combinedBuffedBonus(Dungeon.hero())){
				info += "\n\n" + Messages.get(this, "combined_stats",
						Messages.decimalFormat("#.##", 100f * (hungerMultiplier(combinedBuffedBonus(Dungeon.hero())) - 1f)));
			}
			return info;
		} else {
			return Messages.get(this, "typical_stats", Messages.decimalFormat("#.##", 20f));
		}
	}

	@Override
	public String upgradeStat1(int level){
		if (cursed && cursedKnown) level = Math.min(-1, level-3);
		return Messages.decimalFormat("#.##", 100f * (hungerMultiplier(level+1) - 1f)) + "%";
	}

	private static float hungerMultiplier(int bonus){
		return (float)Math.pow(1.20, bonus);
	}

	@Override
	protected RingBuff buff( ) {
		return new Satiety();
	}

	public class Satiety extends RingBuff {

		@Override
		public boolean act() {
			Hunger hunger = target.buff(Hunger.class);
			if (hunger != null && target.isAlive() && !hunger.isStarving()
					&& !Dungeon.level.locked && target.buff(WellFed.class) == null){
				//hunger normally grows by 1 a turn; with the ring it grows by 1 / multiplier
				float extra = 1f - 1f / (float)Math.pow(1.20, getBuffedBonus(target, Satiety.class));
				if (extra != 0f) hunger.affectHunger(extra);
			}
			spend(TICK);
			return true;
		}
	}
}
