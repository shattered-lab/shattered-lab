/*
 * Shattered Lab, content pack "Warped: armor, magic & bags".
 * ScrollOfRegrowth: from Warped Pixel Dungeon (GabriWar, GPLv3). Grass and tall grass grow across the
 * whole level, and its layout and secrets are revealed. Always known, a stand-alone scroll.
 * Changed from the fork: it grows grass instead of flooding the level with the fork's water blob.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.armory;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

public class ScrollOfRegrowth extends Scroll {

	{
		image = ArmorySheet.SCROLL_REGROWTH;
		talentChance = 0;
	}

	@Override
	public void reset(){
		super.reset();
		image = ArmorySheet.SCROLL_REGROWTH;
	}

	@Override
	public boolean isKnown(){
		return true;
	}

	@Override
	public void doRead(){
		detach( curUser.belongings.backpack );

		Level level = Dungeon.level;
		boolean noticed = false;
		for (int i = 0; i < level.length(); i++){
			int terr = level.map[i];
			if (level.discoverable[i]){
				level.mapped[i] = true;
				if ((Terrain.flags[terr] & Terrain.SECRET) != 0){
					level.discover( i );
					if (level.heroFOV[i]){
						GameScene.discoverTile( i, terr );
						ScrollOfMagicMapping.discover( i );
						noticed = true;
					}
				}
			}

			int grown = terr;
			if (terr == Terrain.EMPTY || terr == Terrain.EMBERS || terr == Terrain.EMPTY_DECO){
				grown = Random.Int( 3 ) == 0 && Actor.findChar( i ) == null ? Terrain.HIGH_GRASS : Terrain.GRASS;
			} else if (terr == Terrain.GRASS && Random.Int( 3 ) == 0
					&& level.plants.get( i ) == null && Actor.findChar( i ) == null){
				grown = Terrain.HIGH_GRASS;
			}
			if (grown != terr){
				Level.set( i, grown );
				GameScene.updateMap( i );
			}
		}
		Dungeon.observe();
		GameScene.updateFog();

		GLog.i( Messages.get( this, "layout" ) );
		if (noticed) Sample.INSTANCE.play( Assets.Sounds.SECRET );
		SpellSprite.show( curUser, SpellSprite.MAP );
		Sample.INSTANCE.play( Assets.Sounds.READ );
		Invisibility.dispel();

		identify();
		readAnimation();
	}

	@Override
	public int value(){
		return 25 * quantity;
	}
}
