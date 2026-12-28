/*
 * Shattered Lab, content pack "Magic Ling: items".
 * RingOfReTenacity: from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), a fork of Shattered Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfElements;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfTenacity;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

//elemental resistance and tenacity in one ring (the fork's RingoOfReTenacity, "Ring of Shelter"), built from
//a hidden ring of each, like RingOfAccEvasion
public class RingOfReTenacity extends Ring {

	{
		icon = ItemSpriteSheet.Icons.RING_ELEMENTS;
		buffClass = ReTenacity.class;
	}

	@Override
	public void reset() {
		super.reset();
		image = MLItemSheet.RING_RETENACITY;
	}

	@Override
	public boolean isKnown() {
		return true;
	}

	@Override
	public void setKnown() {
	}

	private static String ele(int bonus){
		return Messages.decimalFormat("#.##", 100f * (1f - Math.pow(0.825f, bonus)));
	}

	private static String ten(int bonus){
		return Messages.decimalFormat("#.##", 100f * (1f - Math.pow(0.85f, bonus)));
	}

	@Override
	public String statsInfo() {
		if (isIdentified()){
			String info = Messages.get(this, "stats", ele(soloBuffedBonus()), ten(soloBuffedBonus()));
			if (isEquipped(Dungeon.hero()) && soloBuffedBonus() != combinedBuffedBonus(Dungeon.hero())){
				info += "\n\n" + Messages.get(this, "combined_stats",
						ele(combinedBuffedBonus(Dungeon.hero())), ten(combinedBuffedBonus(Dungeon.hero())));
			}
			return info;
		} else {
			return Messages.get(this, "typical_stats", Messages.decimalFormat("#.##", 17.5f),
					Messages.decimalFormat("#.##", 15f));
		}
	}

	@Override
	public String upgradeStat1(int level){
		if (cursed && cursedKnown) level = Math.min(-1, level - 3);
		return ele(level + 1) + "%";
	}

	@Override
	public String upgradeStat2(int level){
		if (cursed && cursedKnown) level = Math.min(-1, level - 3);
		return ten(level + 1) + "%";
	}

	@Override
	protected RingBuff buff() {
		return new ReTenacity();
	}

	private static class HiddenElements extends RingOfElements {
		void stop(){
			if (buff != null){
				buff.detach();
				buff = null;
			}
		}
	}

	private static class HiddenTenacity extends RingOfTenacity {
		void stop(){
			if (buff != null){
				buff.detach();
				buff = null;
			}
		}
	}

	public class ReTenacity extends RingBuff {

		private HiddenElements elements;
		private HiddenTenacity tenacity;

		@Override
		public boolean attachTo(Char target) {
			if (super.attachTo(target)){
				elements = new HiddenElements();
				tenacity = new HiddenTenacity();
				sync();
				elements.activate(target);
				tenacity.activate(target);
				return true;
			}
			return false;
		}

		@Override
		public void detach() {
			if (elements != null){
				elements.stop();
				elements = null;
			}
			if (tenacity != null){
				tenacity.stop();
				tenacity = null;
			}
			super.detach();
		}

		@Override
		public boolean act() {
			sync();
			return super.act();
		}

		private void sync(){
			int lvl = RingOfReTenacity.this.level();
			if (elements != null){
				elements.level(lvl);
				elements.cursed = cursed;
				elements.cursedKnown = cursedKnown;
			}
			if (tenacity != null){
				tenacity.level(lvl);
				tenacity.cursed = cursed;
				tenacity.cursedKnown = cursedKnown;
			}
		}
	}
}
