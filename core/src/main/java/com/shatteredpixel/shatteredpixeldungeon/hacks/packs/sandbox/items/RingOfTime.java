/*
 * Shattered Lab, content pack "Sandbox: ring of time".
 * RingOfTime: from Sandbox Pixel Dungeon by AlphaDraxonis (GPLv3), concept by Arachnentoma, based on
 * Shattered Pixel Dungeon by Evan Debenham. Faster walking and faster attacks at once, each at 40% of the
 * power of a ring of haste and a ring of furor, with the fork's numbers (haste base 0.175, furor 0.09051).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sandbox.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class RingOfTime extends Ring {

	//Sandbox's RingOfHaste.POWER_BASE and RingOfFuror.POWER_BASE, at 40%
	public static final double SPEED_BASE = 1 + 0.175 * 0.4;
	public static final double ATTACK_BASE = 1 + 0.09051 * 0.4;

	{
		//the fork's own buff icon (RING_TIME) is not on our icon sheet: the haste icon stands in
		icon = ItemSpriteSheet.Icons.RING_HASTE;
		buffClass = HasteAndFuror.class;
	}

	//a fixed look, always known: pack rings take no part in the random gem handler
	@Override
	public void reset() {
		super.reset();
		image = SandboxSheet.RING_TIME;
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
					Messages.decimalFormat("#.##", 100f * (Math.pow(SPEED_BASE, soloBuffedBonus()) - 1f)),
					Messages.decimalFormat("#.##", 100f * (Math.pow(ATTACK_BASE, soloBuffedBonus()) - 1f)));
			if (isEquipped(Dungeon.hero()) && soloBuffedBonus() != combinedBuffedBonus(Dungeon.hero())){
				info += "\n\n" + Messages.get(this, "combined_stats",
						Messages.decimalFormat("#.##", 100f * (Math.pow(SPEED_BASE, combinedBuffedBonus(Dungeon.hero())) - 1f)),
						Messages.decimalFormat("#.##", 100f * (Math.pow(ATTACK_BASE, combinedBuffedBonus(Dungeon.hero())) - 1f)));
			}
			return info;
		} else {
			//the fork shows 100 * (1 + base), a slip for 100 * base: the typical +1 ring is 7% and 3.62%
			return Messages.get(this, "typical_stats",
					Messages.decimalFormat("#.##", 100f * (SPEED_BASE - 1)),
					Messages.decimalFormat("#.##", 100f * (ATTACK_BASE - 1)));
		}
	}

	@Override
	public String upgradeStat1(int level){
		if (cursed && cursedKnown) level = Math.min(-1, level-3);
		return Messages.decimalFormat("#.##", 100f * (Math.pow(SPEED_BASE, level+1) - 1f)) + "%";
	}

	@Override
	public String upgradeStat2(int level){
		if (cursed && cursedKnown) level = Math.min(-1, level-3);
		return Messages.decimalFormat("#.##", 100f * (Math.pow(ATTACK_BASE, level+1) - 1f)) + "%";
	}

	@Override
	protected RingBuff buff( ) {
		return new HasteAndFuror();
	}

	//1 with no ring of time: the hooks in RingOfHaste and RingOfFuror change nothing then
	public static float speedMultiplier( Char target ){
		return (float)Math.pow(SPEED_BASE, getBuffedBonus(target, HasteAndFuror.class));
	}

	public static float attackSpeedMultiplier( Char target ){
		return (float)Math.pow(ATTACK_BASE, getBuffedBonus(target, HasteAndFuror.class));
	}

	public class HasteAndFuror extends RingBuff {
	}
}
