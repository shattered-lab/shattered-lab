/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (items/scrolls/ScrollOfAttunement.java). A stand-alone scroll here (the fork's was one of the regular
 * scrolls): always known, fixed look, in no identification list.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.Summon;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

//empowers the hero's summons in sight (Empowered) and weakens the enemies in sight
public class ScrollOfAttunement extends Scroll {

	{
		image = StaffSheet.SCROLL_ATTUNEMENT;
	}

	@Override
	public void reset(){
		super.reset();
		image = StaffSheet.SCROLL_ATTUNEMENT;
	}

	@Override
	public boolean isKnown(){
		return true;
	}

	@Override
	public void doRead(){
		detach(curUser.belongings.backpack);
		new Flare(5, 32).color(0xFFFFFF, true).show(curUser.sprite, 2f);
		Sample.INSTANCE.play(Assets.Sounds.READ);
		Sample.INSTANCE.play(Assets.Sounds.LULLABY);
		Invisibility.dispel();

		int count = 0;
		Mob affected = null;
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])){
			if (!Dungeon.level.heroFOV[mob.pos] || !mob.isAlive()) continue;
			if (mob instanceof Summon){
				Buff.prolong(mob, Empowered.class, Empowered.DURATION);
				count++;
				affected = mob;
			} else if (mob.alignment == Char.Alignment.ENEMY){
				Buff.prolong(mob, Weakness.class, Weakness.DURATION / 4f);
			}
		}
		if (count == 0) GLog.i(Messages.get(this, "none"));
		else if (count == 1) GLog.i(Messages.get(this, "one", affected.name()));
		else GLog.i(Messages.get(this, "many"));

		identify();
		readAnimation();
	}

	@Override
	public int value(){
		return 50 * quantity;
	}
}
