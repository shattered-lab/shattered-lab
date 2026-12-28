// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's Exterminating (tcpd/actors/buffs/Exterminating.kt), Extermination: the monsters that were on a floor when
// it was made carry this mark. The floor's stairs (and its chasms) don't let the hero leave while one of them lives;
// the last one's death opens what Postpaid Loot locked.
// The fork showed the marked monsters for 2 turns with a mind vision buff of its own and a game edit; here the hero
// gets the Talisman of Foresight's awareness of each of them for 2 turns, which shows the same cells. Monsters that
// joined the hero's side no longer keep the floor sealed (the fork wanted them dead too).
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.Tc;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.blobs.ExterminationItemLock;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.effects.ExterminationIndicator;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TalismanOfForesight;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

public class Exterminating extends Buff implements TcBuffs.PersistHeapNesting {

	public static final float REVEAL_DURATION = 2f;

	private ExterminationIndicator sprite;

	@Override
	public void fx(boolean on){
		if (on){
			if (sprite != null) sprite.killAndErase();
			sprite = null;
			if (target.sprite == null) return;
			sprite = new ExterminationIndicator(target.sprite);
			sprite.hardlight(0.5f, 1f, 2f);
			GameScene.effect(sprite);
		} else if (sprite != null){
			sprite.killAndErase();
			sprite = null;
		}
	}

	@Override
	public void detach(){
		super.detach();
		if (Dungeon.level != null) processExtermination(Dungeon.level);
	}

	@Override
	public void applyNestingEffect(Char target){
		Buff.affect(target, Exterminating.class);
	}

	//a living marked monster that still keeps the floor sealed
	public static boolean counts(Mob mob){
		return mob.isAlive() && mob.alignment != Char.Alignment.ALLY && mob.buff(Exterminating.class) != null;
	}

	//the last marked monster died: Postpaid Loot's items come out
	public static void processExtermination(Level level){
		for (Mob mob : level.mobs){
			if (counts(mob)) return;
		}
		ExterminationItemLock lock = (ExterminationItemLock) level.blobs.get(ExterminationItemLock.class);
		if (lock != null && lock.unlockAll(level)){
			GLog.p(Messages.get(Tc.class, "extermination_complete"));
			Sample.INSTANCE.play(Assets.Sounds.LEVELUP, 0.5f, 1.5f);
		}
	}

	//true when the hero may leave the floor; else the marked monsters show for a moment and the log says how many
	public static boolean exterminationDone(Level level){
		if (!TooCruel.on(Tc.EXTERMINATION)) return true;
		//the last marked monster may have turned to the hero's side instead of dying: what was locked comes out now
		boolean any = false;
		for (Mob mob : level.mobs) if (counts(mob)) any = true;
		if (!any) processExtermination(level);
		int n = 0;
		for (Mob mob : level.mobs){
			if (counts(mob)){
				n++;
				reveal(mob);
			}
		}
		if (n > 0){
			if (n > 1){
				GLog.w(Messages.get(Tc.class, "extermination_lock", n));
			} else {
				GLog.w(Messages.get(Tc.class, "extermination_lock_last"));
			}
			if (Dungeon.hero() != null){
				Dungeon.observe();
				GameScene.updateFog();
				for (Hero h : Party.heroes) h.checkVisibleMobs();
			}
			return false;
		}
		return true;
	}

	//the hero sees the monster and the cells around it for 2 turns (one awareness per monster at a time)
	public static void reveal(Mob mob){
		int id = mob.id();
		heroes:
		for (Hero h : Party.heroes){
			for (TalismanOfForesight.CharAwareness a : h.buffs(TalismanOfForesight.CharAwareness.class)){
				if (a.charID == id) continue heroes;
			}
			Buff.append(h, TalismanOfForesight.CharAwareness.class, REVEAL_DURATION).charID = id;
		}
	}

	//a fall into a chasm of a sealed floor ends somewhere else on the floor
	public static void fallIntoPit(Hero hero){
		ScrollOfTeleportation.teleportChar(hero);
		Chasm.heroLand(hero);
	}
}
