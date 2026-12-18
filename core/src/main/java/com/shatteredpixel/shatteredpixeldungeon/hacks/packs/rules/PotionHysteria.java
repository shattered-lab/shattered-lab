/*
 * Shattered Lab
 * Mod rule from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), challenge "Potion hysteria" (simplified: no
 * vending machines). Four good potions turn bad for the hero (exotic potions and brews are unaffected):
 * Strength takes 1 strength instead of giving it, but only while strength is above 10;
 * Mind vision blinds for 5 turns; Invisibility wakes and alerts every monster of the level and takes
 * invisibility away; Haste cripples for 8 turns. Compensation: the meat pie gives 8 turns of haste and a
 * chance of +1 strength, at most 1/2/2/1/1 times in the dungeon regions 1 to 5. State: pie counts per region.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfInvisibility;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfMindVision;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class PotionHysteria extends ModRule {

	public static final String ID = "magicling_potion_hysteria";

	public static final float BLIND = 5f, CRIPPLE = 8f, PIE_HASTE = 8f;
	private static final int[] PIE_LIMIT = {1, 2, 2, 1, 1};

	private static final String KEY_PIE = "shd_pie_str";

	//strength gained from meat pies in each region of the dungeon
	public static int[] pies = new int[PIE_LIMIT.length];

	@Override
	public String id(){
		return ID;
	}

	@Override
	public void store(Bundle bundle){
		bundle.put(KEY_PIE, pies);
	}

	@Override
	public void restore(Bundle bundle){
		pies = new int[PIE_LIMIT.length];
		if (bundle.contains(KEY_PIE)){
			int[] saved = bundle.getIntArray(KEY_PIE);
			System.arraycopy(saved, 0, pies, 0, Math.min(saved.length, pies.length));
		}
	}

	//the hero drank a potion: true if the rule made it a bad one (the potion does nothing else)
	public static boolean flip(Potion potion, Hero hero){
		if (!ModRules.on(ID)) return false;
		if (potion.getClass() == PotionOfStrength.class){
			//a weak hero drinks it as usual
			if (hero.STR <= 10) return false;
			potion.identify();
			hero.STR--;
			hero.sprite.showStatus(CharSprite.NEGATIVE, Messages.get(PotionHysteria.class, "str_short"));
			GLog.n(Messages.get(PotionHysteria.class, "str_msg"));
			return true;
		} else if (potion.getClass() == PotionOfMindVision.class){
			potion.identify();
			Buff.prolong(hero, Blindness.class, BLIND);
			GLog.n(Messages.get(PotionHysteria.class, "blind_msg"));
			return true;
		} else if (potion.getClass() == PotionOfInvisibility.class){
			potion.identify();
			Buff.detach(hero, Invisibility.class);
			for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])){
				if (mob.alignment == com.shatteredpixel.shatteredpixeldungeon.actors.Char.Alignment.ENEMY) mob.beckon(hero.pos);
			}
			GLog.n(Messages.get(PotionHysteria.class, "reveal_msg"));
			return true;
		} else if (potion.getClass() == PotionOfHaste.class){
			potion.identify();
			Buff.prolong(hero, Cripple.class, CRIPPLE);
			GLog.n(Messages.get(PotionHysteria.class, "cripple_msg"));
			return true;
		}
		return false;
	}

	//the hero ate a meat pie
	public static void pie(Hero hero){
		if (!ModRules.on(ID)) return;
		Buff.prolong(hero, Haste.class, PIE_HASTE);
		int region = Math.min(Math.max(Statistics.deepestFloor, 0) / 5, PIE_LIMIT.length - 1);
		if (pies[region] >= PIE_LIMIT[region]){
			GLog.w(Messages.get(PotionHysteria.class, "pie_limit"));
		} else if (Random.Float() < 0.75f - hero.STR / 50f){
			pies[region]++;
			hero.STR++;
			hero.sprite.showStatus(CharSprite.POSITIVE, Messages.get(PotionHysteria.class, "str_short_up"));
			GLog.p(Messages.get(PotionHysteria.class, "pie_str"));
		}
	}
}
