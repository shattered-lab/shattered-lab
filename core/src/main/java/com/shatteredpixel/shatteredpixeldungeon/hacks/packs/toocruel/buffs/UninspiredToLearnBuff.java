// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's UninspiredToLearnBuff (tcpd/actors/buffs/UninspiredToLearnBuff.kt): monsters give no experience, and
// each boss gives three levels' worth.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;

public class UninspiredToLearnBuff extends Buff implements TcBuffs.XpMultiplier, TcBuffs.OnBossSlain {

	{
		//kept through the Imp's vault (Hero.live), as the other hero buffs of the run
		revivePersists = true;
	}

	@Override
	public float xpMultiplier(Class<?> source){
		return source != null && Char.class.isAssignableFrom(source) ? 0f : 1f;
	}

	@Override
	public void onBossSlain(){
		if (!(target instanceof Hero)) return;
		Hero hero = (Hero) target;
		//3 levels worth of experience
		int expToGive = Hero.maxExp(hero.lvl) + Hero.maxExp(hero.lvl + 1) + Hero.maxExp(hero.lvl + 2);
		if (hero.sprite != null){
			hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(expToGive), FloatingText.EXPERIENCE);
		}
		hero.earnExp(expToGive, PotionOfExperience.class);
	}
}
