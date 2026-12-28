// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's SafetyBuffer (tcpd/actors/buffs/SafetyBuffer.kt): 10 charges of ancient magic. Every enemy in the hero's
// view is marked; a turn later a charge is spent on it, stunning it for a turn, and the turn after a bolt from the
// sky hits it for 10 damage. Enemies still in view are marked again, until the charges run out.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.util.TcChars;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class SafetyBuffer extends Buff {

	{
		type = buffType.POSITIVE;
		//kept through the Imp's vault (Hero.live), as the other hero buffs of the run
		revivePersists = true;
	}

	private static final String STACKS = "stacks";
	private static final String DAMAGE = "damage";
	public static final int MAX_STACKS = 10;
	public static final int SMITE_DAMAGE = 10;

	public int stacks = MAX_STACKS;
	public int damage = SMITE_DAMAGE;

	public SafetyBuffer refresh(){
		stacks = MAX_STACKS;
		return this;
	}

	public SafetyBuffer set(int damage){
		if (damage > this.damage) this.damage = damage;
		return this;
	}

	@Override
	public boolean act(){
		if (stacks <= 0){
			detach();
			return true;
		}
		//the Library pauses the run's modifiers (its training dummies are no enemies to spend charges on)
		if (TooCruel.paused()){
			spend(TICK);
			return true;
		}

		boolean[] fov = TcChars.updateFov(target);

		ArrayList<Mob> validMobs = new ArrayList<>();
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])){
			if (mob != target
					&& fov[mob.pos]
					&& mob.alignment != Char.Alignment.ALLY
					&& !(mob instanceof NPC)
					&& mob.buff(SafetySmite.class) == null
					&& mob.buff(SafetySmitePrep.class) == null){
				validMobs.add(mob);
			}
		}

		Random.shuffle(validMobs);
		for (Mob mob : validMobs){
			Buff.affect(mob, SafetySmitePrep.class).set(damage);
		}

		spend(TICK);
		return true;
	}

	@Override
	public int icon(){
		return BuffIndicator.WEAPON;
	}

	@Override
	public void tintIcon(Image icon){
		icon.hardlight(0x33FFFF);
	}

	@Override
	public float iconFadePercent(){
		return Math.max(0f, (MAX_STACKS - stacks) / (float) MAX_STACKS);
	}

	@Override
	public String iconTextDisplay(){
		return Integer.toString(stacks);
	}

	@Override
	public String desc(){
		return Messages.get(this, "desc", stacks);
	}

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(STACKS, stacks);
		bundle.put(DAMAGE, damage);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		stacks = bundle.getInt(STACKS);
		if (bundle.contains(DAMAGE)) damage = bundle.getInt(DAMAGE);
	}

	//a marked enemy: a turn later it is stunned and a charge is spent
	public static class SafetySmitePrep extends Buff {

		public int damage = SMITE_DAMAGE;

		public SafetySmitePrep set(int damage){
			this.damage = damage;
			return this;
		}

		@Override
		public boolean act(){
			Hero hero = Party.one(h -> h.buff(SafetyBuffer.class) != null);
			if (hero == null){
				detach();
				return true;
			}
			SafetyBuffer safetyBuff = hero.buff(SafetyBuffer.class);
			if (safetyBuff == null){
				detach();
				return true;
			}
			//an enemy killed before the strike costs no charge (the fork spent one on the body)
			if (safetyBuff.stacks <= 0 || !target.isAlive() || !Dungeon.level.heroFOV[target.pos]){
				detach();
				return true;
			}

			Buff.affect(target, SafetySmite.class).set(damage);
			Buff.affect(target, Paralysis.class, Paralysis.DURATION);
			Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
			if (hero.sprite != null && target.sprite != null && target.sprite.parent != null){
				target.sprite.parent.add(new Lightning(hero.sprite.center(), target.sprite.center(), null));
			}
			safetyBuff.stacks--;
			detach();
			return true;
		}

		@Override
		public boolean attachTo(Char target){
			boolean attached = super.attachTo(target);
			//slight random to mess up ordering of smites
			spend(TICK * Random.Float(1f, 1.01f));
			return attached;
		}

		@Override
		public void storeInBundle(Bundle bundle){
			super.storeInBundle(bundle);
			bundle.put(DAMAGE, damage);
		}

		@Override
		public void restoreFromBundle(Bundle bundle){
			super.restoreFromBundle(bundle);
			if (bundle.contains(DAMAGE)) damage = bundle.getInt(DAMAGE);
		}
	}

	//the bolt from the sky, a turn after the stun
	public static class SafetySmite extends Buff {

		public int damage = SMITE_DAMAGE;

		public SafetySmite set(int damage){
			this.damage = damage;
			return this;
		}

		@Override
		public boolean act(){
			if (!target.isAlive()){
				detach();
				return true;
			}
			Paralysis p = target.buff(Paralysis.class);
			if (p != null) p.detach();
			target.damage(damage, this);

			if (Dungeon.level.heroFOV[target.pos] && target.sprite != null && target.sprite.parent != null){
				PointF origin = target.sprite.center();
				if (target.sprite.camera() != null) origin.y -= target.sprite.camera().screenHeight();
				target.sprite.parent.add(new Lightning(origin, target.sprite.center(), null));
				Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
				Sample.INSTANCE.play(Assets.Sounds.BLAST);
			}
			detach();
			return true;
		}

		@Override
		public boolean attachTo(Char target){
			boolean attached = super.attachTo(target);
			spend(TICK);
			return attached;
		}

		@Override
		public void storeInBundle(Bundle bundle){
			super.storeInBundle(bundle);
			bundle.put(DAMAGE, damage);
		}

		@Override
		public void restoreFromBundle(Bundle bundle){
			super.restoreFromBundle(bundle);
			if (bundle.contains(DAMAGE)) damage = bundle.getInt(DAMAGE);
		}
	}
}
