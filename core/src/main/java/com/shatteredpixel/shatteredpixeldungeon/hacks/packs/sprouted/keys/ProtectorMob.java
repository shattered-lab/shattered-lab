/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the guardians of the key levels (F actors/mobs/ForestProtector, GraveProtector, FishProtector,
 * VaultProtector, four copies of one class in the fork). One of about 21 spawns on each level is a protector.
 *
 * A flying statue that hunts from the start: it hits in melee when next to its enemy and otherwise throws a
 * lightning bolt along a clear line, which takes 2 turns and deals half again as much to an enemy standing
 * in water. It resists lightning and always drops a dewdrop.
 * Port notes: the fork names all four "flying protector"; they get Warped's names. The zap is drawn and
 * resolved as DM100's bolt in 4.0.2, and its damage counts as DM100.LightningBolt, so the glyph of
 * anti-magic and the like treat it as magic, as they do the DM-100's.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Dewdrop;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLightning;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public abstract class ProtectorMob extends Mob {

	private static final float TIME_TO_ZAP = 2f;

	{
		spriteClass = KeySprites.Protector.class;

		state = HUNTING;
		flying = true;

		lootChance = 1f;

		resistances.add( Electricity.class );
		resistances.add( WandOfLightning.class );
		resistances.add( DM100.LightningBolt.class );
	}

	//the bolt's damage: the fork's Random.Int(lo, hi), hi excluded
	public abstract int zapDamage();

	//Use a plain dewdrop when the dew pack is off.
	@Override
	public Item createLoot() {
		Item violet = KeyHooks.later( "dew.VioletDewdrop" );
		return violet != null ? violet : new Dewdrop();
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return new Ballistica( pos, enemy.pos, Ballistica.MAGIC_BOLT ).collisionPos == enemy.pos;
	}

	@Override
	protected boolean doAttack( Char enemy ) {

		if (Dungeon.level.distance( pos, enemy.pos ) <= 1) {

			return super.doAttack( enemy );

		} else {

			spend( TIME_TO_ZAP );

			Invisibility.dispel( this );
			if (hit( this, enemy, true )) {
				int dmg = zapDamage();
				if (Dungeon.level.water[enemy.pos] && !enemy.flying) {
					dmg = (int) (dmg * 1.5f);
				}
				enemy.damage( dmg, new DM100.LightningBolt() );

				if (enemy.sprite != null && enemy.sprite.visible) {
					enemy.sprite.centerEmitter().burst( SparkParticle.FACTORY, 3 );
					enemy.sprite.flash();
				}

				if (Party.isHero(enemy)) {
					PixelScene.shake( 2, 0.3f );
					if (!enemy.isAlive()) {
						Badges.validateDeathFromEnemyMagic();
						Dungeon.fail( this );
						GLog.n( Messages.get( ProtectorMob.class, "zap_kill", name() ) );
					}
				}
			} else if (enemy.sprite != null) {
				enemy.sprite.showStatus( CharSprite.NEUTRAL, enemy.defenseVerb() );
			}

			if (sprite != null && (sprite.visible || (enemy.sprite != null && enemy.sprite.visible))) {
				sprite.zap( enemy.pos );
				return false;
			} else {
				return true;
			}
		}
	}

	//whether it shouts at the hero it notices (Warped's line; the Chasm's flying protector is silent)
	protected boolean shouts() {
		return true;
	}

	@Override
	public void notice() {
		super.notice();
		if (shouts()) yell( Messages.get( ProtectorMob.class, "notice" ) );
	}
}
