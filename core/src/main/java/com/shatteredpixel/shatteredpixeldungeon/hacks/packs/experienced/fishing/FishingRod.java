/*
 * Shattered Lab, content pack "Experienced: fishing & smithing".
 * FishingRod: from Experienced Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon.
 * The rod casts a Hook into water; the hook catches items over time. A catch stays for one turn only:
 * uncast in time to take it. Efficiency (percent) is how often the hook catches, fortune is how much.
 * Unlike the fork, the rod keeps no flag of its own: it is cast when a Hook stands on the level, so
 * nothing in the hero or in level changes has to reset it.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.fishing;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

public abstract class FishingRod extends Item {

	public static final String AC_CAST = "CAST";
	public static final String AC_UNCAST = "UNCAST";

	{
		identify();
		defaultAction = AC_CAST;
		unique = false;
	}

	//fishing power is (level+1)*amplifier percent; fortune is the number of tries per turn
	protected float amplifier = 1f;
	protected int baseFishingStr = 1;
	public int tier;

	public int fishingPower(){
		return (int) Math.min(1_000_000f, (level()+1)*amplifier);
	}

	public int fishingStrength(){
		return baseFishingStr + Math.min(15000, level()/5);
	}

	//the hook of this level, if one is out
	public static Hook hook(){
		if (Dungeon.level == null) return null;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m instanceof Hook && m.isAlive()) return (Hook) m;
		}
		return null;
	}

	@Override
	public String defaultAction() {
		return hook() == null ? AC_CAST : AC_UNCAST;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(hook() == null ? AC_CAST : AC_UNCAST);
		return actions;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public boolean isUpgradable() {
		return true;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);

		if (action.equals(AC_CAST)){
			if (hook() != null){
				GLog.w(Messages.get(FishingRod.class, "hook_here"));
			} else {
				curUser = hero;
				GameScene.selectCell(caster);
			}
		}
		if (action.equals(AC_UNCAST)){
			Hook hook = hook();
			if (hook == null){
				GLog.w(Messages.get(FishingRod.class, "no_hook_here"));
			} else {
				hook.reel(hero);
			}
		}
	}

	public void cast(final Hero hero, final int target){
		PathFinder.buildDistanceMap(target, BArray.or(Dungeon.level.passable, Dungeon.level.avoid, null));
		if (PathFinder.distance[hero.pos] == Integer.MAX_VALUE) {
			GLog.w(Messages.get(FishingRod.class, "cant_reach"));
			return;
		}

		final Ballistica hooking = new Ballistica(hero.pos, target, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID);

		if (!(Dungeon.level.water[hooking.collisionPos] && !Dungeon.level.solid[hooking.collisionPos])) {
			GLog.w(Messages.get(FishingRod.class, "no_water"));
			return;
		}
		throwSound();
		Sample.INSTANCE.play(Assets.Sounds.CHAINS);
		hero.busy();
		final Callback land = new Callback() {
			@Override
			public void call() {
				Hook hook = new Hook();
				hook.tier = tier;
				hook.tries = fishingStrength();
				hook.power = fishingPower();
				GameScene.add(hook);
				ScrollOfTeleportation.appear(hook, hooking.collisionPos);
				Catalog.countUse(FishingRod.this.getClass());
				hero.spendAndNext(1f);
			}
		};
		if (hero.sprite != null && hero.sprite.parent != null){
			MagicMissile.boltFromChar(hero.sprite.parent, MagicMissile.MAGIC_MISSILE, hero.sprite, hooking.collisionPos, land);
		} else {
			land.call();
		}
	}

	private CellSelector.Listener caster = new CellSelector.Listener() {

		@Override
		public void onSelect(Integer target) {
			if (target == null) return;
			if (Dungeon.level.heroFOV[target]) {
				cast(curUser, target);
			} else {
				GLog.w(Messages.get(FishingRod.class, "cant_see"));
			}
		}

		@Override
		public String prompt() {
			return Messages.get(FishingRod.class, "prompt");
		}
	};

	@Override
	public void onDetach() {
		//the rod leaves the pack: the hook has nothing to hang on
		Hook hook = hook();
		if (hook != null && !hasOtherRod()) hook.die(null);
	}

	private boolean hasOtherRod(){
		if (Dungeon.hero() == null) return false;
		for (Item i : Dungeon.hero().belongings.backpack){
			if (i instanceof FishingRod && i != this) return true;
		}
		return false;
	}

	@Override
	public String desc() {
		String desc = super.desc();
		desc += "\n\n" + Messages.get(FishingRod.class, "basics", fishingPower() * 100, fishingStrength());
		return desc;
	}

	@Override
	public int value() {
		return 60 * Math.max(1, Dungeon.depth) / 5;
	}
}
