/*
 * Shattered Lab, content pack "Warped: melee weapons".
 * Wardrum: from Warped Pixel Dungeon (GabriWar, GPLv3), via Sprouted Pixel Dungeon.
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

public class Wardrum extends PackWeapon {

	{
		image = MeleeSheet.WARDRUM;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 0.8f;

		tier = 3;
		RCH = 2;    //extra reach
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		//resonance: half damage, brief vertigo and terror to every other enemy beside the target
		for (Char ch : resonate(attacker, defender, 2)){
			if (ch.isAlive()) {
				Buff.prolong(ch, Vertigo.class, 3f);
				Buff.prolong(ch, Terror.class, 3f).object = attacker.id();
			}
		}
		return super.proc(attacker, defender, damage);
	}

	@Override
	public String targetingPrompt() {
		return null;
	}

	private int beatTurns(int level){ return Math.min( 4, 2 + level / 3 ); }

	//a war beat: the hero and every ally in sight are hasted, every enemy beside the drummer is terrified
	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		beforeAbilityUsed( hero, null );
		int turns = beatTurns( buffedLvl() );
		Buff.prolong( hero, Haste.class, turns );
		for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m : Dungeon.level.mobs.toArray( new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob[0] )){
			if (!m.isAlive() || !Dungeon.level.heroFOV[m.pos]) continue;
			if (m.alignment == Char.Alignment.ALLY){
				Buff.prolong( m, Haste.class, turns );
			} else if (m.alignment == Char.Alignment.ENEMY && Dungeon.level.distance( hero.pos, m.pos ) <= 2){
				Buff.prolong( m, Terror.class, 2f ).object = hero.id();
			}
		}
		for (int n : PathFinder.NEIGHBOURS8){
			if (Dungeon.level.heroFOV[hero.pos + n]) CellEmitter.bottom( hero.pos + n ).burst( Speck.factory( Speck.DUST ), 2 );
		}
		PixelScene.shake( 3, 0.4f );
		SpatialSound.play( Assets.Sounds.HIT_CRUSH, hero, 1f, 0.6f );
		SpatialSound.play( Assets.Sounds.CHALLENGE, hero, 1f, 0.9f );
		hero.sprite.operate( hero.pos );
		Invisibility.dispel();
		hero.spendAndNext( 1f );
		afterAbilityUsed( hero );
	}

	@Override
	public String abilityInfo() {
		return Messages.get(this, levelKnown ? "ability_desc" : "typical_ability_desc", beatTurns(levelKnown ? buffedLvl() : 0));
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return Integer.toString( beatTurns(level) );
	}
}
