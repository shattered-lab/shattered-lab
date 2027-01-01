/*
 * Shattered Lab, content pack "Antiworld: enemy alchemy".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * EnemyExtract: drunk, it makes a hero better against a family of enemies until the end of the run (EnemyAlchemy).
 * Change from the fork: its message was in Russian only.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alchemy;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.archaeologist.ArchaeologistRewards;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

public class EnemyExtract extends ArchaeologistRewards.KnownPotion {

	private EnemyFamily family = EnemyFamily.GENERIC;
	private boolean quintessence;

	public EnemyExtract(){}

	public EnemyExtract(EnemyFamily family, boolean quintessence){
		set(family, quintessence);
	}

	private void set(EnemyFamily family, boolean quintessence){
		this.family = family;
		this.quintessence = quintessence;
		image = picture();
	}

	@Override
	protected int picture(){
		return quintessence ? AlchemySheet.QUINTESSENCE : AlchemySheet.EXTRACT;
	}

	public EnemyFamily family(){
		return family;
	}

	public boolean quintessence(){
		return quintessence;
	}

	@Override
	public String name(){
		return Messages.get(EnemyExtract.class, quintessence ? "quint_name" : "extract_name", Messages.get(EnemyResource.class, family.key));
	}

	@Override
	public String desc(){
		return Messages.get(EnemyExtract.class, quintessence ? "quint_desc" : "extract_desc");
	}

	@Override
	public void apply(Hero hero){
		EnemyAlchemy.drink(hero, family, quintessence);
		GLog.p(Messages.get(EnemyExtract.class, "drunk", name()));
	}

	@Override
	public boolean isSimilar(Item item){
		return super.isSimilar(item) && ((EnemyExtract) item).family == family && ((EnemyExtract) item).quintessence == quintessence;
	}

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put("family", family.name());
		bundle.put("quintessence", quintessence);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		set(EnemyFamily.byName(bundle.getString("family")), bundle.getBoolean("quintessence"));
	}
}
