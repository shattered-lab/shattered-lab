/*
 * Shattered Lab, content pack "Warped: weapons II".
 * HugeSword: from Warped Pixel Dungeon (GabriWar, GPLv3), where it came from Re-ARranged Pixel Dungeon.
 * Tier 6 great blade; strikes may weaken, and its ability cleaves.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee_b;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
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
import com.watabou.utils.Random;

import java.util.ArrayList;

public class HugeSword extends WeaponB {

	{
		image = MeleeBSheet.HUGE_SWORD;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1f;

		tier = 6;
	}

	@Override
	public int max(int lvl) {
		return 5*(tier+4) +    //50 base
				lvl*(tier+1);
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (Random.Float() < (1f+buffedLvl())/(10f+buffedLvl())) {
			Buff.affect(defender, Weakness.class, 8f);
		}
		return super.proc( attacker, defender, damage );
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target){
		return hero.buff(Sword.CleaveTracker.class) != null ? 0 : 1;
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	private int boost(int lvl){
		return Math.round(0.17f*max(lvl));
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		Sword.cleaveAbility(hero, target, 1, augment.damageFactor(boost(buffedLvl())), this);
	}

	@Override
	public String abilityInfo() {
		return boostInfo(levelKnown ? boost(buffedLvl()) : Math.round(0.17f*max(0)));
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return boostStat(level, boost(level));
	}
}

