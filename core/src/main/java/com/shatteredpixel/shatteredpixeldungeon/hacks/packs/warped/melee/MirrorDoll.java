/*
 * Shattered Lab, content pack "Warped: melee weapons".
 * MirrorDoll: from Warped Pixel Dungeon (GabriWar, GPLv3), via Sprouted Pixel Dungeon.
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

public class MirrorDoll extends PackWeapon {

	{
		image = MeleeSheet.MIRROR_DOLL;
		hitSound = Assets.Sounds.HIT;
		hitSoundPitch = 1.2f;

		tier = 2;
		RCH = 2;    //extra reach
	}

	@Override
	public int max(int lvl) {
		return  5*(tier) +      //10 base, down from 15
				lvl*(tier);     //+2 per level, down from +3
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		//deals its damage a second time against magically shielded targets
		if (defender.shielding() > 0){
			defender.damage(damage, this);
		}
		//blinds on hit, or deals 50% bonus damage to already blinded targets
		if (defender.buff(Blindness.class) != null) {
			defender.damage(Math.round(damage * 0.5f), this);
		} else {
			Buff.prolong(defender, Blindness.class, 5f);
		}
		return super.proc(attacker, defender, damage);
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target){
		return 2;
	}

	//swap places with any enemy in view; it comes out of the mirror blinded
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		if (target == null) return;
		Char enemy = Actor.findChar(target);
		if (enemy == null || enemy == hero || hero.isCharmedBy(enemy) || !Dungeon.level.heroFOV[target]){
			GLog.w(Messages.get(MeleeWeapon.class, "ability_no_target"));
			return;
		}
		if (hero.rooted || enemy.rooted
				|| enemy.properties().contains(Char.Property.IMMOVABLE)
				|| (Char.hasProp(enemy, Char.Property.LARGE) && !Dungeon.level.openSpace[hero.pos])){
			GLog.w(Messages.get(this, "ability_bad_position"));
			if (hero.rooted) PixelScene.shake(1, 1f);
			return;
		}
		beforeAbilityUsed(hero, enemy);
		int from = hero.pos, to = enemy.pos;
		new Flare(6, 16).color(0xDDEEFF, true).show(hero.sprite, 0.5f);
		if (enemy.sprite != null) new Flare(6, 16).color(0xDDEEFF, true).show(enemy.sprite, 0.5f);
		CellEmitter.get(from).burst(Speck.factory(Speck.LIGHT), 6);
		CellEmitter.get(to).burst(Speck.factory(Speck.LIGHT), 6);
		if (Dungeon.level.map[from] == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.OPEN_DOOR) com.shatteredpixel.shatteredpixeldungeon.levels.features.Door.leave(from);
		if (Dungeon.level.map[to] == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.OPEN_DOOR) com.shatteredpixel.shatteredpixeldungeon.levels.features.Door.leave(to);
		hero.pos = to;
		enemy.pos = from;
		Dungeon.level.occupyCell(hero);
		Dungeon.level.occupyCell(enemy);
		hero.sprite.place(to);
		if (enemy.sprite != null) enemy.sprite.place(from);
		Dungeon.observe();
		GameScene.updateFog();
		Buff.prolong(enemy, Blindness.class, 3 + buffedLvl());
		SpatialSound.play(Assets.Sounds.MELD, hero, 1f, 1.3f);
		Invisibility.dispel();
		hero.spendAndNext(hero.attackDelay());
		afterAbilityUsed(hero);
	}

	@Override
	public String abilityInfo() {
		return Messages.get(this, levelKnown ? "ability_desc" : "typical_ability_desc", 3 + (levelKnown ? buffedLvl() : 0));
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return Integer.toString(3 + level);
	}
}
