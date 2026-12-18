/*
 * Shattered Lab, content pack "Experienced: treasure & curiosities".
 * OsmiridiumShield: from Experienced Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Buff of the osmiridium plate: blocks all damage for a few seconds and heals for half of it. The fork checks for it in Char.damage; here it is a shield buff.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ShieldBuff;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

public class OsmiridiumShield extends ShieldBuff {

	public static final float DURATION = 9f;

	private float left = DURATION;

	{
		type = buffType.POSITIVE;
		announced = true;
		//used before any other shield
		shieldUsePriority = 3;
		detachesAtZero = false;
	}

	//reports a token shield so that the game asks this buff first; only its timer ends it
	@Override
	public int shielding() {
		return 1;
	}

	@Override
	public int absorbDamage(int dmg) {
		//blocks the hit and turns half of it into healing (the fork lets it go past max HP; here it stops there)
		int heal = Math.min(dmg / 2, target.HT - target.HP);
		if (heal > 0) {
			target.HP += heal;
			target.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
		}
		return 0;
	}

	public void extendDuration() {
		left = DURATION;
	}

	@Override
	public boolean act() {
		left -= TICK;
		if (left <= 0) {
			detach();
		} else {
			spend(TICK);
		}
		return true;
	}

	@Override
	public int icon() {
		return BuffIndicator.ARMOR;
	}

	@Override
	public float iconFadePercent() {
		return Math.max(0, (DURATION - left) / DURATION);
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString((int) Math.ceil(left));
	}

	@Override
	public void fx(boolean on) {
		if (on) target.sprite.add(CharSprite.State.SHIELDED);
		else target.sprite.remove(CharSprite.State.SHIELDED);
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", (int) Math.ceil(left));
	}

	private static final String LEFT = "left";

	@Override
	public void storeInBundle(com.watabou.utils.Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(LEFT, left);
	}

	@Override
	public void restoreFromBundle(com.watabou.utils.Bundle bundle) {
		super.restoreFromBundle(bundle);
		left = bundle.getFloat(LEFT);
	}
}
