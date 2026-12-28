/*
 * Shattered Lab, content pack "Sprouted: dew".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * what the tinkerers share (F actors/mobs/npcs/Tinkerer1 and Tinkerer3). A tinkerer stands still behind a
 * magical shield: nothing hurts him and no spell takes hold of him. Bring him a toadstool while you carry a dew
 * vial and he upgrades the vial (offer); without a toadstool he asks for one, and without a vial he only marvels
 * at the dungeon. Once he has upgraded the vial he vanishes.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest;
import com.watabou.noosa.Game;

public abstract class Tinkerer extends NPC {

	{
		spriteClass = TinkererSprite.class;

		properties.add( Property.IMMOVABLE );
	}

	//the window of the vial upgrade, for a hero who brought a toadstool
	protected abstract void offer( Toadstool toadstool );

	@Override
	public int defenseSkill( Char enemy ) {
		return INFINITE_EVASION;
	}

	@Override
	public void damage( int dmg, Object src ) {
		//the shield takes it
	}

	@Override
	public boolean add( Buff buff ) {
		return false;
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	public boolean interact( Char c ) {
		sprite.turnTo( pos, c.pos );

		if (!(c instanceof Hero)) {
			return true;
		}
		Hero hero = (Hero) c;

		final Toadstool toadstool = hero.belongings.getItem( Toadstool.class );
		boolean vial = hero.belongings.getItem( DewVial.class ) != null;
		if (toadstool != null && vial) {
			Game.runOnRenderThread( () -> offer( toadstool ) );
		} else {
			final String msg = Messages.get( this, vial ? "need_mushroom" : "greeting" );
			Game.runOnRenderThread( () -> GameScene.show( new WndQuest( Tinkerer.this, msg ) ) );
		}
		return true;
	}

	//the toadstool is given and the tinkerer goes his way (F WndTinkerer.selectUpgrade)
	protected void finish( String farewell ) {
		Hero hero = Dungeon.hero();
		Toadstool t = hero.belongings.getItem( Toadstool.class );
		if (t != null) t.detach( hero.belongings.backpack );
		yell( farewell );
		destroy();
		if (sprite != null) sprite.die();
	}

	protected static String heroName() {
		return Messages.titleCase( Dungeon.hero().name() );
	}
}
