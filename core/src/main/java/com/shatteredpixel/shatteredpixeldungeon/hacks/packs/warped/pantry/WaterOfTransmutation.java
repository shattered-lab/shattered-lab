/* Warped Pixel Dungeon by GabriWar (GPLv3), from Sprouted Pixel Dungeon by dachhack. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WellWater;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class WaterOfTransmutation extends WellWater {
	@Override
	protected boolean affectHero(Hero hero){ return false; }

	private static class Transmutation extends ScrollOfTransmutation {
		boolean accepts(Item item){ return usableOnItem(item); }
	}

	@Override
	protected Item affectItem(Item item, int pos){
		Item destructo = com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items.ItemHooks.transmute(item); if (destructo != null) return destructo; //Sprouted Mr Destructo (sprouted_items)
		if (item instanceof PotionOfStrength) return new PotionOfMight();
		//Extra tiers have no corresponding generator pool in 4.0.2.
		if (item instanceof MeleeWeapon){
			int tier = ((MeleeWeapon)item).tier;
			if (tier < 1 || tier > Generator.wepTiers.length) return null;
		}
		if (item instanceof MissileWeapon){
			int tier = ((MissileWeapon)item).tier;
			if (tier < 1 || tier > Generator.misTiers.length) return null;
		}
		if (!new Transmutation().accepts(item)) return null;
		return ScrollOfTransmutation.changeItem(item);
	}

	@Override
	public void use(BlobEmitter emitter){
		super.use(emitter);
		emitter.start(Speck.factory(Speck.CHANGE), 0.2f, 0);
	}

	@Override
	public String tileDesc(){ return Messages.get(this, "desc"); }
}
