/*
 * Shattered Lab, content pack "Warped: armor, magic & bags".
 * Nomnom: from Warped Pixel Dungeon (GabriWar, GPLv3). A chance to devour the enemy outright, healing
 * and feeding the wielder.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.armory.enchants;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.utils.Random;

public class Nomnom extends Weapon.Enchantment {

	private static ItemSprite.Glowing RED = new ItemSprite.Glowing( 0xCC2266 );

	@Override
	public int proc( Weapon weapon, Char attacker, Char defender, int damage ){
		int level = Math.max( 0, weapon.buffedLvl() * 3 );
		// lvl 0 - 25%
		// lvl 1 ~ 27%
		// lvl 2 ~ 29%
		float procChance = (level + 25f) / (level + 100f) * procChanceMultiplier( attacker );
		//bosses and minibosses can't be eaten whole: their fights have phases and scripts (Shattered Lab change)
		boolean edible = !defender.properties().contains( Char.Property.BOSS )
				&& !defender.properties().contains( Char.Property.MINIBOSS );
		if (edible && Random.Float() < procChance){
			defender.damage( defender.HP, this );
			int maxValue = Math.round( damage * (level + 2) / (float)(level + 3) );
			int effValue = Math.min( Random.IntRange( 0, maxValue ), attacker.HT - attacker.HP );
			if (effValue > 0){
				attacker.HP += effValue;
				attacker.sprite.emitter().start( Speck.factory( Speck.HEALING ), 0.4f, 1 );
				attacker.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( effValue ), FloatingText.HEALING );
			}
			Hunger hunger = attacker.buff( Hunger.class );
			if (hunger != null){
				hunger.satisfy( maxValue );
				SpellSprite.show( attacker, SpellSprite.FOOD );
			}
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing(){
		return RED;
	}
}
