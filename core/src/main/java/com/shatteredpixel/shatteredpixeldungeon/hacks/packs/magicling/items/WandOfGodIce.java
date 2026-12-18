/*
 * Shattered Lab, content pack "Magic Ling: items".
 * WandOfGodIce: from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), a fork of Shattered Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.DamageWand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

//a frost bolt that reveals secrets along its path and chills everyone around the target. The fork's
//blizzard blob and its slowing buff are not ported; the chill stands in for them
public class WandOfGodIce extends DamageWand {

	{
		image = MLItemSheet.WAND_GODICE;
		collisionProperties = Ballistica.STOP_TARGET | Ballistica.STOP_SOLID;
	}

	public int min(int lvl){
		return 5 + lvl / 2;
	}

	public int max(int lvl){
		return 5 * lvl + 6;
	}

	@Override
	public void onZap(Ballistica beam) {
		affectMap(beam);
		Char ch = Actor.findChar(beam.collisionPos);
		int dmg = damageRoll() + (buffedLvl() > 4 ? buffedLvl() - 4 : 0);
		if (ch != null){
			wandProc(ch, chargesPerCast());
			ch.damage(dmg, this);
		}
		for (int i : PathFinder.NEIGHBOURS9){
			int cell = beam.collisionPos + i;
			if (cell < 0 || cell >= Dungeon.level.length() || Dungeon.level.solid[cell]) continue;
			CellEmitter.center(cell).burst(SnowParticle.FACTORY, 4);
			Heap heap = Dungeon.level.heaps.get(cell);
			if (heap != null) heap.freeze();
			Char c = Actor.findChar(cell);
			if (c != null && c.isAlive() && c.alignment != Char.Alignment.ALLY && c != curUser){
				//the target gets it for sure, the rest with the fork's 3 in (5+lvl) chance to fail
				if (c == ch || Random.Int(5 + buffedLvl()) >= 3){
					Buff.prolong(c, Chill.class, 2f + buffedLvl() / 3f);
					c.sprite.emitter().burst(Speck.factory(Speck.STAR), 6);
				}
			}
		}
	}

	private void affectMap(Ballistica beam){
		boolean noticed = false;
		for (int c : beam.subPath(0, beam.dist)){
			if (!Dungeon.level.insideMap(c)) continue;
			for (int n : PathFinder.NEIGHBOURS9){
				int cell = c + n;
				if (Dungeon.level.discoverable[cell]) Dungeon.level.mapped[cell] = true;
				int terr = Dungeon.level.map[cell];
				if ((Terrain.flags[terr] & Terrain.SECRET) != 0){
					Dungeon.level.discover(cell);
					GameScene.discoverTile(cell, terr);
					ScrollOfMagicMapping.discover(cell);
					noticed = true;
				}
			}
		}
		if (noticed) Sample.INSTANCE.play(Assets.Sounds.SECRET);
		GameScene.updateFog();
	}

	@Override
	public void fx(Ballistica beam, Callback callback) {
		MagicMissile.boltFromChar(curUser.sprite.parent, MagicMissile.FROST, curUser.sprite, beam.collisionPos, callback);
		Sample.INSTANCE.play(Assets.Sounds.ZAP);
	}

	@Override
	public void onHit(MagesStaff staff, Char attacker, Char defender, int damage) {
		int level = Math.max(0, staff.buffedLvl());
		if (Random.Float() < (level + 1f) / (level + 4f) * procChanceMultiplier(attacker)){
			Buff.prolong(defender, Chill.class, 2f + level / 3f);
		}
	}

	@Override
	public void staffFx(MagesStaff.StaffParticle particle) {
		particle.color(Random.Int(0x00FFFF));
		particle.am = 0.5f;
		particle.setLifespan(1f);
		particle.speed.polar(Random.Float(PointF.G2R), 2f);
		particle.setSize(1f, 2f);
		particle.radiateXY(0.5f);
	}
}
