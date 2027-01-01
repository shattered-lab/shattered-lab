/*
 * Shattered Lab, content pack "Warped: weapons II".
 * ObsidianShield: from Warped Pixel Dungeon (GabriWar, GPLv3), where it came from Re-ARranged Pixel Dungeon.
 * Tier 6 shield: extra defence while held, and the Round Shield's guard as its Duelist ability.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee_b;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.effects.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.*;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee.PackWeapon;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Door;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing;
import com.watabou.noosa.Image;
import java.text.DecimalFormat;

public class ObsidianShield extends WeaponB {

	{
		image = MeleeBSheet.OBSIDIAN_SHIELD;
		tier = 6;
	}

	@Override
	public int max(int lvl) {
		return  4*(tier-1) +    //20 base
				lvl*(tier-1);   //+5 per +1
	}

	@Override
	public int defenseFactor(Char owner) {
		return 4 + 2 * buffedLvl(); //4 extra defence, plus 2 per level
	}

	//what the shields take off a magical blow: this one, and a lance and shield held to defend
	public static int magicGuard(Char ch) {
		if (!(ch instanceof Hero)) return 0;
		KindOfWeapon held = ((Hero) ch).belongings.weapon();
		if (held instanceof ObsidianShield || held instanceof LanceNShield && !((LanceNShield) held).stance) {
			return Random.NormalIntRange(0, 4 + 2 * held.buffedLvl());
		}
		return 0;
	}

	@Override
	public String statsInfo() {
		if (isIdentified()) {
			return Messages.get(this, "stats_desc", 4 + 2 * buffedLvl());
		} else {
			return Messages.get(this, "typical_stats_desc", 4);
		}
	}

	@Override
	public String targetingPrompt() {
		return null;
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		RoundShield.guardAbility(hero, 3+buffedLvl(), this);
	}

	@Override
	public String abilityInfo() {
		int duration = levelKnown ? 3+buffedLvl() : 3;
		return Messages.get(this, levelKnown ? "ability_desc" : "typical_ability_desc", duration);
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return Integer.toString(3 + level);
	}
}

