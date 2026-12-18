/*
 * Shattered Lab, content pack "Warped: melee weapons".
 * AssassinsKnife: from Warped Pixel Dungeon (GabriWar, GPLv3), via Sprouted Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.effects.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.*;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class AssassinsKnife extends PackWeapon {

	{
		image = MeleeSheet.ASSASSINS_KNIFE;
		hitSound = Assets.Sounds.HIT_STAB;
		hitSoundPitch = 1.2f;

		tier = 2;
		DLY = 0.67f; //~1.5x speed
	}

	@Override
	public int max(int lvl) {
		return  4*(tier+1) +    //12 base, down from 15
				lvl*(tier+1);   //scaling unchanged
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target){
		return 2;
	}

	//blink to the far side of an enemy within 4 tiles and strike it there, unmissable, for 150% damage
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		if (target == null) return;
		final Char enemy = Actor.findChar(target);
		if (enemy == null || enemy == hero || hero.isCharmedBy(enemy) || !Dungeon.level.heroFOV[target]){
			GLog.w(Messages.get(MeleeWeapon.class, "ability_no_target"));
			return;
		}
		if (hero.rooted || Dungeon.level.distance(hero.pos, target) > 4){
			GLog.w(Messages.get(MeleeWeapon.class, "ability_target_range"));
			if (hero.rooted) PixelScene.shake(1, 1f);
			return;
		}
		//the cell behind the target, as seen from the hero; failing that, any free cell beside it
		int w = Dungeon.level.width();
		int dx = Integer.signum((target % w) - (hero.pos % w)), dy = Integer.signum((target / w) - (hero.pos / w));
		int behind = target + dx + dy * w;
		int dest = -1;
		if (behind >= 0 && behind < Dungeon.level.length() && Dungeon.level.passable[behind] && Actor.findChar(behind) == null){
			dest = behind;
		} else {
			for (int n : PathFinder.NEIGHBOURS8){
				int c = target + n;
				if (c < 0 || c >= Dungeon.level.length() || c == hero.pos) continue;
				if (!Dungeon.level.passable[c] || Actor.findChar(c) != null) continue;
				if (dest == -1 || Dungeon.level.trueDistance(c, hero.pos) > Dungeon.level.trueDistance(dest, hero.pos)) dest = c;
			}
		}
		if (dest == -1){
			GLog.w(Messages.get(this, "ability_bad_position"));
			return;
		}
		final int landing = dest;
		final int boost = augment.damageFactor(3 + buffedLvl());
		hero.busy();
		CellEmitter.get(hero.pos).burst(Speck.factory(Speck.WOOL), 6);
		SpatialSound.play(Assets.Sounds.PUFF, hero, 0.8f, 1.2f);
		hero.sprite.jump(hero.pos, landing, 0, 0.1f, new com.watabou.utils.Callback() {
			@Override
			public void call() {
				if (Dungeon.level.map[hero.pos] == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.OPEN_DOOR){
					com.shatteredpixel.shatteredpixeldungeon.levels.features.Door.leave(hero.pos);
				}
				hero.pos = landing;
				Dungeon.level.occupyCell(hero);
				Dungeon.observe();
				GameScene.updateFog();
				CellEmitter.get(landing).burst(Speck.factory(Speck.WOOL), 4);
				hero.belongings.abilityWeapon = AssassinsKnife.this;
				if (enemy.isAlive() && hero.canAttack(enemy)){
					hero.sprite.attack(enemy.pos, new com.watabou.utils.Callback() {
						@Override
						public void call() {
							beforeAbilityUsed(hero, enemy);
							com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator.target(enemy);
							if (hero.attack(enemy, 1.5f, boost, Char.INFINITE_ACCURACY)){
								SpatialSound.play(Assets.Sounds.HIT_STAB, enemy, 1f, 0.9f);
								Wound.hit(enemy);
								if (!enemy.isAlive()) onAbilityKill(hero, enemy);
							}
							Invisibility.dispel();
							hero.spendAndNext(hero.attackDelay());
							afterAbilityUsed(hero);
						}
					});
				} else {
					//the enemy slipped away: the charge is still spent, the move is not free
					hero.belongings.abilityWeapon = null;
					beforeAbilityUsed(hero, enemy);
					hero.belongings.abilityWeapon = null;
					GLog.w(Messages.get(MeleeWeapon.class, "ability_no_target"));
					hero.spendAndNext(1 / hero.speed());
				}
			}
		});
	}

	@Override
	public String abilityInfo() {
		return boostInfo(3 + (levelKnown ? buffedLvl() : 0));
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return boostStat(level, 3 + level);
	}
}
