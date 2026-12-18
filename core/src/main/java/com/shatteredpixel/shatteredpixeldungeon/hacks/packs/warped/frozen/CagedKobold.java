/*
 * Shattered Lab, content pack "Warped: Frozen Caves".
 * CagedKobold: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon by Evan
 * Debenham), which took it from Remixed Dungeon's ice caves (NYRDS). A kobold locked in a frozen cage on
 * the branch's first floor; it trades its candle for the ice key that the guardian core two floors down
 * carries.
 *
 * Changes from the fork: the quest state lives in the kobold (the floor is made once per run), no journal
 * landmark (the game's landmarks are a fixed list). The candle is the "Warped: wands, rings, artifacts &
 * bombs" candle of mind vision while that pack is on; otherwise the kobold gives its supplies (two potions
 * of mind vision and a scroll of magic mapping).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.frozen;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.arcana.CandleOfMindVision;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfMindVision;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class CagedKobold extends NPC {

	{
		spriteClass = FrozenSprites.CagedKoboldSprite.class;

		properties.add(Property.IMMOVABLE);
	}

	//the hero has heard what it wants
	public boolean given = false;

	@Override
	public int defenseSkill(Char enemy) {
		return INFINITE_EVASION;
	}

	@Override
	public void damage(int dmg, Object src) {
		//the cage takes it
	}

	//no spell takes hold of it in its cage (a charmed or terrified kobold would walk off with it)
	@Override
	public boolean add(Buff buff) {
		return false;
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	public boolean interact(Char c) {
		sprite.turnTo(pos, c.pos);

		if (!(c instanceof Hero)) {
			return true;
		}
		Hero hero = (Hero) c;

		IceKey key = hero.belongings.getItem(IceKey.class);
		if (key != null) {
			key.detach(hero.belongings.backpack);
			boolean candle = FrozenBranch.packOn("warped_arcana");
			for (Item it : reward(candle)) {
				if (!it.collect()) Dungeon.level.drop(it, hero.pos).sprite.drop();
			}
			final String end = Messages.get(this, candle ? "end" : "end_supplies");
			Game.runOnRenderThread(() -> GameScene.show(new WndQuest(CagedKobold.this, end)));
			CellEmitter.get(pos).start(Speck.factory(Speck.LIGHT), 0.2f, 3);

			destroy();
			sprite.die();
		} else if (given) {
			GLog.i(Messages.get(this, "reminder"));
		} else {
			Game.runOnRenderThread(() -> GameScene.show(new WndQuest(CagedKobold.this, Messages.get(CagedKobold.this, "intro"))));
			given = true;
		}
		return true;
	}

	static ArrayList<Item> reward(boolean candle) {
		ArrayList<Item> out = new ArrayList<>();
		if (candle) {
			out.add(new CandleOfMindVision().identify());
		} else {
			out.add(new PotionOfMindVision().quantity(2));
			out.add(new ScrollOfMagicMapping());
		}
		return out;
	}

	private static final String GIVEN = "given";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(GIVEN, given);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		given = bundle.getBoolean(GIVEN);
	}
}
