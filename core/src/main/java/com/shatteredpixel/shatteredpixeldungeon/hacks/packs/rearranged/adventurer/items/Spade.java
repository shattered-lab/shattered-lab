/*
 * Shattered Lab, content pack "Re-ARranged: Adventurer".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * Spade: the shovel made into a tier-5 weapon, fast (0.8 turns a swing), and digs as the shovel does.
 * In the fork the old amulet of the temple branch turns the shovel into it; Shattered Lab has no temple
 * branch, so the spade is found only in the library (see the pack's report).
 *
 * Once the blacksmith's quest is done, an Adventurer can join an identified spade with the pickaxe into a
 * mining tool. The fork offers this as the pickaxe's INFUSE action; here the spade offers it, so the
 * game's pickaxe stays untouched. The new tool keeps the spade's upgrades, enchantment and curse.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.items;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.UpgradeLimit;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.AdventurerSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Pickaxe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public class Spade extends Shovel {

	public static final String AC_INFUSE = "INFUSE";

	{
		defaultAction = AC_DIG;

		image = AdventurerSheet.SPADE;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1.1f;

		tier = 5;
		DLY = 0.8f; //1.25x speed

		unique = true;
		bones = false;
	}

	@Override
	public int max(int lvl) {
		return  5*(tier+1) +
				lvl*(tier+1);
	}

	//heavy blow as the war hammer's
	@Override
	protected int abilityBoost(int lvl){
		return 6 + Math.round(1.5f*lvl);
	}

	//can this spade be joined with the hero's pickaxe?
	public boolean canInfuse(Hero hero){
		return !(this instanceof MinersTool)
				&& hero.heroClass == HeroClass.ADVENTURER
				&& isIdentified()
				&& Blacksmith.Quest.completed()
				&& hero.belongings.getItem(Pickaxe.class) != null;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (canInfuse(hero)) {
			actions.add(AC_INFUSE);
		}
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (action.equals(AC_INFUSE) && canInfuse(hero)) {
			infuse(hero);
		}
	}

	//the pickaxe and this spade become a mining tool
	public MinersTool infuse(Hero hero){
		Pickaxe pickaxe = hero.belongings.getItem(Pickaxe.class);
		MinersTool result = changeWeapon(this);

		if (isEquipped(hero)){
			cursed = false; //to allow it to be unequipped
			doUnequip(hero, false);
			result.doEquip(hero);
		} else {
			detach(hero.belongings.backpack);
			if (!result.collect()){
				Dungeon.level.drop(result, hero.pos).sprite.drop();
			}
		}

		Sample.INSTANCE.play( Assets.Sounds.EVOKE );
		hero.sprite.operate( hero.pos );
		CellEmitter.center( hero.pos ).burst( Speck.factory( Speck.STAR ), 10 );
		GLog.p( Messages.get(Spade.class, "infuse") );
		if (pickaxe != null) {
			if (pickaxe.isEquipped(hero)) pickaxe.doUnequip(hero, false);
			else pickaxe.detach(hero.belongings.backpack);
		}
		updateQuickslot();
		return result;
	}

	private static MinersTool changeWeapon( Weapon w ) {
		MinersTool n = new MinersTool();

		int level = UpgradeLimit.transferredLevel(w, n, w.trueLevel());
		if (level > 0) {
			n.upgrade( level );
		} else if (level < 0) {
			n.degrade( -level );
		}

		n.enchantment = w.enchantment;
		n.enchantHardened = w.enchantHardened;
		n.curseInfusionBonus = w.curseInfusionBonus;
		n.masteryPotionBonus = w.masteryPotionBonus;
		n.levelKnown = w.levelKnown;
		n.cursedKnown = w.cursedKnown;
		n.cursed = w.cursed;
		n.augment = w.augment;

		return n;
	}
}
