/*
 * Shattered Lab, content pack "Warped: weapons II".
 * NeptunusTrident: from Warped Pixel Dungeon (GabriWar, GPLv3), where it came from Sprouted Pixel Dungeon (dachhack).
 * Relic trident: when charged it floods the ground around the wielder and slows what stands there.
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

public class NeptunusTrident extends RelicWeapon {

	{
		image = MeleeBSheet.NEPTUNUS_TRIDENT;
	}

	public static final String AC_FLOOD = "FLOOD";

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (isEquipped(hero) && charge >= chargeCap) {
			actions.add(AC_FLOOD);
		}
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (action.equals(AC_FLOOD)) return Messages.get(this, "ac_flood");
		return super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (action.equals(AC_FLOOD)) {
			if (charge < chargeCap) return;
			GLog.p(Messages.get(this, "activate"));
			charge = 0;
			flood(Math.max(3, Math.round(level() / 5f)), hero);
			updateQuickslot();
		}
	}

	private void flood(int distance, Hero hero) {
		int length = Dungeon.level.length();
		int width = Dungeon.level.width();
		for (int i = width; i < length - width; i++) {
			if (Dungeon.level.distance(hero.pos, i) < distance && isFloodable(i)) {
				Level.set(i, Terrain.WATER);
				GameScene.updateMap(i);
				Char ch = Actor.findChar(i);
				if (ch != null && ch != hero) {
					Buff.affect(ch, Slow.class, Slow.DURATION / 3f + Math.max(0, level()));
				}
			}
		}
		Dungeon.observe();
	}

	private boolean isFloodable(int cell) {
		int terrain = Dungeon.level.map[cell];
		return terrain == Terrain.EMPTY
				|| terrain == Terrain.GRASS
				|| terrain == Terrain.HIGH_GRASS
				|| terrain == Terrain.EMBERS
				|| terrain == Terrain.EMPTY_DECO
				|| terrain == Terrain.FURROWED_GRASS
				|| terrain == Terrain.WATER;
	}
}

