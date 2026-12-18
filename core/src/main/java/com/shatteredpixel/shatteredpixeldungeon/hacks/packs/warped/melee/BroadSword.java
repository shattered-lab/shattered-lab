/*
 * Shattered Lab, content pack "Warped: melee weapons".
 * BroadSword: from Warped Pixel Dungeon (GabriWar, GPLv3), via Sprouted Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.effects.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.*;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class BroadSword extends PackWeapon {

	{
		image = MeleeSheet.BROAD_SWORD;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1f;

		tier = 3;
	}

	//a wide arc: the target, and whoever stands on the two cells beside it, all cut in one swing
	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		strike(hero, target, (h, enemy) -> {
			final int boost = augment.damageFactor( 3 + buffedLvl() );
			int w = Dungeon.level.width();
			int dx = (enemy.pos % w) - (h.pos % w), dy = (enemy.pos / w) - (h.pos / w);
			int side = -dy + dx * w;
			boolean any = false;
			for (int c : new int[]{ enemy.pos, enemy.pos + side, enemy.pos - side }){
				if (c < 0 || c >= Dungeon.level.length()) continue;
				Char ch = Actor.findChar( c );
				if (ch == null || ch == h || ch.alignment != Char.Alignment.ENEMY) continue;
				h.belongings.abilityWeapon = BroadSword.this;
				boolean can = h.canAttack( ch );
				if (!can) continue;
				if (h.attack( ch, 1f, boost, Char.INFINITE_ACCURACY )){
					any = true;
					Wound.hit( ch );
					if (!ch.isAlive()) onAbilityKill( h, ch );
				}
			}
			if (any) SpatialSound.play( Assets.Sounds.HIT_SLASH, h, 1f, 0.8f );
			for (int n : PathFinder.NEIGHBOURS8){
				if (Dungeon.level.heroFOV[h.pos + n]) CellEmitter.get( h.pos + n ).burst( Speck.factory( Speck.DUST ), 1 );
			}
		});
	}

	@Override
	public String abilityInfo() {
		return boostInfo(3 + (levelKnown ? buffedLvl() : 0));
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return boostStat(level, 3 + level);
	}
}
