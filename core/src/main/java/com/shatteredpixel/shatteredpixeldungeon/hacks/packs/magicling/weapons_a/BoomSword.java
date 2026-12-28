/*
 * Shattered Lab, content pack "Magic Ling: weapons I".
 * BoomSword: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * Tier 5. Killing blows may load a bomb; the loaded bomb is thrown with the ZAP action. At +2 and above the bomb is random.
 * Duelist ability: a quick step that turns the hero invisible (the fork's own). The fork's ammo animation is left out.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_a;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

public class BoomSword extends MLWeapon {

	public static final String AC_ZAP = "ZAP";

	private int ammo = 0;
	private Bomb nextBomb = null;

	{
		image = MLSheet.BOOM_SWORD;
		tier = 5;
	}

	public int maxAmmo() {
		return 1 + buffedLvl() / 2;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (ammo > 0) actions.add( AC_ZAP );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute( hero, action );
		if (action.equals( AC_ZAP )){
			if (ammo > 0){
				GameScene.selectCell( zapper );
			} else {
				GLog.n( Messages.get( this, "no_ammo" ) );
			}
		}
	}

	private final CellSelector.Listener zapper = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer target ) {
			if (target == null || ammo <= 0) return;
			if (Dungeon.level.avoid[target] || !Dungeon.level.passable[target]){
				GLog.w( Messages.get( BoomSword.this, "cant_reach" ) );
				return;
			}
			final Hero hero = Dungeon.hero();
			ammo--;
			final Bomb bomb = nextBomb != null ? nextBomb : generateBomb();
			nextBomb = ammo > 0 ? generateBomb() : null;
			updateQuickslot();
			hero.sprite.zap( target );
			Sample.INSTANCE.play( Assets.Sounds.MISS );
			((MissileSprite) hero.sprite.parent.recycle( MissileSprite.class )).reset( hero.sprite, target, bomb, new Callback() {
				@Override
				public void call() {
					bomb.explode( target );
					Invisibility.dispel();
					hero.spendAndNext( 1f );
				}
			} );
		}

		@Override
		public String prompt() {
			return Messages.get( BoomSword.class, "prompt" );
		}
	};

	private Bomb generateBomb() {
		if (buffedLvl() >= 2){
			switch (Random.Int( 8 )) {
				case 0: return new ArcaneBomb();
				case 1: return new Firebomb();
				case 2: return new FlashBangBomb();
				case 3: return new FrostBomb();
				case 4: return new ShrapnelBomb();
				case 5: return new Noisemaker();
				case 6: return new HolyBomb();
			}
		}
		return new Bomb();
	}

	@Override
	public int proc( Char attacker, Char defender, int damage ) {
		final Char target = defender;
		Actor.add( new Actor() {
			{
				actPriority = VFX_PRIO;
			}
			@Override
			protected boolean act() {
				if (!target.isAlive() && ammo < maxAmmo() && Random.Float() < 0.25f + buffedLvl() * 0.05f){
					ammo++;
					if (nextBomb == null) nextBomb = generateBomb();
					GLog.p( Messages.get( BoomSword.this, "ammo_ready", Messages.get( nextBomb.getClass(), "name" ) ) );
					updateQuickslot();
				}
				Actor.remove( this );
				return true;
			}
		} );
		return super.proc( attacker, defender, damage );
	}

	@Override
	public String info() {
		String info = super.info();
		if (ammo > 0){
			if (nextBomb == null) nextBomb = generateBomb();
			info += "\n\n" + Messages.get( this, "has_ammo", ammo, maxAmmo(), Messages.get( nextBomb.getClass(), "name" ) );
		} else {
			info += "\n\n" + Messages.get( this, "needs_ammo" );
		}
		return info;
	}

	@Override
	public int min(int lvl) {
		return 8 + lvl * 3;
	}

	@Override
	public int max(int lvl) {
		return 15 + lvl * 6;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( "ammo", ammo );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		ammo = bundle.getInt( "ammo" );
	}

	@Override
	public String targetingPrompt() {
		return Messages.get( this, "prompt" );
	}

	@Override
	public boolean useTargeting() {
		return false;
	}

	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		if (target == null) return;
		int turns = 2 + buffedLvl();
		PathFinder.buildDistanceMap( hero.pos, BArray.or( Dungeon.level.passable, Dungeon.level.avoid, null ), 5 );
		if (PathFinder.distance[target] == Integer.MAX_VALUE || !Dungeon.level.heroFOV[target] || hero.rooted){
			GLog.w( Messages.get( this, "ability_target_range" ) );
			if (hero.rooted) PixelScene.shake( 1, 1f );
			return;
		}
		if (Actor.findChar( target ) != null){
			GLog.w( Messages.get( this, "ability_occupied" ) );
			return;
		}
		beforeAbilityUsed( hero, null );
		Buff.affect( hero, Invisibility.class, turns - 1 ); //1 fewer turns as the ability is instant
		hero.sprite.turnTo( hero.pos, target );
		hero.pos = target;
		Dungeon.level.occupyCell( hero );
		Dungeon.observe();
		GameScene.updateFog();
		hero.checkVisibleMobs();
		hero.sprite.place( hero.pos );
		CellEmitter.get( hero.pos ).burst( Speck.factory( Speck.WOOL ), 6 );
		Sample.INSTANCE.play( Assets.Sounds.PUFF );
		hero.next();
		afterAbilityUsed( hero );
	}

	@Override
	public String abilityInfo() {
		return Messages.get( this, levelKnown ? "ability_desc" : "typical_ability_desc", 2 + (levelKnown ? buffedLvl() : 0) );
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return Integer.toString( 2 + level );
	}
}
