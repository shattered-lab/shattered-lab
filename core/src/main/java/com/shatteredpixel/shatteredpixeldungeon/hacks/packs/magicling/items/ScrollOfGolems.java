/*
 * Shattered Lab, content pack "Magic Ling: items".
 * ScrollOfGolems: from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), a fork of Shattered Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BloodParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.InventoryScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//a stand-alone scroll (the fork's was an exotic scroll): always known, fixed look. Turns a melee weapon or an
//unworn armor from the pack into an allied statue wearing it, with the reader's current health. A cursed
//piece is cleansed, but the statue is born at half health.
public class ScrollOfGolems extends InventoryScroll {

	{
		image = MLItemSheet.SCROLL_GOLEMS;
		talentChance = 0;
	}

	@Override
	public void reset() {
		super.reset();
		image = MLItemSheet.SCROLL_GOLEMS;
	}

	@Override
	public boolean isKnown() {
		return true;
	}

	@Override
	protected boolean usableOnItem(Item item) {
		return (item instanceof MeleeWeapon || item instanceof Armor) && !item.isEquipped(curUser);
	}

	@Override
	protected void onItemSelected(Item item) {
		ArrayList<Integer> spots = new ArrayList<>();
		for (int offset : PathFinder.NEIGHBOURS8){
			int p = curUser.pos + offset;
			if (Actor.findChar(p) == null && Dungeon.level.passable[p] && !Dungeon.level.avoid[p]){
				spots.add(p);
			}
		}
		if (spots.isEmpty()){
			//no room: the scroll is not spent
			GLog.w(Messages.get(this, "no_room"));
			if (!curUser.belongings.backpack.contains(this)) collect(curUser.belongings.backpack);
			return;
		}

		Sample.INSTANCE.play(Assets.Sounds.CHALLENGE, 1f, 0.8f);
		boolean cursedItem = item.cursed;
		item.cursed = false;
		item.detach(curUser.belongings.backpack);
		int hp = Math.max(1, curUser.HP);
		Mob statue;
		if (item instanceof MeleeWeapon){
			statue = new GolemStatue((MeleeWeapon) item, hp);
		} else {
			statue = new ArmoredGolem((Armor) item, hp);
		}
		if (cursedItem) statue.HP = Math.max(1, statue.HT / 2);
		statue.pos = Random.element(spots);
		GameScene.add(statue);
		Dungeon.level.occupyCell(statue);
		CellEmitter.get(statue.pos).burst(cursedItem ? BloodParticle.FACTORY : ElmoParticle.FACTORY, 10);
		GLog.p(Messages.get(this, "golem"));
	}

	@Override
	public int value() {
		return 50 * quantity;
	}

	@Override
	public int energyVal() {
		return 8 * quantity;
	}
}
