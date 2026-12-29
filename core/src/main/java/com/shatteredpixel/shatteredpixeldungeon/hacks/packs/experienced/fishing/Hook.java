/*
 * Shattered Lab, content pack "Experienced: fishing & smithing".
 * Hook: from Experienced Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon.
 * The float of a fishing rod. Every turn it makes `tries` rolls for a catch, with the loot of a ring of
 * wealth of level `power`. A catch is shown with "!!!" and is lost on the next turn, so reel it in
 * (FishingRod UNCAST) at once. It is an NPC: not in any monster list, and it leaves when the hero cannot see it.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.fishing;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Doom;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfWealth;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collection;

public class Hook extends NPC {

	public int tries;
	public int tier = 1;
	public int power = 0;
	public ArrayList<Item> items = new ArrayList<>();

	//rolls left until the next catch, and consumables left until a piece of equipment
	private float countdown = -1;
	private int toEquip = -1;
	private int unseen = 0;

	//a catch is cut to this many items, so a huge rod cannot flood the level
	private static final int MAX_CATCH = 40;

	{
		spriteClass = HookSprite.class;
		properties.add(Property.IMMOVABLE);
		properties.add(Property.STATIC);
	}

	private static final String TRIES = "tries";
	private static final String TIER = "tier";
	private static final String POWER = "power";
	private static final String ITEMS = "items";
	private static final String COUNTDOWN = "countdown";
	private static final String TO_EQUIP = "to_equip";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(TRIES, tries);
		bundle.put(TIER, tier);
		bundle.put(POWER, power);
		bundle.put(ITEMS, items);
		bundle.put(COUNTDOWN, countdown);
		bundle.put(TO_EQUIP, toEquip);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		tries = bundle.getInt(TRIES);
		tier = bundle.getInt(TIER);
		power = bundle.getInt(POWER);
		countdown = bundle.getFloat(COUNTDOWN);
		toEquip = bundle.getInt(TO_EQUIP);
		items = new ArrayList<>();
		for (Object o : (Collection<?>) bundle.getCollection(ITEMS)){
			if (o instanceof Item) items.add((Item) o);
		}
	}

	@Override
	public void updateSpriteState() {
		super.updateSpriteState();
		if (sprite instanceof HookSprite){
			((HookSprite) sprite).updateTier(tier);
			sprite.place(pos);
		}
	}

	@Override
	public int defenseSkill( Char enemy ) {
		return INFINITE_EVASION;
	}

	@Override
	protected Char chooseEnemy() {
		return null;
	}

	@Override
	public void damage( int dmg, Object src ) {
	}

	@Override
	public boolean reset() {
		return true;
	}

	//the hero pulls the line: the catch, if there is one, comes to the hero
	public void reel(Hero hero){
		for (Item item : items){
			if (com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot.TreasureBag.gold(item, hero)) continue;
			if (item.collect(hero.belongings.backpack)){
				GameScene.pickUp(item, hero.pos);
				GLog.i(Messages.get(Hero.class, "you_now_have", item.name()));
			} else {
				Dungeon.level.drop(item, hero.pos).sprite.drop(pos);
			}
		}
		items.clear();
		die(new Doom());
	}

	@Override
	protected boolean act() {
		if (!items.isEmpty()) {
			items.clear();
			if (sprite != null) new Flare(6, 20).color(0xFF0000, true).show(sprite, 3f);
			Sample.INSTANCE.play( Assets.Sounds.DEGRADE );
		}

		//the line is cut when the hero walks away from it
		if (!Dungeon.level.heroFOV[pos]){
			if (++unseen > 2){
				die(new Doom());
				return true;
			}
		} else {
			unseen = 0;
		}

		ArrayList<Item> catches = fish();
		if (!catches.isEmpty()) {
			items.addAll(catches);
			if (sprite != null){
				RingOfWealth.showFlareForBonusDrop(sprite);
				sprite.showStatus( CharSprite.POSITIVE, "!!!");
			}
			Sample.INSTANCE.play( Assets.Sounds.CHARGEUP );
			spend(1f);
		}
		return super.act();
	}

	//the drop logic of a ring of wealth of level `power`, run `tries` times
	private ArrayList<Item> fish(){
		ArrayList<Item> drops = new ArrayList<>();
		if (countdown < 0 && toEquip < 0){
			countdown = Random.NormalIntRange(0, 20);
			toEquip = Random.NormalIntRange(5, 10);
		}
		countdown -= tries;
		while (countdown <= 0 && drops.size() < MAX_CATCH){
			if (toEquip <= 0){
				drops.add(equipment());
				toEquip = Random.NormalIntRange(5, 10);
			} else {
				drops.add(RingOfWealth.genConsumableDrop(Math.min(power, 15) - 1));
				toEquip--;
			}
			countdown += Random.NormalIntRange(0, 20);
		}
		if (countdown <= 0) countdown = Random.NormalIntRange(0, 20);
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.ExpPerks.fishing(drops); //SHD
		return drops;
	}

	private Item equipment(){
		int level = Math.min(power, 15) - 1;
		Item result;
		//each upgrade of the ring raises the depth the loot is made for by 1
		int floorset = (Dungeon.depth + level)/5;
		switch (Random.Int(5)){
			default: case 0: case 1:
				Weapon w = Generator.randomWeapon(floorset, true);
				if (!w.hasGoodEnchant() && Random.Int(10) < level)      w.enchant();
				else if (w.hasCurseEnchant())                           w.enchant(null);
				result = w;
				break;
			case 2:
				Armor a = Generator.randomArmor(floorset);
				if (!a.hasGoodGlyph() && Random.Int(10) < level)        a.inscribe();
				else if (a.hasCurseGlyph())                             a.inscribe(null);
				result = a;
				break;
			case 3:
				result = Generator.randomUsingDefaults(Generator.Category.RING);
				break;
			case 4:
				result = Generator.random(Generator.Category.ARTIFACT);
				break;
		}
		//minimum level is 1/2/3/4/5/6 when the ring level is 1/3/5/7/9/11
		if (result.isUpgradable()){
			int minLevel = (level+1)/2;
			if (result.level() < minLevel){
				result.level(minLevel);
			}
		}
		result.cursed = false;
		result.cursedKnown = true;
		return result;
	}
}
