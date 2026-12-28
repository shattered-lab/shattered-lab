/*
 * Shattered Lab, content pack "Magic Ling: items".
 * RingOfAccEvasion: from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), a fork of Shattered Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfAccuracy;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEvasion;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

//accuracy and evasion in one ring. Like the fork it keeps a hidden ring of each inside, so the game's own
//accuracy and evasion code sees them
public class RingOfAccEvasion extends Ring {

	{
		icon = ItemSpriteSheet.Icons.RING_ACCURACY;
		buffClass = AccEvasion.class;
	}

	//a fixed look, always known: pack rings take no part in the random gem handler
	@Override
	public void reset() {
		super.reset();
		image = MLItemSheet.RING_ACC_EVASION;
	}

	@Override
	public boolean isKnown() {
		return true;
	}

	@Override
	public void setKnown() {
	}

	private static String acc(int bonus){
		return Messages.decimalFormat("#.##", 100f * (Math.pow(1.3f, bonus) - 1f));
	}

	private static String eva(int bonus){
		return Messages.decimalFormat("#.##", 100f * (Math.pow(1.125f, bonus) - 1f));
	}

	@Override
	public String statsInfo() {
		if (isIdentified()){
			String info = Messages.get(this, "stats", acc(soloBuffedBonus()), eva(soloBuffedBonus()));
			if (isEquipped(Dungeon.hero()) && soloBuffedBonus() != combinedBuffedBonus(Dungeon.hero())){
				info += "\n\n" + Messages.get(this, "combined_stats",
						acc(combinedBuffedBonus(Dungeon.hero())), eva(combinedBuffedBonus(Dungeon.hero())));
			}
			return info;
		} else {
			return Messages.get(this, "typical_stats", Messages.decimalFormat("#.##", 30f),
					Messages.decimalFormat("#.##", 12.5f));
		}
	}

	@Override
	public String upgradeStat1(int level){
		if (cursed && cursedKnown) level = Math.min(-1, level - 3);
		return acc(level + 1) + "%";
	}

	@Override
	public String upgradeStat2(int level){
		if (cursed && cursedKnown) level = Math.min(-1, level - 3);
		return eva(level + 1) + "%";
	}

	@Override
	protected RingBuff buff() {
		return new AccEvasion();
	}

	private static class HiddenAccuracy extends RingOfAccuracy {
		void stop(){
			if (buff != null){
				buff.detach();
				buff = null;
			}
		}
	}

	private static class HiddenEvasion extends RingOfEvasion {
		void stop(){
			if (buff != null){
				buff.detach();
				buff = null;
			}
		}
	}

	public class AccEvasion extends RingBuff {

		private HiddenAccuracy accuracy;
		private HiddenEvasion evasion;

		@Override
		public boolean attachTo(Char target) {
			if (super.attachTo(target)){
				accuracy = new HiddenAccuracy();
				evasion = new HiddenEvasion();
				sync();
				accuracy.activate(target);
				evasion.activate(target);
				return true;
			}
			return false;
		}

		@Override
		public void detach() {
			if (accuracy != null){
				accuracy.stop();
				accuracy = null;
			}
			if (evasion != null){
				evasion.stop();
				evasion = null;
			}
			super.detach();
		}

		@Override
		public boolean act() {
			sync();
			return super.act();
		}

		//the hidden rings copy the real ring's level and curse. Its raw level, not soloBonus(): the hidden
		//rings add their own +1
		private void sync(){
			int lvl = RingOfAccEvasion.this.level();
			if (accuracy != null){
				accuracy.level(lvl);
				accuracy.cursed = cursed;
				accuracy.cursedKnown = cursedKnown;
			}
			if (evasion != null){
				evasion.level(lvl);
				evasion.cursed = cursed;
				evasion.cursedKnown = cursedKnown;
			}
		}
	}
}
