/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F items/SewersKey, PrisonKey, CavesKey, CityKey: four copies of one class): the ancient keys.
 * OPEN PORTAL on a floor of the main dungeon (or in the Library) takes the hero to the key's level, built anew;
 * OPEN PORTAL there brings the hero back to the same floor and cell. Leaving, the hero gives back what belongs
 * to that level, the key stays behind on it, and big kill counts earn a reward (handed over on arrival).
 * Elsewhere a strong aura stops the key, and the turn is lost.
 * Port notes:
 * - the fork allowed depths 2 to 24 of its dungeon, which has no other branches; Lab allows every floor of the
 *   main dungeon from the Library to floor 25 except the boss floors and sealed (locked) levels, and no other
 *   branch: almost all of them bar travel between floors, and the arenas would break;
 * - the fork took every forest dart or holy hand grenade the hero had; only those of the level are taken back
 *   (FieldDart, BattleGrenade); fishing bombs come only from the fishing chest, so all of them are taken;
 * - a pet that does not follow no longer stops the key: pets always follow in Lab.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedPortal;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedState;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

public abstract class SproutedKey extends Item {

	public static final String AC_PORT = "PORT";
	public static final float TIME_TO_USE = 1;

	{
		image = KeySheet.ANCIENT_KEY;
		stackable = false;
		unique = true;
	}

	//the depth of branch 20 the key opens
	public abstract int levelDepth();

	//the key's glow (the fork's Glowing)
	protected abstract int glowColor();

	//whether an item of the hero belongs to the key's level and is given back on leaving
	protected boolean levelBound( Item item ) {
		return false;
	}

	//the leaving rewards for the kill counters (s is never null)
	protected abstract void rewards( SproutedState s, ArrayList<Item> out );

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_PORT );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		if (!action.equals( AC_PORT )) {
			super.execute( hero, action );
			return;
		}
		if (onOwnLevel()) {
			hero.spend( TIME_TO_USE );
			hero.busy();
			leave( hero );
		} else if (usableHere()) {
			hero.spend( TIME_TO_USE );
			hero.busy();
			SproutedPortal.go( hero, SproutedBranch.ID, levelDepth(), true );
		} else {
			hero.spend( TIME_TO_USE );
			GLog.w( Messages.get( SproutedKey.class, "preventing" ) );
		}
	}

	public boolean onOwnLevel() {
		return Dungeon.branch == SproutedBranch.ID && Dungeon.depth == levelDepth();
	}

	//the main dungeon and the Library, not a boss floor or a sealed level
	public static boolean usableHere() {
		return Dungeon.branch == 0 && Dungeon.depth >= 0 && Dungeon.depth <= 25
				&& !Dungeon.bossLevel() && Dungeon.level != null && !Dungeon.level.locked;
	}

	//back from the key's level: what belongs to it stays, so does the key; the rewards wait for the arrival
	public void leave( Hero hero ) {
		for (Item item : hero.belongings.getAllItems( Item.class )) {
			if (item != this && levelBound( item )) {
				item.detachAll( hero.belongings.backpack );
			}
		}
		Dungeon.level.drop( detachAll( hero.belongings.backpack ), hero.pos ).sprite.drop( hero.pos );
		updateQuickslot();

		SproutedState s = SproutedState.get();
		ArrayList<Item> out = new ArrayList<>();
		rewards( s, out );
		s.keyRewards.addAll( out );

		SproutedPortal.back( hero );
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return new ItemSprite.Glowing( glowColor() );
	}

	@Override
	public String desc() {
		return Messages.get( SproutedKey.class, "desc" );
	}
}
