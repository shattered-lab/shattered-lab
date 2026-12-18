/*
 * Shattered Lab, content pack "Warped: weapons II".
 * Shovel: from Warped Pixel Dungeon (GabriWar, GPLv3), where it came from Re-ARranged Pixel Dungeon.
 * Tier 1 unique shovel: digs the grass around the hero for seeds, and its Duelist ability throws dirt in an enemy's face.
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
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;

public class Shovel extends WeaponB {

	public static final String AC_DIG = "DIG";

	{
		defaultAction = AC_DIG;

		image = MeleeBSheet.SHOVEL;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1.1f;

		tier = 1;

		unique = true;
		bones = false;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_DIG);
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (action.equals(AC_DIG)) return Messages.get(Shovel.class, "ac_dig");
		return super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (action.equals(AC_DIG)) {
			dig(hero);
		}
	}

	//the grass around the hero is dug up into bare earth, and sometimes gives a seed
	public void dig(Hero hero) {
		ArrayList<Integer> tiles = new ArrayList<>();
		for (int i : PathFinder.NEIGHBOURS9) {
			int tile = hero.pos + i;
			if (tile >= 0 && tile < Dungeon.level.length() && Dungeon.level.map[tile] == Terrain.GRASS) {
				tiles.add(tile);
			}
		}

		if (tiles.isEmpty()) {
			GLog.w(Messages.get(Shovel.class, "no_grass"));
			return;
		}

		for (int tile : tiles) {
			Level.set(tile, Terrain.EMPTY);
			GameScene.updateMap(tile);
			CellEmitter.get(tile).burst( LeafParticle.LEVEL_SPECIFIC, 4 );
			if (Random.Float() < 0.1f) {
				Dungeon.level.drop(Generator.randomUsingDefaults(Generator.Category.SEED), hero.pos).sprite.drop(tile);
			}
		}

		hero.busy();
		SpatialSound.play(Assets.Sounds.TRAMPLE, hero.pos, 2, 1.1f);
		hero.sprite.operate(hero.pos);
		hero.spendAndNext(Actor.TICK);
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(Shovel.class, "prompt");
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		dirtAbility(hero, target, this);
	}

	@Override
	public String abilityInfo() {
		int turns = levelKnown ? 4 + buffedLvl() : 4;
		return Messages.get(Shovel.class, levelKnown ? "ability_desc" : "typical_ability_desc", turns);
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return Integer.toString(4 + level);
	}

	//dirt flung up to 3 tiles: the target is blinded, and one standing on grass or in water is rooted as well
	public static void dirtAbility(Hero hero, Integer target, WeaponB wep){
		if (target == null) return;
		Ballistica toss = new Ballistica(hero.pos, target, Ballistica.PROJECTILE);
		int cell = toss.collisionPos;
		Char enemy = Actor.findChar(cell);
		if (enemy == null || enemy == hero || hero.isCharmedBy(enemy) || !Dungeon.level.heroFOV[cell]){
			GLog.w(Messages.get(MeleeWeapon.class, "ability_no_target"));
			return;
		}
		if (Dungeon.level.distance(hero.pos, cell) > 3){
			GLog.w(Messages.get(MeleeWeapon.class, "ability_target_range"));
			return;
		}
		wep.before(hero, enemy);
		Buff.prolong(enemy, Blindness.class, 4 + wep.buffedLvl());
		int t = Dungeon.level.map[cell];
		if (t == Terrain.GRASS || t == Terrain.HIGH_GRASS || t == Terrain.FURROWED_GRASS || Dungeon.level.water[cell]){
			Buff.prolong(enemy, Roots.class, 2f);
		}
		hero.sprite.zap(cell);
		for (int c : toss.subPath(1, toss.dist)){
			if (Dungeon.level.heroFOV[c]) CellEmitter.get(c).burst(Speck.factory(Speck.DUST), 2);
		}
		CellEmitter.center(cell).burst(Speck.factory(Speck.DUST), 10);
		SpatialSound.play(Assets.Sounds.TRAMPLE, cell, 1f, 1.2f);
		Invisibility.dispel();
		hero.spendAndNext(hero.attackDelay());
		wep.after(hero);
	}
}

