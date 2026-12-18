/*
 * Shattered Lab, content pack "Warped: weapons II".
 * Base of the weapons of this pack: PackWeapon (from the first Warped pack) plus public bridges to the protected ability hooks, for the helpers shared between weapons.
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
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public abstract class WeaponB extends PackWeapon {

	//heals a character directly, with the usual floating number
	public static void mend( Char ch, int amount ){
		amount = Math.min( amount, ch.HT - ch.HP );
		if (amount <= 0) return;
		ch.HP += amount;
		if (ch.sprite != null) ch.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( amount ), FloatingText.HEALING );
	}

	public void before( Hero hero, Char target ){
		beforeAbilityUsed( hero, target );
	}

	public void after( Hero hero ){
		afterAbilityUsed( hero );
	}

	//a sure heavy blow on a reachable enemy: the shared Duelist ability of weapons that have none of their own
	protected void powerStrike( Hero hero, Integer target, int boost ){
		strike( hero, target, (h, enemy) -> {
			if (h.attack( enemy, 1f, augment.damageFactor( boost ), Char.INFINITE_ACCURACY )){
				SpatialSound.play( Assets.Sounds.HIT_STRONG, enemy );
			}
			if (!enemy.isAlive()) onAbilityKill( h, enemy );
		} );
	}

	protected int powerBoost( int lvl ){
		return Math.round( 0.25f * max( lvl ) );
	}

	@Override
	public String targetingPrompt() {
		return Messages.get( this, "prompt" );
	}

	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		powerStrike( hero, target, powerBoost( buffedLvl() ) );
	}

	@Override
	public String abilityInfo() {
		return boostInfo( levelKnown ? powerBoost( buffedLvl() ) : powerBoost( 0 ) );
	}

	@Override
	public String upgradeAbilityStat( int level ) {
		return boostStat( level, powerBoost( level ) );
	}
}

