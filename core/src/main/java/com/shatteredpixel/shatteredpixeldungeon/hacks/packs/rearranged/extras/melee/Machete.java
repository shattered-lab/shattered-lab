/*
 * Shattered Lab, content pack "Re-ARranged: trinkets, spells & katanas".
 * Machete: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon, where it
 * is the Adventurer's tool. Tier 1, slow, reaches two tiles, and makes enemies bleed. Its SLASH action
 * attacks an enemy in reach even when it isn't wielded, or cuts down the tall grass in a cone toward a
 * tile. The fork's talents for it and the ropes it yielded (a fork-only system) are left out.
 * Duelist ability (new): Hack, a sure heavy hit that bleeds the enemy badly.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Wound;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.LeafParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.ExtrasSheet;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee.PackWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Machete extends PackWeapon {

	public static final String AC_SLASH = "SLASH";

	{
		defaultAction = AC_SLASH;

		image = ExtrasSheet.MACHETE;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1.1f;

		tier = 1;
		DLY = 1.5f; //0.67x speed
		RCH = 2;    //2x range

		bones = false;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_SLASH);
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (action.equals(AC_SLASH)) {
			usesTargeting = true;
			curUser = hero;
			curItem = this;
			GameScene.selectCell(slasher);
		}
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		Buff.affect(defender, Bleeding.class).set(1 + Math.round(buffedLvl() / 2f));
		return super.proc(attacker, defender, damage);
	}

	@Override
	public int max(int lvl) {
		return 5*(tier+2) + lvl*(tier+2);
	}

	@Override public int reachFactor(Char owner){ return super.reachFactor(owner) + com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.AdventurerHooks.macheteReach(owner); } //SHD: the Adventurer's long machete talent (pack rearranged_adventurer)

	//a hack: a sure hit with extra damage, and the wound bleeds
	private int boost(){ return augment.damageFactor( 3 + buffedLvl() ); }

	private int bleed(){ return 3 + buffedLvl(); }

	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		strike(hero, target, (h, enemy) -> {
			if (h.attack( enemy, 1f, boost(), Char.INFINITE_ACCURACY )){
				Wound.hit( enemy );
				PixelScene.shake( 1, 0.2f );
				SpatialSound.play( Assets.Sounds.HIT_SLASH, enemy, 1f, 0.8f );
				if (enemy.isAlive()){
					Buff.affect( enemy, Bleeding.class ).set( bleed() );
				} else {
					onAbilityKill( h, enemy );
				}
			}
		});
	}

	@Override
	public String abilityInfo() {
		return boostInfo( levelKnown ? 3 + buffedLvl() : 3, levelKnown ? bleed() : 3 );
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return boostStat(level, 3 + level);
	}

	//cuts down the tall grass in a cone toward pos
	public void slash(int pos) {
		Hero hero = Dungeon.hero();
		if (pos == hero.pos) {
			GLog.w(Messages.get(this, "cannot_target"));
			return;
		}

		curUser.spendAndNext(Actor.TICK);
		Sample.INSTANCE.play(Assets.Sounds.HIT_SLASH, 2, Random.Float(0.9f, 1.3f));
		curUser.sprite.zap(pos);

		Ballistica aim = new Ballistica(curUser.pos, pos, Ballistica.STOP_TARGET);
		ConeAOE cone = new ConeAOE(aim, aim.dist, 90,
				Ballistica.STOP_TARGET | Ballistica.STOP_SOLID | Ballistica.IGNORE_SOFT_SOLID);

		for (int cell : cone.cells){
			int terrain = Dungeon.level.map[cell];
			if (terrain == Terrain.HIGH_GRASS || terrain == Terrain.FURROWED_GRASS) {
				if (terrain == Terrain.HIGH_GRASS) {
					Dungeon.level.pressCell(cell);
				}
				Level.set(cell, Terrain.GRASS);
				GameScene.updateMap(cell);
				CellEmitter.get(cell).burst( LeafParticle.LEVEL_SPECIFIC, 4 );
				com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.AdventurerHooks.grassCut(hero, cell); //SHD: the Adventurer gets vine ropes and berries from the grass (pack rearranged_adventurer)
			}
		}
		Dungeon.observe();
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.AdventurerHooks.afterSlash(hero); //SHD: the vine ropes go to the Adventurer's backpack (pack rearranged_adventurer)
	}

	private CellSelector.Listener slasher = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer target ) {
			if (target == null) return;
			Hero hero = Dungeon.hero();
			Char ch = Actor.findChar(target);
			if (ch != null && ch != hero && ch.alignment == Char.Alignment.ENEMY) {
				hero.belongings.abilityWeapon = Machete.this; //the machete attacks even if it isn't wielded
				try {
					if (!hero.canAttack(ch)) {
						GLog.w(Messages.get(Machete.this, "cannot_reach"));
					} else {
						hero.sprite.zap(ch.pos);
						hero.busy();
						hero.spendAndNext(hero.attackDelay());
						hero.attack(ch, 1, 0, 1);
						Invisibility.dispel();
					}
				} finally {
					hero.belongings.abilityWeapon = null;
				}
			} else {
				if (Dungeon.level.distance(hero.pos, target) > Machete.this.reachFactor(hero)) {
					GLog.w(Messages.get(Machete.this, "cannot_reach"));
					return;
				}
				slash(target);
			}
		}

		@Override
		public String prompt() {
			return Messages.get(MeleeWeapon.class, "prompt");
		}
	};
}
