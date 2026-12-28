/*
 * Shattered Lab, content pack "Summoning: items".
 * WandOfBounceBeams: from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Wand: a beam that pierces everything and bounces off walls. Bounce geometry is written afresh (the fork's Ballistica reflects itself); enemies are left vulnerable instead of the fork's defence debuff.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PurpleParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.DamageWand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class WandOfBounceBeams extends DamageWand {

	{
		image = SummonSheet.WAND_BOUNCE;
		collisionProperties = Ballistica.STOP_SOLID;
	}

	//the beam's pieces: for each, the open cells it crosses; the cell it leaves from is the last of the previous piece
	private ArrayList<ArrayList<Integer>> pieces = new ArrayList<>();
	private ArrayList<Integer> corners = new ArrayList<>();

	public int bounceCount(int lvl) {
		return Math.min(6, 2 + lvl / 2);
	}

	@Override
	public int min(int lvl) {
		return 3 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 8 + 2 * lvl;
	}

	private void trace(Ballistica first) {
		pieces.clear();
		corners.clear();
		int w = Dungeon.level.width();
		boolean[] solid = Dungeon.level.solid;
		int src = first.sourcePos;
		int end = first.path.get(first.path.size() - 1);
		int vx = end % w - src % w, vy = end / w - src / w;
		Ballistica cur = first;
		corners.add(src);
		for (int b = 0; b <= bounceCount(buffedLvl()); b++) {
			ArrayList<Integer> piece = new ArrayList<>();
			int last = cur.sourcePos;
			for (int i = 1; i <= cur.dist && i < cur.path.size(); i++) {
				int c = cur.path.get(i);
				if (solid[c]) break;
				piece.add(c);
				last = c;
			}
			pieces.add(piece);
			corners.add(last);
			if (b == bounceCount(buffedLvl()) || cur.dist >= cur.path.size() || !solid[cur.path.get(cur.dist)]) break;

			int wall = cur.path.get(cur.dist);
			int dx = Integer.signum(wall % w - last % w), dy = Integer.signum(wall / w - last / w);
			boolean flipX, flipY;
			if (dx != 0 && dy != 0) {
				boolean sx = solid[last + dx], sy = solid[last + dy * w];
				flipX = sx || !sy;
				flipY = sy || !sx;
			} else {
				flipX = dx != 0;
				flipY = dy != 0;
			}
			if (flipX) vx = -vx;
			if (flipY) vy = -vy;
			if (vx == 0 && vy == 0) break;
			float s = 12f / Math.max(Math.abs(vx), Math.abs(vy));
			int tx = Math.max(0, Math.min(w - 1, last % w + Math.round(vx * s)));
			int ty = Math.max(0, Math.min(Dungeon.level.height() - 1, last / w + Math.round(vy * s)));
			cur = new Ballistica(last, tx + ty * w, Ballistica.STOP_SOLID);
			if (cur.dist < 1) break;
		}
	}

	@Override
	public void fx(Ballistica beam, Callback callback) {
		trace(beam);
		for (int i = 0; i + 1 < corners.size(); i++) {
			PointF from = i == 0 ? curUser.sprite.center() : DungeonTilemap.raisedTileCenterToWorld(corners.get(i));
			PointF to = DungeonTilemap.raisedTileCenterToWorld(corners.get(i + 1));
			curUser.sprite.parent.add(new Beam.DeathRay(from, to));
		}
		Sample.INSTANCE.play(Assets.Sounds.RAY);
		callback.call();
	}

	@Override
	public void onZap(Ballistica beam) {
		if (pieces.isEmpty()) trace(beam);
		int charges = chargesPerCast();
		for (ArrayList<Integer> piece : pieces) {
			ArrayList<Char> hit = new ArrayList<>();
			for (int c : piece) {
				Char ch = Actor.findChar(c);
				if (ch != null && !Party.isHero(ch) && !hit.contains(ch)) hit.add(ch);
			}
			for (Char ch : hit) {
				wandProc(ch, charges);
				ch.damage(damageRoll(), this);
				if (ch.isAlive()) Buff.prolong(ch, Vulnerable.class, 3f);
				if (ch.sprite != null) ch.sprite.centerEmitter().burst(PurpleParticle.BURST, Random.IntRange(1, 2));
			}
		}
		pieces.clear();
		corners.clear();
	}

	@Override
	public void onHit(MagesStaff staff, Char attacker, Char defender, int damage) {
		if (Random.Int(buffedLvl() + 3) >= 2) {
			Buff.prolong(defender, Vulnerable.class, 2f + buffedLvl() / 2f);
		}
	}

	@Override
	public String statsDesc() {
		if (levelKnown)
			return Messages.get(this, "stats_desc", min(), max(), bounceCount(buffedLvl()));
		else
			return Messages.get(this, "stats_desc", min(0), max(0), bounceCount(0));
	}

	@Override
	public void staffFx(MagesStaff.StaffParticle particle) {
		particle.color(0x220022);
		particle.am = 0.6f;
		particle.setLifespan(1f);
		particle.acc.set(10, -10);
		particle.setSize(0.5f, 3f);
		particle.shuffleXY(1f);
	}
}
