/*
 * Shattered Lab, content pack "Experienced: treasure & curiosities".
 * DeterminationShield: from Experienced Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Buff of the scroll of determination (the fork's RageShield): drains enemies in sight into health.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ShadowCaster;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Point;

import java.util.ArrayList;

public class DeterminationShield extends Buff {

	{
		type = buffType.POSITIVE;
		announced = true;
	}

	private int left;
	private int max;

	private static final String LEFT = "left";
	private static final String MAX = "max";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(LEFT, left);
		bundle.put(MAX, max);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		left = bundle.getInt(LEFT);
		max = bundle.getInt(MAX);
	}

	public void set(int amount) {
		left = amount;
		max = amount;
	}

	@Override
	public int icon() {
		return BuffIndicator.ARMOR;
	}

	@Override
	public void tintIcon(Image icon) {
		icon.hardlight(1f, 0f, 0f);
	}

	@Override
	public float iconFadePercent() {
		return Math.max(0, (max - left) / (float) Math.max(1, max));
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString(left);
	}

	@Override
	public String toString() {
		return Messages.get(this, "name");
	}

	@Override
	public String heroMessage() {
		return Messages.get(this, "heromsg");
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", left);
	}

	@Override
	public boolean act() {
		if (target.isAlive()) {
			boolean[] FOV = new boolean[Dungeon.level.length()];
			Point c = Dungeon.level.cellToPoint(target.pos);
			ShadowCaster.castShadow(c.x, c.y, Dungeon.level.width(), FOV, Dungeon.level.losBlocking, 8);

			ArrayList<Char> affected = new ArrayList<>();
			for (int i = 0; i < FOV.length; i++) {
				if (FOV[i]) {
					Char ch = Actor.findChar(i);
					if (ch != null && ch.alignment != target.alignment && ch.alignment != Char.Alignment.NEUTRAL) {
						affected.add(ch);
					}
				}
			}

			for (Char ch : affected) {
				if (left > 0 && target.HP < target.HT) {
					target.sprite.parent.add(new Beam.HealthRay(target.sprite.center(), DungeonTilemap.raisedTileCenterToWorld(ch.pos)));
					float drain = ch.HT / 40f + 1;
					if (Dungeon.level.adjacent(target.pos, ch.pos)) {
						drain = ch.HT / 8f + 1;
					}
					int amount = Math.round(drain);
					ch.damage(amount, this);
					left -= amount;
					Buff.prolong(ch, Amok.class, 2f);
					target.HP = Math.min(target.HP + amount, target.HT);
					target.sprite.showStatus(CharSprite.POSITIVE, Integer.toString(amount));
					if (left <= 0) {
						detach();
						break;
					}
				}
			}
			spend(TICK);
		} else {
			detach();
		}
		return true;
	}

	@Override
	public void fx(boolean on) {
		if (on) target.sprite.add(CharSprite.State.SHIELDED);
		else target.sprite.remove(CharSprite.State.SHIELDED);
	}
}
