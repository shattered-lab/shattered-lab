/*
 * Shattered Lab, content pack "Warped: melee weapons".
 * Trumpet: from Warped Pixel Dungeon (GabriWar, GPLv3), via Sprouted Pixel Dungeon.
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

public class Trumpet extends PackWeapon {

	{
		image = MeleeSheet.TRUMPET;
		hitSound = Assets.Sounds.HIT;
		hitSoundPitch = 0.8f;

		tier = 4;
		RCH = 2;    //extra reach
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		resonate(attacker, defender, 3);
		return super.proc(attacker, defender, damage);
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target){
		return 2;
	}

	@Override
	public String targetingPrompt() {
		return null;
	}

	private int fanfareReach(int level){ return Math.min( 5, 3 + level / 3 ); }

	//a fanfare: a blast that stops every enemy in earshot for a turn and heartens every ally
	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		beforeAbilityUsed( hero, null );
		int reach = fanfareReach( buffedLvl() );
		boolean any = false;
		for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m : Dungeon.level.mobs.toArray( new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob[0] )){
			if (!m.isAlive() || !Dungeon.level.heroFOV[m.pos] || Dungeon.level.distance( hero.pos, m.pos ) > reach) continue;
			if (m.alignment == Char.Alignment.ENEMY){
				Buff.affect( m, Paralysis.class, 1f );
				any = true;
			} else if (m.alignment == Char.Alignment.ALLY){
				Buff.prolong( m, Bless.class, 3f );
			}
		}
		Buff.prolong( hero, Bless.class, 3f );
		if (hero.sprite != null){
			new Flare( 8, 12 + 4 * reach ).color( 0xFFD700, true ).show( hero.sprite, 0.9f ).angularSpeed = 45;
		}
		PixelScene.shake( any ? 2 : 1, 0.3f );
		SpatialSound.play( Assets.Sounds.CHALLENGE, hero, 1f, 1.3f );
		SpatialSound.play( Assets.Sounds.BEACON, hero, 0.8f, 1.5f );
		hero.sprite.operate( hero.pos );
		Invisibility.dispel();
		hero.spendAndNext( 1f );
		afterAbilityUsed( hero );
	}

	@Override
	public String abilityInfo() {
		return Messages.get(this, levelKnown ? "ability_desc" : "typical_ability_desc", fanfareReach(levelKnown ? buffedLvl() : 0));
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return Integer.toString( fanfareReach(level) );
	}
}
