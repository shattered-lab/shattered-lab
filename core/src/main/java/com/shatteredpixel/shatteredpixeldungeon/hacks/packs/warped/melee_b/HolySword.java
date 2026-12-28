/*
 * Shattered Lab, content pack "Warped: weapons II".
 * HolySword: from Warped Pixel Dungeon (GabriWar, GPLv3), where it came from Re-ARranged Pixel Dungeon.
 * Tier 7 sword that needs 24 strength: below it a plain weak blade, at it the true holy sword that heals on every hit and whose ability shields the wielder.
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
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.watabou.noosa.Image;

public class HolySword extends WeaponB {

	{
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1f;
		image = MeleeBSheet.HOLY_SWORD;

		tier = 7;
	}

	private boolean worthy(){
		return Dungeon.hero() != null && Dungeon.hero().STR() >= STRReq();
	}

	@Override
	public int image() {
		return worthy() ? MeleeBSheet.HOLY_SWORD_TRUE : MeleeBSheet.HOLY_SWORD;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (hero.STR() < STRReq()){
			actions.remove(AC_ABILITY);
		}
		return actions;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (attacker instanceof Hero && ((Hero) attacker).STR() >= STRReq()) {
			int healAmt = Math.min( Math.round(damage * 0.4f), attacker.HT - attacker.HP );
			if (healAmt > 0) WeaponB.mend(attacker, healAmt);
		}
		return super.proc( attacker, defender, damage );
	}

	@Override
	public int max(int lvl) {
		if (worthy()) {
			return  8*(tier+1) +
					lvl*(tier+1);
		} else {
			return  3*(tier-3) +
					lvl*(tier-3);
		}
	}

	@Override
	public String desc() {
		return Messages.get(this, worthy() ? "true_desc" : "normal_desc");
	}

	@Override
	protected float baseDelay( Char owner ) {
		float delay = augment.delayFactor(this.DLY);
		if (owner instanceof Hero) {
			int encumbrance = STRReq() - ((Hero)owner).STR();
			if (encumbrance > 0){
				delay *= Math.pow( 2f, encumbrance );
			} else {
				delay *= 0.5f;
			}
		}
		return delay;
	}

	@Override
	public String name() {
		String n = Messages.get(this, worthy() ? "true_name" : "name");
		return enchantment != null && (cursedKnown || !enchantment.curse()) ? enchantment.name( n ) : n;
	}

	@Override
	public int STRReq(int lvl) {
		int req = 24; //base 24, cannot be reduced by upgrades
		if (masteryPotionBonus){
			req -= 2;
		}
		return req;
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		beforeAbilityUsed(hero, null);
		Buff.affect(hero, Barrier.class).setShield(Math.round(hero.HT*0.2f));
		hero.sprite.operate(hero.pos);
		SpatialSound.play(Assets.Sounds.CHARGEUP, hero);
		hero.spendAndNext(Actor.TICK);
		afterAbilityUsed(hero);
	}

	@Override
	public String abilityInfo() {
		return Messages.get(this, worthy() ? "true_ability_desc" : "ability_desc");
	}
}

