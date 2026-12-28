/*
 * Shattered Lab, content pack "Experienced: treasure & curiosities".
 * WandOfEarthblast: from Experienced Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Wand of avalanche: a cone of falling rock that digs through walls and stuns. In the fork it is made in alchemy only; here it is a plain wand.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.DamageWand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Camera;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.ColorMath;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class WandOfEarthblast extends DamageWand {

	{
		image = LootSheet.WAND_EARTHBLAST;
		collisionProperties = Ballistica.STOP_TARGET;
	}

	@Override
	public int min(int lvl) {
		return (6 + lvl * 3) * chargesPerCast();
	}

	@Override
	public int max(int lvl) {
		return (30 + 6 * lvl) * chargesPerCast();
	}

	ConeAOE cone;

	@Override
	public void onZap(Ballistica bolt) {
		ArrayList<Char> affectedChars = new ArrayList<>();
		boolean mapChanged = false;
		for (int cell : cone.cells) {
			//ignore caster cell
			if (cell == bolt.sourcePos || com.shatteredpixel.shatteredpixeldungeon.coop.CoopRules.spared(curUser, Actor.findChar(cell))) continue;

			CellEmitter.bottom(cell).burst(Speck.factory(Speck.ROCK), 10);
			//the rockfall flattens plain walls, but never the level's edge or its stairs
			int t = Dungeon.level.map[cell];
			if ((t == Terrain.WALL || t == Terrain.WALL_DECO)
					&& Dungeon.level.insideMap(cell)
					&& !Dungeon.bossLevel() //boss arenas keep their walls
					&& cell != Dungeon.level.entrance() && cell != Dungeon.level.exit()) {
				Level.set(cell, Terrain.EMPTY);
				mapChanged = true;
			}
			Char ch = Actor.findChar(cell);
			if (ch != null) affectedChars.add(ch);
		}
		if (mapChanged) {
			Dungeon.level.buildFlagMaps();
			Dungeon.level.cleanWalls();
			GameScene.updateMap();
			Dungeon.observe();
		}

		int charges = chargesPerCast();
		for (Char ch : affectedChars) {
			float dmg = damageRoll();
			switch (Dungeon.level.distance(ch.pos, Dungeon.hero().pos)) {
				case 0: case 1: case 2: case 3: case 4: dmg *= 0.66f; break;
				case 5: case 6: dmg *= 0.33f; break;
				case 7: case 8: dmg *= 0.16f; break;
				case 9: case 10: case 11: dmg *= 0.1f; break;
				default: dmg *= 0.04f; break;
			}
			wandProc(ch, charges);
			ch.damage(Math.round(dmg), this);
			if (ch.isAlive()) {
				Buff.affect(ch, Paralysis.class, Paralysis.DURATION * charges);
			}
		}

		Sample.INSTANCE.play(Assets.Sounds.ROCKS);
		Camera.main.shake(3, 0.7f);
	}

	@Override
	public void onHit(MagesStaff staff, Char attacker, Char defender, int damage) {
		//acts like the stunning enchantment
		new EarthBlastOnHit().proc(staff, attacker, defender, damage);
	}

	private static class EarthBlastOnHit extends Weapon.Enchantment {

		@Override
		protected float procChanceMultiplier(Char attacker) {
			return Wand.procChanceMultiplier(attacker);
		}

		@Override
		public ItemSprite.Glowing glowing() {
			return null;
		}

		@Override
		public int proc(Weapon weapon, Char attacker, Char defender, int damage) {
			int level = Math.max(0, weapon.buffedLvl());
			// lvl 0 - 14%
			// lvl 1 - 19%
			// lvl 2 - 22%
			float procChance = (level / 2f + 1f) / (level + 7f) * procChanceMultiplier(attacker);
			if (Random.Float() < procChance) {
				float powerMulti = Math.max(1f, procChance);
				Buff.affect(defender, Paralysis.class, 2 * powerMulti);
				Buff.detach(defender, Paralysis.ParalysisResist.class);
				com.shatteredpixel.shatteredpixeldungeon.effects.Splash.at(defender.sprite.center(),
						Random.Int(6) == 0 ? ColorMath.random(0xA4E8C8, 0x4C8B68) :
								ColorMath.random(0xB88865, 0x4A3524), 8);
			}
			return damage;
		}
	}

	@Override
	public void fx(Ballistica bolt, Callback callback) {
		int d = 3 + (chargesPerCast() - 1);
		int dist = Math.min(bolt.dist, d);
		cone = new ConeAOE(bolt, d, 90, collisionProperties);

		//cast to cells at the tip, rather than all cells, better performance
		for (Ballistica ray : cone.outerRays) {
			((MagicMissile) curUser.sprite.parent.recycle(MagicMissile.class)).reset(
					MagicMissile.EARTH_CONE,
					curUser.sprite,
					ray.path.get(ray.dist),
					null);
		}

		//final zap at half distance, for timing of the actual wand effect
		MagicMissile.boltFromChar(curUser.sprite.parent,
				MagicMissile.EARTH,
				curUser.sprite,
				bolt.path.get(dist / 2),
				callback);
		Sample.INSTANCE.play(Assets.Sounds.ZAP);
		Sample.INSTANCE.play(Assets.Sounds.ROCKS);
	}

	@Override
	protected int chargesPerCast() {
		//consumes 30% of current charges, rounded up, with a minimum of one
		return Math.max(1, (int) Math.ceil(curCharges * 0.3d));
	}

	@Override
	public String statsDesc() {
		if (levelKnown)
			return Messages.get(this, "stats_desc", chargesPerCast(), min(), max());
		else
			return Messages.get(this, "stats_desc", chargesPerCast(), min(0), max(0));
	}

	@Override
	public void staffFx(MagesStaff.StaffParticle particle) {
		particle.color(ColorMath.random(0xB88865, 0x4C8B68));
		particle.am = 0.5f;
		particle.setLifespan(0.75f);
		particle.acc.set(0, -6);
		particle.setSize(1.25f, 3f);
		particle.shuffleXY(0.55f);
		float dst = Random.Float(11f);
		particle.x -= dst;
		particle.y += dst;
	}
}
