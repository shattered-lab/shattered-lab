/*
 * Shattered Lab, content pack "Magic Ling: weapons I".
 * ImperialExorcism: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * Tier 1. The fork gives it no ability; here the Duelist strikes twice as hard at undead and demonic enemies.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_a;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;

public class ImperialExorcism extends MLWeapon {

	{
		image = MLSheet.IMPERIAL;
		tier = 1;
		unique = true;
	}

	//in the hands of the spell swordswoman it shows her subclass
	@Override
	public int image(){
		return com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.spellsword.SpellswordClass.sword(
				com.shatteredpixel.shatteredpixeldungeon.coop.Party.ownerOf( this ), image );
	}

	public static final String DETACH = "DETACH_IMPERIAL";
	private static final String TRANSFER = "TRANSFER";

	public static int cold(Weapon host, Char defender){
		if (!(host instanceof ImperialExorcism) && host.imperialBlade == null) return 0;
		if (defender.buff(Chill.class) == null && defender.buff(Frost.class) == null) return 0;
		return Random.Int(1, 3 + Math.max(0, host.buffedLvl()));
	}

	/** The lines a weapon shows that carries this blade. */
	public static String hostInfo(Weapon host){
		ImperialExorcism blade = host.imperialBlade;
		String s = Messages.get(blade, "embedded", 2 + Math.max(0, host.buffedLvl()));
		if (blade.enchantment != null) s += "\n" + Messages.get(blade, "adds", blade.enchantment.name());
		return s;
	}

	public static void separate(Hero hero, Weapon host){
		ImperialExorcism blade = host.imperialBlade;
		if (blade == null) return;
		host.imperialBlade = null;
		if (!blade.collect()) Dungeon.level.drop(blade, hero.pos);
		hero.sprite.operate(hero.pos);
		updateQuickslot();
	}

	@Override
	public ArrayList<String> actions(Hero hero){
		ArrayList<String> list = super.actions(hero);
		if (isIdentified()) list.add(TRANSFER);
		return list;
	}

	@Override
	public String actionName(String action, Hero hero){
		return TRANSFER.equals(action) ? Messages.get(this,"transfer") : super.actionName(action,hero);
	}

	public boolean attach(Hero hero, MeleeWeapon host){
		if (host == null || host instanceof ImperialExorcism || host.imperialBlade != null
				|| !isIdentified() || !host.isIdentified() || !hero.belongings.contains(host)) return false;
		if (isEquipped(hero)){
			if (!doUnequip(hero,false,false)) return false;
		} else {
			if (!hero.belongings.backpack.contains(this)) return false;
			detachAll(hero.belongings.backpack);
		}
		host.imperialBlade = this;
		updateQuickslot();
		return true;
	}

	@Override
	public void execute(Hero hero, String action){
		super.execute(hero,action);
		if (!TRANSFER.equals(action) || !isIdentified()) return;
		GameScene.selectItem(new WndBag.ItemSelector(){
			public String textPrompt(){ return Messages.get(ImperialExorcism.this,"prompt"); }
			public boolean itemSelectable(Item item){
				return item instanceof MeleeWeapon && !(item instanceof ImperialExorcism)
						&& item.isIdentified() && ((MeleeWeapon)item).imperialBlade == null;
			}
			public void onSelect(Item item){
				if (itemSelectable(item) && attach(hero,(MeleeWeapon)item)){
					hero.sprite.operate(hero.pos);
					Sample.INSTANCE.play(Assets.Sounds.EVOKE);
					hero.spendAndNext(Actor.TICK);
				}
			}
		});
	}

	@Override
	public String desc(){
		return super.desc()+"\n\n"+Messages.get(this,"cold",2+Math.max(0,buffedLvl()));
	}

	@Override
	public int min(int lvl) {
		return 2 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 7 + lvl * 3;
	}

	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		strike( hero, target, (h, enemy) -> {
			boolean unholy = enemy.properties().contains( Char.Property.UNDEAD ) || enemy.properties().contains( Char.Property.DEMONIC );
			if (h.attack( enemy, unholy ? 2f : 1f, 0, Char.INFINITE_ACCURACY )){
				Sample.INSTANCE.play( Assets.Sounds.HIT_STRONG );
				if (!enemy.isAlive()) onAbilityKill( h, enemy );
			}
		} );
	}

	@Override
	public String abilityInfo() {
		return Messages.get( this, "ability_desc" );
	}
}
