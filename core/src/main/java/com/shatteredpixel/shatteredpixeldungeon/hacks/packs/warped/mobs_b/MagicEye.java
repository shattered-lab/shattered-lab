/*
 * Shattered Lab, content pack "Warped: monsters II".
 * MagicEye: ported from Warped Pixel Dungeon (GabriWar, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PurpleParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Vampiric;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfDisintegration;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

//a huge floating eye whose gaze hits everything along the ray (a miniboss: not in the spawn rotation)
public class MagicEye extends Mob {

	{
		spriteClass = BSprites.MagicEye.class;

		HP = HT = 400;
		defenseSkill = 40;
		viewDistance = Light.DISTANCE;

		EXP = 16;

		flying = true;

		loot = PotionOfHealing.class;
		lootChance = 0.05f;

		properties.add( Property.DEMONIC );

		immunities.add( Terror.class );

		resistances.add( WandOfDisintegration.class );
		resistances.add( Grim.class );
		resistances.add( Vampiric.class );
	}

	@Override
	public float spawningWeight() {
		return 0;
	}

	@Override
	public float attackDelay() {
		return 1.6f;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 20, 40 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 30;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 70 );
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		//the gaze hits anything standing anywhere along the ray, not just at its end
		Ballistica beam = new Ballistica( pos, enemy.pos, Ballistica.STOP_SOLID );
		return beam.subPath( 1, beam.dist ).contains( enemy.pos );
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		if (Dungeon.level.adjacent( pos, enemy.pos )) {
			return super.doAttack( enemy );
		}
		boolean visible = Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[enemy.pos];
		spend( attackDelay() );

		Ballistica beam = new Ballistica( pos, enemy.pos, Ballistica.STOP_SOLID );
		boolean heroDied = false;
		for (int cell : beam.subPath( 1, beam.dist )) {
			Char ch = Actor.findChar( cell );
			if (ch == null || ch == this) continue;

			if (hit( this, ch, true )) {
				ch.damage( Random.NormalIntRange( 50, 100 ), this );
				if (Dungeon.level.heroFOV[cell]) {
					ch.sprite.flash();
					CellEmitter.center( cell ).burst( PurpleParticle.BURST, Random.IntRange( 1, 2 ) );
				}
				if (Party.isHero(ch) && !ch.isAlive()) heroDied = true;
			} else if (ch.sprite != null) {
				ch.sprite.showStatus( com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite.NEUTRAL, ch.defenseVerb() );
			}
		}

		if (heroDied) {
			Dungeon.fail( this );
			GLog.n( Messages.get( this, "deathgaze_kill" ) );
		}

		if (visible && sprite != null) {
			sprite.zap( beam.collisionPos );
			return false;
		}
		return true;
	}
}
