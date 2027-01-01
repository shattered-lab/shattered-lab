/*
 * Shattered Lab, content pack "Antiworld: enemy alchemy".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * EnemyResource: a common or rare material of a family of enemies.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alchemy;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;

public class EnemyResource extends Item {

	private EnemyFamily family;
	private boolean rare;

	{
		stackable = true;
	}

	public EnemyResource(){
		this(EnemyFamily.GENERIC, false);
	}

	public EnemyResource(EnemyFamily family, boolean rare){
		set(family, rare);
	}

	private void set(EnemyFamily family, boolean rare){
		this.family = family;
		this.rare = rare && family.rareKey != null;
		image = this.rare ? family.rareImage : family.image;
	}

	public EnemyFamily family(){
		return family;
	}

	public boolean rare(){
		return rare;
	}

	@Override
	public String name(){
		return Messages.get(EnemyResource.class, rare ? family.rareKey : family.key);
	}

	@Override
	public String desc(){
		return Messages.get(EnemyResource.class, rare ? "rare_desc" : "common_desc");
	}

	@Override
	public boolean isSimilar(Item item){
		return super.isSimilar(item) && ((EnemyResource) item).family == family && ((EnemyResource) item).rare == rare;
	}

	@Override
	public boolean isUpgradable(){
		return false;
	}

	@Override
	public boolean isIdentified(){
		return true;
	}

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put("family", family.name());
		bundle.put("rare", rare);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		set(EnemyFamily.byName(bundle.getString("family")), bundle.getBoolean("rare"));
	}
}
