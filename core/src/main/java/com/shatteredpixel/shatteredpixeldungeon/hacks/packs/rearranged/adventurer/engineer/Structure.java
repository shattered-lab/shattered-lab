/*
 * Shattered Lab, content pack "Re-ARranged: Adventurer".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * A structure the Engineer builds (the fork's Building): an allied, immovable, inorganic NPC that can't be put to sleep, scared
 * or charmed. Talking to it offers to dismantle it.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.engineer;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;

public abstract class Structure extends NPC {

	{
		alignment = Alignment.ALLY;
		state = PASSIVE;

		properties.add(Property.IMMOVABLE);
		properties.add(Property.INORGANIC);

		immunities.add( Sleep.class );
		immunities.add( Terror.class );
		immunities.add( Dread.class );
		immunities.add( AllyBuff.class );
		immunities.add( Amok.class );
	}

	//points the hero has in a talent (0 without a hero, e.g. a building made for the rankings)
	protected static int talent(Talent t){
		return Dungeon.hero() == null ? 0 : Dungeon.hero().pointsInTalent(t);
	}

	//called once when the Engineer puts it up
	public void onBuilt(){
	}

	@Override
	public boolean canInteract(Char c) {
		return true;
	}

	@Override
	public boolean interact( Char c ) {
		if (!Party.isHero(c)){
			return true;
		}
		Game.runOnRenderThread(this::askDismiss);
		return true;
	}

	protected void askDismiss(){
		GameScene.show(new WndOptions( sprite(),
				Messages.get(Structure.class, "dismiss_title"),
				Messages.get(Structure.class, "dismiss_body"),
				Messages.get(Structure.class, "dismiss_confirm"),
				Messages.get(Structure.class, "dismiss_cancel") ){
			@Override
			protected void onSelect(int index) {
				if (index == 0){
					die(null);
				}
			}
		});
	}
}
