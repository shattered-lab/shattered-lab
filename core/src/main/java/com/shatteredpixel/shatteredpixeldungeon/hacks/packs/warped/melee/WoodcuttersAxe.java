/*
 * Shattered Lab, content pack "Warped: melee weapons".
 * WoodcuttersAxe: from Warped Pixel Dungeon (GabriWar, GPLv3).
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

public class WoodcuttersAxe extends PackWeapon {

	{
		image = MeleeSheet.WOODCUTTERS_AXE;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 0.9f;

		tier = 2;
		bones = false;
	}

	@Override
	public int STRReq( int lvl ){
		return super.STRReq( lvl ) + 2; //tier 3 strength requirement with tier 2 damage stats
	}

	//a tool, not a duelist's weapon: no ability was ever designed for it
	@Override
	public String targetingPrompt() {
		return null;
	}

	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		GLog.w( Messages.get( MeleeWeapon.class, "ability_cant_use" ) );
	}

	@Override
	public String abilityInfo() {
		return Messages.get( this, "ability_none" );
	}
}
