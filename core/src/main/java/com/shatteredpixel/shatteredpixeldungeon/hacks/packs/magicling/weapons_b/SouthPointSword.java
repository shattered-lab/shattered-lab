/*
 * Shattered Lab, content pack "Magic Ling: weapons II".
 * SouthPointSword: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), folder spdtomlpd. Tier 4; its ability maps the surroundings like a Stone of Clairvoyance.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_b;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee.PackWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.CheckedCell;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;

public class SouthPointSword extends PackWeapon {

	public static final int RADIUS = 15;

	{
		image = WeaponsBSheet.SOUTH_POINT_SWORD;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1f;

		tier = 4;
	}

	@Override
	public int min(int lvl) {
		return 4 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 20 + lvl*4;
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target) {
		return 5;
	}

	@Override
	public String targetingPrompt() {
		return null;
	}

	//guidance: everything within 15 tiles is mapped and its secrets revealed
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		beforeAbilityUsed(hero, null);
		revealArea(hero.pos, RADIUS);
		GLog.p(Messages.get(this, "ability_used"));
		hero.sprite.operate(hero.pos);
		hero.spendAndNext(Actor.TICK);
		afterAbilityUsed(hero);
	}

	private void revealArea(int center, int radius) {
		boolean noticed = false;
		for (int cell = 0; cell < Dungeon.level.length(); cell++) {
			if (Dungeon.level.trueDistance(center, cell) > radius) continue;
			CheckedCell fx = new CheckedCell();
			fx.reset(cell, center);
			GameScene.effectOverFog(fx);
			Dungeon.level.mapped[cell] = true;
			if (Dungeon.level.secret[cell]) {
				int oldValue = Dungeon.level.map[cell];
				Dungeon.level.discover(cell);
				if (Dungeon.level.heroFOV[cell]) {
					GameScene.discoverTile(cell, oldValue);
					ScrollOfMagicMapping.discover(cell);
					noticed = true;
				}
			}
		}
		if (noticed) Sample.INSTANCE.play(Assets.Sounds.SECRET);
		GameScene.updateFog();
	}
}
