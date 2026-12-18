/*
 * Shattered Lab, content pack "Warped: melee weapons".
 * WindBottle: from Warped Pixel Dungeon (GabriWar, GPLv3), via Re-ARranged Pixel Dungeon.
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

public class WindBottle extends PackWeapon {

	{
		image = MeleeSheet.WIND_BOTTLE;
		hitSound = Assets.Sounds.HIT_MAGIC;
		hitSoundPitch = 1.1f;

		tier = 3;
		RCH = 2;    //extra reach
	}

	@Override
	public int max(int lvl) {
		return  5*(tier) +      //15 base, down from 20
				lvl*(tier);     //+3 per level, down from +4
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		//knocks the target back 1 tile
		int oppositeDefender = defender.pos + (defender.pos - attacker.pos);
		Ballistica trajectory = new Ballistica(defender.pos, oppositeDefender, Ballistica.MAGIC_BOLT);
		com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave.throwChar(defender, trajectory, 1, true, false, this);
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

	private int gustPower(){ return 1 + buffedLvl() / 4; }

	//a gust: the bottle is uncorked toward a tile and everything in the cone before it is blown back and blinded
	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		if (target == null || target == hero.pos){
			GLog.w( Messages.get( MeleeWeapon.class, "ability_no_target" ) );
			return;
		}
		Ballistica core = new Ballistica( hero.pos, target, Ballistica.STOP_SOLID );
		com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE cone =
				new com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE( core, 2, 60, Ballistica.STOP_SOLID );
		beforeAbilityUsed( hero, null );
		hero.sprite.zap( target );
		SpatialSound.play( Assets.Sounds.PUFF, hero, 1f, 0.7f );
		SpatialSound.play( Assets.Sounds.MISS, hero, 1f, 0.5f );
		int power = gustPower();
		boolean any = false;
		for (int c : cone.cells){
			if (Dungeon.level.heroFOV[c] && !Dungeon.level.solid[c]) CellEmitter.get( c ).burst( WindParticle.FACTORY, 3 );
			Char ch = Actor.findChar( c );
			if (ch == null || ch == hero) continue;
			any = true;
			Buff.prolong( ch, Blindness.class, 2f );
			if (!Pushing.pushingExistsForChar( ch )){
				Ballistica push = new Ballistica( ch.pos, ch.pos + (ch.pos - hero.pos), Ballistica.MAGIC_BOLT );
				com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave.throwChar( ch, push, power, true, false, this );
			}
		}
		if (!any) GLog.w( Messages.get( this, "ability_nothing" ) );
		Invisibility.dispel();
		hero.spendAndNext( 1f );
		afterAbilityUsed( hero );
	}

	@Override
	public String abilityInfo() {
		return Messages.get(this, levelKnown ? "ability_desc" : "typical_ability_desc", levelKnown ? gustPower() : 1);
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return Integer.toString( 1 + level / 4 );
	}
}
