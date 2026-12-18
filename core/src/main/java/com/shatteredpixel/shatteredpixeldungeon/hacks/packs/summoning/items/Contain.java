/*
 * Shattered Lab, content pack "Summoning: items".
 * Contain: from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Spell: traps a weak enemy inside itself; cast again to let it out, amok for a short time. The fork judged the catch by corruption resistance, which this game no longer has: weaker (more wounded) enemies are caught more often, a failed catch costs the enemy half its health.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.TargetedSpell;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.TargetHealthIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class Contain extends TargetedSpell {

	{
		image = SummonSheet.CONTAIN;
	}

	public Mob containedMob = null;
	//a saved mob stays in its bundle until it is let out: it is rebuilt only then, when the level exists
	private Bundle pending = null;
	private String mobName = null;

	private boolean full() {
		return containedMob != null || pending != null;
	}

	@Override
	protected void affectTarget(Ballistica bolt, Hero hero) {
		Char ch = Actor.findChar(bolt.collisionPos);
		if (ch instanceof Mob) {
			Mob mob = (Mob) ch;
			if (!full() && mob.alignment == Char.Alignment.ENEMY
					&& !mob.properties().contains(Char.Property.BOSS)
					&& !mob.properties().contains(Char.Property.MINIBOSS)
					&& !mob.properties().contains(Char.Property.IMMOVABLE)) {
				float hp = mob.HP / (float) mob.HT;
				if (Random.Float() >= hp * hp) {
					//the spell used up goes, and a new one, holding the mob, takes its place
					Contain full = new Contain();
					full.containedMob = mob;
					full.mobName = mob.name();
					Dungeon.level.mobs.remove(mob);
					mob.sprite.killAndErase();
					mob.state = mob.PASSIVE;
					Actor.remove(mob);
					TargetHealthIndicator.instance.target(null);
					for (int i = 0; i < 3; i++) Sample.INSTANCE.play(Assets.Sounds.HIT);
					full.collect();
				} else {
					mob.damage(Math.round(mob.HP * 0.5f), hero);
				}
				onSpellused();
				return;
			}
		} else if (ch == null && Dungeon.level.passable[bolt.collisionPos]) {
			//cast with a mob inside: let it out
			if (full()) {
				if (containedMob == null) {
					Bundle holder = new Bundle();
					holder.put(MOB, pending);
					containedMob = (Mob) holder.get(MOB);
				}
				Mob mb = containedMob;
				containedMob = null;
				pending = null;
				mobName = null;
				mb.pos = bolt.collisionPos;
				GameScene.add(mb);
				ScrollOfTeleportation.appear(mb, bolt.collisionPos);
				Dungeon.level.occupyCell(mb);
				mb.state = mb.WANDERING;
				Actor.fixTime();
				Buff.affect(mb, Amok.class, 6f);
				Sample.INSTANCE.play(Assets.Sounds.MIMIC);
				onSpellused();
				return;
			}
		}
		GLog.i(Messages.get(this, "nothing"));
	}

	@Override
	public boolean isSimilar(com.shatteredpixel.shatteredpixeldungeon.items.Item item) {
		return super.isSimilar(item) && !full() && !((Contain) item).full();
	}

	@Override
	public int value() {
		return 40 * quantity;
	}

	@Override
	public int energyVal() {
		return 6 * quantity;
	}

	private static final ItemSprite.Glowing RED = new ItemSprite.Glowing(0xFF002A, 0.5f);

	@Override
	public ItemSprite.Glowing glowing() {
		return full() ? RED : null;
	}

	private static final String MOB = "mob";
	private static final String NAME = "mob_name";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		if (containedMob != null) {
			bundle.put(MOB, containedMob);
			bundle.put(NAME, containedMob.name());
		} else if (pending != null) {
			bundle.put(MOB, pending);
			bundle.put(NAME, mobName);
		}
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(MOB)) {
			pending = bundle.getBundle(MOB);
			mobName = bundle.getString(NAME);
		}
	}

	@Override
	public String desc() {
		String desc = super.desc();
		if (full()) {
			desc += "\n\n" + Messages.get(this, "desc_mob", containedMob != null ? containedMob.name() : mobName);
		}
		return desc;
	}
}
