/*
 * Shattered Lab, content pack "Experienced: arena".
 * TicketToArena: from Experienced Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Takes the hero to the arena and remembers where from; used again in the arena, it takes the hero back
 * there and is spent.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.arena;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class TicketToArena extends Item {

	public static final String AC_USE = "USE";

	{
		image = ArenaSheet.TICKET;
		stackable = true;
		defaultAction = AC_USE;
	}

	//where the hero came from (depth -1: nowhere yet)
	public int depth = -1;
	public int branch = 0;
	public int pos = -1;

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_USE);
		return actions;
	}

	private static boolean inArena(){
		return Dungeon.branch == ArenaBranch.ID;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (!action.equals(AC_USE)) return;

		if (!inArena()){
			if (!Dungeon.interfloorTeleportAllowed()){
				GLog.w(Messages.get(this, "preventing"));
				return;
			}
			depth = Dungeon.depth;
			branch = Dungeon.branch;
			pos = hero.pos;
			travel();
			InterlevelScene.curTransition = new LevelTransition(Dungeon.level, -1, LevelTransition.Type.BRANCH_EXIT,
					ArenaBranch.DEPTH, ArenaBranch.ID, LevelTransition.Type.BRANCH_ENTRANCE);
			InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
			Game.switchScene(InterlevelScene.class);
		} else {
			if (depth < 0){
				GLog.w(Messages.get(this, "no_stub"));
				return;
			}
			int d = depth, b = branch, p = pos;
			depth = -1;
			detach(hero.belongings.backpack);
			travel();
			InterlevelScene.mode = InterlevelScene.Mode.RETURN;
			InterlevelScene.returnDepth = d;
			InterlevelScene.returnBranch = b;
			InterlevelScene.returnPos = p;
			Game.switchScene(InterlevelScene.class);
		}
	}

	private void travel(){
		Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
		Level.beforeTransition();
		Invisibility.dispel();
	}

	@Override
	public String desc() {
		String desc = super.desc();
		if (depth >= 0){
			desc += "\n\n" + Messages.get(this, "desc_stub", depth);
		}
		return desc;
	}

	@Override
	public int value() {
		return 210 * quantity;
	}

	private static final String DEPTH = "depth";
	private static final String BRANCH = "branch";
	private static final String POS = "pos";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(DEPTH, depth);
		bundle.put(BRANCH, branch);
		bundle.put(POS, pos);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		depth = bundle.contains(DEPTH) ? bundle.getInt(DEPTH) : -1;
		branch = bundle.getInt(BRANCH);
		pos = bundle.contains(POS) ? bundle.getInt(POS) : -1;
	}
}
