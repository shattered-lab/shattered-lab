/*
 * Shattered Lab, content pack "Summoning: items".
 * WandOfCrystalBullet: from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Wand: a crystal that bursts into shards, each hitting an enemy next to the impact. The fork's wand had its own level modes and hero-level damage; here it scales with its level like the game's wands, and the enemy at the impact is hit too.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.DamageWand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class WandOfCrystalBullet extends DamageWand {

	{
		image = SummonSheet.WAND_CRYSTAL;
	}

	private static final int[] COLORS = {0xE380E3, 0x9485C9};

	@Override
	public int min(int lvl) {
		return 1 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 6 + 2 * lvl;
	}

	public int shards(int lvl) {
		return Math.min(8, 3 + lvl);
	}

	@Override
	public void onZap(Ballistica bolt) {
		int center = bolt.collisionPos;
		Dungeon.level.pressCell(center);
		Splash.at(center, COLORS[Random.Int(2)], 4 + level() * 2);

		ArrayList<Char> targets = new ArrayList<>();
		for (int i = -1; i < PathFinder.NEIGHBOURS8.length; i++) {
			int c = i < 0 ? center : center + PathFinder.NEIGHBOURS8[i];
			if (c < 0 || c >= Dungeon.level.length()) continue;
			Char ch = Actor.findChar(c);
			if (ch != null && !Party.isHero(ch) && ch.alignment != Char.Alignment.ALLY
					&& !targets.contains(ch) && targets.size() < shards(buffedLvl())) {
				targets.add(ch);
			}
		}

		int charges = chargesPerCast();
		for (Char ch : targets) {
			if (ch.pos != center && ch.sprite != null && ch.sprite.parent != null) {
				((MagicMissile) ch.sprite.parent.recycle(MagicMissile.class)).reset(
						MagicMissile.SHAMAN_PURPLE, center, ch.pos, null);
			}
			wandProc(ch, charges);
			ch.damage(damageRoll(), this);
			if (ch.sprite != null) ch.sprite.burst(COLORS[Random.Int(2)] | 0xFF000000, level() + 3);
		}
		if (!targets.isEmpty()) Sample.INSTANCE.play(Assets.Sounds.SHATTER);
	}

	@Override
	public void fx(Ballistica bolt, Callback callback) {
		MagicMissile.boltFromChar(curUser.sprite.parent, MagicMissile.SHAMAN_PURPLE, curUser.sprite,
				bolt.collisionPos, callback);
		Sample.INSTANCE.play(Assets.Sounds.ZAP);
	}

	@Override
	public void onHit(MagesStaff staff, Char attacker, Char defender, int damage) {
		for (int c : PathFinder.NEIGHBOURS8) {
			Char ch = Actor.findChar(defender.pos + c);
			if (ch != null && ch != attacker && ch.alignment != Char.Alignment.ALLY) {
				ch.damage(Math.round(damage * Random.Float(0.3f, 0.75f)), attacker);
				if (ch.sprite != null) ch.sprite.burst(COLORS[Random.Int(2)] | 0xFF000000, level() + 3);
			}
		}
	}

	@Override
	public String statsDesc() {
		if (levelKnown)
			return Messages.get(this, "stats_desc", min(), max(), shards(buffedLvl()));
		else
			return Messages.get(this, "stats_desc", min(0), max(0), shards(0));
	}

	@Override
	public void staffFx(MagesStaff.StaffParticle particle) {
		particle.color(COLORS[Random.Int(2)]);
		particle.am = 0.5f;
		particle.setLifespan(1f);
		particle.speed.polar(Random.Float(PointF.PI2), 2f);
		particle.setSize(1f, 2f);
		particle.radiateXY(0.5f);
	}
}
