// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// What the fork's PrisonExpress and BossRush buffs share (tcpd/actors/buffs/PrisonExpress.kt, BossRush.kt): three
// announcements while the hero is rooted, then the hero is taken down the stairs at once, floor after floor.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PitfallParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

public abstract class TcRush extends Buff {

	{
		revivePersists = true;
	}

	public static final int MAX_ANNOUNCEMENTS = 3;

	protected int announcements = MAX_ANNOUNCEMENTS;

	public int announcements(){
		return announcements;
	}

	//false: the hero was sent down the stairs, the actor loop stops for the level switch. If the stairs can't be taken
	//(a sealed level), the rush tries again next turn: the fork stopped the actor loop anyway and the game hung.
	protected boolean countdown(){
		if (announcements <= 0){
			return !TooCruel.transitionNow(Dungeon.level, LevelTransition.Type.REGULAR_EXIT, true);
		}
		affect(target, Roots.class, Roots.DURATION);
		Levitation lev = target.buff(Levitation.class);
		if (lev != null) lev.detach();
		int pos = target.pos;
		for (int i : PathFinder.NEIGHBOURS9){
			int cell = pos + i;
			if (cell < 0 || cell >= Dungeon.level.length()) continue;
			if (!Dungeon.level.solid[cell] || Dungeon.level.passable[cell]){
				CellEmitter.floor(cell).pour(PitfallParticle.FACTORY4, 0.1f);
			}
		}
		GLog.i(Messages.get(this, "announce_" + announcements));
		announcements--;
		return true;
	}

	protected void land(){
		PixelScene.shake(4f, 1f);
		Roots roots = target.buff(Roots.class);
		if (roots != null) roots.detach();
		prolong(target, Cripple.class, Cripple.DURATION);
		GLog.i(Messages.get(this, "landing"));
	}

	//the rush waits in the Library and in branch levels (the Blackjack shop): there is no way down from those
	//(the fork kept counting there and got stuck in the shop)
	protected boolean waits(){
		return TooCruel.paused() || Dungeon.branch != 0;
	}

	private static final String ANNOUNCEMENTS = "announcements";

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(ANNOUNCEMENTS, announcements);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		announcements = bundle.getInt(ANNOUNCEMENTS);
	}
}
