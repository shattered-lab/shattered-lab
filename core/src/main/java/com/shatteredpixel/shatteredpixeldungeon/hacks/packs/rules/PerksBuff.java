/*
 * Shattered Lab
 * The icon of the "Experienced: perks" rule: it sits among the hero's buffs once a perk is learned, and
 * tapping it lists every perk the hero owns and what it does.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

public class PerksBuff extends Buff {

	{
		type = buffType.POSITIVE;
		revivePersists = true;
	}

	@Override
	public int icon(){
		return BuffIndicator.MOMENTUM;
	}

	@Override
	public void tintIcon(Image icon){
		icon.hardlight(0.15f, 0.7f, 0.5f);
	}

	@Override
	public String name(){
		return Messages.get(this, "name");
	}

	@Override
	public String desc(){
		StringBuilder list = new StringBuilder();
		for (ExpPerks.Perk p : ExpPerks.owned){
			if (list.length() > 0) list.append("\n\n");
			list.append("_").append(p.title()).append(":_ ").append(p.desc());
		}
		if (list.length() == 0) list.append(Messages.get(this, "none"));
		return Messages.get(this, "desc", ExpPerks.owned.size(), list.toString());
	}
}
