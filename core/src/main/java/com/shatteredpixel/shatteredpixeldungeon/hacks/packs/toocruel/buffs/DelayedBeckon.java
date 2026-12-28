// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's DelayedBeckon (tcpd/actors/buffs/DelayedBeckon.kt): a waiting monster wakes and goes for the hero when its
// count runs out. The count starts when the hero comes within 2 cells in sight, or when something within 2 cells of it
// is hurt. In Your Face starts it at 0: the monster wakes on its first turn. Jack-in-the-box gives it to every mimic.
// The fork woke mimics and statues with methods it added to them; here a hiding mimic stops hiding and a passive
// statue starts wandering before the call, which is what those methods did.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.Bundle;

public class DelayedBeckon extends Buff implements TcBuffs.OnDamageTaken {

	public static final int NOTICE_DISTANCE = 2;
	public static final int NOTICE_TIMEOUT = 2;

	private static final String TICKER = "ticker";

	private int ticker = -1;

	@Override
	public boolean act(){
		//the Library pauses the run's modifiers
		if (TooCruel.paused() || Party.of(this) == null){
			spend(TICK);
			return true;
		}
		if (ticker == 0){
			if (target instanceof Mob){
				Mob t = (Mob) target;
				if (t instanceof Mimic){
					((Mimic) t).stopHiding();
				} else if (t instanceof Statue && t.state == t.PASSIVE){
					t.state = t.WANDERING;
				}
				t.beckon(Party.of(this).pos);
			}
			diactivate();
			return true;
		}
		if (ticker < 0){
			if (Dungeon.level.distance(target.pos, Party.of(this).pos) <= NOTICE_DISTANCE && hasFov(target.pos, Party.of(this).pos)){
				start();
			}
		}
		if (ticker > 0){
			if (target.sprite != null) target.sprite.showStatus(CharSprite.NEUTRAL, ticker + "...");
			ticker--;
		}
		spend(TICK);
		return true;
	}

	public void start(){
		start(NOTICE_TIMEOUT);
	}

	public void start(int delay){
		if (ticker < 0 || ticker > delay) ticker = delay;
	}

	public int ticker(){
		return ticker;
	}

	@Override
	public void onDamageTaken(int damage, Object src){
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])){
			if (Dungeon.level.distance(target.pos, mob.pos) <= NOTICE_DISTANCE && hasFov(target.pos, mob.pos)){
				DelayedBeckon b = mob.buff(DelayedBeckon.class);
				if (b != null) b.start();
			}
		}
	}

	private static boolean hasFov(int a, int b){
		return new Ballistica(a, b, Ballistica.STOP_SOLID | Ballistica.STOP_TARGET).collisionPos == b;
	}

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(TICKER, ticker);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		ticker = bundle.getInt(TICKER);
	}
}
