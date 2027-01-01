/*
 * Shattered Lab, content pack "Antiworld: enemy alchemy".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * EnemyCounterPotion: a flask to throw. It hits every enemy on 3x3 cells, each at full strength, with what its
 * family of enemies fears; the concentrated one is stronger and adds a second effect. It is never drunk.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alchemy;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.archaeologist.ArchaeologistRewards;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

public class EnemyCounterPotion extends ArchaeologistRewards.KnownPotion {

	static {
		mustThrowPots.add(EnemyCounterPotion.class);
	}

	private EnemyFamily family = EnemyFamily.RODENT;
	private boolean enhanced;

	public EnemyCounterPotion(){}

	public EnemyCounterPotion(EnemyFamily family, boolean enhanced){
		set(family, enhanced);
	}

	private void set(EnemyFamily family, boolean enhanced){
		//the remnants of no family make no flask
		this.family = family == EnemyFamily.GENERIC ? EnemyFamily.RODENT : family;
		this.enhanced = enhanced;
		image = picture();
	}

	@Override
	protected int picture(){
		return enhanced ? AlchemySheet.COUNTER_ENHANCED : AlchemySheet.COUNTER;
	}

	public EnemyFamily family(){
		return family;
	}

	public boolean enhanced(){
		return enhanced;
	}

	@Override
	public String defaultAction(){
		return AC_THROW;
	}

	@Override
	public ArrayList<String> actions(Hero hero){
		ArrayList<String> actions = super.actions(hero);
		actions.remove(AC_DRINK);
		return actions;
	}

	@Override
	public void execute(Hero hero, String action){
		if (!AC_DRINK.equals(action)) super.execute(hero, action);
	}

	@Override
	public String name(){
		return Messages.get(EnemyCounterPotion.class, (enhanced ? "enhanced_name_" : "name_") + family.key);
	}

	@Override
	public String desc(){
		return Messages.get(EnemyCounterPotion.class, enhanced ? "enhanced_desc" : "desc", Messages.get(EnemyResource.class, family.key));
	}

	@Override
	public void apply(Hero hero){
		shatter(hero.pos);
	}

	@Override
	public void shatter(int cell){
		splash(cell);
		if (Dungeon.level.heroFOV[cell]){
			GLog.i(Messages.get(Potion.class, "shatter"));
			Sample.INSTANCE.play(Assets.Sounds.SHATTER);
		}
		for (int offset : PathFinder.NEIGHBOURS9){
			int c = cell + offset;
			if (!Dungeon.level.insideMap(c) || Dungeon.level.solid[c]) continue;
			Char target = Actor.findChar(c);
			if (target != null && target.isAlive() && target.alignment == Char.Alignment.ENEMY) affect(target);
		}
	}

	private void affect(Char t){
		switch (family){
			case RODENT:
				if (!hurt(t, 7, 12)) return;
				Buff.affect(t, Bleeding.class).set(enhanced ? 12 : 7);
				if (enhanced) Buff.affect(t, Poison.class).set(6);
				break;
			case GNOLL:
				if (!hurt(t, 8, 14)) return;
				Buff.prolong(t, Cripple.class, enhanced ? 14 : 8);
				if (enhanced) Buff.prolong(t, Blindness.class, 8);
				break;
			case SKELETON:
				if (!hurt(t, 9, 16)) return;
				Buff.affect(t, Burning.class).reignite(t, enhanced ? 6f : 3f);
				if (enhanced) Buff.prolong(t, Cripple.class, 8);
				break;
			case SPIDER:
				if (!hurt(t, 7, 12)) return;
				Buff.prolong(t, Chill.class, enhanced ? 14 : 8);
				if (enhanced) Buff.prolong(t, Paralysis.class, 3);
				break;
			case DEMON:
				if (!hurt(t, 9, 16)) return;
				Buff.prolong(t, Weakness.class, enhanced ? 14 : 8);
				if (enhanced) Buff.prolong(t, Vulnerable.class, 10);
				break;
			case UNDEAD:
				if (!hurt(t, 9, 16)) return;
				Buff.affect(t, Burning.class).reignite(t, enhanced ? 6f : 3f);
				if (enhanced) Buff.affect(t, Corrosion.class).set(5, 3);
				break;
			case CONSTRUCT:
				if (!hurt(t, 8, 14)) return;
				Buff.affect(t, Corrosion.class).set(enhanced ? 7 : 4, enhanced ? 4 : 2);
				if (enhanced) Buff.prolong(t, Paralysis.class, 3);
				break;
			case ELEMENTAL:
				if (!hurt(t, 8, 14)) return;
				Buff.prolong(t, Chill.class, enhanced ? 16 : 10);
				if (enhanced) Buff.prolong(t, Paralysis.class, 3);
				break;
			default:
				break;
		}
	}

	//true if it lives
	private boolean hurt(Char t, int plain, int concentrated){
		t.damage(enhanced ? concentrated : plain, this);
		return t.isAlive();
	}

	@Override
	public boolean isSimilar(Item item){
		return super.isSimilar(item) && ((EnemyCounterPotion) item).family == family && ((EnemyCounterPotion) item).enhanced == enhanced;
	}

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put("family", family.name());
		bundle.put("enhanced", enhanced);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		set(EnemyFamily.byName(bundle.getString("family")), bundle.getBoolean("enhanced"));
	}
}
