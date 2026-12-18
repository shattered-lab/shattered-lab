// From Warped Pixel Dungeon by GabriWar (GPLv3), based on Remixed Dungeon by NYRDS.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.spider;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b.SpiderServant;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.Wound;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sungrass;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//ported from Remixed PD: the Spider Queen's trinket. Each use pays a quarter of the
//bearer's max HP (and any sungrass healing) to call a spider servant to their side.
public class SpiderCharm extends Item {

	public static final String AC_USE = "USE";

	private static final ItemSprite.Glowing WHITE = new ItemSprite.Glowing( 0xFFFFFF );

	{
		image = WarpedSpider.SHEET.base;

		defaultAction = AC_USE;
		unique = true;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_USE );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {

		super.execute( hero, action );

		if (action.equals( AC_USE )) {
			//it will not take the last of a life: the price must leave the bearer standing
			if (hero.HP <= hero.HT / 4) {
				GLog.w( Messages.get( this, "too_weak" ) );
				return;
			}
			Wound.hit( hero );
			hero.damage( hero.HT / 4, this );
			Buff.detach( hero, Sungrass.Health.class );

			if (!hero.isAlive()) {
				Dungeon.fail( this );
				GLog.n( Messages.get( this, "ondeath" ) );
				return;
			}

			ArrayList<Integer> spawnPoints = new ArrayList<>();
			for (int i : PathFinder.NEIGHBOURS8) {
				int p = hero.pos + i;
				if (Actor.findChar( p ) == null && Dungeon.level.passable[p]) {
					spawnPoints.add( p );
				}
			}

			if (!spawnPoints.isEmpty()) {
				SpiderServant pet = new Pet();
				pet.pos = Random.element( spawnPoints );
				GameScene.add( pet );
				Actor.addDelayed( new Pushing( pet, hero.pos, pet.pos ), -1 );
			}
		}
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return WHITE;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	public static class Pet extends SpiderServant {
		{
			alignment = Alignment.ALLY;
			intelligentAlly = true;
			state = WANDERING;
		}
	}
}
